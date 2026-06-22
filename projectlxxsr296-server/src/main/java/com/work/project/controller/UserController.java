package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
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

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

//@ResponseBody /* 此注解表示该类下的所有方法返回的数据都是直接写给浏览器的，而不是跳转页面 */
//@Controller
// 快速日志打印
@Slf4j
@RestController /* == @ResponseBody 和 @Controller */
@RequestMapping("/user")
public class UserController {

    @Autowired
    UserService userService;
    @Resource
    private UserMapper userMapper;
    
    @PostMapping("/store")
        public RetJson createUser(@RequestBody JSONObject jsonParam, HttpServletRequest request) {
            User user = new User();
            // 从JSON中提取属性值
            user.setUser_name(jsonParam.getString("user_name"));
            user.setAvatar(jsonParam.getString("avatar"));
            user.setPhone(jsonParam.getString("phone"));
            user.setEmail(jsonParam.getString("email"));
            user.setSex(jsonParam.getInteger("sex"));
            user.setRole_id(jsonParam.getInteger("role_id"));
            user.setStatus(jsonParam.getInteger("status"));
            user.setRemark(jsonParam.getString("remark"));
            user.setIs_super(jsonParam.getInteger("is_super"));
            // 获取拦截器中存储的用户信息
            Integer userId = (Integer) request.getAttribute("user_id");
            String userName = (String) request.getAttribute("user_name");
            String avatar = (String) request.getAttribute("avatar");

            System.out.println("当前登录用户 ID: " + userId);
            System.out.println("当前登录用户名: " + userName);
            System.out.println("当前登录用户头像: " + avatar);

            // 如果没有提供密码，则使用手机号后六位作为默认密码
            String providedPassword = jsonParam.getString("password");
            if (providedPassword == null || providedPassword.isEmpty()) {
                String defaultPassword = user.getPhone().substring(Math.max(0, user.getPhone().length() - 6));
                // 加密手机号后六位作为默认密码
                BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
                String encryptedDefaultPassword = passwordEncoder.encode(defaultPassword);
                user.setPassword(encryptedDefaultPassword);
            } else {
                // 加密提供的密码
                BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
                String encryptedPassword = passwordEncoder.encode(providedPassword);
                user.setPassword(encryptedPassword);
            }
            userService.save(user);
            return new RetJson<>(0, "success", jsonParam);
        }

        @RequestMapping("/destroy")
        public RetJson removeUserById(@RequestParam("id") String id) {
            MPJLambdaWrapper<User> wrapper = new MPJLambdaWrapper<>();
            wrapper.eq("id", id);

            boolean isDeleted = userService.remove(wrapper);

            return new RetJson<>(0, "success", isDeleted);
        }

        @RequestMapping("/update")
        public RetJson updateUserById(@RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
            JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

           String user_name =  jsonObject.getString("user_name");
           String avatar =  jsonObject.getString("avatar");
           String phone =  jsonObject.getString("phone");
           String email =  jsonObject.getString("email");
           String password = jsonObject.getString("password");
           Integer sex =  jsonObject.getInteger("sex");
           Integer role_id =   jsonObject.getInteger("role_id");
           Integer status =   jsonObject.getInteger("status");
           String remark =   jsonObject.getString("remark");
           Integer is_super =  jsonObject.getInteger("is_super");


            User user = new User();
            user.setUser_name(user_name);
            user.setAvatar(avatar);
            user.setPhone(phone);
            user.setEmail(email);
            user.setSex(sex);
            user.setRole_id(role_id);
            user.setStatus(status);
            user.setRemark(remark);
            user.setIs_super(is_super);

     
            UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id",id);
            boolean isUpdate = userService.update(user,updateWrapper);
            return new RetJson<>(0, "success", isUpdate);
        }

