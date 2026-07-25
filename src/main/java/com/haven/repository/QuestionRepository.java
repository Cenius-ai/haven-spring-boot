package com.haven.repository;

import com.haven.domain.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findBySurveyIdOrderByOrderIndexAsc(Long surveyId);
    int countBySurveyId(Long surveyId);
}
