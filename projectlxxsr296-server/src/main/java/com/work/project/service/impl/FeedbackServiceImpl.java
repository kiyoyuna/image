package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.Feedback;
import com.work.project.mapper.FeedbackMapper;
import com.work.project.service.FeedbackService;

// 将实现类注入到容器中
@org.springframework.stereotype.Service
public class FeedbackServiceImpl extends MPJBaseServiceImpl<FeedbackMapper,Feedback> implements FeedbackService {


}