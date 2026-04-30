package com.asset.management.controller;

import com.asset.management.entity.AssetReceive;
import com.asset.management.entity.User;
import com.asset.management.service.AssetReceiveService;
import com.asset.management.service.AssetService;
import com.asset.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/asset-receives")
public class AssetReceiveController {
    @Autowired
    private AssetReceiveService assetReceiveService;

    @Autowired
    private AssetService assetService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User currentUser = userService.findByUsername(username);
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            // 管理员可以查看所有领用记录
            if (keyword != null && !keyword.trim().isEmpty()) {
                model.addAttribute("receives", assetReceiveService.search(keyword.trim()));
                model.addAttribute("keyword", keyword.trim());
            } else {
                model.addAttribute("receives", assetReceiveService.findAll());
            }
        } else {
            // 普通用户只能查看自己的领用记录
            if (keyword != null && !keyword.trim().isEmpty()) {
                // 先搜索所有，然后过滤
                List<AssetReceive> allReceives = assetReceiveService.search(keyword.trim());
                List<AssetReceive> myReceives = allReceives.stream()
                    .filter(r -> r.getReceiver() != null && r.getReceiver().getId().equals(currentUser.getId()))
                    .collect(java.util.stream.Collectors.toList());
                model.addAttribute("receives", myReceives);
                model.addAttribute("keyword", keyword.trim());
            } else {
                model.addAttribute("receives", assetReceiveService.findApprovedByReceiverId(currentUser.getId()));
            }
        }
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("assets", assetService.findAll());
        return "asset-receives/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("assetReceive", new AssetReceive());
        model.addAttribute("assets", assetService.findAll());
        return "asset-receives/form";
    }

    @PostMapping
    public String save(@ModelAttribute AssetReceive assetReceive,
                       @RequestParam(value = "assetId", required = false) String assetIdStr) {
        if (assetIdStr != null && !assetIdStr.trim().isEmpty()) {
            try {
                Long assetId = Long.parseLong(assetIdStr);
                assetReceive.setAsset(assetService.findById(assetId));
            } catch (NumberFormatException e) {
                // Invalid asset ID
            }
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        assetReceive.setReceiver(userService.findByUsername(username));
        assetReceive.setStatus("PENDING");
        assetReceive.setReceiveDate(LocalDate.now());
        assetReceiveService.save(assetReceive);
        return "redirect:/asset-receives";
    }

    @GetMapping("/approve/{id}")
    public String approve(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        assetReceiveService.approve(id, userService.findByUsername(username));
        return "redirect:/asset-receives";
    }

    @GetMapping("/reject/{id}")
    public String reject(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        assetReceiveService.reject(id, userService.findByUsername(username));
        return "redirect:/asset-receives";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            assetReceiveService.delete(id);
        }
        return "redirect:/asset-receives";
    }
}