        @RequestMapping("/resetpassword")
        public RetJson resetPassword(@RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){

            JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));
            String phone =  jsonObject.getString("phone");

            User user = new User();
            user.setPhone(phone);

            String defaultPassword = user.getPhone().substring(Math.max(0, user.getPhone().length() - 6));

            // 加密手机号后六位作为重置密码
            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            String encryptedDefaultPassword = passwordEncoder.encode(defaultPassword);

            user.setPassword(encryptedDefaultPassword);

            UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id",id);
            boolean isUpdate= userService.update(user,updateWrapper);
            return new RetJson<>(0, "success", isUpdate);
        }


        @RequestMapping("/updatepassword")
        public RetJson updatePassword(@RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
            User user = new User();
            JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));
            String password =  jsonObject.getString("password");
            // 加密提供的密码
            BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
            String encryptedPassword = passwordEncoder.encode(password);
            user.setPassword(encryptedPassword);

            UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("id",id);
            boolean isUpdate= userService.update(user,updateWrapper);
            return new RetJson<>(0, "success", isUpdate);
        }

    @RequestMapping("/index")
    public RetJson getUser(
            @RequestParam(name = "pg", defaultValue = "1") String pg,
            @RequestParam(name = "limit", defaultValue = "10") String limit,
            @RequestParam(name = "user_name", required = false) String userName,
            @RequestParam(name = "avatar", required = false) String avatar,
            @RequestParam(name = "phone", required = false) String phone,
            @RequestParam(name = "email", required = false) String email,
            @RequestParam(name = "password", required = false) String password,
            @RequestParam(name = "sex", required = false) Integer sex,
            @RequestParam(name = "role_id", required = false) Integer roleId,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "remark", required = false) String remark,
            @RequestParam(name = "is_super", required = false) Integer isSuper
    ) {

        // 默认值检查
        if (limit == null) limit = "10";
        if (pg == null) pg = "1";

        // 创建查询条件构造器
        MPJLambdaWrapper<User> wrapper = new MPJLambdaWrapper<User>();

        // 添加排序
        wrapper.orderByDesc(User::getId);

        // 根据请求参数添加查询条件
        if (userName != null) {
            wrapper.like(User::getUser_name, userName);  // 模糊匹配用户名
        }
        if (avatar != null) {
            wrapper.like(User::getAvatar, avatar);  // 模糊匹配头像
        }
        if (phone != null) {
            wrapper.eq(User::getPhone, phone);  // 模糊匹配手机号
        }
        if (email != null) {
            wrapper.eq(User::getEmail, email);  // 模糊匹配邮箱
        }
        if (password != null) {
            wrapper.eq(User::getPassword, password);  // 精确匹配密码
        }
        if (sex != null) {
            wrapper.eq(User::getSex, sex);  // 精确匹配性别
        }
        if (roleId != null) {
            wrapper.eq(User::getRole_id, roleId);  // 精确匹配角色ID
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);  // 精确匹配状态
        }
        if (remark != null) {
            wrapper.like(User::getRemark, remark);  // 模糊匹配备注
        }
        if (isSuper != null) {
            wrapper.eq(User::getIs_super, isSuper);  // 精确匹配是否超级管理员
        }

        // 分页查询
        IPage<UserDto> pageParam = userMapper.selectJoinPage(
                new Page<UserDto>(Long.parseLong(pg), Long.parseLong(limit)),
                UserDto.class,
                wrapper);

        List<UserDto> records = pageParam.getRecords(); // 数据list集合
        long total = pageParam.getTotal(); // 获取总记录数
        long getCurrent = pageParam.getCurrent(); // 获取当前页

        // 分页查询结果
        GetResponse result = new GetResponse(getCurrent, total, records);
        return new RetJson<>(0, "success", result);
    }

    @RequestMapping("/show")
        public  RetJson getUserById(@RequestParam("id") Integer id) {
            MPJLambdaWrapper<User> wrapper = new MPJLambdaWrapper<User>();
            wrapper.eq(User::getId,id);
            wrapper.orderByDesc(User::getId);
            return new RetJson<>(0, "success", userService.getOne(wrapper));
        }





}
    
    