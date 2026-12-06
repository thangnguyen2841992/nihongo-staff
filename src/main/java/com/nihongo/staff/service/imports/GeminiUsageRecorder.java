package com.nihongo.staff.service.imports;

import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.ZoneId;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

/**
 * Counts book-import requests to Gemini in the shared gemini_usage table, so the admin usage panel (nihongo-user)
 * sees the whole project's use of the daily quota. Same table and day as nihongo-user's GeminiUsage.
 * Never slows down or breaks an import: rows are written on a background thread and failures are ignored.
 */
@Component
public class GeminiUsageRecorder {
    private static final Logger log = LoggerFactory.getLogger(GeminiUsageRecorder.class);
    /** Gemini's requests-per-day quota resets at midnight Pacific time. */
    static final ZoneId QUOTA_ZONE = ZoneId.of("America/Los_Angeles");
    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS gemini_usage (
              usage_day DATE NOT NULL,
              model VARCHAR(100) NOT NULL,
              requests INT NOT NULL DEFAULT 0,
              rate_limited INT NOT NULL DEFAULT 0,
              last_request_at DATETIME(3) NULL,
              last_rate_limited_at DATETIME(3) NULL,
              PRIMARY KEY (usage_day, model)
            )""";
    private static final String COUNT = """
            INSERT INTO gemini_usage (usage_day, model, requests, rate_limited, last_request_at, last_rate_limited_at)
            VALUES (?, ?, 1, ?, ?, ?)
            ON DUPLICATE KEY UPDATE requests = requests + 1, rate_limited = rate_limited + VALUES(rate_limited),
              last_request_at = VALUES(last_request_at),
              last_rate_limited_at = COALESCE(VALUES(last_rate_limited_at), last_rate_limited_at)""";

    private final JdbcTemplate jdbc;
    private final ExecutorService writer = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "gemini-usage");
        thread.setDaemon(true);
        return thread;
    });
    private volatile boolean tableReady;

    public GeminiUsageRecorder(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /** One request Gemini answered with {@code status}. */
    public void record(String model, int status) {
        if (model == null || model.isBlank()) return;
        Instant now = Instant.now();
        try {
            writer.execute(() -> write(model, status == 429, now));
        } catch (RejectedExecutionException ignored) {
            // shutting down
        }
    }

    private void write(String model, boolean rateLimited, Instant at) {
        try {
            if (!tableReady) synchronized (this) {
                if (!tableReady) { jdbc.execute(CREATE_TABLE); tableReady = true; }
            }
            Timestamp time = Timestamp.from(at);
            jdbc.update(COUNT, at.atZone(QUOTA_ZONE).toLocalDate(), model, rateLimited ? 1 : 0, time, rateLimited ? time : null);
        } catch (RuntimeException e) {
            log.debug("Could not count a Gemini request: {}", e.toString());
        }
    }

    @PreDestroy
    void stop() { writer.shutdown(); }
}
