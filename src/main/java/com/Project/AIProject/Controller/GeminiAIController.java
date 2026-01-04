package com.Project.AIProject.Controller;

//import org.springframework.ai.vertexai.gemini.VertexAiGeminiChatModel;
import com.Project.AIProject.Model.Prompt;
import com.Project.AIProject.Model.Summary;
import com.Project.AIProject.Service.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/geminiAI")
@CrossOrigin("*")
public class GeminiAIController {
    @Autowired
    private GeminiService geminiService;

    @PostMapping("/ask")
    public String getResponse(@RequestBody Prompt prompt){
        return geminiService.getGeminiResponse(prompt);
    }

    @PostMapping("/summary")
    public Summary getSummary(@RequestBody Prompt summary){
        return geminiService.getSummary(summary);
    }
}
