package com.chery.cherycloud.demand.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chery.cherycloud.core.log.exception.ServiceException;
import com.chery.cherycloud.core.mp.service.impl.UShareServiceImpl;
import com.chery.cherycloud.core.tool.api.ResultCode;
import com.chery.cherycloud.core.tool.utils.BeanUtil;
import com.chery.cherycloud.demand.dto.response.UserRespDTO;
import com.chery.cherycloud.demand.model.entity.User;
import com.chery.cherycloud.demand.mapper.UserMapper;
import com.chery.cherycloud.demand.model.query.UserQuery;
import com.chery.cherycloud.demand.model.request.UserReq;
import com.chery.cherycloud.demand.service.IUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends UShareServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public List<User> list(UserReq queryDTO) {
        UserQuery query = BeanUtil.copyProperties(queryDTO, UserQuery.class);
        return baseMapper.selectUserPage(new Page<>(1,10),query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean create(UserRespDTO userDTO) {
        // 创建用户
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);
        
        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(1);
        }

        return save( user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean update(UserRespDTO userDTO) {
        // 验证ID
        if (userDTO.getId() == null) {
            throw new ServiceException(ResultCode.PARAM_MISS);
        }


        // 更新用户
        User user = new User();
        BeanUtils.copyProperties(userDTO, user);

        return this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean delete(Long id) {
        return removeById(id);
    }
}
