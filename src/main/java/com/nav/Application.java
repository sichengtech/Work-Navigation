package com.nav;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 工作导航系统 — 启动入口
 *
 * Spring Boot 应用启动类，使用嵌入式 Tomcat 容器。
 * 启动后可通过 http://localhost:8080 访问前台首页，
 * 通过 http://localhost:8080/admin/login 访问管理后台。
 */
@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
