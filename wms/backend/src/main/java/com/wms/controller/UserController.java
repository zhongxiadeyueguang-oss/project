package com.wms.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wms.common.Result;
import com.wms.common.RequirePerm;
import com.wms.dto.UserSaveReq;
import com.wms.entity.User;
import com.wms.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@RequirePerm("user:manage")
public class UserController {

    private final UserService userService;

    @GetMapping
    public Result<IPage<User>> page(@RequestParam(defaultValue = "1") long page,
                                    @RequestParam(defaultValue = "10") long size,
                                    @RequestParam(required = false) String kw) {
        return Result.ok(userService.page(page, size, kw));
    }

    /**
     * 人员下拉：拣货员、仓库负责人等场景，具备对应业务权限即可读取
     */
    @GetMapping("/options")
    @RequirePerm({"wave:assign", "wave:pick", "user:manage", "basedata:manage"})
    public Result<java.util.List<java.util.Map<String, Object>>> options(
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String perm,
            @RequestParam(required = false) String role) {
        return Result.ok(userService.options(warehouseId, perm, role));
    }

    @PostMapping
    public Result<Void> create(@Valid @RequestBody UserSaveReq req) {
        userService.save(req);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody UserSaveReq req) {
        userService.update(id, req);
        return Result.ok();
    }

    @PostMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return Result.ok();
    }
}
