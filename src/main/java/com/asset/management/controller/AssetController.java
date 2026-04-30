package com.asset.management.controller;

import com.asset.management.entity.Asset;
import com.asset.management.entity.Department;
import com.asset.management.entity.User;
import com.asset.management.service.AssetService;
import com.asset.management.service.DepartmentService;
import com.asset.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/assets")
public class AssetController {
    @Autowired
    private AssetService assetService;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        List<Asset> assets;
        if (keyword != null && !keyword.trim().isEmpty()) {
            assets = assetService.search(keyword.trim());
            model.addAttribute("keyword", keyword.trim());
        } else {
            assets = assetService.findAll();
        }
        model.addAttribute("assets", assets);
        
        // 库存统计
        int totalQuantity = assets.stream().mapToInt(Asset::getQuantity).sum();
        long inUseCount = assets.stream().filter(a -> "在用".equals(a.getStatus())).count();
        long idleCount = assets.stream().filter(a -> "闲置".equals(a.getStatus())).count();
        long assetTypes = assets.stream().map(Asset::getType).distinct().count();
        
        model.addAttribute("totalQuantity", totalQuantity);
        model.addAttribute("inUseCount", inUseCount);
        model.addAttribute("idleCount", idleCount);
        model.addAttribute("assetTypes", assetTypes);
        
        return "assets/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("asset", new Asset());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("users", userService.findAll());
        return "assets/form";
    }

    @PostMapping
    public String save(@ModelAttribute Asset asset,
                       @RequestParam(value = "departmentId", required = false) String departmentIdStr,
                       @RequestParam(value = "userId", required = false) String userIdStr) {
        if (departmentIdStr != null && !departmentIdStr.trim().isEmpty()) {
            try {
                Long departmentId = Long.parseLong(departmentIdStr);
                Department dept = departmentService.findById(departmentId);
                asset.setDepartment(dept);
            } catch (NumberFormatException e) {
                asset.setDepartment(null);
            }
        } else {
            asset.setDepartment(null);
        }
        if (userIdStr != null && !userIdStr.trim().isEmpty()) {
            try {
                Long userId = Long.parseLong(userIdStr);
                User user = userService.findById(userId);
                asset.setUser(user);
            } catch (NumberFormatException e) {
                asset.setUser(null);
            }
        } else {
            asset.setUser(null);
        }
        assetService.save(asset);
        return "redirect:/assets";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("asset", assetService.findById(id));
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("users", userService.findAll());
        return "assets/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        assetService.delete(id);
        return "redirect:/assets";
    }
}