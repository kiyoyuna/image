package com.work.project.service.impl;
import com.github.yulichang.base.MPJBaseServiceImpl;
import com.work.project.bean.Backup;
import com.work.project.mapper.BackupMapper;
import com.work.project.service.BackupService;

// 将实现类注入到容器中
@org.springframework.stereotype.Service
public class BackupServiceImpl extends MPJBaseServiceImpl<BackupMapper,Backup> implements BackupService {


}