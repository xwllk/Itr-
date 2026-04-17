package com.chery.cherycloud.demand.service;

import com.chery.cherycloud.core.mp.service.UShareService;
import com.chery.cherycloud.demand.dto.response.UserRespDTO;
import com.chery.cherycloud.demand.model.entity.User;
import com.chery.cherycloud.demand.model.request.UserReq;

import java.util.List;

/**
 * 用户服务接口
 */
public interface IUserService extends UShareService<User> {


    /**
     * 查询用户列表
     */
    List<User> list(UserReq queryDTO);

    /**
     * 创建用户
     */
    boolean create(UserRespDTO userDTO);

    /**
     * 更新用户
     */
    Boolean update(UserRespDTO userDTO);

    /**
     * 删除用户
     */
    Boolean delete(Long id);
}
