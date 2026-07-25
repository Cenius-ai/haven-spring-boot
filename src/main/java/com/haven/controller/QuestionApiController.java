package com.haven.controller;

import com.haven.domain.Question;
import com.haven.service.QuestionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class QuestionApiController {

    private final QuestionService questionService;

    public QuestionApiController(QuestionService questionService) {
        this.questionService = questionService;
    }

    @GetMapping("/surveys/{surveyId}/questions")
    public ResponseEntity<List<Question>> listBySurvey(@PathVariable Long surveyId) {
        return ResponseEntity.ok(questionService.listBySurvey(surveyId));
    }

    @PostMapping("/surveys/{surveyId}/questions")
    public ResponseEntity<Question> create(@PathVariable Long surveyId, @RequestBody Question question) {
        return questionService.create(surveyId, question)
                .map(q -> ResponseEntity.status(HttpStatus.CREATED).body(q))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/questions/{id}")
    public ResponseEntity<Question> update(@PathVariable Long id, @RequestBody Question question) {
        return questionService.update(id, question)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/questions/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (questionService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/questions/reorder")
    public ResponseEntity<Void> reorder(@RequestBody List<Long> orderedIds) {
        questionService.reorder(orderedIds);
        return ResponseEntity.ok().build();
    }
}
