package com.exam.question.service;

import com.exam.common.exception.BadRequestException;
import com.exam.common.exception.ForbiddenException;
import com.exam.common.security.UserPrincipal;
import com.exam.question.dto.QuestionDtos.*;
import com.exam.question.entity.Question;
import com.exam.question.repository.QuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {

    @Mock private QuestionRepository questionRepository;
    private QuestionService questionService;

    private final UserPrincipal faculty = new UserPrincipal(2L, "faculty@test.com", "Dr. Faculty", "ROLE_FACULTY");
    private final UserPrincipal otherFaculty = new UserPrincipal(3L, "other@test.com", "Other", "ROLE_FACULTY");

    @BeforeEach
    void setUp() {
        questionService = new QuestionService(questionRepository);
    }

    @Test
    void createValidMcqQuestionSucceeds() {
        when(questionRepository.save(any(Question.class))).thenAnswer(inv -> {
            Question q = inv.getArgument(0);
            q.setId(1L);
            return q;
        });

        QuestionRequest req = new QuestionRequest(
                "What is 2 + 2?", "Math", "Arithmetic", "EASY", "MCQ",
                BigDecimal.valueOf(2), "B", null, null, null, "Basic math",
                List.of(new OptionDto("A", "3"), new OptionDto("B", "4"),
                        new OptionDto("C", "5"), new OptionDto("D", "6"))
        );

        QuestionDto created = questionService.create(req, faculty);
        assertEquals(1L, created.id());
        assertEquals("B", created.correctOptionKey());
        assertEquals(4, created.options().size());
    }

    @Test
    void createMcqWithInvalidCorrectKeyThrows() {
        QuestionRequest req = new QuestionRequest(
                "Bad key?", "Math", "Arithmetic", "EASY", "MCQ",
                BigDecimal.ONE, "Z", null, null, null, null,
                List.of(new OptionDto("A", "1"), new OptionDto("B", "2"))
        );
        assertThrows(BadRequestException.class, () -> questionService.create(req, faculty));
    }

    @Test
    void facultyCannotDeleteAnotherFacultyQuestion() {
        Question q = new Question();
        q.setId(5L);
        q.setCreatedBy(faculty.id());
        q.setActive(true);
        when(questionRepository.findById(5L)).thenReturn(Optional.of(q));
        assertThrows(ForbiddenException.class, () -> questionService.delete(5L, otherFaculty));
    }

    @Test
    void batchStudentDtoNeverExposesCorrectAnswer() {
        Question q = new Question();
        q.setId(9L);
        q.setQuestionText("Secret answer test?");
        q.setSubject("CS");
        q.setTopic("Security");
        q.setDifficulty(Question.Difficulty.MEDIUM);
        q.setQuestionType(Question.QuestionType.MCQ);
        q.setMarks(BigDecimal.valueOf(2));
        q.setCorrectOptionKey("A");
        q.setExplanation("Hidden before submit");
        q.setActive(true);

        when(questionRepository.findByIdInAndActiveTrue(List.of(9L))).thenReturn(List.of(q));
        List<StudentQuestionDto> studentList = questionService.getBatchStudentInternal(List.of(9L));
        assertEquals(1, studentList.size());
        // Record StudentQuestionDto literally does not have correctOptionKey or explanation fields
        assertEquals(9L, studentList.get(0).id());
    }
}
