package com.example.quiz.config;

import com.example.quiz.entity.User;
import com.example.quiz.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 演示账号初始化：密码用 BCrypt 动态生成，所以不写在 SQL 里。
 * 关闭方式：app.init-demo-user=false
 */
@Component
@ConditionalOnProperty(prefix = "app", name = "init-demo-user", havingValue = "true", matchIfMissing = true)
public class DemoDataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataInitializer.class);
    private static final String DEFAULT_PASSWORD = "123456";

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public DemoDataInitializer(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        Long count = userMapper.selectCount(null);
        if (count != null && count > 0) {
            log.info("已存在用户数据，跳过演示账号初始化");
            return;
        }
        createUser("admin", "管理员", "ADMIN");
        createUser("student", "备考的同学", "USER");
        log.info("演示账号初始化完成：admin/123456（管理员）、student/123456（普通用户）");
    }

    private void createUser(String username, String nickname, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        user.setNickname(nickname);
        user.setRole(role);
        user.setStatus(1);
        userMapper.insert(user);
    }
}
