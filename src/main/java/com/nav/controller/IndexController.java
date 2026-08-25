package com.nav.controller;

import com.nav.config.AdminConfig;
import com.nav.model.NavData;
import com.nav.model.NavTheme;
import com.nav.service.NavService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 前台首页控制器
 *
 * 处理 GET / 请求，渲染导航展示页面。
 * 将导航数据和站点配置传递给 Thymeleaf 模板。
 */
@Controller
public class IndexController {

    private final NavService navService;
    private final AdminConfig adminConfig;

    public IndexController(NavService navService, AdminConfig adminConfig) {
        this.navService = navService;
        this.adminConfig = adminConfig;
    }

    /**
     * 前台首页
     *
     * 渲染所有分类及其导航项。
     * 导航项支持两种形态：
     * - 二级（直达链接）：name 渲染为可点击链接，无环境标签
     * - 三级（环境分组）：name + 多个环境标签
     *
     * @param model Thymeleaf 模型，传递 navData 和站点配置
     * @return 模板名称 index
     */
    @GetMapping("/")
    public String index(Model model) {
        NavData data = navService.getData();
        model.addAttribute("navData", data);
        model.addAttribute("siteTitle", data.getSiteTitle());
        model.addAttribute("siteSubtitle", data.getSiteSubtitle());
        model.addAttribute("siteFooter", data.getSiteFooter());
        model.addAttribute("siteThemeCss", NavTheme.resolve(data.getSiteTheme()).getCssPath());
        model.addAttribute("appVersion", adminConfig.getVersion());
        return "index";
    }
}
