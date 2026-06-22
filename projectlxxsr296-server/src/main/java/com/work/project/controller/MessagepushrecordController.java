package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Messagepushrecord;
import com.work.project.dto.MessagepushrecordDto;
import com.work.project.mapper.MessagepushrecordMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.MessagepushrecordService;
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
@RequestMapping("/messagepushrecord")
public class MessagepushrecordController {

    
    @Autowired
    MessagepushrecordService messagepushrecordService;
    @javax.annotation.Resource
    private MessagepushrecordMapper messagepushrecordMapper;
    
    @RequestMapping("/store")
    public RetJson createMessagepushrecord(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer mp_targettype = jsonObject.getInteger("mp_targettype");
        String mp_targetids = jsonObject.getString("mp_targetids");
        String mp_title = jsonObject.getString("mp_title");
        String mp_content = jsonObject.getString("mp_content");
        Integer mp_sendcount = jsonObject.getInteger("mp_sendcount");
        Integer mp_readcount = jsonObject.getInteger("mp_readcount");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Messagepushrecord messagepushrecord = new Messagepushrecord();
        messagepushrecord.setMp_targettype(mp_targettype);
        messagepushrecord.setMp_targetids(mp_targetids);
        messagepushrecord.setMp_title(mp_title);
        messagepushrecord.setMp_content(mp_content);
        messagepushrecord.setMp_sendcount(mp_sendcount);
        messagepushrecord.setMp_readcount(mp_readcount);
        messagepushrecord.setUserid(userid);
        messagepushrecord.setCd(cd);
        messagepushrecord.setMd(md);

        messagepushrecordService.save(messagepushrecord);
        return new RetJson<>(0, "success", messagepushrecord);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeMessagepushrecordById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Messagepushrecord> wrapper = new MPJLambdaWrapper<Messagepushrecord>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = messagepushrecordService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearMessagepushrecord(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Messagepushrecord> wrapper = new MPJLambdaWrapper<Messagepushrecord>();
       
        
            
            // 执行删除操作
            boolean isDeleted = messagepushrecordService.remove(wrapper);
            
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
    public RetJson updateMessagepushrecordById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer mp_targettype = jsonObject.getInteger("mp_targettype");
        String mp_targetids = jsonObject.getString("mp_targetids");
        String mp_title = jsonObject.getString("mp_title");
        String mp_content = jsonObject.getString("mp_content");
        Integer mp_sendcount = jsonObject.getInteger("mp_sendcount");
        Integer mp_readcount = jsonObject.getInteger("mp_readcount");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Messagepushrecord messagepushrecord = new Messagepushrecord();
        messagepushrecord.setMp_targettype(mp_targettype);
        messagepushrecord.setMp_targetids(mp_targetids);
        messagepushrecord.setMp_title(mp_title);
        messagepushrecord.setMp_content(mp_content);
        messagepushrecord.setMp_sendcount(mp_sendcount);
        messagepushrecord.setMp_readcount(mp_readcount);
        
        messagepushrecord.setCd(cd);
        messagepushrecord.setMd(md);

        UpdateWrapper<Messagepushrecord> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = messagepushrecordService.update(messagepushrecord,updateWrapper);
        return new RetJson<>(0, "success", messagepushrecord);
    }

    @RequestMapping("/index")
    public RetJson  getMessagepushrecord(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "mp_targettype",defaultValue = "") String mp_targettype,
        @RequestParam(name = "mp_title",defaultValue = "") String mp_title,
        @RequestParam(name = "mp_sendcount",defaultValue = "") String mp_sendcount,
        @RequestParam(name = "mp_readcount",defaultValue = "") String mp_readcount,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Messagepushrecord> wrapper = new MPJLambdaWrapper<Messagepushrecord>();
       
        wrapper.selectAll(Messagepushrecord.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Messagepushrecord::getUserid);


        wrapper.orderByDesc(Messagepushrecord::getId);

        
        if ( !mp_targettype.isEmpty() ) wrapper.eq(Messagepushrecord::getMp_targettype,mp_targettype); 
        if ( !mp_title.isEmpty() ) wrapper.like(Messagepushrecord::getMp_title,mp_title);
        if ( !mp_sendcount.isEmpty() ) wrapper.like(Messagepushrecord::getMp_sendcount,mp_sendcount);
        if ( !mp_readcount.isEmpty() ) wrapper.like(Messagepushrecord::getMp_readcount,mp_readcount);
        if ( !userid.isEmpty() ) wrapper.eq(Messagepushrecord::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Messagepushrecord::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Messagepushrecord::getMd, md);

        
        IPage<MessagepushrecordDto> pageParam = messagepushrecordMapper.selectJoinPage(
        new Page<MessagepushrecordDto>(Long.parseLong(pg), Long.parseLong(limit)),
        MessagepushrecordDto.class,
        wrapper);
        List<MessagepushrecordDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Messagepushrecord getMessagepushrecordById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "mp_targettype",defaultValue = "") String mp_targettype,
        @RequestParam(name = "mp_title",defaultValue = "") String mp_title,
        @RequestParam(name = "mp_sendcount",defaultValue = "") String mp_sendcount,
        @RequestParam(name = "mp_readcount",defaultValue = "") String mp_readcount,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Messagepushrecord> wrapper = new MPJLambdaWrapper<Messagepushrecord>();
       
        wrapper.selectAll(Messagepushrecord.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Messagepushrecord::getUserid);

        wrapper.orderByDesc(Messagepushrecord::getId);
        if ( !id.isEmpty() ) wrapper.eq(Messagepushrecord::getId,id);
        
        if ( !mp_targettype.isEmpty() ) wrapper.eq(Messagepushrecord::getMp_targettype,mp_targettype); 
        if ( !mp_title.isEmpty() ) wrapper.like(Messagepushrecord::getMp_title,mp_title);
        if ( !mp_sendcount.isEmpty() ) wrapper.like(Messagepushrecord::getMp_sendcount,mp_sendcount);
        if ( !mp_readcount.isEmpty() ) wrapper.like(Messagepushrecord::getMp_readcount,mp_readcount);
        if ( !userid.isEmpty() ) wrapper.eq(Messagepushrecord::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Messagepushrecord::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Messagepushrecord::getMd, md);


        wrapper.last("LIMIT 1");
        List< Messagepushrecord> resultList = messagepushrecordMapper.selectJoinList( Messagepushrecord.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    