package com.nihongo.staff.service;

import com.nihongo.staff.model.*;
import com.nihongo.staff.model.dto.*;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
import com.nihongo.staff.security.ContentHtml;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/** Pure entity-to-DTO mappings for staff content (books, lessons, grammar, examples, keywords). */
final class StaffContentMapper {

    private StaffContentMapper() {
    }

    static ExerciseKeywordDTO mapExerciseToDTO(
            ExersiceKeyword entity
    ) {

        return ExerciseKeywordDTO.builder()
                .audioUrl(entity.getAudioAssetId() == null ? null : "/api/staff/imported-audio/exercises/" + entity.getExerciseKeywordId())
                .exerciseKeywordId(
                        entity.getExerciseKeywordId()
                )
                .contentNihongo(
                        ContentHtml.clean(entity.getContentNihongo())
                )
                .answerA(
                        entity.getAnswerA()
                )
                .answerB(
                        entity.getAnswerB()
                )
                .answerC(
                        entity.getAnswerC()
                )
                .answerD(
                        entity.getAnswerD()
                )
                .correctAnswer(
                        entity.getCorrectAnswer()
                )
                .lessonId(
                        entity.getLessons()
                                .getLessonId()
                )
                .exerciseTypeId(
                        entity.getExerciseType()
                                .getExerciseTypeId()
                )
                .exerciseTypeName(
                        entity.getExerciseType()
                                .getName()
                )
                .build();
    }


    static BookResponse mapBook(
            Books book,
            List<ImageDTO> images
    ) {

        BookResponse response =
                new BookResponse();

        response.setBookId(
                book.getBookId()
        );

        response.setBookName(
                book.getBookName()
        );
        response.setPublicationStatus(book.getPublicationStatus() == null ? "PUBLISHED" : book.getPublicationStatus().name());

        response.setLevelName(
                book.getLevel().getLevelName()
        );

        response.setTypeName(
                book.getTypes().getTypeName()
        );

        response.setImageUrls(
                images
        );

        return response;
    }


    static LessonResponse mapLessonToResponse(
            Lessons lesson
    ) {

        LessonResponse response =
                new LessonResponse();

        response.setLessonId(
                lesson.getLessonId()
        );

        response.setName(
                lesson.getName()
        );

        response.setDescription(
                lesson.getDescription()
        );

        response.setBookId(
                lesson.getBook().getBookId()
        );

        response.setReading(
                ContentHtml.clean(lesson.getReading())
        );
        response.setAudioTrack(lesson.getAudioTrack());
        response.setAudioUrl(lesson.getAudioAssetId() == null ? null : "/api/staff/imported-audio/lessons/" + lesson.getLessonId());

        return response;
    }

    static String validAudioTrack(String track) {
        if (track == null || track.isBlank()) return null;
        if (!track.matches("(?:0[1-9]|[1-5][0-9]|6[0-4])"))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Số CD phải nằm trong 01–64.");
        return track;
    }


    static GrammarResponse mapGrammarToResponse(
            Grammar grammar
    ) {

        GrammarResponse response =
                new GrammarResponse();

        response.setGrammarId(
                grammar.getGrammarId()
        );

        response.setTitle(
                grammar.getTitle()
        );

        response.setDescription(
                grammar.getDescription()
        );

        response.setLessonId(
                grammar.getLessons()
                        .getLessonId()
        );

        response.setImageUrl(
                grammar.getImageUrl()
        );

        return response;
    }


    static ImageDTO mapImageToDTO(
            Images image
    ) {

        ImageDTO dto =
                new ImageDTO();

        dto.setImageId(
                image.getImageId()
        );

        dto.setImgUrl(
                image.getUrl()
        );

        return dto;
    }


    static ExampleResponse mapExampleToDTO(
            Example example
    ) {

        ExampleResponse response =
                new ExampleResponse();

        response.setExampleId(
                example.getExampleId()
        );

        response.setNihongo(
                ContentHtml.clean(example.getNihongo())
        );

        response.setVietnamese(
                ContentHtml.clean(example.getVietnamese())
        );

        response.setGrammarId(
                example.getGrammar()
                        .getGrammarId()
        );

        return response;
    }
}
