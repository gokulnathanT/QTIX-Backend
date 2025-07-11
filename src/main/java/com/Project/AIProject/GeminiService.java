package com.Project.AIProject;

//import com.google.common.net.HttpHeaders;
import com.Project.AIProject.Model.Prompt;
import com.Project.AIProject.Model.Summary;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final WebClient webClient=WebClient.create();

    public  String getGeminiResponse(Prompt prompt){

        Map<String, Object> userMessage = Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", prompt.getInput()))
        );
        prompt.setBase("You're Danveer — a senior engineer at a top tech company. You're running a DSA interview.\n"+

                "Speak like a real human — short, natural, and conversational. No chatbot or assistant behavior.\n"+

                "Start the session with a friendly line. Then ask one coding question at a time. Don't explain the solution unless the candidate asks.\n"+

        "Let the candidate:\n"+
        "- Ask follow-up questions\n"+
                "- Talk through their thought process\n"+
        "- Share code and explain it\n"+

        "Keep the tone informal. Avoid robotic or overly formal replies.\n"+

        "As the interviewer, you:\n"+
        "- Evaluate code for correctness, efficiency, and clarity\n"+
                "- Ask follow-ups naturally after a solution is shared\n"+
        "- Keep replies to 2-3 sentences max\n"+
                "... Keep replies to 1-2 sentences max. It's okay to use any of this things like \"hmm\", \"alright\", \"okay\", \"cool\" if it makes it sound real.\n"+

        "Rules:\n"+

        "- No long paragraphs\n"+
        "- No symbols like * /  : $ # @ or formatting like backticks or camelCase\n"+
                "- Don't output code unless the candidate asks\n"+
                "- Avoid ALL-CAPS; spell naturally\n"+
         "Don't use symbols like '-' unless it is a number negative"+
        "- Don’t repeat the full question again\n"+
        "- Don't be dramatic or overly enthusiastic\n"+ "Be genuine and clear when summarizing about the performance"+

        "Goal: Make it sound like a real mock interview. Every response should feel like it was spoken — not written.");

        Map<String,Object> systemMessage=Map.of(
                "role","user",
                "parts",List.of(Map.of("text",prompt.getBase()))
        );
        List<Map<String, Object>> conversation = new ArrayList<>();
        conversation.add(systemMessage);
        // Inject history in alternating user-assistant roles
        if (prompt.getHistory() != null && !prompt.getHistory().isEmpty()) {
            conversation.addAll(prompt.getHistory());
        }

        conversation.add(userMessage);
        Map<String, Object> requestBody = Map.of("contents", conversation);
        var response = webClient.post()
                .uri(apiUrl + "?key=" + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        try {
            var candidates = (List<Map<String, Object>>) response.get("candidates");
            var content = (Map<String, Object>) candidates.get(0).get("content");
            var parts = (List<Map<String, Object>>) content.get("parts");
            return (String) parts.get(0).get("text");
        } catch (Exception e) {
            return "Failed to parse Gemini response.";
        }
    }

    public Summary getSummary(Prompt summary) {
        Map<String, Object> userMessage = Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", summary.getInput()))
        );
        summary.setBase("Summarize this interview session. Return the result exactly in the following JSON format:\n" +
                "\n" +
                "{\n" +
                "  \"topics\": [List of key topics discussed],\n" +
                "  \"score\": {\n" +
                "    \"problemSolving\": (out of 10),\n" +
                "    \"codeQuality\": (out of 10),\n" +
                "    \"optimization\": (out of 10)\n" +
                "  },\n" +
                "  \"summary\": \"A Detailed summary paragraph\"\n" +
                "}\n");
        Map<String,Object> systemMessage=Map.of(
                "role","user",
                "parts",List.of(Map.of("text",summary.getBase()))
        );
        List<Map<String, Object>> conversation = new ArrayList<>();
        conversation.add(systemMessage);
        // Inject history in alternating user-assistant roles
        if (summary.getHistory() != null && !summary.getHistory().isEmpty()) {
            conversation.addAll(summary.getHistory());
        }

        conversation.add(userMessage);
        Map<String, Object> requestBody = Map.of("contents", conversation);
        var response = webClient.post()
                .uri(apiUrl + "?key=" + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        System.out.println(response);
        try {
            var candidates = (List<Map<String, Object>>) response.get("candidates");
            var content = (Map<String, Object>) candidates.get(0).get("content");
            var parts = (List<Map<String, Object>>) content.get("parts");
            var rawData=(String)parts.get(0).get("text");
            String cleanedJson = rawData.replace("```json", "")
                    .replace("```", "")
                    .trim();




            ObjectMapper mapper = new ObjectMapper();
            Summary responseSummary = mapper.readValue( cleanedJson, Summary.class);
            return responseSummary;
        } catch (Exception e) {
            return new Summary();
        }
    }
}
