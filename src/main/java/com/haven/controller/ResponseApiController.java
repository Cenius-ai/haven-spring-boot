package com.haven.controller;

import com.haven.domain.SurveyResponse;
import com.haven.service.ResponseService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/surveys/{surveyId}/responses")
public class ResponseApiController {

    private final ResponseService responseService;

    public ResponseApiController(ResponseService responseService) {
        this.responseService = responseService;
    }

    @GetMapping
    public ResponseEntity<List<SurveyResponse>> list(@PathVariable Long surveyId) {
        return ResponseEntity.ok(responseService.listBySurvey(surveyId));
    }

    @PostMapping
    public ResponseEntity<?> submit(@PathVariable Long surveyId, @RequestBody Map<Long, String> answers) {
        return responseService.submit(surveyId, answers)
                .map(r -> ResponseEntity.status(HttpStatus.CREATED).body((Object) Map.of(
                        "id", r.getId(),
                        "message", "Response submitted successfully."
                )))
                .orElse(ResponseEntity.badRequest().body(Map.of(
                        "error", "Survey not found or not published."
                )));
    }
}
