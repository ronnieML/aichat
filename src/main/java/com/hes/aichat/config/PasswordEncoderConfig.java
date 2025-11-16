package com.hes.aichat.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码编码器配置类
 * 独立于SecurityConfig，避免循环依赖
 */
@Configuration
public class PasswordEncoderConfig {

    /**
     * 密码编码器Bean
     * 将PasswordEncoder从SecurityConfig中分离出来，避免循环依赖
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}