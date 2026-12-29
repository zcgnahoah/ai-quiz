package com.example.quiz.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.quiz.common.BizException;
import com.example.quiz.common.ResultCode;
import com.example.quiz.dto.LoginDTO;
import com.example.quiz.dto.RegisterDTO;
import com.example.quiz.entity.User;
import com.example.quiz.mapper.UserMapper;
import com.example.quiz.security.JwtUtil;
import com.example.quiz.security.LoginUser;
import com.example.quiz.security.UserContext;
import com.example.quiz.service.AuthService;
import com.example.quiz.vo.LoginVO;
import com.example.quiz.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectOne(Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, dto.getUsername()));
        // 用户名不存在与密码错误给同样的提示，避免被撞库探测账号
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BizException(ResultCode.FORBIDDEN, "账号已被禁用");
        }
        return buildLoginVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterDTO dto) {
        Long exists = userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, dto.getUsername()));
        if (exists != null && exists > 0) {
            throw new BizException(ResultCode.CONFLICT, "用户名已被占用");
        }
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() == null || dto.getNickname().isBlank()
                ? dto.getUsername() : dto.getNickname());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);
        return buildLoginVO(user);
    }

    @Override
    public UserVO currentUser() {
        LoginUser loginUser = UserContext.require();
        User user = userMapper.selectById(loginUser.getId());
        if (user == null) {
            throw new BizException(ResultCode.UNAUTHORIZED, "用户不存在");
        }
        return new UserVO(user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }

    private LoginVO buildLoginVO(User user) {
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getRole());
        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.create(loginUser));
        vo.setExpiresIn(jwtUtil.getExpireSeconds());
        vo.setUser(new UserVO(user.getId(), user.getUsername(), user.getNickname(), user.getRole()));
        return vo;
    }
}
