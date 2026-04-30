package com.asset.management.controller;

import com.asset.management.entity.User;
import com.asset.management.entity.Role;
import com.asset.management.service.UserService;
import com.asset.management.service.DepartmentService;
import com.asset.management.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

@Controller
@RequestMapping("/users")
public class UserController {
    @Autowired
    private UserService userService;

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private RoleService roleService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "users/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("allRoles", roleService.findAll());
        return "users/form";
    }

    @PostMapping
    public String save(@ModelAttribute User user,
                       @RequestParam(value = "departmentId", required = false) String departmentIdStr,
                       @RequestParam(value = "roleIds", required = false) Long[] roleIds) {
        if (departmentIdStr != null && !departmentIdStr.trim().isEmpty()) {
            try {
                Long departmentId = Long.parseLong(departmentIdStr);
                user.setDepartment(departmentService.findById(departmentId));
            } catch (NumberFormatException e) {
                user.setDepartment(null);
            }
        } else {
            user.setDepartment(null);
        }
        if (roleIds != null) {
            Set<Role> roles = new HashSet<>();
            for (Long roleId : roleIds) {
                Role role = roleService.findById(roleId);
                if (role != null) {
                    roles.add(role);
                }
            }
            user.setRoles(roles);
        }
        userService.save(user);
        return "redirect:/users";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        User user = userService.findById(id);
        model.addAttribute("user", user);
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("allRoles", roleService.findAll());
        return "users/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        userService.delete(id);
        return "redirect:/users";
    }
}