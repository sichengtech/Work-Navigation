package com.nav.interceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 管理后台登录拦截器
 *
 * 校验 Session 中是否存在 admin 属性，未登录时：
 * - API 请求（/admin/api/*）返回 HTTP 401 + JSON 错误体，由前端 JS 处理跳转
 * - 页面请求（其他 /admin/*）返回 HTTP 302 重定向到登录页
 *
 * 这样设计的原因是：前端 fetch AJAX 请求遇到 302 时不会自动跳转页面，
 * 而 401 状态码可在 JS 中捕获并执行 window.location.href 跳转。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 检查 Session 中是否有登录标记
        Object admin = request.getSession().getAttribute("admin");
        if (admin != null) {
            return true; // 已登录，放行
        }

        String path = request.getRequestURI();
        if (path.startsWith("/admin/api/")) {
            // API 请求：返回 401 + JSON，让前端 JS 处理跳转
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"message\":\"未登录\"}");
        } else {
            // 页面请求：重定向到登录页
            response.sendRedirect("/admin/login");
        }
        return false;
    }
}
