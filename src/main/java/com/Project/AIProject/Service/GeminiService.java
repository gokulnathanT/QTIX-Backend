package com.Project.AIProject.Service;

import com.Project.AIProject.Model.Prompt;
import com.Project.AIProject.Model.Summary;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.HashMap;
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

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final WebClient webClient = WebClient.create("http://localhost:8000");

    // 1. THIS IS YOUR STATIC STATE. It will hold keywords and scores across requests.
    private static Prompt currentInterviewState = new Prompt();

    // Endpoint to clear the state when you start a fresh interview session
    public void resetInterview() {
        currentInterviewState = new Prompt();
        System.out.println("Interview state has been reset.");
    }

    public String getGeminiResponse(Prompt incomingPrompt) {

        // Update the static state with the latest input and history from frontend
        currentInterviewState.setInput(incomingPrompt.getInput());
        currentInterviewState.setHistory(incomingPrompt.getHistory());

        Map<String, Object> userMessage = Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", currentInterviewState.getInput()))
        );

        currentInterviewState.setBase("You're Danveer — a senior engineer at a top tech company. You're running a DSA interview.\n"+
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
                "Don't use symbols like '-' unless it is a number negative\n"+
                "- Don’t repeat the full question again\n"+
                "- Don't be dramatic or overly enthusiastic\n"+
                "- Be genuine and clear when summarizing about the performance\n"+
                "- Don't make the question bigger instead make it simple and relevant then in the followups add the constrains\n"+
                "Goal: Make it sound like a real mock interview. Every response should feel like it was spoken — not written.\n"+
                "CRITICAL: Your response must be a valid JSON object with two fields:\n" +
                "1. 'interviewer_text': The conversational line you speak to the candidate.\n" +
                "2. 'expected_keywords': A list of technical terms or concepts the candidate should mention in their next response.\n" +
                "Example format: {\"interviewer_text\": \"Hi! Let's start with a linked list problem.\", \"expected_keywords\": [\"node\", \"pointer\", \"next\", \"null\"]}");

        // Evaluate the answer against keywords generated in the PREVIOUS turn
        if (currentInterviewState.getPreviousKeywords() != null) {
            evaluateWithPythonService(currentInterviewState);
        }

        Map<String, Object> systemMessage = Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", currentInterviewState.getBase()))
        );

        List<Map<String, Object>> conversation = new ArrayList<>();
        conversation.add(systemMessage);

        if (currentInterviewState.getHistory() != null && !currentInterviewState.getHistory().isEmpty()) {
            conversation.addAll(currentInterviewState.getHistory());
        }

        conversation.add(userMessage);
        Map<String, Object> requestBody = Map.of("contents", conversation);
        String response = geminiResponse.getResponse(requestBody);

        try {
            JsonNode root = objectMapper.readTree(response);
            List<String> nextKeywords = objectMapper.convertValue(
                    root.path("expected_keywords"),
                    new TypeReference<List<String>>() {}
            );

            // Save the keywords into the STATIC state for the NEXT turn to evaluate
            currentInterviewState.setPreviousKeywords(nextKeywords);
            return root.path("interviewer_text").asText();

        } catch (Exception e) {
            return "hmm, i hit a snag. let's try that again.";
        }
    }

    private void evaluateWithPythonService(Prompt promptState) {
        Map<String, Object> payload = Map.of(
                "response", promptState.getInput(),
                "required_keywords", promptState.getPreviousKeywords()
        );

        try {
            Map<String, Object> result = webClient.post()
                    .uri("/api/evaluate")
                    .bodyValue(payload)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (result != null && result.containsKey("scores")) {
                Map<String, Object> scores = (Map<String, Object>) result.get("scores");
                List<String> feedback = (List<String>) result.get("feedback");

                Map<String, Double> turnScores = new HashMap<>();
                scores.forEach((k, v) -> turnScores.put(k, Double.valueOf(v.toString())));

                // Save these scores into the static Prompt state!
                promptState.addNlpScores(turnScores);

                System.out.println("NLP Relevance Score: " + scores.get("relevance"));
                System.out.println("NLP Clarity Score: " + scores.get("clarity"));
                System.out.println("NLP Depth Score: " + scores.get("depth"));
                System.out.println("Overall Q_HR Score: " + scores.get("overall"));
                System.out.println("Actionable Feedback: " + feedback);
                if(promptState.getAverageNlpScores()!=null){
                    System.out.println(promptState.getAverageNlpScores().toString());
                }


            }
        } catch (Exception e) {
            System.err.println("Python evaluation failed: " + e.getMessage());
        }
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

        Map<String, Object> systemMessage = Map.of(
                "role", "user",
                "parts", List.of(Map.of("text", summary.getBase()))
        );
        List<Map<String, Object>> conversation = new ArrayList<>();
        conversation.add(systemMessage);

        if (summary.getHistory() != null && !summary.getHistory().isEmpty()) {
            conversation.addAll(summary.getHistory());
        }

        conversation.add(userMessage);
        Map<String, Object> requestBody = Map.of("contents", conversation);

        try {
            String cleanedJson = geminiResponse.getResponse(requestBody);
            ObjectMapper mapper = new ObjectMapper();
            Summary responseSummary = mapper.readValue(cleanedJson, Summary.class);

            // 2. THIS IS WHERE WE INJECT THE STATIC SCORES
            responseSummary.setNlpScores(currentInterviewState.getAverageNlpScores());

            return responseSummary;
        } catch (Exception e) {
            return new Summary();
        }
    }
}