package com.project.keyword_detection.controller;

import com.project.keyword_detection.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class dashboardController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    DashboardService dashboardService;

    @GetMapping("/dashboard")
    public String dashboardViewer(@RequestParam(value = "query", required = false)
                                      String query, Model model){
    return dashboardService.dashboard(query,model);
    }
}
