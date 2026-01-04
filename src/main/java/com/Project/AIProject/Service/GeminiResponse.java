package com.Project.AIProject.Service;


import com.sun.jdi.request.ExceptionRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class GeminiResponse {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final WebClient webClient=WebClient.create();

    public String getResponse(Map<String,Object> requestBody){
        var response=webClient.post()
                .uri(apiUrl+"?key="+apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        System.out.println(response);
        try{
            var candidates = (List<Map<String, Object>>) response.get("candidates");
            var content = (Map<String, Object>) candidates.get(0).get("content");
            var parts = (List<Map<String, Object>>) content.get("parts");
            var rawData=(String)parts.get(0).get("text");

            String cleanedJson = rawData.replace("```json", "")
                    .replace("```", "")
                    .trim();
            return cleanedJson;
        }
        catch (Exception e){
            return "";
        }
    }
}
