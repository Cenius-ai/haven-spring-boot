package com.haven.service;

import com.haven.domain.Question;
import com.haven.domain.Survey;
import com.haven.repository.AnswerRepository;
import com.haven.repository.QuestionRepository;
import com.haven.repository.SurveyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class QuestionService {

    private final QuestionRepository questionRepo;
    private final SurveyRepository surveyRepo;
    private final AnswerRepository answerRepo;

    public QuestionService(QuestionRepository questionRepo, SurveyRepository surveyRepo,
                           AnswerRepository answerRepo) {
        this.questionRepo = questionRepo;
        this.surveyRepo = surveyRepo;
        this.answerRepo = answerRepo;
    }

    @Transactional(readOnly = true)
    public List<Question> listBySurvey(Long surveyId) {
        return questionRepo.findBySurveyIdOrderByOrderIndexAsc(surveyId);
    }

    @Transactional(readOnly = true)
    public Optional<Question> getById(Long id) {
        return questionRepo.findById(id);
    }

    public Optional<Question> create(Long surveyId, Question question) {
        return surveyRepo.findById(surveyId).map(survey -> {
            question.setSurvey(survey);
            int nextOrder = questionRepo.countBySurveyId(surveyId);
            question.setOrderIndex(nextOrder);
            return questionRepo.save(question);
        });
    }

    public Optional<Question> update(Long id, Question updated) {
        return questionRepo.findById(id).map(q -> {
            q.setType(updated.getType());
            q.setLabel(updated.getLabel());
            q.setOptions(updated.getOptions());
            q.setRequired(updated.isRequired());
            return questionRepo.save(q);
        });
    }

    public boolean delete(Long id) {
        if (questionRepo.existsById(id)) {
            answerRepo.deleteByQuestionId(id);
            questionRepo.deleteById(id);
            return true;
        }
        return false;
    }

    public void reorder(List<Long> orderedIds) {
        for (int idx = 0; idx < orderedIds.size(); idx++) {
            final int orderIndex = idx;
            questionRepo.findById(orderedIds.get(idx)).ifPresent(q -> {
                q.setOrderIndex(orderIndex);
                questionRepo.save(q);
            });
        }
    }
}
