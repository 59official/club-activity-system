package com.club.filter;

import javax.servlet.*;
import java.io.IOException;

/** 统一 UTF-8 编码过滤器。 */
public class EncodingFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) { }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        // 只对页面请求声明编码；静态资源（CSS/JS/图片）的 Content-Type 交给容器自己判断，
        // 否则 CSS 会被当成 text/html 下发，浏览器会拒绝应用样式。
        String uri = (request instanceof javax.servlet.http.HttpServletRequest)
                ? ((javax.servlet.http.HttpServletRequest) request).getRequestURI() : "";
        if (!uri.startsWith(((javax.servlet.http.HttpServletRequest) request).getContextPath() + "/static/")) {
            response.setCharacterEncoding("UTF-8");
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() { }
}
