package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.Chatmsg;
import com.work.project.mapper.ChatmsgMapper;
import com.work.project.service.ChatmsgService;

// 将实现类注入到容器中
@org.springframework.stereotype.Service
public class ChatmsgServiceImpl extends MPJBaseServiceImpl<ChatmsgMapper,Chatmsg> implements ChatmsgService {


}