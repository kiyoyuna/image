package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.Notice;
import com.work.project.mapper.NoticeMapper;
import com.work.project.service.NoticeService;

// 将实现类注入到容器中
@org.springframework.stereotype.Service
public class NoticeServiceImpl extends MPJBaseServiceImpl<NoticeMapper,Notice> implements NoticeService {


}