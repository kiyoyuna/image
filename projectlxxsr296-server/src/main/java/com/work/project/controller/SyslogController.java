package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Syslog;
import com.work.project.dto.SyslogDto;
import com.work.project.mapper.SyslogMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.SyslogService;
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
@RequestMapping("/syslog")
public class SyslogController {

    
    @Autowired
    SyslogService syslogService;
    @javax.annotation.Resource
    private SyslogMapper syslogMapper;
    
    @RequestMapping("/store")
    public RetJson createSyslog(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String logstitle = jsonObject.getString("logstitle");
        String logip = jsonObject.getString("logip");
        String loglevel = jsonObject.getString("loglevel");
        String logcontent = jsonObject.getString("logcontent");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Syslog syslog = new Syslog();
        syslog.setLogstitle(logstitle);
        syslog.setLogip(logip);
        syslog.setLoglevel(loglevel);
        syslog.setLogcontent(logcontent);
        syslog.setUserid(userid);
        syslog.setCd(cd);
        syslog.setMd(md);

        syslogService.save(syslog);
        return new RetJson<>(0, "success", syslog);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeSyslogById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Syslog> wrapper = new MPJLambdaWrapper<Syslog>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = syslogService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearSyslog(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Syslog> wrapper = new MPJLambdaWrapper<Syslog>();
       
        
            
            // 执行删除操作
            boolean isDeleted = syslogService.remove(wrapper);
            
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
    public RetJson updateSyslogById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String logstitle = jsonObject.getString("logstitle");
        String logip = jsonObject.getString("logip");
        String loglevel = jsonObject.getString("loglevel");
        String logcontent = jsonObject.getString("logcontent");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Syslog syslog = new Syslog();
        syslog.setLogstitle(logstitle);
        syslog.setLogip(logip);
        syslog.setLoglevel(loglevel);
        syslog.setLogcontent(logcontent);
        
        syslog.setCd(cd);
        syslog.setMd(md);

        UpdateWrapper<Syslog> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = syslogService.update(syslog,updateWrapper);
        return new RetJson<>(0, "success", syslog);
    }

    @RequestMapping("/index")
    public RetJson  getSyslog(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "logstitle",defaultValue = "") String logstitle,
        @RequestParam(name = "logip",defaultValue = "") String logip,
        @RequestParam(name = "loglevel",defaultValue = "") String loglevel,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Syslog> wrapper = new MPJLambdaWrapper<Syslog>();
       
        wrapper.selectAll(Syslog.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Syslog::getUserid);


        wrapper.orderByDesc(Syslog::getId);

        
        if ( !logstitle.isEmpty() ) wrapper.like(Syslog::getLogstitle,logstitle);
        if ( !logip.isEmpty() ) wrapper.like(Syslog::getLogip,logip);
        if ( !loglevel.isEmpty() ) wrapper.eq(Syslog::getLoglevel,loglevel); 
        if ( !userid.isEmpty() ) wrapper.eq(Syslog::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Syslog::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Syslog::getMd, md);

        
        IPage<SyslogDto> pageParam = syslogMapper.selectJoinPage(
        new Page<SyslogDto>(Long.parseLong(pg), Long.parseLong(limit)),
        SyslogDto.class,
        wrapper);
        List<SyslogDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Syslog getSyslogById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "logstitle",defaultValue = "") String logstitle,
        @RequestParam(name = "logip",defaultValue = "") String logip,
        @RequestParam(name = "loglevel",defaultValue = "") String loglevel,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Syslog> wrapper = new MPJLambdaWrapper<Syslog>();
       
        wrapper.selectAll(Syslog.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Syslog::getUserid);

        wrapper.orderByDesc(Syslog::getId);
        if ( !id.isEmpty() ) wrapper.eq(Syslog::getId,id);
        
        if ( !logstitle.isEmpty() ) wrapper.like(Syslog::getLogstitle,logstitle);
        if ( !logip.isEmpty() ) wrapper.like(Syslog::getLogip,logip);
        if ( !loglevel.isEmpty() ) wrapper.eq(Syslog::getLoglevel,loglevel); 
        if ( !userid.isEmpty() ) wrapper.eq(Syslog::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Syslog::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Syslog::getMd, md);


        wrapper.last("LIMIT 1");
        List< Syslog> resultList = syslogMapper.selectJoinList( Syslog.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    