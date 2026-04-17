package com.chery.cherycloud.demand.wrapper;

import com.chery.cherycloud.core.mp.support.BaseEntityWrapper;
import com.chery.cherycloud.demand.model.entity.User;
import com.chery.cherycloud.demand.model.vo.UserVO;
import org.springframework.stereotype.Component;


public class UserWrapper extends BaseEntityWrapper<User, UserVO> {

    public static UserWrapper build() {
        return new UserWrapper();
    }
    @Override
    public UserVO entityVO(User entity) {

        return null;
    }
}
