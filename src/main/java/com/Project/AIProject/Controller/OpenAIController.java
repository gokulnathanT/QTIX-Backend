//package com.Project.AIProject.Controller;
//
//
//import org.springframework.ai.openai.OpenAiChatModel;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/openai")
//@CrossOrigin("*")
//public class OpenAIController {
//
//
//    private OpenAiChatModel chatModel;
//
//    public OpenAIController(OpenAiChatModel chatModel) {
//        this.chatModel = chatModel;
//    }
//
//    @GetMapping("/{message}")
//    public ResponseEntity<String> getResponse(@PathVariable String message){
//        String response=chatModel.call(message);
//        return ResponseEntity.ok(response);
//    }
//}
