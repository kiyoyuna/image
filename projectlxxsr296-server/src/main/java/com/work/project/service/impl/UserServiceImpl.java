package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.User;
import com.work.project.mapper.UserMapper;
import com.work.project.service.UserService;
import org.springframework.stereotype.Service;

// 将实现类注入到容器中
@Service
public class UserServiceImpl extends MPJBaseServiceImpl<UserMapper,User> implements UserService {


}