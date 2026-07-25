package com.haven.service;

import com.haven.domain.Answer;
import com.haven.domain.Question;
import com.haven.domain.Survey;
import com.haven.domain.SurveyResponse;
import com.haven.repository.AnswerRepository;
import com.haven.repository.QuestionRepository;
import com.haven.repository.SurveyRepository;
import com.haven.repository.SurveyResponseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class ResponseService {

    private final SurveyResponseRepository responseRepo;
    private final SurveyRepository surveyRepo;
    private final QuestionRepository questionRepo;
    private final AnswerRepository answerRepo;

    public ResponseService(SurveyResponseRepository responseRepo, SurveyRepository surveyRepo,
                           QuestionRepository questionRepo, AnswerRepository answerRepo) {
        this.responseRepo = responseRepo;
        this.surveyRepo = surveyRepo;
        this.questionRepo = questionRepo;
        this.answerRepo = answerRepo;
    }

    @Transactional(readOnly = true)
    public List<SurveyResponse> listBySurvey(Long surveyId) {
        return responseRepo.findBySurveyIdOrderBySubmittedAtDesc(surveyId);
    }

    @Transactional(readOnly = true)
    public Optional<SurveyResponse> getById(Long id) {
        return responseRepo.findById(id);
    }

    public Optional<SurveyResponse> submit(Long surveyId, Map<Long, String> answers) {
        Optional<Survey> surveyOpt = surveyRepo.findById(surveyId);
        if (surveyOpt.isEmpty()) {
            return Optional.empty();
        }
        Survey survey = surveyOpt.get();
        if (!survey.isPublished()) {
            return Optional.empty();
        }

        SurveyResponse response = new SurveyResponse(survey);
        responseRepo.save(response);

        for (Map.Entry<Long, String> entry : answers.entrySet()) {
            Optional<Question> qOpt = questionRepo.findById(entry.getKey());
            if (qOpt.isPresent() && qOpt.get().getSurvey().getId().equals(surveyId)) {
                Answer answer = new Answer(response, qOpt.get(), entry.getValue());
                answerRepo.save(answer);
            }
        }

        return Optional.of(response);
    }

    @Transactional(readOnly = true)
    public List<Answer> getAnswers(Long responseId) {
        return answerRepo.findByResponseId(responseId);
    }
}
