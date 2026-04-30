package com.asset.management.controller;

import com.asset.management.entity.AssetPurchase;
import com.asset.management.service.AssetPurchaseService;
import com.asset.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/asset-purchases")
public class AssetPurchaseController {
    @Autowired
    private AssetPurchaseService assetPurchaseService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            model.addAttribute("purchases", assetPurchaseService.search(keyword.trim()));
            model.addAttribute("keyword", keyword.trim());
        } else {
            model.addAttribute("purchases", assetPurchaseService.findAll());
        }
        return "asset-purchases/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("purchase", new AssetPurchase());
        return "asset-purchases/form";
    }

    @PostMapping
    public String save(@ModelAttribute AssetPurchase purchase) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        purchase.setApplicant(userService.findByUsername(username));
        purchase.setStatus("PENDING");
        purchase.setPurchaseDate(LocalDate.now());
        assetPurchaseService.save(purchase);
        return "redirect:/asset-purchases";
    }

    @GetMapping("/approve/{id}")
    public String approve(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        assetPurchaseService.approve(id, userService.findByUsername(username));
        return "redirect:/asset-purchases";
    }

    @GetMapping("/reject/{id}")
    public String reject(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        assetPurchaseService.reject(id, userService.findByUsername(username));
        return "redirect:/asset-purchases";
    }

    @GetMapping("/complete/{id}")
    public String complete(@PathVariable Long id) {
        assetPurchaseService.complete(id);
        return "redirect:/asset-purchases";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            assetPurchaseService.delete(id);
        }
        return "redirect:/asset-purchases";
    }
}
