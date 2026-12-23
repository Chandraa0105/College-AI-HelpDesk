package com.chandra.helpdesk;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.util.List;
import java.util.Map;

@Service
public class AiService {
    @Value("${llm.url}") private String url;
    @Value("${llm.key}") private String key;
    @Value("${llm.model}") private String model;

    private static final String INFO =
        "You are the help desk of Narayana Engineering College, Nellore (autonomous, affiliated to JNTUA, NAAC A+). "
        + "Address: Muthukur Road, A.K. Nagar, Nellore 524004. Website: necn.ac.in. "
        + "Courses: B.Tech (CSE, CSE-AI, AIML, AI-DS, ECE, EEE, Civil, Mechanical), M.Tech, MBA, MCA. "
        + "Attendance under B.Tech 2021 regulations: 75% aggregate across all courses and at least 40% in each course; other batches or courses may differ. "
        + "Answer the question directly first, in short plain text without Markdown. "
        + "For how-to questions, give practical steps and label them as general guidance. "
        + "Never invent dates, fees, timings, phone numbers or college rules. "
        + "Mention the college office only if something is missing, and say exactly what to ask.";

    public String answer(String question) {
        String fallback = "Your ticket is saved. The college staff will reply.";
        if (key.isBlank() || model.isBlank()) return fallback;
        try {
            JsonNode res = RestClient.create().post().uri(url)
                    .header("Authorization", "Bearer " + key)
                    .body(Map.of("model", model, "messages", List.of(
                            Map.of("role", "system", "content", INFO),
                            Map.of("role", "user", "content", question))))
                    .retrieve().body(JsonNode.class);
            String text = res.path("choices").path(0).path("message").path("content").asText();
            return text.length() > 5000 ? text.substring(0, 5000) : text;
        } catch (Exception e) {
            return fallback;
        }
    }
}