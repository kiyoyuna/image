package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Feedback;
import com.work.project.dto.FeedbackDto;
import com.work.project.mapper.FeedbackMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.FeedbackService;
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
@RequestMapping("/feedback")
public class FeedbackController {

    
    @Autowired
    FeedbackService feedbackService;
    @javax.annotation.Resource
    private FeedbackMapper feedbackMapper;
    
    @RequestMapping("/store")
    public RetJson createFeedback(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String fb_content = jsonObject.getString("fb_content");
        String fb_contact = jsonObject.getString("fb_contact");
        Integer fb_status = jsonObject.getInteger("fb_status");
        String fb_reply = jsonObject.getString("fb_reply");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Feedback feedback = new Feedback();
        feedback.setFb_content(fb_content);
        feedback.setFb_contact(fb_contact);
        feedback.setFb_status(fb_status);
        feedback.setFb_reply(fb_reply);
        feedback.setUserid(userid);
        feedback.setCd(cd);
        feedback.setMd(md);

        feedbackService.save(feedback);
        return new RetJson<>(0, "success", feedback);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeFeedbackById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Feedback> wrapper = new MPJLambdaWrapper<Feedback>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = feedbackService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearFeedback(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Feedback> wrapper = new MPJLambdaWrapper<Feedback>();
       
        
            
            // 执行删除操作
            boolean isDeleted = feedbackService.remove(wrapper);
            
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
    public RetJson updateFeedbackById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String fb_content = jsonObject.getString("fb_content");
        String fb_contact = jsonObject.getString("fb_contact");
        Integer fb_status = jsonObject.getInteger("fb_status");
        String fb_reply = jsonObject.getString("fb_reply");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Feedback feedback = new Feedback();
        feedback.setFb_content(fb_content);
        feedback.setFb_contact(fb_contact);
        feedback.setFb_status(fb_status);
        feedback.setFb_reply(fb_reply);
        
        feedback.setCd(cd);
        feedback.setMd(md);

        UpdateWrapper<Feedback> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = feedbackService.update(feedback,updateWrapper);
        return new RetJson<>(0, "success", feedback);
    }

    @RequestMapping("/index")
    public RetJson  getFeedback(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "fb_contact",defaultValue = "") String fb_contact,
        @RequestParam(name = "fb_status",defaultValue = "") String fb_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Feedback> wrapper = new MPJLambdaWrapper<Feedback>();
       
        wrapper.selectAll(Feedback.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Feedback::getUserid);


        wrapper.orderByDesc(Feedback::getId);

        
        if ( !fb_contact.isEmpty() ) wrapper.like(Feedback::getFb_contact,fb_contact);
        if ( !fb_status.isEmpty() ) wrapper.eq(Feedback::getFb_status,fb_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Feedback::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Feedback::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Feedback::getMd, md);

        
        IPage<FeedbackDto> pageParam = feedbackMapper.selectJoinPage(
        new Page<FeedbackDto>(Long.parseLong(pg), Long.parseLong(limit)),
        FeedbackDto.class,
        wrapper);
        List<FeedbackDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Feedback getFeedbackById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "fb_contact",defaultValue = "") String fb_contact,
        @RequestParam(name = "fb_status",defaultValue = "") String fb_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Feedback> wrapper = new MPJLambdaWrapper<Feedback>();
       
        wrapper.selectAll(Feedback.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Feedback::getUserid);

        wrapper.orderByDesc(Feedback::getId);
        if ( !id.isEmpty() ) wrapper.eq(Feedback::getId,id);
        
        if ( !fb_contact.isEmpty() ) wrapper.like(Feedback::getFb_contact,fb_contact);
        if ( !fb_status.isEmpty() ) wrapper.eq(Feedback::getFb_status,fb_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Feedback::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Feedback::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Feedback::getMd, md);


        wrapper.last("LIMIT 1");
        List< Feedback> resultList = feedbackMapper.selectJoinList( Feedback.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    