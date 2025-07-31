package com.beniamin.projecttemplatewithauth.service;

import com.beniamin.projecttemplatewithauth.dto.LoginDto;
import com.beniamin.projecttemplatewithauth.dto.SignUpDto;
import com.beniamin.projecttemplatewithauth.dto.UserInfoDto;

public interface AuthService {
    String login(LoginDto loginDto);
    String register(SignUpDto signUpDto);
    UserInfoDto getUserInfo(String username);
}

