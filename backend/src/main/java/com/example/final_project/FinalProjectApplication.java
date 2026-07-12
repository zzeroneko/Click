package com.example.final_project;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableJpaAuditing
@SpringBootApplication
@EnableScheduling
public class FinalProjectApplication {

  public static void main(String[] args) {
    // .env 파일이 있으면 읽고, 없으면 OS 환경변수를 그대로 사용 (Docker 실행 대응)
    Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

    setPropertyIfPresent("MAIL_USERNAME", dotenv);
    setPropertyIfPresent("MAIL_PASSWORD", dotenv);
    setPropertyIfPresent("FRONT_USER_URL", dotenv);
    setPropertyIfPresent("FRONT_ADMIN_URL", dotenv);
    setPropertyIfPresent("CORS_ALLOWED_ORIGINS", dotenv);
    setPropertyIfPresent("TRUSTED_PROXY_CIDRS", dotenv);
    setPropertyIfPresent("SESSION_COOKIE_SECURE", dotenv);
    setPropertyIfPresent("CSRF_COOKIE_SECURE", dotenv);
    setPropertyIfPresent("SESSION_TIMEOUT", dotenv);
    setPropertyIfPresent("LOGIN_THROTTLE_MAX_REQUESTS", dotenv);
    setPropertyIfPresent("LOGIN_THROTTLE_WINDOW", dotenv);
    setPropertyIfPresent("EMAIL_THROTTLE_MAX_REQUESTS", dotenv);
    setPropertyIfPresent("EMAIL_THROTTLE_WINDOW", dotenv);
    setPropertyIfPresent("VERIFICATION_THROTTLE_MAX_REQUESTS", dotenv);
    setPropertyIfPresent("VERIFICATION_THROTTLE_WINDOW", dotenv);
    setPropertyIfPresent("PORTONE_API_SECRET", dotenv);
    setPropertyIfPresent("PORTONE_WEBHOOK_SECRET", dotenv);
    setPropertyIfPresent("PORTONE_STORE_ID", dotenv);
    setPropertyIfPresent("PORTONE_API_BASE_URL", dotenv);
    setPropertyIfPresent("PORTONE_WEBHOOK_TOLERANCE", dotenv);
    setPropertyIfPresent("UPLOAD_MAX_FILE_SIZE", dotenv);
    setPropertyIfPresent("UPLOAD_MAX_REQUEST_SIZE", dotenv);
    setPropertyIfPresent("ADMIN_USERNAME", dotenv);
    setPropertyIfPresent("ADMIN_PASSWORD", dotenv);

    SpringApplication.run(FinalProjectApplication.class, args);
  }

  private static void setPropertyIfPresent(String key, Dotenv dotenv) {
    String value = dotenv.get(key);
    if (value != null) {
      System.setProperty(key, value);
    }
  }
}
