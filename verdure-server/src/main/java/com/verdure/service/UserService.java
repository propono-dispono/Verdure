package com.verdure.service;

import com.verdure.dto.UserLoginDTO;
import com.verdure.entity.User;

public interface UserService {

    /**
     * 微信登录
     * @param userLoginDTO
     * @return
     */
    User wxLogin(UserLoginDTO userLoginDTO);
}
