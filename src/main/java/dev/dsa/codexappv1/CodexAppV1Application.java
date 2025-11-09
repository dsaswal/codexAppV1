package dev.dsa.codexappv1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching
@EnableScheduling
public class CodexAppV1Application {

    public static void main(String[] args) {
        SpringApplication.run(CodexAppV1Application.class, args);
    }
}
