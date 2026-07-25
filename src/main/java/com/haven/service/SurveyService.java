package com.haven.service;

import com.haven.domain.Survey;
import com.haven.repository.SurveyRepository;
import com.haven.repository.SurveyResponseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SurveyService {

    private final SurveyRepository surveyRepo;
    private final SurveyResponseRepository responseRepo;

    public SurveyService(SurveyRepository surveyRepo, SurveyResponseRepository responseRepo) {
        this.surveyRepo = surveyRepo;
        this.responseRepo = responseRepo;
    }

    @Transactional(readOnly = true)
    public List<Survey> listAll() {
        return surveyRepo.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Optional<Survey> getById(Long id) {
        return surveyRepo.findById(id);
    }

    public Survey create(Survey survey) {
        if (survey.getCreatedAt() == null) {
            survey.setCreatedAt(LocalDateTime.now());
        }
        if (survey.getTitle() == null || survey.getTitle().isBlank()) {
            survey.setTitle("Untitled Survey");
        }
        return surveyRepo.save(survey);
    }

    public Optional<Survey> update(Long id, Survey updated) {
        return surveyRepo.findById(id).map(s -> {
            s.setTitle(updated.getTitle());
            s.setDescription(updated.getDescription());
            s.setPublished(updated.isPublished());
            return surveyRepo.save(s);
        });
    }

    public boolean delete(Long id) {
        if (surveyRepo.existsById(id)) {
            surveyRepo.deleteById(id);
            return true;
        }
        return false;
    }

    @Transactional(readOnly = true)
    public int countResponses(Long surveyId) {
        return responseRepo.countBySurveyId(surveyId);
    }
}
