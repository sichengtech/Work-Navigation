package com.nav.controller;

import com.nav.config.AdminConfig;
import com.nav.model.EnvUrl;
import com.nav.model.NavData;
import com.nav.model.NavItem;
import com.nav.model.NavTheme;
import com.nav.service.NavService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理后台控制器
 *
 * 所有 /admin/** 路径都由 AuthInterceptor 拦截认证。
 * 提供登录、退出、导航增删改查、站点配置等管理功能。
 * API 接口统一返回 JSON { success: true/false }。
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminConfig adminConfig;
    private final NavService navService;

    public AdminController(AdminConfig adminConfig, NavService navService) {
        this.adminConfig = adminConfig;
        this.navService = navService;
    }

    // ==================== 登录/退出 ====================

    /** 登录页面（GET） */
    @GetMapping("/login")
    public String loginPage(Model model) {
        model.addAttribute("appVersion", adminConfig.getVersion());
        return "admin-login";
    }

    /**
     * 执行登录（POST）
     *
     * 校验密码是否正确。通过后将 "admin" 写入 Session。
     * 密码错误返回登录页并显示错误提示。
     */
    @PostMapping("/login")
    public String login(@RequestParam String password, HttpServletRequest request, Model model) {
        if (adminConfig.getPassword().equals(password)) {
            request.getSession().setAttribute("admin", "true");
            return "redirect:/admin";
        }
        model.addAttribute("error", "密码错误");
        model.addAttribute("appVersion", adminConfig.getVersion());
        return "admin-login";
    }

    /** 管理后台首页 */
    @GetMapping("")
    public String adminPage(Model model) {
        NavData data = navService.getData();
        model.addAttribute("navData", data);
        model.addAttribute("siteTitle", data.getSiteTitle());
        model.addAttribute("siteSubtitle", data.getSiteSubtitle());
        model.addAttribute("siteFooter", data.getSiteFooter());
        model.addAttribute("siteTheme", NavTheme.resolve(data.getSiteTheme()).getCode());
        model.addAttribute("themes", NavTheme.values());
        return "admin";
    }

    /** 退出登录，清除 Session */
    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        request.getSession().invalidate();
        return "redirect:/admin/login";
    }

    // ==================== 分类管理 ====================

    /** 添加新分类 */
    @PostMapping("/api/add-category")
    @ResponseBody
    public Map<String, Object> addCategory(@RequestParam String name) {
        navService.addCategory(name);
        return successResult();
    }

    /** 编辑分类的名称和排序序号 */
    @PostMapping("/api/save-category")
    @ResponseBody
    public Map<String, Object> saveCategory(
            @RequestParam int categoryIndex,
            @RequestParam String name,
            @RequestParam int sort) {
        navService.updateCategory(categoryIndex, name, sort);
        return successResult();
    }

    /** 删除分类 */
    @PostMapping("/api/delete-category")
    @ResponseBody
    public Map<String, Object> deleteCategory(@RequestParam int categoryIndex) {
        navService.deleteCategory(categoryIndex);
        return successResult();
    }

    // ==================== 导航项管理 ====================

    /**
     * 保存导航项（新增或编辑）
     *
     * 参数说明：
     * - categoryIndex: 所属分类的索引
     * - itemIndex: 导航项索引，为空时表示新增
     * - name: 导航名称
     * - sort: 排序序号
     * - url: 直达地址（二级链接），不为空时忽略环境地址
     * - instruction: 导航说明
     * - envs[]: 环境名称数组（与环境地址表格对应）
     * - urls[]: URL 地址数组
     * - envSorts[]: 环境地址排序数组
     */
    @PostMapping("/api/save-item")
    @ResponseBody
    public Map<String, Object> saveItem(
            @RequestParam int categoryIndex,
            @RequestParam(required = false) Integer itemIndex,
            @RequestParam String name,
            @RequestParam int sort,
            @RequestParam(required = false) String url,
            @RequestParam(required = false) String instruction,
            @RequestParam(required = false) String[] envs,
            @RequestParam(required = false) String[] urls,
            @RequestParam(required = false, defaultValue = "") String[] envSorts) {
        // 构造导航项对象
        NavItem item = new NavItem();
        item.setName(name);
        item.setSort(sort);
        // 直达地址：有值时为二级链接，null 时为三级环境分组
        item.setUrl(url != null && !url.trim().isEmpty() ? url.trim() : null);
        item.setInstruction(instruction != null ? instruction : "");

        // 处理环境地址表格数据，将数组转换成 EnvUrl 对象列表
        List<EnvUrl> envUrlList = new ArrayList<>();
        if (envs != null && urls != null) {
            int len = Math.min(envs.length, urls.length);
            for (int i = 0; i < len; i++) {
                // 跳过空 URL 的行
                if (urls[i] != null && !urls[i].trim().isEmpty()) {
                    EnvUrl eu = new EnvUrl(envs[i], urls[i]);
                    if (i < envSorts.length && !envSorts[i].isEmpty()) {
                        try {
                            eu.setSort(Integer.parseInt(envSorts[i]));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                    envUrlList.add(eu);
                }
            }
        }
        // 环境地址列表为空时设为 null，保证 JSON 中不出现空数组
        item.setItems(envUrlList.isEmpty() ? null : envUrlList);

        // 有 itemIndex 为编辑，否则为新增
        if (itemIndex != null && itemIndex >= 0) {
            navService.updateItem(categoryIndex, itemIndex, item);
        } else {
            navService.saveItem(categoryIndex, item);
        }
        return successResult();
    }

    /** 删除导航项 */
    @PostMapping("/api/delete-item")
    @ResponseBody
    public Map<String, Object> deleteItem(
            @RequestParam int categoryIndex,
            @RequestParam int itemIndex) {
        navService.deleteItem(categoryIndex, itemIndex);
        return successResult();
    }

    // ==================== 数据查询 ====================

    /** 获取完整导航数据（JSON 格式，供前端调试用） */
    @GetMapping("/api/data")
    @ResponseBody
    public NavData getData() {
        return navService.getData();
    }

    // ==================== 站点配置 ====================

    /** 保存站点配置（标题/副标题/页脚/首页主题） */
    @PostMapping("/api/save-site-config")
    @ResponseBody
    public Map<String, Object> saveSiteConfig(
            @RequestParam String title,
            @RequestParam String subtitle,
            @RequestParam String footer,
            @RequestParam(required = false) String theme) {
        navService.saveSiteConfig(title, subtitle, footer, theme);
        return successResult();
    }

    // ==================== 工具方法 ====================

    /** 构造统一成功响应 */
    private Map<String, Object> successResult() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return result;
    }
}
