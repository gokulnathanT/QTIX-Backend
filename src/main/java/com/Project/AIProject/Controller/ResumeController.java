package com.Project.AIProject.Controller;


import com.Project.AIProject.Service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/resume")
@CrossOrigin("*")
public class ResumeController {

    @Autowired
    public ResumeService resumeService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadResume(@RequestParam("file")MultipartFile file) throws IOException {

        try{
            resumeService.getKeywords(file);
            return ResponseEntity.ok("resume uploaded successfully");
        }
        catch(Exception e){
            return ResponseEntity.badRequest().body("resume upload failed");
        }
    }
}
