package com.chery.cherycloud.demand.controller;

import com.chery.cherycloud.core.tool.api.R;
import com.chery.cherycloud.demand.dto.response.UserRespDTO;
import com.chery.cherycloud.demand.model.request.UserReq;
import com.chery.cherycloud.demand.model.vo.UserVO;
import com.chery.cherycloud.demand.service.IUserService;
import com.chery.cherycloud.demand.wrapper.UserWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器
 */
@Tag(name = "用户管理", description = "用户的增删改查接口")
@RestController
@RequestMapping("/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final IUserService userService;

    @Operation(summary = "根据ID查询用户", description = "根据用户ID获取用户详情")
    @GetMapping("/{id}")
    public R<UserVO> getById(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id) {
        return R.data(UserWrapper.build().entityVO(userService.getById(id)));
    }

    @Operation(summary = "查询用户列表", description = "根据条件查询用户列表")
    @GetMapping("/list")
    public R<List<UserVO>> list(UserReq userReq) {
        return R.data(UserWrapper.build().listVO( userService.list(userReq)));
    }

    @Operation(summary = "创建用户", description = "创建新用户")
    @PostMapping
    public R<Boolean> create(
            @Parameter(description = "用户信息", required = true)
            @Validated @RequestBody UserRespDTO userDTO) {
        return R.data(userService.create(userDTO));
    }

    @Operation(summary = "更新用户", description = "更新用户信息")
    @PutMapping
    public R<Boolean> update(
            @Parameter(description = "用户信息", required = true)
            @Validated @RequestBody UserRespDTO userDTO) {
        return R.data(userService.update(userDTO));
    }

    @Operation(summary = "删除用户", description = "根据ID删除用户")
    @DeleteMapping("/{id}")
    public R<Boolean> delete(
            @Parameter(description = "用户ID", required = true)
            @PathVariable Long id) {
        return R.data(userService.delete(id));
    }
}
