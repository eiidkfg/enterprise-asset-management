package com.asset.management.config;

import com.asset.management.entity.*;
import com.asset.management.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        createDefaultPermissions();
        createDefaultRoles();
        createDefaultDepartments();
        createDefaultAdminUser();
    }

    private void createDefaultPermissions() {
        String[] permissions = {"USER_MANAGE", "ROLE_MANAGE", "DEPARTMENT_MANAGE", "ASSET_MANAGE", "ASSET_REQUEST_MANAGE"};
        for (String permName : permissions) {
            if (permissionRepository.findByName(permName) == null) {
                Permission permission = new Permission();
                permission.setName(permName);
                permission.setDescription(permName + " permission");
                permissionRepository.save(permission);
            }
        }
    }

    private void createDefaultRoles() {
        if (roleRepository.findByName("ADMIN") == null) {
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("Administrator role");
            Set<Permission> adminPermissions = new HashSet<>();
            adminPermissions.add(permissionRepository.findByName("USER_MANAGE"));
            adminPermissions.add(permissionRepository.findByName("ROLE_MANAGE"));
            adminPermissions.add(permissionRepository.findByName("DEPARTMENT_MANAGE"));
            adminPermissions.add(permissionRepository.findByName("ASSET_MANAGE"));
            adminPermissions.add(permissionRepository.findByName("ASSET_REQUEST_MANAGE"));
            adminRole.setPermissions(adminPermissions);
            roleRepository.save(adminRole);
        }

        if (roleRepository.findByName("MANAGER") == null) {
            Role managerRole = new Role();
            managerRole.setName("MANAGER");
            managerRole.setDescription("Manager role");
            Set<Permission> managerPermissions = new HashSet<>();
            managerPermissions.add(permissionRepository.findByName("ASSET_MANAGE"));
            managerPermissions.add(permissionRepository.findByName("ASSET_REQUEST_MANAGE"));
            managerRole.setPermissions(managerPermissions);
            roleRepository.save(managerRole);
        }

        if (roleRepository.findByName("USER") == null) {
            Role userRole = new Role();
            userRole.setName("USER");
            userRole.setDescription("Regular user role");
            Set<Permission> userPermissions = new HashSet<>();
            userPermissions.add(permissionRepository.findByName("ASSET_REQUEST_MANAGE"));
            userRole.setPermissions(userPermissions);
            roleRepository.save(userRole);
        }
    }

    private void createDefaultDepartments() {
        String[] departments = {"技术部", "市场部", "财务部", "行政部"};
        for (String deptName : departments) {
            if (departmentRepository.findByName(deptName) == null) {
                Department department = new Department();
                department.setName(deptName);
                department.setDescription(deptName + " department");
                departmentRepository.save(department);
            }
        }
    }

    private void createDefaultAdminUser() {
        if (userRepository.findByUsername("admin") == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin"));
            admin.setName("管理员");
            admin.setEmail("admin@example.com");
            admin.setPhone("13800138000");
            admin.setDepartment(departmentRepository.findByName("行政部"));
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(roleRepository.findByName("ADMIN"));
            admin.setRoles(adminRoles);
            userRepository.save(admin);
        }
    }
}