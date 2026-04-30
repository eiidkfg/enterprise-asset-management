package com.asset.management.controller;

import com.asset.management.service.AssetService;
import com.asset.management.service.AssetRequestService;
import com.asset.management.service.DepartmentService;
import com.asset.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    @Autowired
    private AssetService assetService;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private AssetRequestService assetRequestService;

    @Autowired
    private UserService userService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("totalAssets", assetService.findAll().size());
        model.addAttribute("totalDepartments", departmentService.findAll().size());
        model.addAttribute("totalUsers", userService.findAll().size());
        model.addAttribute("pendingRequests", assetRequestService.findByStatus("PENDING").size());
        model.addAttribute("approvedRequests", assetRequestService.findByStatus("APPROVED").size());
        model.addAttribute("rejectedRequests", assetRequestService.findByStatus("REJECTED").size());
        return "dashboard";
    }
}