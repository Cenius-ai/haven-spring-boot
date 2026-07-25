package com.haven;

import com.haven.domain.*;
import com.haven.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final SurveyRepository surveyRepo;
    private final QuestionRepository questionRepo;
    private final SurveyResponseRepository responseRepo;
    private final AnswerRepository answerRepo;

    public DataSeeder(SurveyRepository surveyRepo, QuestionRepository questionRepo,
                      SurveyResponseRepository responseRepo, AnswerRepository answerRepo) {
        this.surveyRepo = surveyRepo;
        this.questionRepo = questionRepo;
        this.responseRepo = responseRepo;
        this.answerRepo = answerRepo;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (surveyRepo.count() > 0) {
            log.info("Seed data already present — skipping.");
            return;
        }
        log.info("Seeding demo data…");

        seedCustomerSatisfaction();
        seedEventFeedback();
        seedProductResearch();

        log.info("Seed complete: {} surveys created.", surveyRepo.count());
    }

    private void seedCustomerSatisfaction() {
        Survey s = new Survey("Customer Satisfaction Survey",
                "Help us understand how we're doing. Your honest feedback shapes our service.");
        s.setPublished(true);
        s.setCreatedAt(LocalDateTime.now().minusDays(30));
        surveyRepo.save(s);

        Question q1 = new Question(s, "TEXT", "Your name", null, false, 0);
        Question q2 = new Question(s, "RADIO", "How would you rate our service overall?",
                "Excellent,Very Good,Good,Fair,Poor", true, 1);
        Question q3 = new Question(s, "CHECKBOX", "Which services have you used?",
                "Customer Support,Product Consultation,Technical Help,Account Management,Billing", true, 2);
        Question q4 = new Question(s, "TEXTAREA", "What could we improve?", null, false, 3);
        Question q5 = new Question(s, "SELECT", "How did you hear about us?",
                "Search Engine,Social Media,Friend Referral,Advertisement,Other", false, 4);
        questionRepo.saveAll(List.of(q1, q2, q3, q4, q5));

        // 12 varied responses
        String[][] responseData = {
            {"Rebecca Okafor",  "Excellent", "Customer Support,Technical Help", "Faster email responses would help.", "Search Engine"},
            {"James Chen",      "Very Good", "Product Consultation,Billing", "Nothing major — keep it up.", "Friend Referral"},
            {"Maria Silva",     "Good",      "Customer Support", "Phone wait times are a bit long.", "Social Media"},
            {"David Park",      "Excellent", "Customer Support,Account Management", "Everything has been great!", "Search Engine"},
            {"Aisha Nguyen",    "Fair",      "Technical Help,Billing", "Billing statements are confusing.", "Advertisement"},
            {"Thomas Wright",   "Very Good","Customer Support,Product Consultation,Technical Help", "Love the knowledge base.", "Friend Referral"},
            {"Elena Rossi",     "Excellent", "Account Management", "My account manager is outstanding.", "Other"},
            {"Kwame Asante",    "Good",      "Customer Support,Billing", "Good but could be more proactive.", "Search Engine"},
            {"Sophie Laurent",  "Very Good","Technical Help,Product Consultation", "The tech team solved my issue fast.", "Social Media"},
            {"Raj Patel",       "Excellent", "Customer Support,Technical Help,Account Management", "Best support I've ever had.", "Friend Referral"},
            {"Lin Zhang",       "Good",      "Product Consultation", "The consultant was knowledgeable.", "Advertisement"},
            {"Nia Johnson",     "Very Good","Customer Support,Billing,Technical Help", "Solid experience overall.", "Search Engine"},
        };

        for (String[] row : responseData) {
            SurveyResponse resp = new SurveyResponse(s);
            resp.setSubmittedAt(s.getCreatedAt().plusDays((long)(Math.random() * 28)));
            responseRepo.save(resp);
            answerRepo.saveAll(List.of(
                new Answer(resp, q1, row[0]),
                new Answer(resp, q2, row[1]),
                new Answer(resp, q3, row[2]),
                new Answer(resp, q4, row[3]),
                new Answer(resp, q5, row[4])
            ));
        }
    }

    private void seedEventFeedback() {
        Survey s = new Survey("Event Feedback Form",
                "Thanks for attending! Tell us about your experience so we can make the next event even better.");
        s.setPublished(true);
        s.setCreatedAt(LocalDateTime.now().minusDays(14));
        surveyRepo.save(s);

        Question q1 = new Question(s, "TEXT", "Attendee name", null, false, 0);
        Question q2 = new Question(s, "SELECT", "Which event did you attend?",
                "Annual Conference,Workshop Series,Networking Mixer,Webinar,Lunch & Learn", true, 1);
        Question q3 = new Question(s, "RADIO", "Overall experience",
                "Outstanding,Great,Good,Average,Disappointing", true, 2);
        Question q4 = new Question(s, "CHECKBOX", "What stood out?",
                "Speaker Quality,Venue,Food & Drinks,Networking,Content Relevance,Organization", true, 3);
        Question q5 = new Question(s, "TEXTAREA", "Suggestions for future events", null, false, 4);
        questionRepo.saveAll(List.of(q1, q2, q3, q4, q5));

        String[][] responseData = {
            {"Marcus Webb",    "Annual Conference", "Outstanding", "Speaker Quality,Networking,Content Relevance", "More breakout sessions would be great."},
            {"Yuki Tanaka",    "Workshop Series",   "Great",       "Content Relevance,Organization",               "Hands-on exercises were the best part."},
            {"Fatima Al-Rashid","Networking Mixer", "Good",        "Food & Drinks,Networking",                      "Name tags with industries would help."},
            {"Oscar Lindholm", "Annual Conference", "Outstanding", "Speaker Quality,Venue,Organization",            "The keynote was world-class."},
            {"Priya Kapoor",   "Webinar",           "Great",       "Content Relevance,Speaker Quality",             "Please record sessions for later viewing."},
            {"Carlos Mendez",  "Lunch & Learn",     "Average",     "Food & Drinks",                                 "Topic was too basic for experienced folks."},
            {"Hannah Baker",   "Workshop Series",   "Outstanding", "Speaker Quality,Content Relevance,Organization","Will definitely attend the advanced series."},
            {"Dmitri Volkov",  "Annual Conference", "Great",       "Networking,Venue",                              "The venue was stunning."},
        };

        for (String[] row : responseData) {
            SurveyResponse resp = new SurveyResponse(s);
            resp.setSubmittedAt(s.getCreatedAt().plusDays((long)(Math.random() * 13)));
            responseRepo.save(resp);
            answerRepo.saveAll(List.of(
                new Answer(resp, q1, row[0]),
                new Answer(resp, q2, row[1]),
                new Answer(resp, q3, row[2]),
                new Answer(resp, q4, row[3]),
                new Answer(resp, q5, row[4])
            ));
        }
    }

    private void seedProductResearch() {
        Survey s = new Survey("Product Research Survey",
                "We're exploring new features and need your input. Your answers will directly influence our roadmap.");
        s.setPublished(true);
        s.setCreatedAt(LocalDateTime.now().minusDays(7));
        surveyRepo.save(s);

        Question q1 = new Question(s, "TEXT", "Your name", null, false, 0);
        Question q2 = new Question(s, "CHECKBOX", "Which features interest you most?",
                "Dark Mode,Dashboard Analytics,API Integrations,Mobile App,Team Collaboration,Automated Reports", true, 1);
        Question q3 = new Question(s, "RADIO", "How likely are you to recommend us?",
                "Very Likely,Likely,Neutral,Unlikely,Very Unlikely", true, 2);
        Question q4 = new Question(s, "SELECT", "Your primary use case",
                "Personal,Small Business,Enterprise,Education,Non-Profit", false, 3);
        Question q5 = new Question(s, "TEXTAREA", "Any other features you'd like to see?", null, false, 4);
        questionRepo.saveAll(List.of(q1, q2, q3, q4, q5));

        String[][] responseData = {
            {"Amir Hussain",   "Dark Mode,API Integrations,Mobile App",           "Very Likely", "Small Business", "A calendar integration would be useful."},
            {"Clara Johansson","Dashboard Analytics,Automated Reports",           "Likely",      "Enterprise",    "We need better export options."},
            {"Jordan Miles",   "Dark Mode,Team Collaboration,Mobile App",         "Very Likely", "Personal",      "Love the direction you're heading."},
            {"Mei-Lin Wu",     "API Integrations,Automated Reports,Dashboard Analytics","Neutral","Education",   "Pricing for schools would help adoption."},
            {"Samir Desai",    "Mobile App,Dark Mode,Team Collaboration",         "Likely",      "Non-Profit",    "Offline mode would be a game-changer."},
        };

        for (String[] row : responseData) {
            SurveyResponse resp = new SurveyResponse(s);
            resp.setSubmittedAt(s.getCreatedAt().plusDays((long)(Math.random() * 6)));
            responseRepo.save(resp);
            answerRepo.saveAll(List.of(
                new Answer(resp, q1, row[0]),
                new Answer(resp, q2, row[1]),
                new Answer(resp, q3, row[2]),
                new Answer(resp, q4, row[3]),
                new Answer(resp, q5, row[4])
            ));
        }
    }
}
