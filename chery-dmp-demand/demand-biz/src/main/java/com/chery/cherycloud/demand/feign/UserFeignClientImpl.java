package com.chery.cherycloud.demand.feign;

import com.chery.cherycloud.demand.dto.request.UserReqDTO;
import com.chery.cherycloud.demand.dto.response.UserRespDTO;
import com.chery.cherycloud.demand.api.feign.IUserFeignClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserFeignClientImpl implements IUserFeignClient {

    @Override
    public UserRespDTO getById(Long id) {
        return null;
    }

    @Override
    public List<UserRespDTO> list(UserReqDTO queryDTO) {
        return List.of();
    }

    @Override
    public UserRespDTO create(UserReqDTO userDTO) {
        return null;
    }

    @Override
    public UserRespDTO update(UserReqDTO userDTO) {
        return null;
    }

    @Override
    public Boolean delete(Long id) {
        return null;
    }
}
