package com.Project.AIProject.Service;

//import com.google.common.net.HttpHeaders;
import com.Project.AIProject.Model.Prompt;
import com.Project.AIProject.Model.Summary;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    @Autowired
    public GeminiResponse geminiResponse;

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
        "- Don't make the question bigger instead make it simple and relevant then in the followups add the constrains"+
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
        String response=geminiResponse.getResponse((requestBody));
        return response;

    }

    public Summary getSummary(Prompt summary) {
        Map<String, Object> userMessage = Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", summary.getInput()))
        );
        summary.setBase(
                "Summarize this interview session. Evaluate the candidate using a rule-based approach. "
                        + "Each score must be independently assigned out of 10 based on FAANG-level standards. "
                        + "Use the following evaluation guidance internally while scoring:\n\n"
                        + "Problem Solving: 35% importance\n"
                        + "Code Quality: 25% importance\n"
                        + "Optimization: 25% importance\n"
                        + "Interactiveness: 15% importance\n\n"
                        + "Do NOT calculate or return any final or combined score. "
                        + "Return the result exactly in the following JSON format:\n\n"
                        + "{\n"
                        + "  \"topics\": [List only the discussed data structure and algorithm topics "
                        + "such as Array, Dynamic Programming, Linked List, String, Stack, etc.],\n"
                        + "  \"score\": {\n"
                        + "    \"problemSolving\": (score out of 10, strict and capability-based),\n"
                        + "    \"codeQuality\": (score out of 10, strict and capability-based),\n"
                        + "    \"optimization\": (score out of 10, strict and capability-based),\n"
                        + "    \"interactiveness\": (score out of 10, strict and capability-based)\n"
                        + "  },\n"
                        + "  \"summary\": \"A brief summary paragraph\"\n"
                        + "}\n"
        );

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
        try{
            String cleanedJson = geminiResponse.getResponse(requestBody);
            ObjectMapper mapper = new ObjectMapper();
            Summary responseSummary = mapper.readValue( cleanedJson, Summary.class);
            return responseSummary;
        } catch (Exception e) {
            return new Summary();
        }
    }
}
