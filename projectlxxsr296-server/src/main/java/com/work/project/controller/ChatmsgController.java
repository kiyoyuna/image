package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Chatmsg;
import com.work.project.dto.ChatmsgDto;
import com.work.project.mapper.ChatmsgMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.ChatmsgService;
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
@RequestMapping("/chatmsg")
public class ChatmsgController {

    
    @Autowired
    ChatmsgService chatmsgService;
    @javax.annotation.Resource
    private ChatmsgMapper chatmsgMapper;
    
    @RequestMapping("/store")
    public RetJson createChatmsg(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String chatcontent = jsonObject.getString("chatcontent");
        String fromuserid = jsonObject.getString("fromuserid");
        String touserid = jsonObject.getString("touserid");
        String chatid = jsonObject.getString("chatid");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Chatmsg chatmsg = new Chatmsg();
        chatmsg.setChatcontent(chatcontent);
        chatmsg.setFromuserid(fromuserid);
        chatmsg.setTouserid(touserid);
        chatmsg.setChatid(chatid);
        chatmsg.setUserid(userid);
        chatmsg.setCd(cd);
        chatmsg.setMd(md);

        chatmsgService.save(chatmsg);
        return new RetJson<>(0, "success", chatmsg);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeChatmsgById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Chatmsg> wrapper = new MPJLambdaWrapper<Chatmsg>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = chatmsgService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearChatmsg(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Chatmsg> wrapper = new MPJLambdaWrapper<Chatmsg>();
       
        
            
            // 执行删除操作
            boolean isDeleted = chatmsgService.remove(wrapper);
            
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
    public RetJson updateChatmsgById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String chatcontent = jsonObject.getString("chatcontent");
        String fromuserid = jsonObject.getString("fromuserid");
        String touserid = jsonObject.getString("touserid");
        String chatid = jsonObject.getString("chatid");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Chatmsg chatmsg = new Chatmsg();
        chatmsg.setChatcontent(chatcontent);
        chatmsg.setFromuserid(fromuserid);
        chatmsg.setTouserid(touserid);
        chatmsg.setChatid(chatid);
        
        chatmsg.setCd(cd);
        chatmsg.setMd(md);

        UpdateWrapper<Chatmsg> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = chatmsgService.update(chatmsg,updateWrapper);
        return new RetJson<>(0, "success", chatmsg);
    }

    @RequestMapping("/index")
    public RetJson  getChatmsg(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "chatcontent",defaultValue = "") String chatcontent,
        @RequestParam(name = "fromuserid",defaultValue = "") String fromuserid,
        @RequestParam(name = "touserid",defaultValue = "") String touserid,
        @RequestParam(name = "chatid",defaultValue = "") String chatid,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Chatmsg> wrapper = new MPJLambdaWrapper<Chatmsg>();
       
        wrapper.selectAll(Chatmsg.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Chatmsg::getUserid);


        wrapper.orderByDesc(Chatmsg::getId);

        
        if ( !chatcontent.isEmpty() ) wrapper.like(Chatmsg::getChatcontent,chatcontent);
        if ( !fromuserid.isEmpty() ) wrapper.eq(Chatmsg::getFromuserid,fromuserid);
        if ( !touserid.isEmpty() ) wrapper.eq(Chatmsg::getTouserid,touserid);
        if ( !chatid.isEmpty() ) wrapper.eq(Chatmsg::getChatid,chatid);
        if ( !userid.isEmpty() ) wrapper.eq(Chatmsg::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Chatmsg::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Chatmsg::getMd, md);

        
        IPage<ChatmsgDto> pageParam = chatmsgMapper.selectJoinPage(
        new Page<ChatmsgDto>(Long.parseLong(pg), Long.parseLong(limit)),
        ChatmsgDto.class,
        wrapper);
        List<ChatmsgDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Chatmsg getChatmsgById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "chatcontent",defaultValue = "") String chatcontent,
        @RequestParam(name = "fromuserid",defaultValue = "") String fromuserid,
        @RequestParam(name = "touserid",defaultValue = "") String touserid,
        @RequestParam(name = "chatid",defaultValue = "") String chatid,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Chatmsg> wrapper = new MPJLambdaWrapper<Chatmsg>();
       
        wrapper.selectAll(Chatmsg.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Chatmsg::getUserid);

        wrapper.orderByDesc(Chatmsg::getId);
        if ( !id.isEmpty() ) wrapper.eq(Chatmsg::getId,id);
        
        if ( !chatcontent.isEmpty() ) wrapper.like(Chatmsg::getChatcontent,chatcontent);
        if ( !fromuserid.isEmpty() ) wrapper.eq(Chatmsg::getFromuserid,fromuserid);
        if ( !touserid.isEmpty() ) wrapper.eq(Chatmsg::getTouserid,touserid);
        if ( !chatid.isEmpty() ) wrapper.eq(Chatmsg::getChatid,chatid);
        if ( !userid.isEmpty() ) wrapper.eq(Chatmsg::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Chatmsg::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Chatmsg::getMd, md);


        wrapper.last("LIMIT 1");
        List< Chatmsg> resultList = chatmsgMapper.selectJoinList( Chatmsg.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    