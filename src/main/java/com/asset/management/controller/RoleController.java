package com.asset.management.controller;

import com.asset.management.entity.Permission;
import com.asset.management.entity.Role;
import com.asset.management.service.RoleService;
import com.asset.management.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

@Controller
@RequestMapping("/roles")
public class RoleController {
    @Autowired
    private RoleService roleService;

    @Autowired
    private PermissionService permissionService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("roles", roleService.findAll());
        return "roles/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("role", new Role());
        model.addAttribute("permissions", permissionService.findAll());
        return "roles/form";
    }

    @PostMapping
    public String save(Role role, @RequestParam(value = "permissionIds", required = false) Long[] permissionIds) {
        if (permissionIds != null) {
            Set<Permission> permissions = new HashSet<>();
            for (Long permId : permissionIds) {
                Permission perm = permissionService.findById(permId);
                if (perm != null) {
                    permissions.add(perm);
                }
            }
            role.setPermissions(permissions);
        }
        roleService.save(role);
        return "redirect:/roles";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("role", roleService.findById(id));
        model.addAttribute("permissions", permissionService.findAll());
        return "roles/form";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        roleService.delete(id);
        return "redirect:/roles";
    }
}