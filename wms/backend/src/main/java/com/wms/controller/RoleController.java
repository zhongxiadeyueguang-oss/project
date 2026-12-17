package com.wms.controller;

import com.wms.common.PermissionCatalog;
import com.wms.common.RequirePerm;
import com.wms.common.Result;
import com.wms.dto.RoleSaveReq;
import com.wms.service.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @RequirePerm("role:manage")
    public Result<List<Map<String, Object>>> list() {
        return Result.ok(roleService.list());
    }

    @GetMapping("/options")
    @RequirePerm("user:manage")
    public Result<List<Map<String, Object>>> options() {
        return Result.ok(roleService.options());
    }

    @GetMapping("/permissions")
    @RequirePerm("role:manage")
    public Result<List<PermissionCatalog.Group>> catalog() {
        return Result.ok(roleService.catalog());
    }

    @PostMapping
    @RequirePerm("role:manage")
    public Result<Void> save(@Valid @RequestBody RoleSaveReq req) {
        roleService.save(req);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @RequirePerm("role:manage")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.ok();
    }
}
