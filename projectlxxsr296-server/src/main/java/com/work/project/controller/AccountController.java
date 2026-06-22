package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.dto.UserDto;
import com.work.project.mapper.UserMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.work.project.response.RetJson;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import com.work.project.util.JwtUtil;

import java.util.Collections;

//@ResponseBody /* 此注解表示该类下的所有方法返回的数据都是直接写给浏览器的，而不是跳转页面 */
//@Controller
// 快速日志打印
@Slf4j
@RestController /* == @ResponseBody 和 @Controller */
public class AccountController {

    @Autowired
    UserService userService;
    @Autowired
    private JwtUtil jwtUtil;

    @Resource
    private UserMapper userMapper;
    
    @PostMapping("/register")
    public RetJson register(@RequestBody JSONObject jsonParam) {
        User user = new User();
        // 从JSON中提取属性值
        user.setUser_name(jsonParam.getString("user_name"));
        user.setAvatar(jsonParam.getString("avatar"));
        user.setPhone(jsonParam.getString("phone"));
        user.setEmail(jsonParam.getString("email"));
        user.setSex(jsonParam.getInteger("sex"));
        if (jsonParam.containsKey("role_id")) {
            user.setRole_id(jsonParam.getInteger("role_id"));
        } else {
            user.setRole_id(3);
        }

        user.setStatus(1);
        user.setIs_super(0);
        String providedPassword = jsonParam.getString("password");
        // 加密提供的密码
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        String encryptedPassword = passwordEncoder.encode(providedPassword);
        user.setPassword(encryptedPassword);

        userService.save(user);
        return new RetJson<>(0, "success", jsonParam);
    }

    @PostMapping("/signin")
    public RetJson login(@RequestBody JSONObject jsonParam) {

        String password = jsonParam.getString("password");
        String phone = jsonParam.getString("phone");
        // 加密提供的密码
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        MPJLambdaWrapper<User> wrapper = new MPJLambdaWrapper<User>();
        wrapper.eq(User::getPhone,phone);
        User user = userService.getOne(wrapper);

        if (user == null) {
            // 用户不存在
            return new RetJson(500, "用户不存在", "业务错误");
        }
        // 检查密码是否匹配
        if (passwordEncoder.matches(password, user.getPassword())) {
            // 密码匹配-生成JWT令牌
            String token = jwtUtil.generateToken(user);
            return new RetJson<>(0, "success", Collections.singletonMap("authToken", token));
        } else {
            // 密码不匹配
            return new RetJson(500, "密码错误", "业务错误");
        }

    }

    





}
    
    