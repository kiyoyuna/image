package com.work.project.filter;

import com.work.project.response.RetJson;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import com.work.project.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;


public class MyInterceptor implements HandlerInterceptor {

    JwtUtil jwtUtil = new JwtUtil();

    // 定义不需要 JWT 验证的接口地址数组
    private final List<String> excludedPaths = Arrays.asList("index","show","/signin", "/register","/role","/uploadsinglefile","syslog");
    private static final RetJson FORBIDDEN_RET_JSON = new RetJson(403, "登录已过期，请重新登录", "业务错误");

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 打印请求的 URL 和参数
        System.out.println("接受到请求 [" + request.getMethod() + "]--" + request.getRequestURI() + "--start");
        System.out.println("该请求前端传递的参数是" + request.getQueryString());
        System.out.println("接受到请求 [" + request.getMethod() + "]--" + request.getRequestURI() + "--end");

        // 静态文件直接放行
        String requestUri = request.getRequestURI();
        if (isStaticFile(requestUri)) {
            System.out.println("Allowing access to static file: " + requestUri);
            return true;
        } else {
            // 如果当前请求路径在排除列表中，则跳过 JWT 验证逻辑
            if (excludedPaths.stream().anyMatch(path -> request.getRequestURI().contains(path))) {
                System.out.println("直接跳过");
                return true;
            } else {

                System.out.println("继续执行");
                // 从请求头中获取 Authorization
                String authHeader = request.getHeader("Authorization");
                if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    return false;
                }
                // 提取 Token
                String token = authHeader.substring(7);
                try {
                    // 调用 parseToken 方法验证 Token
                    Claims claims = jwtUtil.parseToken(token);

                    // 判断 claims 不为 null
                    if (claims != null) {
                        // 将用户信息存储在请求中
                        System.out.println(claims);
                        request.setAttribute("user_id", claims.get("user_id"));
                        request.setAttribute("user_name", claims.get("user_name"));
                        request.setAttribute("avatar", claims.get("avatar"));
                        request.setAttribute("is_super", claims.get("is_super"));
                        request.setAttribute("phone", claims.get("phone"));
                        request.setAttribute("email", claims.get("email"));
                        request.setAttribute("role_id", claims.get("role_id"));
                        request.setAttribute("sex", claims.get("sex"));

                        return true;
                    } else {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        // Return FORBIDDEN_RET_JSON as a JSON response
                        return respondWithJson(response, FORBIDDEN_RET_JSON);
                    }
                } catch (ExpiredJwtException e) {
                    // 设置 HTTP 状态码为 403 (Forbidden)
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    return respondWithJson(response, FORBIDDEN_RET_JSON);


                }
            }
        }


    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 在请求处理之后执行，但在视图渲染之前（Controller方法调用之后）
        System.out.println("请求拦截器 - 在请求处理之后执行");
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 在整个请求完成之后，即视图渲染完成后执行
        System.out.println("请求拦截器 - 在整个请求完成之后执行");
    }
    private boolean respondWithJson(HttpServletResponse response, Object responseObject) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        ResponseEntity<Object> entity = new ResponseEntity<>(responseObject, HttpStatus.FORBIDDEN);
        PrintWriter out = response.getWriter();
        new ObjectMapper().writeValue(out, entity.getBody());
        out.flush();
        out.close();
        return false;
    }

    private boolean isStaticFile(String requestUri) {
        List<String> staticFileExtensions = Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".css", ".js",".docx",".pdf",".mp3",".mp4",".avi",".flv");
        return staticFileExtensions.stream().anyMatch(requestUri::endsWith);
    }
}

