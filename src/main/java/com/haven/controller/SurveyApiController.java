package com.haven.controller;

import com.haven.domain.Survey;
import com.haven.service.SurveyService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/surveys")
public class SurveyApiController {

    private final SurveyService surveyService;

    public SurveyApiController(SurveyService surveyService) {
        this.surveyService = surveyService;
    }

    @GetMapping
    public List<Survey> list() {
        return surveyService.listAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Survey> get(@PathVariable Long id) {
        return surveyService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Survey> create(@RequestBody Survey survey) {
        Survey created = surveyService.create(survey);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Survey> update(@PathVariable Long id, @RequestBody Survey survey) {
        return surveyService.update(id, survey)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (surveyService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/{id}/stats")
    public ResponseEntity<Map<String, Object>> stats(@PathVariable Long id) {
        return surveyService.getById(id).map(s -> {
            Map<String, Object> stats = new HashMap<>();
            stats.put("responseCount", surveyService.countResponses(id));
            stats.put("questionCount", s.getQuestions().size());
            return ResponseEntity.ok(stats);
        }).orElse(ResponseEntity.notFound().build());
    }
}
