package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.Post;
import com.work.project.mapper.PostMapper;
import com.work.project.service.PostService;

// 将实现类注入到容器中
@org.springframework.stereotype.Service
public class PostServiceImpl extends MPJBaseServiceImpl<PostMapper,Post> implements PostService {


}