package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.News;
import com.work.project.mapper.NewsMapper;
import com.work.project.service.NewsService;

// 将实现类注入到容器中
@org.springframework.stereotype.Service
public class NewsServiceImpl extends MPJBaseServiceImpl<NewsMapper,News> implements NewsService {


}