package com.project.keyword_detection.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class DatasetImportService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void importDataset() {
        try {
            String projectDir = System.getProperty("user.dir");
            String csvPath = Paths.get(projectDir, "ai-python", "resources", "dataset2.csv").toString();

            File file = new File(csvPath);
            if (!file.exists()) {
                System.out.println("Fant ikke filen: " + csvPath);
                return;
            }

            BufferedReader reader = new BufferedReader(new FileReader(file));
            String sql = "Insert into social_media_posts (brukernavn, lokasjon, tidspunkt, tekst, label) Values(?,?,?,?,?)";
            int count = 0;
            List<Object[]> batch = new ArrayList<>();
            System.out.println("Starter import av datasett:" + csvPath);
            reader.readLine();

            String line;


            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String [] parts = line.split(";", 5);
                if (parts.length < 5) {
                    System.out.println("Hopper over linje (mangler kolonner):" + line);
                    continue;
                }

                String username = parts[0].trim();
                String location = parts[1].trim();
                String timestampStr = parts[2].trim();
                String text = parts[3].trim();
                String labelStr = parts[4].trim();

                Timestamp ts;
                try {
                   ts = Timestamp.valueOf(timestampStr.replace("T", ""));
                } catch (Exception e) {
                    ts = new Timestamp(System.currentTimeMillis());
                }

                int label;
                try {
                    label = Integer.parseInt(labelStr);
                } catch (NumberFormatException e) {
                    label = 0; //fallback
                }

                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

                try {
                    LocalDateTime parsedTime = LocalDateTime.parse(timestampStr, formatter);
                    batch.add(new Object[]{username,location,java.sql.Timestamp.valueOf(parsedTime),text,label});
                    count++;
                } catch (Exception e){
                    System.out.println("Ugyldig tidspunkt-format, hopper over linje: " +timestampStr);
                }


                if (batch.size()==5000){
                    jdbcTemplate.batchUpdate(sql,batch);
                    batch.clear();
                    System.out.println("Importert " +count+ " rader så langt...");
                }
            }

            if (batch.isEmpty()){
                jdbcTemplate.batchUpdate(sql,batch);
            }
            System.out.println("Ferdig! totalt importert: " +count+ "rader.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
