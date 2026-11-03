package com.nihongo.staff.controller;

import com.nihongo.staff.model.monitoring.MonitorEventRule;
import com.nihongo.staff.service.monitor.event.MonitorEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** Event của tất cả target, dùng cho bảng event dưới bản đồ Topology. */
@RestController @RequiredArgsConstructor
@RequestMapping("/api/staff/events")
@PreAuthorize("hasAnyRole('ADMIN','STAFF')")
public class MonitorEventsController {
    private final MonitorEventService service;
    @GetMapping
    public MonitorEventService.Page search(@RequestParam(required = false) MonitorEventRule.Severity severity,
            @RequestParam(required = false) Long beforeId) {
        return service.searchAll(severity, beforeId);
    }
}
