package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Chatattachment;
import com.work.project.dto.ChatattachmentDto;
import com.work.project.mapper.ChatattachmentMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.ChatattachmentService;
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
@RequestMapping("/chatattachment")
public class ChatattachmentController {

    
    @Autowired
    ChatattachmentService chatattachmentService;
    @javax.annotation.Resource
    private ChatattachmentMapper chatattachmentMapper;
    
    @RequestMapping("/store")
    public RetJson createChatattachment(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer ca_messageid = jsonObject.getInteger("ca_messageid");
        Integer ca_messagetype = jsonObject.getInteger("ca_messagetype");
        String ca_fileurl = jsonObject.getString("ca_fileurl");
        String ca_filetype = jsonObject.getString("ca_filetype");
        String ca_filename = jsonObject.getString("ca_filename");
        String ca_filesize = jsonObject.getString("ca_filesize");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Chatattachment chatattachment = new Chatattachment();
        chatattachment.setCa_messageid(ca_messageid);
        chatattachment.setCa_messagetype(ca_messagetype);
        chatattachment.setCa_fileurl(ca_fileurl);
        chatattachment.setCa_filetype(ca_filetype);
        chatattachment.setCa_filename(ca_filename);
        chatattachment.setCa_filesize(ca_filesize);
        chatattachment.setUserid(userid);
        chatattachment.setCd(cd);
        chatattachment.setMd(md);

        chatattachmentService.save(chatattachment);
        return new RetJson<>(0, "success", chatattachment);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeChatattachmentById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Chatattachment> wrapper = new MPJLambdaWrapper<Chatattachment>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = chatattachmentService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearChatattachment(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Chatattachment> wrapper = new MPJLambdaWrapper<Chatattachment>();
       
        
            
            // 执行删除操作
            boolean isDeleted = chatattachmentService.remove(wrapper);
            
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
    public RetJson updateChatattachmentById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer ca_messageid = jsonObject.getInteger("ca_messageid");
        Integer ca_messagetype = jsonObject.getInteger("ca_messagetype");
        String ca_fileurl = jsonObject.getString("ca_fileurl");
        String ca_filetype = jsonObject.getString("ca_filetype");
        String ca_filename = jsonObject.getString("ca_filename");
        String ca_filesize = jsonObject.getString("ca_filesize");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Chatattachment chatattachment = new Chatattachment();
        chatattachment.setCa_messageid(ca_messageid);
        chatattachment.setCa_messagetype(ca_messagetype);
        chatattachment.setCa_fileurl(ca_fileurl);
        chatattachment.setCa_filetype(ca_filetype);
        chatattachment.setCa_filename(ca_filename);
        chatattachment.setCa_filesize(ca_filesize);
        
        chatattachment.setCd(cd);
        chatattachment.setMd(md);

        UpdateWrapper<Chatattachment> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = chatattachmentService.update(chatattachment,updateWrapper);
        return new RetJson<>(0, "success", chatattachment);
    }

    @RequestMapping("/index")
    public RetJson  getChatattachment(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ca_messageid",defaultValue = "") String ca_messageid,
        @RequestParam(name = "ca_messagetype",defaultValue = "") String ca_messagetype,
        @RequestParam(name = "ca_filetype",defaultValue = "") String ca_filetype,
        @RequestParam(name = "ca_filename",defaultValue = "") String ca_filename,
        @RequestParam(name = "ca_filesize",defaultValue = "") String ca_filesize,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Chatattachment> wrapper = new MPJLambdaWrapper<Chatattachment>();
       
        wrapper.selectAll(Chatattachment.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Chatattachment::getUserid);


        wrapper.orderByDesc(Chatattachment::getId);

        
        if ( !ca_messageid.isEmpty() ) wrapper.eq(Chatattachment::getCa_messageid,ca_messageid);
        if ( !ca_messagetype.isEmpty() ) wrapper.eq(Chatattachment::getCa_messagetype,ca_messagetype); 
        if ( !ca_filetype.isEmpty() ) wrapper.like(Chatattachment::getCa_filetype,ca_filetype);
        if ( !ca_filename.isEmpty() ) wrapper.like(Chatattachment::getCa_filename,ca_filename);
        if ( !ca_filesize.isEmpty() ) wrapper.like(Chatattachment::getCa_filesize,ca_filesize);
        if ( !userid.isEmpty() ) wrapper.eq(Chatattachment::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Chatattachment::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Chatattachment::getMd, md);

        
        IPage<ChatattachmentDto> pageParam = chatattachmentMapper.selectJoinPage(
        new Page<ChatattachmentDto>(Long.parseLong(pg), Long.parseLong(limit)),
        ChatattachmentDto.class,
        wrapper);
        List<ChatattachmentDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Chatattachment getChatattachmentById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ca_messageid",defaultValue = "") String ca_messageid,
        @RequestParam(name = "ca_messagetype",defaultValue = "") String ca_messagetype,
        @RequestParam(name = "ca_filetype",defaultValue = "") String ca_filetype,
        @RequestParam(name = "ca_filename",defaultValue = "") String ca_filename,
        @RequestParam(name = "ca_filesize",defaultValue = "") String ca_filesize,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Chatattachment> wrapper = new MPJLambdaWrapper<Chatattachment>();
       
        wrapper.selectAll(Chatattachment.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Chatattachment::getUserid);

        wrapper.orderByDesc(Chatattachment::getId);
        if ( !id.isEmpty() ) wrapper.eq(Chatattachment::getId,id);
        
        if ( !ca_messageid.isEmpty() ) wrapper.eq(Chatattachment::getCa_messageid,ca_messageid);
        if ( !ca_messagetype.isEmpty() ) wrapper.eq(Chatattachment::getCa_messagetype,ca_messagetype); 
        if ( !ca_filetype.isEmpty() ) wrapper.like(Chatattachment::getCa_filetype,ca_filetype);
        if ( !ca_filename.isEmpty() ) wrapper.like(Chatattachment::getCa_filename,ca_filename);
        if ( !ca_filesize.isEmpty() ) wrapper.like(Chatattachment::getCa_filesize,ca_filesize);
        if ( !userid.isEmpty() ) wrapper.eq(Chatattachment::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Chatattachment::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Chatattachment::getMd, md);


        wrapper.last("LIMIT 1");
        List< Chatattachment> resultList = chatattachmentMapper.selectJoinList( Chatattachment.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    