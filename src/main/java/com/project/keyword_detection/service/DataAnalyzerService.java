package com.project.keyword_detection.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class DataAnalyzerService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private AiService aiService;

    public void analyzeAndSaveAll(){

        int batchSize = 20000;
        int offset = 0;

        while (true) {
            String selectSql =
                    "Select id,tekst from social_media_posts" +
                            " ORDER BY id limit " + batchSize + " OFFSET " + offset;

            //Hent en batch fra DB
            List<Map<String, Object>> posts = jdbcTemplate.queryForList(selectSql);
            if (posts.isEmpty()) {
                System.out.println("Ingen flere innlegg - stopper ved oppset " +offset);
                break;
            }

            System.out.println("Leser batch med offset " +offset+ "(" +posts.size()+" innlegg)");

            //Analyser hver rad i batchen
            for (Map<String, Object> post : posts) {
                try {

                int id = ((Number) post.get("id")).intValue();
                String text = (String) post.get("tekst");

                Map<String, Object> response = aiService.analyzeText(text);
                    if (response != null && response.containsKey("label")) {
                        int label = ((Number)
                                response.get("label")).intValue();
                        double confidence = ((Number)
                                response.get("confidence")).doubleValue();
                        String version = (String) response.getOrDefault("model_version", "v1.0");


                        int exists = jdbcTemplate.queryForObject("Select count(*) from analyzed_data WHERE post_id = ?", Integer.class, id);

                        if (exists == 0){
                        jdbcTemplate.update("Insert into analyzed_data (post_id, text, label, confidence, model_version, analyzed_at)" +
                                "Values(?,?,?,?,?, CURRENT_TIMESTAMP)", id, text, label, confidence, version);
                        }
                    }

        } catch (Exception e){
                    System.out.println("Feil ved analyse av innlegg " +post.get("id")+":"+e.getMessage());
                }
            }

            //Oppdater offset etter ferdig batch
            offset += batchSize;
            System.out.println("Ferdig med batch til offset " +offset+"("+posts.size()+" rader)");
        }

        System.out.println("Ferdig analysert alle poster!");

    }

}
