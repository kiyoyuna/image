package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Backup;
import com.work.project.dto.BackupDto;
import com.work.project.mapper.BackupMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.BackupService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.work.project.response.RetJson;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;



//@ResponseBody /* 此注解表示该类下的所有方法返回的数据都是直接写给浏览器的，而不是跳转页面 */
//@Controller
// 快速日志打印
@Slf4j
@RestController /* == @ResponseBody 和 @Controller */
@RequestMapping("/backup")
public class BackupController {

    
    @Autowired
    BackupService backupService;
    @javax.annotation.Resource
    private BackupMapper backupMapper;
    
    @RequestMapping("/store")
    public RetJson createBackup(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String backdata = jsonObject.getString("backdata");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Backup backup = new Backup();
        backup.setBackdata(backdata);
        backup.setUserid(userid);
        backup.setCd(cd);
        backup.setMd(md);

        backupService.save(backup);
        return new RetJson<>(0, "success", backup);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeBackupById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Backup> wrapper = new MPJLambdaWrapper<Backup>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = backupService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearBackup(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Backup> wrapper = new MPJLambdaWrapper<Backup>();
       
        
            
            // 执行删除操作
            boolean isDeleted = backupService.remove(wrapper);
            
            if (isDeleted) {
                return new RetJson<>(0, "成功清空所有记录", null);
            } else {
                return new RetJson<>(1, "清空记录失败", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new RetJson<>(1, "清空记录时发生错误: " + e.getMessage(), null);
        }
    }

    @RequestMapping("/update")
    public RetJson updateBackupById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String backdata = jsonObject.getString("backdata");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Backup backup = new Backup();
        backup.setBackdata(backdata);
        
        backup.setCd(cd);
        backup.setMd(md);

        UpdateWrapper<Backup> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = backupService.update(backup,updateWrapper);
        return new RetJson<>(0, "success", backup);
    }

    @RequestMapping("/index")
    public RetJson  getBackup(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Backup> wrapper = new MPJLambdaWrapper<Backup>();
       
        wrapper.selectAll(Backup.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Backup::getUserid);


        wrapper.orderByDesc(Backup::getId);

        
        if ( !userid.isEmpty() ) wrapper.eq(Backup::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Backup::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Backup::getMd, md);

        
        IPage<BackupDto> pageParam = backupMapper.selectJoinPage(
        new Page<BackupDto>(Long.parseLong(pg), Long.parseLong(limit)),
        BackupDto.class,
        wrapper);
        List<BackupDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Backup getBackupById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Backup> wrapper = new MPJLambdaWrapper<Backup>();
       
        wrapper.selectAll(Backup.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Backup::getUserid);

        wrapper.orderByDesc(Backup::getId);
        if ( !id.isEmpty() ) wrapper.eq(Backup::getId,id);
        
        if ( !userid.isEmpty() ) wrapper.eq(Backup::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Backup::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Backup::getMd, md);


        wrapper.last("LIMIT 1");
        List< Backup> resultList = backupMapper.selectJoinList( Backup.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    