package com.exam.question.service;

import com.exam.common.exception.BadRequestException;
import com.exam.common.exception.ForbiddenException;
import com.exam.common.exception.ResourceNotFoundException;
import com.exam.common.security.UserPrincipal;
import com.exam.question.dto.QuestionDtos.*;
import com.exam.question.entity.Question;
import com.exam.question.entity.QuestionOption;
import com.exam.question.repository.QuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class QuestionService {
    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public List<QuestionDto> search(String q, String subject, String difficulty, String type,
                                    UserPrincipal principal, boolean mineOnly) {
        Long ownerFilter = (principal.isAdmin() && !mineOnly) ? null : (mineOnly ? principal.id() : null);
        // Faculty sees their own questions by default; admin sees all
        if (principal.isFaculty()) {
            ownerFilter = principal.id();
        }

        Question.Difficulty diffEnum = parseDifficulty(difficulty);
        Question.QuestionType typeEnum = parseType(type);
        return questionRepository.search(ownerFilter, blankToNull(subject), diffEnum, typeEnum, blankToNull(q))
                .stream().map(this::toDto).toList();
    }

    public QuestionDto getById(Long id, UserPrincipal principal) {
        Question question = findActive(id);
        if (principal.isFaculty() && !question.getCreatedBy().equals(principal.id())) {
            throw new ForbiddenException("You can only view your own questions");
        }
        return toDto(question);
    }

    @Transactional
    public QuestionDto create(QuestionRequest req, UserPrincipal principal) {
        Question question = new Question();
        applyRequest(question, req);
        question.setCreatedBy(principal.id());
        question.setActive(true);
        return toDto(questionRepository.save(question));
    }

    @Transactional
    public QuestionDto update(Long id, QuestionRequest req, UserPrincipal principal) {
        Question question = findActive(id);
        if (principal.isFaculty() && !question.getCreatedBy().equals(principal.id())) {
            throw new ForbiddenException("You can only edit your own questions");
        }
        applyRequest(question, req);
        return toDto(questionRepository.save(question));
    }

    @Transactional
    public void delete(Long id, UserPrincipal principal) {
        Question question = findActive(id);
        if (principal.isFaculty() && !question.getCreatedBy().equals(principal.id())) {
            throw new ForbiddenException("You can only delete your own questions");
        }
        question.setActive(false);
        questionRepository.save(question);
    }

    public List<String> getSubjects() {
        return questionRepository.findDistinctSubjects();
    }

    public Map<String, Object> getStats(UserPrincipal principal) {
        long total = principal.isAdmin()
                ? questionRepository.countByActiveTrue()
                : questionRepository.countByCreatedByAndActiveTrue(principal.id());
        return Map.of("totalQuestions", total, "subjects", questionRepository.findDistinctSubjects());
    }

    public List<QuestionDto> getBatchInternal(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return questionRepository.findByIdInAndActiveTrue(ids).stream().map(this::toDto).toList();
    }

    public List<StudentQuestionDto> getBatchStudentInternal(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        return questionRepository.findByIdInAndActiveTrue(ids).stream().map(this::toStudentDto).toList();
    }

    private void applyRequest(Question question, QuestionRequest req) {
        Question.Difficulty diff = parseDifficulty(req.difficulty());
        if (diff == null) throw new BadRequestException("Difficulty must be EASY, MEDIUM, or HARD");
        Question.QuestionType type = parseType(req.questionType());
        if (type == null) throw new BadRequestException("Question type must be MCQ or PROGRAMMING");

        question.setQuestionText(req.questionText().trim());
        question.setSubject(req.subject().trim());
        question.setTopic(req.topic().trim());
        question.setDifficulty(diff);
        question.setQuestionType(type);
        question.setMarks(req.marks());
        question.setExplanation(blankToNull(req.explanation()));
        question.setStarterCode(blankToNull(req.starterCode()));
        question.setExpectedOutput(blankToNull(req.expectedOutput()));
        question.setProgrammingLanguage(blankToNull(req.programmingLanguage()));

        question.getOptions().clear();
        if (type == Question.QuestionType.MCQ) {
            if (req.options() == null || req.options().size() < 2) {
                throw new BadRequestException("MCQ questions require at least 2 options (4 recommended)");
            }
            Set<String> validKeys = new HashSet<>();
            for (OptionDto opt : req.options()) {
                if (opt.optionKey() == null || opt.optionKey().isBlank()
                        || opt.optionText() == null || opt.optionText().isBlank()) {
                    throw new BadRequestException("Each option must have a key and text");
                }
                String key = opt.optionKey().trim().toUpperCase();
                if (!validKeys.add(key)) {
                    throw new BadRequestException("Duplicate option key: " + key);
                }
                question.getOptions().add(new QuestionOption(question, key, opt.optionText().trim()));
            }
            String correct = req.correctOptionKey() == null ? "" : req.correctOptionKey().trim().toUpperCase();
            if (!validKeys.contains(correct)) {
                throw new BadRequestException("Correct option key must match one of the provided options: " + validKeys);
            }
            question.setCorrectOptionKey(correct);
        } else {
            question.setCorrectOptionKey(null);
        }
    }

    private Question findActive(Long id) {
        Question q = questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with ID: " + id));
        if (!Boolean.TRUE.equals(q.getActive())) {
            throw new ResourceNotFoundException("Question not found with ID: " + id);
        }
        return q;
    }

    private QuestionDto toDto(Question q) {
        List<OptionDto> opts = q.getOptions().stream()
                .map(o -> new OptionDto(o.getOptionKey(), o.getOptionText()))
                .toList();
        return new QuestionDto(
                q.getId(), q.getQuestionText(), q.getSubject(), q.getTopic(),
                q.getDifficulty().name(), q.getQuestionType().name(), q.getMarks(),
                q.getCorrectOptionKey(), q.getStarterCode(), q.getExpectedOutput(),
                q.getProgrammingLanguage(), q.getExplanation(), q.getCreatedBy(),
                opts, q.getCreatedAt(), q.getUpdatedAt()
        );
    }

    private StudentQuestionDto toStudentDto(Question q) {
        List<OptionDto> opts = q.getOptions().stream()
                .map(o -> new OptionDto(o.getOptionKey(), o.getOptionText()))
                .toList();
        return new StudentQuestionDto(
                q.getId(), q.getQuestionText(), q.getSubject(), q.getTopic(),
                q.getDifficulty().name(), q.getQuestionType().name(), q.getMarks(),
                q.getStarterCode(), q.getProgrammingLanguage(), opts
        );
    }

    private Question.Difficulty parseDifficulty(String raw) {
        if (raw == null || raw.isBlank() || "ALL".equalsIgnoreCase(raw)) return null;
        try { return Question.Difficulty.valueOf(raw.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { throw new BadRequestException("Invalid difficulty: " + raw); }
    }

    private Question.QuestionType parseType(String raw) {
        if (raw == null || raw.isBlank() || "ALL".equalsIgnoreCase(raw)) return null;
        try { return Question.QuestionType.valueOf(raw.trim().toUpperCase()); }
        catch (IllegalArgumentException e) { throw new BadRequestException("Invalid question type: " + raw); }
    }

    private String blankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}
