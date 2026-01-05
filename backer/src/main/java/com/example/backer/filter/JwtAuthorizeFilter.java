package com.example.backer.filter;


import com.auth0.jwt.interfaces.DecodedJWT;
import com.example.backer.utils.JwtUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
/**
 * JWT身份认证过滤器
 *
 * 该过滤器用于处理基于JWT令牌的身份认证，在Spring Security过滤器链中验证用户身份。
 * 继承OncePerRequestFilter确保每个请求只被过滤一次，避免重复认证处理。
 * 从HTTP请求头中提取Authorization令牌，解析JWT并设置Spring Security上下文。
 * 支持无状态的用户认证机制，为分布式系统和微服务架构提供统一的身份验证。
 * 配合JwtUtils工具类实现令牌解析、用户信息提取和权限设置。
 * 主要用于保护需要身份验证的API端点，实现细粒度的访问控制。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Component
public class JwtAuthorizeFilter extends OncePerRequestFilter {
    /**
     * JWT工具类
     *
     * 用于JWT令牌的解析、验证和用户信息提取。
     * 提供令牌有效性检查、用户详情构建和用户ID获取等功能。
     */
    @Resource
    private JwtUtils utils;

    /**
     * 执行JWT身份认证过滤处理
     *
     * 从请求头中提取Authorization令牌，解析JWT并验证其有效性。
     * 如果JWT有效，则将用户信息设置到Spring Security上下文中。
     * 在请求属性中设置用户ID，供后续业务逻辑使用。
     * 无论认证是否成功，都会继续执行过滤器链中的后续过滤器。
     *
     * @param request HTTP请求对象，包含Authorization头和其他请求信息
     * @param response HTTP响应对象，用于设置响应信息
     * @param filterChain 过滤器链，用于继续执行后续过滤器
     * @throws ServletException 当Servlet处理失败时抛出
     * @throws IOException 当I/O操作失败时抛出
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        DecodedJWT jwt=utils.resolveJwt(authorization);
        if(jwt!=null){
            UserDetails user=utils.toUser(jwt);
            UsernamePasswordAuthenticationToken authentication=
                    new UsernamePasswordAuthenticationToken(user,null,user.getAuthorities());
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
            SecurityContextHolder.getContext().setAuthentication(authentication);
            request.setAttribute("id",utils.toId(jwt));
        }
        filterChain.doFilter(request,response);
    }
}
