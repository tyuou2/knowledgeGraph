package com.example.backer.config;


import com.example.backer.commom.Result;
import com.example.backer.entity.Account;
import com.example.backer.entity.vo.response.AuthorizeVO;
import com.example.backer.filter.JwtAuthorizeFilter;
import com.example.backer.service.AccountService;
import com.example.backer.utils.JwtUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
/**
 * Spring Security安全配置类
 *
 * 该配置类负责配置Spring Security框架的安全策略，包括认证、授权、跨域、JWT令牌处理等。
 * 通过@Configuration注解标识为Spring配置类，定义了完整的安全过滤器链和相关处理器。
 * 主要功能包括JWT认证、CORS跨域支持、登录登出处理、异常处理等安全机制。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfiguration {

    @Resource
    JwtUtils utils;

    @Resource
    JwtAuthorizeFilter jwtAuthorizeFilter;

    @Resource
    AccountService service;
    /**
     * 配置安全过滤器链
     *
     * 创建并配置Spring Security的过滤器链，定义了完整的安全策略。
     * 包括CORS配置、请求授权规则、表单登录、登出处理、异常处理、CSRF禁用、
     * 无状态会话管理以及JWT认证过滤器的集成。
     *
     * @param http HttpSecurity配置对象
     * @return SecurityFilterChain 配置好的安全过滤器链
     * @throws Exception 配置过程中可能出现的异常
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(
                        conf->conf.requestMatchers("/auth/**").permitAll()
                                .requestMatchers("/dify/**").permitAll() // 新增放行
                                .requestMatchers("/doc.html", "/swagger-ui/**", "/v3/api-docs/**", "/webjars/**").permitAll()
                                .anyRequest().authenticated()
                )
                .formLogin(conf->conf
                        .loginProcessingUrl("/auth/login")
                        .failureHandler(this::onAuthenticationFailure)
                        .successHandler(this::onAuthenticationSuccess)
                        //这里进行表单登录配置，指定登录处理的URL和成功、失败处理器
                )
                .logout(conf -> conf
                        .logoutUrl("/auth/logout")
                        .logoutSuccessHandler(this::onLogoutSuccess)
                )
                .exceptionHandling(conf->conf
                        .authenticationEntryPoint(this::onUnanthorized)
                        .accessDeniedHandler(this::onAccessDeny)
                )
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(conf -> conf
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .addFilterBefore(jwtAuthorizeFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }





    /**
     * 处理认证成功事件
     *
     * 当用户登录认证成功后调用此方法，生成JWT令牌并返回用户信息。
     * 从认证对象中获取用户信息，创建JWT令牌，构建授权响应对象，
     * 包含令牌、过期时间、用户角色等信息并以JSON格式返回。
     *
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param authentication 认证成功的认证对象
     * @throws IOException 写入响应时可能出现的IO异常
     * @throws ServletException Servlet处理异常
     */
    private void onAuthenticationSuccess(HttpServletRequest request,
                                         HttpServletResponse response,
                                         Authentication authentication) throws IOException, ServletException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        System.out.println("认证成功: " + authentication.getName());

        //这个地方可能出错
        User user = (User) authentication.getPrincipal();
        //根据用户名或邮箱查找账户信息
        Account account = service.findAccountByAccountNumberOrEmail(user.getUsername());
        //生成JWT令牌
        String token= utils.createJwt(user, account.getAccountId(), account.getUsername());
        AuthorizeVO vo= new AuthorizeVO();
        //设置响应的令牌过期时间
        vo.setExpire(utils.expireTime());
        vo.setRole(account.getRole());
        vo.setToken(token);
        vo.setUsername(account.getUsername());
        vo.setAccountId(account.getAccountId());
        //将用户信息和令牌写入响应返回
        response.getWriter().write(Result.success(vo).asJsonString());
    }
    /**
     * 处理登出成功事件
     *
     * 当用户成功登出时调用此方法，将JWT令牌加入黑名单并返回响应。
     * 从请求头中获取Authorization令牌，调用JWT工具类使令牌失效，
     * 根据处理结果返回相应的成功或失败响应。
     *
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param authentication 认证对象
     * @throws IOException 写入响应时可能出现的IO异常
     */
    private void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter writer = response.getWriter();
        String authorization=request.getHeader("Authorization");
        if(utils.invalidateJwt(authorization)){
           writer.write(Result.success(Result.success()).asJsonString());

        }
        else{
            writer.write(Result.fail(400,"退出登录失败").asJsonString());
        }
    }

    /**
     * 处理认证失败事件
     *
     * 当用户登录认证失败时调用此方法，返回认证失败的错误信息。
     * 设置响应内容类型为JSON格式，将认证异常信息封装为统一的错误响应格式返回。
     *
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param exception 认证异常对象
     * @throws IOException 写入响应时可能出现的IO异常
     * @throws ServletException Servlet处理异常
     */
    private void onAuthenticationFailure(HttpServletRequest request,
                                         HttpServletResponse response,
                                         AuthenticationException exception) throws IOException, ServletException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        System.out.println(request);
        System.out.println(response);
        System.out.println("认证失败: " + exception.getMessage());
        response.getWriter().write(Result.unauthorized(exception.getMessage()).asJsonString());
    }
    /**
     * 处理访问拒绝事件
     *
     * 当用户访问被拒绝时调用此方法，通常是因为权限不足。
     * 设置响应内容类型为JSON格式，将访问拒绝异常信息封装为统一的错误响应格式返回。
     *
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param accessDeniedException 访问拒绝异常对象
     * @throws IOException 写入响应时可能出现的IO异常
     * @throws ServletException Servlet处理异常
     */
    public void  onAccessDeny(HttpServletRequest request,
                              HttpServletResponse response,
                              AccessDeniedException accessDeniedException) throws IOException, ServletException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(Result.unauthorized(accessDeniedException.getMessage()).asJsonString());
    }

    /**
     * 处理未授权访问事件
     *
     * 当用户未经认证就访问受保护资源时调用此方法。
     * 设置响应内容类型为JSON格式，将认证异常信息封装为统一的错误响应格式返回。
     *
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param cexception 认证异常对象
     * @throws IOException 写入响应时可能出现的IO异常
     * @throws ServletException Servlet处理异常
     */
    public void onUnanthorized(HttpServletRequest request,
                               HttpServletResponse response,
                               AuthenticationException cexception) throws IOException, ServletException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        System.out.println("未授权访问: " + cexception.getMessage());
        response.getWriter().write(Result.unauthorized(cexception.getMessage()).asJsonString());
    }

    /**
     * 配置CORS跨域资源共享
     *
     * 创建并配置CORS配置源，允许前端应用跨域访问后端API。
     * 配置允许的源地址、HTTP方法、请求头以及凭证传递，
     * 主要用于支持前后端分离架构下的跨域请求。
     *
     * @return CorsConfigurationSource 配置好的CORS配置源
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173"));  // 允许的前端源
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept"));
        configuration.setAllowCredentials(true);  // 关键：允许凭证

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
