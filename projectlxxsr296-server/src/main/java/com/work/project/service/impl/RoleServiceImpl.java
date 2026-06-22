package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.Role;
import com.work.project.mapper.RoleMapper;
import com.work.project.service.RoleService;
import org.springframework.stereotype.Service;

// 将实现类注入到容器中
@Service
public class RoleServiceImpl extends MPJBaseServiceImpl<RoleMapper,Role> implements RoleService {


}