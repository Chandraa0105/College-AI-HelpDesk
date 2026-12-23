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

    public String answer(String question) {
        String fallback = "Your ticket is saved. The college staff will reply.";
        if (key.isBlank() || model.isBlank()) return fallback;
        try {
            JsonNode res = RestClient.create().post().uri(url)
                    .header("Authorization", "Bearer " + key)
                    .body(Map.of("model", model, "messages", List.of(
                            Map.of("role", "system", "content",
                                    "You are the help desk of Narayana Engineering College, Nellore. Address: Muthukur Road, A.K. Nagar, Nellore 524004. Courses: B.Tech, M.Tech, MBA, MCA. Website: necn.ac.in. Answer briefly in plain text without Markdown or ** symbols. Never invent dates, fees or rules; ask the student to check with the college office."),
                            Map.of("role", "user", "content", question))))
                    .retrieve().body(JsonNode.class);
            String text = res.path("choices").path(0).path("message").path("content").asText();
            return text.length() > 5000 ? text.substring(0, 5000) : text;
        } catch (Exception e) {
            return fallback;
        }
    }
}

