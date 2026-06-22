package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.Postcomment;
import com.work.project.mapper.PostcommentMapper;
import com.work.project.service.PostcommentService;

// 将实现类注入到容器中
@org.springframework.stereotype.Service
public class PostcommentServiceImpl extends MPJBaseServiceImpl<PostcommentMapper,Postcomment> implements PostcommentService {


}