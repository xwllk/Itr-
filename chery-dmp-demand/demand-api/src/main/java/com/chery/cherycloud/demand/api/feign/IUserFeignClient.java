package com.chery.cherycloud.demand.api.feign;

import com.chery.cherycloud.demand.dto.response.UserRespDTO;
import com.chery.cherycloud.demand.dto.request.UserReqDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户 Feign 客户端接口
 */
@FeignClient(name = "chery-dmp-demand", contextId = "userFeignClient")
public interface IUserFeignClient {

    /**
     * 根据ID查询用户
     */
    @GetMapping("/feign/client/user/{id}")
    UserRespDTO getById(@PathVariable("id") Long id);

    /**
     * 查询用户列表
     */
    @GetMapping("/feign/client/user/list")
    List<UserRespDTO> list(UserReqDTO queryDTO);

    /**
     * 创建用户
     */
    @PostMapping("/feign/client/user")
    UserRespDTO create(@RequestBody UserReqDTO userDTO);

    /**
     * 更新用户
     */
    @PutMapping("/feign/client/user")
    UserRespDTO update(@RequestBody UserReqDTO userDTO);

    /**
     * 删除用户
     */
    @DeleteMapping("/feign/client/user/{id}")
    Boolean delete(@PathVariable("id") Long id);
}
