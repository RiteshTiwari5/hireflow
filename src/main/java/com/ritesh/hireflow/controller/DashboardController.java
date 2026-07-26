package com.ritesh.hireflow.controller;

import com.ritesh.hireflow.dto.DashboardResponse;
import com.ritesh.hireflow.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final DashboardService dashboardService;
    @GetMapping
    public DashboardResponse getDashboardStats(){
        return dashboardService.getDashboardStats();
    }
}
