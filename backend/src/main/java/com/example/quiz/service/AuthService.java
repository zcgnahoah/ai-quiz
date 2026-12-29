package com.example.quiz.service;

import com.example.quiz.dto.LoginDTO;
import com.example.quiz.dto.RegisterDTO;
import com.example.quiz.vo.LoginVO;
import com.example.quiz.vo.UserVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    LoginVO register(RegisterDTO dto);

    UserVO currentUser();
}
