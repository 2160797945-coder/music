package com.example.online.music.filter;

import javax.servlet.FilterChain;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.example.online.music.common.JwtUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

//@Component
public class TokenAuthenticationFilter extends OncePerRequestFilter {


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String token = request.getHeader("Token");
        String requestURI = request.getRequestURI();
        //必须放行登录或者注册请求,对其他请求进行 token 认证
        if (requestURI.equals("/admin/login/status") || requestURI.equals("/user/login/status") || requestURI.equals("/user/add")) {
            filterChain.doFilter(request, response);
        } else if (token == null || JwtUtils.isTokenExpired(token)) {
            // 未登录或者 token 已失效 不放行, 将请求转发到未通过认证的处理器上
            RequestDispatcher requestDispatcher = request.getRequestDispatcher("/token/expire");
            requestDispatcher.forward(request, response);
        } else {
            filterChain.doFilter(request, response);
        }

    }
}
