package be.uantwerpen.fti.se.backend.controller;

import be.uantwerpen.fti.se.backend.model.Permission;
import be.uantwerpen.fti.se.backend.repository.PermissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/permissions")
public class PermissionController {
    @Autowired
    private PermissionRepository permissionRepository;

    @GetMapping("/All")
    public List<Permission> getAllPermissions() {
        return ((List<Permission>) permissionRepository.findAll())
                .stream()
                .toList();
    }



}
