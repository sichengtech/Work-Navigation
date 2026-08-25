package com.nav.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 管理后台配置
 *
 * 从 application.yml 中读取 nav 前缀的配置项：
 * - nav.password:  管理后台登录密码，默认 123456
 * - nav.data-file: 导航数据 JSON 文件路径，默认 data/nav-data.json
 * - nav.version:   应用版本号，默认读取 pom.xml 中的 <version>（打包时由 Maven 过滤注入 application.yml）
 *
 * 可在 JAR 同级放置 application.yml 覆盖默认值。
 */
@Component
@ConfigurationProperties(prefix = "nav")
public class AdminConfig {

    /** 管理后台登录密码，默认 123456 */
    private String password = "123456";

    /** 导航数据 JSON 文件路径（相对于 JAR 运行目录） */
    private String dataFile = "data/nav-data.json";

    /** 应用版本号，显示在首页底部和管理登录页 */
    private String version = "V1.1";

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDataFile() {
        return dataFile;
    }

    public void setDataFile(String dataFile) {
        this.dataFile = dataFile;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }
}
