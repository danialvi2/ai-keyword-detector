package com.project.keyword_detection.controller;


import com.project.keyword_detection.service.DataAnalyzerService;
import com.project.keyword_detection.service.DatasetImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class keywordDetectionController {

    @Autowired
    DataAnalyzerService dataAnalyzerService;

    @Autowired
    private DatasetImportService datasetImportService;

    @GetMapping("/analyzeAll")
    public ResponseEntity<String> analyzeAllAsync(){
        dataAnalyzerService.analyzeAndSaveAll();
        return ResponseEntity.ok("Analyse av 700 000 innlegg er fullført.");
    }


    @GetMapping("/import-dataset")
    public String importDataset() {
        datasetImportService.importDataset();
        return "Datasettet importert til social_media_posts-tabellen";
    }

}
