package com.Project.AIProject.Service;


import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ResumeService {


    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final WebClient webClient=WebClient.create();

    @Autowired
    public GeminiResponse geminiResponse;


    public void getKeywords(MultipartFile file) throws IOException {
        try(InputStream inputStream=file.getInputStream()){
            PDDocument document=PDDocument.load(inputStream);
            PDFTextStripper pdfTextStripper = new PDFTextStripper();
            String content=pdfTextStripper.getText(document);
            System.out.println(content);
            document.close();
            String prompt = "Analyze this resume text. Return a strict JSON object with two keys: " +
                    "'technical' (technologies, tools, hard skills) and " +
                    "'behavioral' (soft skills, leadership, achievements). " +
                    "Do not include markdown formatting. Text:  " ;

            Map<String,Object> systemMessage=Map.of(
                    "role","user","parts", List.of(Map.of("text",prompt))
            );
            Map<String,Object> resumeData=Map.of(
                    "role","user","parts", List.of(Map.of("text",content))
            );
            List<Map<String, Object>> inputData = new ArrayList<>();
            inputData.add(systemMessage);
            inputData.add(resumeData);
            Map<String,Object> requestBody=Map.of("contents",inputData);
            System.out.println(requestBody);
            String response= geminiResponse.getResponse(requestBody);
            System.out.println("Response received!"); // Checkpoint 2
            System.out.println(response);

        }



    }
}
