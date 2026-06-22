package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.Itemcategory;
import com.work.project.mapper.ItemcategoryMapper;
import com.work.project.service.ItemcategoryService;

// 将实现类注入到容器中
@org.springframework.stereotype.Service
public class ItemcategoryServiceImpl extends MPJBaseServiceImpl<ItemcategoryMapper,Itemcategory> implements ItemcategoryService {


}