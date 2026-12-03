package com.nihongo.staff.controller;

import com.nihongo.staff.repository.ILessonsRepository;
import com.nihongo.staff.service.IStaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * The lessons of a level's published books (name, book) with how many exercises each has: what a learner must finish
 * for the course to be complete. No lesson content is returned.
 */
@RestController
@RequestMapping("/api/staff/levels")
@RequiredArgsConstructor
public class LessonChecklistController {
    public record LessonChecklistItem(Long lessonId, String name, Long bookId, long exercises) {}

    private final IStaffService staff;
    private final ILessonsRepository lessons;

    @PreAuthorize("@contentAccess.level(#levelId,authentication)")
    @GetMapping("/{levelId}/lesson-checklist")
    public List<LessonChecklistItem> checklist(@PathVariable Long levelId) {
        var books = staff.getBooksByLevel(levelId).stream()
                .filter(book -> "PUBLISHED".equals(book.getPublicationStatus()))
                .map(book -> book.getBookId()).toList();
        if (books.isEmpty()) return List.of();
        return lessons.exerciseCountsByBooks(books).stream()
                .map(row -> new LessonChecklistItem(((Number) row[0]).longValue(), (String) row[1],
                        row[2] == null ? null : ((Number) row[2]).longValue(), ((Number) row[3]).longValue()))
                .toList();
    }
}
