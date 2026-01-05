package com.example.backer.filter;

import com.example.backer.utils.Const;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
/**
 * CORS跨域资源共享过滤器
 *
 * 该过滤器用于处理跨域请求，解决前后端分离架构中的跨域访问问题。
 * 继承HttpFilter，在请求处理链中添加必要的CORS响应头信息。
 * 支持动态Origin配置，允许来自任意源的跨域请求访问。
 * 配置了常用的HTTP方法和请求头白名单，确保前端能够正常调用API。
 * 使用Spring的@Order注解控制过滤器执行顺序，确保在其他过滤器之前处理CORS。
 * 主要用于Vue.js等前端框架与Spring Boot后端的跨域通信支持。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Component
@Order(Const.ORDER_CORS)
public class CorsFilter extends HttpFilter {

    /**
     * 执行CORS过滤处理
     *
     * 在请求处理链中添加CORS响应头，然后继续执行后续过滤器。
     * 对所有HTTP请求都进行CORS头部处理，包括预检请求(OPTIONS)。
     * 确保跨域请求能够正常通过浏览器的同源策略检查。
     *
     * @param request HTTP请求对象，包含客户端请求信息
     * @param response HTTP响应对象，用于设置CORS响应头
     * @param chain 过滤器链，用于继续执行后续过滤器
     * @throws IOException 当I/O操作失败时抛出
     * @throws ServletException 当Servlet处理失败时抛出
     */
    @Override
    public void doFilter(HttpServletRequest  request,HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        this.addCorsHeaders(request, response);
        chain.doFilter(request, response);
    }
    /**
     * 添加CORS相关的HTTP响应头
     *
     * 动态设置Access-Control-Allow-Origin为请求来源，实现灵活的跨域配置。
     * 配置允许的HTTP方法，支持常用的REST API操作。
     * 设置允许的请求头，包括Authorization和Content-Type等关键头部。
     * 采用动态Origin策略，避免硬编码特定域名，提高部署灵活性。
     *
     * @param request HTTP请求对象，用于获取Origin头信息
     * @param response HTTP响应对象，用于设置CORS响应头
     */
    private void addCorsHeaders(HttpServletRequest request,HttpServletResponse response) {
//这里写成5173就是前端的地址，仅允许5173的请求
//        response.addHeader("Access-Control-Allow-Origin", "http://localhost:5173");

        response.addHeader("Access-Control-Allow-Origin", request.getHeader("Origin"));
        response.addHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        response.addHeader("Access-Control-Allow-Headers", " Authorization,Content-Type");
    }
}
