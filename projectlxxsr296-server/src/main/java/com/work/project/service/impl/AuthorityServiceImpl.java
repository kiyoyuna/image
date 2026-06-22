package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.Authority;
import com.work.project.mapper.AuthorityMapper;
import com.work.project.service.AuthorityService;
import org.springframework.stereotype.Service;

// 将实现类注入到容器中
@Service
public class AuthorityServiceImpl extends MPJBaseServiceImpl<AuthorityMapper,Authority> implements AuthorityService {


}