package com.example.final_project.config;

import com.example.final_project.service.MemberService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdminSetupConfig {

  private static final Logger log = LoggerFactory.getLogger(AdminSetupConfig.class);

  @Bean
  CommandLineRunner initAdmin(
      MemberService service,
      @Value("${ADMIN_USERNAME:}") String username,
      @Value("${ADMIN_PASSWORD:}") String password) {
    return args -> {
      if (username.isBlank() || password.isBlank()) {
        log.info("관리자 계정 자동 생성을 건너뜁니다.");
        return;
      }
      service.registerAdmin(username, password);
    };
  }
}