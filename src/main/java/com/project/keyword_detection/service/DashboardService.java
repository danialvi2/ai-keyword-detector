package com.project.keyword_detection.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

@Service
public class DashboardService {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public String dashboard(String query, Model model) {
        int total = jdbcTemplate.queryForObject("Select count(*) from analyzed_data", Integer.class);
        int flagged = jdbcTemplate.queryForObject("Select count(*) from analyzed_data where label = 1", Integer.class);
        double percentage = total == 0?0: (flagged * 100.0/total);

        model.addAttribute("total", total);
        model.addAttribute("flagged", flagged);
        model.addAttribute("percentage", String.format("%.2f", percentage));

        //Søke-felt i dashboard
        String sql = "Select post_id, text, confidence, analyzed_at" + " from analyzed_data where label = 1";
        Object[]params;

        if (query !=null && !query.trim().isEmpty()) {
            sql += " AND (LOWER(text) LIKE ?";
            String like = "%"+query.toLowerCase()+"%";
            params = new Object[]{like};
            model.addAttribute("query", query);
        } else {
            params = new Object[]{};
            model.addAttribute("query", "");
        }

        sql += " Order By analyzed_at DESC LIMIT 50";
        var flaggedPosts = params.length >0 ? jdbcTemplate.queryForList(sql, params):jdbcTemplate.queryForList(sql);
        model.addAttribute("flaggedPosts", flaggedPosts);
        return "dashboard";
    }
}

