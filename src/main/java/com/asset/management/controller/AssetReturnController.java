package com.asset.management.controller;

import com.asset.management.entity.AssetReceive;
import com.asset.management.entity.AssetReturn;
import com.asset.management.entity.User;
import com.asset.management.service.AssetReceiveService;
import com.asset.management.service.AssetReturnService;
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
@RequestMapping("/asset-returns")
public class AssetReturnController {
    @Autowired
    private AssetReturnService assetReturnService;

    @Autowired
    private AssetService assetService;

    @Autowired
    private UserService userService;

    @Autowired
    private AssetReceiveService assetReceiveService;

    @GetMapping
    public String list(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            model.addAttribute("returns", assetReturnService.search(keyword.trim()));
            model.addAttribute("keyword", keyword.trim());
        } else {
            model.addAttribute("returns", assetReturnService.findAll());
        }
        model.addAttribute("assets", assetService.findAll());
        return "asset-returns/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User currentUser = userService.findByUsername(username);
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("assetReturn", new AssetReturn());
        model.addAttribute("isAdmin", isAdmin);

        if (isAdmin) {
            // 管理员可以看到所有资产
            model.addAttribute("assets", assetService.findAll());
        } else {
            // 普通用户只能看到自己已领用的资产
            List<AssetReceive> myReceives = assetReceiveService.findApprovedByReceiverId(currentUser.getId());
            model.addAttribute("myReceives", myReceives);
        }

        return "asset-returns/form";
    }

    @PostMapping
    public String save(@ModelAttribute AssetReturn assetReturn,
                       @RequestParam(value = "assetId", required = false) String assetIdStr) {
        if (assetIdStr != null && !assetIdStr.trim().isEmpty()) {
            try {
                Long assetId = Long.parseLong(assetIdStr);
                assetReturn.setAsset(assetService.findById(assetId));
            } catch (NumberFormatException e) {
                // Invalid asset ID
            }
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        assetReturn.setReturner(userService.findByUsername(username));
        assetReturn.setStatus("PENDING");
        assetReturn.setReturnDate(LocalDate.now());
        assetReturnService.save(assetReturn);
        return "redirect:/asset-returns";
    }

    @GetMapping("/approve/{id}")
    public String approve(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        assetReturnService.approve(id, userService.findByUsername(username));
        return "redirect:/asset-returns";
    }

    @GetMapping("/reject/{id}")
    public String reject(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        assetReturnService.reject(id, userService.findByUsername(username));
        return "redirect:/asset-returns";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            assetReturnService.delete(id);
        }
        return "redirect:/asset-returns";
    }
}
