package com.haven.repository;

import com.haven.domain.SurveyResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SurveyResponseRepository extends JpaRepository<SurveyResponse, Long> {
    List<SurveyResponse> findBySurveyIdOrderBySubmittedAtDesc(Long surveyId);
    int countBySurveyId(Long surveyId);
}
