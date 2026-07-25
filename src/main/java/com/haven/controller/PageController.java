package com.haven.controller;

import com.haven.domain.Question;
import com.haven.domain.Survey;
import com.haven.domain.SurveyResponse;
import com.haven.service.QuestionService;
import com.haven.service.ResponseService;
import com.haven.service.SurveyService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class PageController {

    private final SurveyService surveyService;
    private final QuestionService questionService;
    private final ResponseService responseService;

    public PageController(SurveyService surveyService, QuestionService questionService,
                          ResponseService responseService) {
        this.surveyService = surveyService;
        this.questionService = questionService;
        this.responseService = responseService;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Survey> surveys = surveyService.listAll();
        // Attach response counts
        record SurveyCard(Survey survey, int responseCount) {}
        List<SurveyCard> cards = surveys.stream()
                .map(s -> new SurveyCard(s, surveyService.countResponses(s.getId())))
                .toList();
        model.addAttribute("surveys", cards);
        return "index";
    }

    @GetMapping("/surveys/new")
    public String newSurvey(Model model) {
        model.addAttribute("survey", null);
        model.addAttribute("isNew", true);
        return "builder";
    }

    @GetMapping("/surveys/{id}/edit")
    public String editSurvey(@PathVariable Long id, Model model) {
        return surveyService.getById(id).map(survey -> {
            model.addAttribute("survey", survey);
            model.addAttribute("isNew", false);
            model.addAttribute("questions", questionService.listBySurvey(id));
            return "builder";
        }).orElse("redirect:/");
    }

    @GetMapping("/surveys/{id}/respond")
    public String respondForm(@PathVariable Long id, Model model) {
        return surveyService.getById(id).map(survey -> {
            if (!survey.isPublished()) {
                return "redirect:/";
            }
            model.addAttribute("survey", survey);
            model.addAttribute("questions", questionService.listBySurvey(id));
            return "respond";
        }).orElse("redirect:/");
    }

    @GetMapping("/surveys/{id}/responses")
    public String viewResponses(@PathVariable Long id, Model model) {
        return surveyService.getById(id).map(survey -> {
            List<SurveyResponse> responses = responseService.listBySurvey(id);
            List<Question> questions = questionService.listBySurvey(id);
            model.addAttribute("survey", survey);
            model.addAttribute("questions", questions);
            model.addAttribute("responses", responses);
            return "responses";
        }).orElse("redirect:/");
    }
}
