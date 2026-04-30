package com.asset.management.controller;

import com.asset.management.entity.Asset;
import com.asset.management.entity.AssetRequest;
import com.asset.management.entity.User;
import com.asset.management.service.AssetRequestService;
import com.asset.management.service.AssetService;
import com.asset.management.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Date;
import java.util.List;

/**
 * 资产申请控制器
 * 处理资产申请的增删改查及审批操作
 */
@Controller
@RequestMapping("/asset-requests")
public class AssetRequestController {

    // ==================== 常量定义 ====================

    /** 管理员角色标识 */
    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    /** 申请状态：待审批 */
    private static final String STATUS_PENDING = "PENDING";

    /** 视图路径：列表页 */
    private static final String VIEW_LIST = "asset-requests/list";

    /** 视图路径：表单页 */
    private static final String VIEW_FORM = "asset-requests/form";

    /** 重定向路径：列表页 */
    private static final String REDIRECT_LIST = "redirect:/asset-requests";

    // ==================== 依赖注入 ====================

    private final AssetRequestService assetRequestService;
    private final AssetService assetService;
    private final UserService userService;

    /**
     * 构造器注入（推荐方式，便于单元测试）
     *
     * @param assetRequestService 资产申请服务
     * @param assetService        资产服务
     * @param userService         用户服务
     */
    public AssetRequestController(AssetRequestService assetRequestService,
                                  AssetService assetService,
                                  UserService userService) {
        this.assetRequestService = assetRequestService;
        this.assetService = assetService;
        this.userService = userService;
    }

    // ==================== 查询方法 ====================

    /**
     * 查询资产申请列表
     * 支持按关键词搜索
     *
     * @param keyword 搜索关键词（可选）
     * @param model   视图模型
     * @return 列表页面视图
     */
    @GetMapping
    public String list(@RequestParam(value = "keyword", required = false) String keyword,
                       Model model) {
        List<AssetRequest> requests;
        String trimmedKeyword = (keyword != null) ? keyword.trim() : "";

        if (!trimmedKeyword.isEmpty()) {
            // 按关键词搜索
            requests = assetRequestService.search(trimmedKeyword);
            model.addAttribute("keyword", trimmedKeyword);
        } else {
            // 查询全部
            requests = assetRequestService.findAll();
        }

        model.addAttribute("requests", requests);
        return VIEW_LIST;
    }

    // ==================== 创建方法 ====================

    /**
     * 显示创建资产申请表单
     *
     * @param model 视图模型
     * @return 表单页面视图
     */
    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("request", new AssetRequest());
        model.addAttribute("assets", assetService.findAll());
        return VIEW_FORM;
    }

    // ==================== 保存方法 ====================

    /**
     * 保存资产申请
     * 自动设置申请人、申请时间和初始状态
     *
     * @param assetIdStr 资产ID字符串（表单参数）
     * @param request    资产申请对象
     * @param attributes 重定向属性（用于传递提示信息）
     * @return 重定向到列表页
     */
    @PostMapping
    public String save(@RequestParam(value = "assetId", required = false) String assetIdStr,
                       @ModelAttribute AssetRequest request,
                       RedirectAttributes attributes) {
        // 关联资产
        associateAsset(request, assetIdStr);

        // 设置申请人
        User currentUser = getCurrentUser();
        request.setUser(currentUser);

        // 设置申请时间和状态
        request.setRequestDate(new Date());
        request.setStatus(STATUS_PENDING);

        // 保存申请
        assetRequestService.save(request);

        // 添加成功提示
        attributes.addFlashAttribute("message", "资产申请提交成功");

        return REDIRECT_LIST;
    }

    // ==================== 审批方法 ====================

    /**
     * 审批通过资产申请
     *
     * @param id         申请ID
     * @param attributes 重定向属性
     * @return 重定向到列表页
     */
    @GetMapping("/approve/{id}")
    public String approve(@PathVariable Long id,
                          RedirectAttributes attributes) {
        User currentUser = getCurrentUser();
        assetRequestService.approve(id, currentUser);
        attributes.addFlashAttribute("message", "申请已审批通过");
        return REDIRECT_LIST;
    }

    /**
     * 拒绝资产申请
     *
     * @param id         申请ID
     * @param attributes 重定向属性
     * @return 重定向到列表页
     */
    @GetMapping("/reject/{id}")
    public String reject(@PathVariable Long id,
                         RedirectAttributes attributes) {
        User currentUser = getCurrentUser();
        assetRequestService.reject(id, currentUser);
        attributes.addFlashAttribute("message", "申请已拒绝");
        return REDIRECT_LIST;
    }

    // ==================== 删除方法 ====================

    /**
     * 删除资产申请（仅限管理员）
     *
     * @param id         申请ID
     * @param attributes 重定向属性
     * @return 重定向到列表页
     */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         RedirectAttributes attributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // 权限检查：仅管理员可删除
        if (isAdmin(auth)) {
            assetRequestService.delete(id);
            attributes.addFlashAttribute("message", "申请已删除");
        } else {
            attributes.addFlashAttribute("error", "无权删除：需要管理员权限");
        }

        return REDIRECT_LIST;
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 关联资产到申请
     *
     * @param request    资产申请对象
     * @param assetIdStr 资产ID字符串
     */
    private void associateAsset(AssetRequest request, String assetIdStr) {
        if (assetIdStr == null || assetIdStr.trim().isEmpty()) {
            return;
        }

        try {
            Long assetId = Long.parseLong(assetIdStr.trim());
            Asset asset = assetService.findById(assetId);
            request.setAsset(asset);
        } catch (NumberFormatException e) {
            // 无效的资产ID，记录日志或忽略
            // 生产环境建议使用日志框架：log.warn("Invalid asset ID: {}", assetIdStr);
        }
    }

    /**
     * 获取当前登录用户
     *
     * @return 当前用户对象
     */
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userService.findByUsername(username);
    }

    /**
     * 检查当前用户是否为管理员
     *
     * @param auth 认证信息
     * @return true-是管理员，false-不是管理员
     */
    private boolean isAdmin(Authentication auth) {
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        return auth.getAuthorities().stream()
                .anyMatch(authority -> ROLE_ADMIN.equals(authority.getAuthority()));
    }
}