package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Notice;
import com.work.project.dto.NoticeDto;
import com.work.project.mapper.NoticeMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.NoticeService;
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
@RequestMapping("/notice")
public class NoticeController {

    
    @Autowired
    NoticeService noticeService;
    @javax.annotation.Resource
    private NoticeMapper noticeMapper;
    
    @RequestMapping("/store")
    public RetJson createNotice(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String no_title = jsonObject.getString("no_title");
        String no_excerpt = jsonObject.getString("no_excerpt");
        String no_content = jsonObject.getString("no_content");
        Integer no_status = jsonObject.getInteger("no_status");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Notice notice = new Notice();
        notice.setNo_title(no_title);
        notice.setNo_excerpt(no_excerpt);
        notice.setNo_content(no_content);
        notice.setNo_status(no_status);
        notice.setUserid(userid);
        notice.setCd(cd);
        notice.setMd(md);

        noticeService.save(notice);
        return new RetJson<>(0, "success", notice);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeNoticeById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Notice> wrapper = new MPJLambdaWrapper<Notice>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = noticeService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearNotice(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Notice> wrapper = new MPJLambdaWrapper<Notice>();
       
        
            
            // 执行删除操作
            boolean isDeleted = noticeService.remove(wrapper);
            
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
    public RetJson updateNoticeById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String no_title = jsonObject.getString("no_title");
        String no_excerpt = jsonObject.getString("no_excerpt");
        String no_content = jsonObject.getString("no_content");
        Integer no_status = jsonObject.getInteger("no_status");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Notice notice = new Notice();
        notice.setNo_title(no_title);
        notice.setNo_excerpt(no_excerpt);
        notice.setNo_content(no_content);
        notice.setNo_status(no_status);
        
        notice.setCd(cd);
        notice.setMd(md);

        UpdateWrapper<Notice> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = noticeService.update(notice,updateWrapper);
        return new RetJson<>(0, "success", notice);
    }

    @RequestMapping("/index")
    public RetJson  getNotice(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "no_title",defaultValue = "") String no_title,
        @RequestParam(name = "no_status",defaultValue = "") String no_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Notice> wrapper = new MPJLambdaWrapper<Notice>();
       
        wrapper.selectAll(Notice.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Notice::getUserid);


        wrapper.orderByDesc(Notice::getId);

        
        if ( !no_title.isEmpty() ) wrapper.like(Notice::getNo_title,no_title);
        if ( !no_status.isEmpty() ) wrapper.eq(Notice::getNo_status,no_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Notice::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Notice::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Notice::getMd, md);

        
        IPage<NoticeDto> pageParam = noticeMapper.selectJoinPage(
        new Page<NoticeDto>(Long.parseLong(pg), Long.parseLong(limit)),
        NoticeDto.class,
        wrapper);
        List<NoticeDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Notice getNoticeById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "no_title",defaultValue = "") String no_title,
        @RequestParam(name = "no_status",defaultValue = "") String no_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Notice> wrapper = new MPJLambdaWrapper<Notice>();
       
        wrapper.selectAll(Notice.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Notice::getUserid);

        wrapper.orderByDesc(Notice::getId);
        if ( !id.isEmpty() ) wrapper.eq(Notice::getId,id);
        
        if ( !no_title.isEmpty() ) wrapper.like(Notice::getNo_title,no_title);
        if ( !no_status.isEmpty() ) wrapper.eq(Notice::getNo_status,no_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Notice::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Notice::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Notice::getMd, md);


        wrapper.last("LIMIT 1");
        List< Notice> resultList = noticeMapper.selectJoinList( Notice.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    