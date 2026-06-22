package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Founditem;
import com.work.project.bean.User;
import com.work.project.bean.Foundcomment;
import com.work.project.dto.FoundcommentDto;
import com.work.project.mapper.FoundcommentMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.FoundcommentService;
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
@RequestMapping("/foundcomment")
public class FoundcommentController {

    
    @Autowired
    FoundcommentService foundcommentService;
    @javax.annotation.Resource
    private FoundcommentMapper foundcommentMapper;
    
    @RequestMapping("/store")
    public RetJson createFoundcomment(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer fc_foundid = jsonObject.getInteger("fc_foundid");
        String fc_content = jsonObject.getString("fc_content");
        Integer fc_status = jsonObject.getInteger("fc_status");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Foundcomment foundcomment = new Foundcomment();
        foundcomment.setFc_foundid(fc_foundid);
        foundcomment.setFc_content(fc_content);
        foundcomment.setFc_status(fc_status);
        foundcomment.setUserid(userid);
        foundcomment.setCd(cd);
        foundcomment.setMd(md);

        foundcommentService.save(foundcomment);
        return new RetJson<>(0, "success", foundcomment);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeFoundcommentById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Foundcomment> wrapper = new MPJLambdaWrapper<Foundcomment>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = foundcommentService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearFoundcomment(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Foundcomment> wrapper = new MPJLambdaWrapper<Foundcomment>();
       
        
            
            // 执行删除操作
            boolean isDeleted = foundcommentService.remove(wrapper);
            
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
    public RetJson updateFoundcommentById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer fc_foundid = jsonObject.getInteger("fc_foundid");
        String fc_content = jsonObject.getString("fc_content");
        Integer fc_status = jsonObject.getInteger("fc_status");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Foundcomment foundcomment = new Foundcomment();
        foundcomment.setFc_foundid(fc_foundid);
        foundcomment.setFc_content(fc_content);
        foundcomment.setFc_status(fc_status);
        
        foundcomment.setCd(cd);
        foundcomment.setMd(md);

        UpdateWrapper<Foundcomment> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = foundcommentService.update(foundcomment,updateWrapper);
        return new RetJson<>(0, "success", foundcomment);
    }

    @RequestMapping("/index")
    public RetJson  getFoundcomment(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "fc_foundid",defaultValue = "") String fc_foundid,
        @RequestParam(name = "fc_status",defaultValue = "") String fc_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Foundcomment> wrapper = new MPJLambdaWrapper<Foundcomment>();
       
        
        wrapper.selectAll(Foundcomment.class)
            .select(Founditem::getKyufi_title)
            .leftJoin(Founditem.class, Founditem::getId, Foundcomment::getFc_foundid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Foundcomment::getUserid);


        wrapper.orderByDesc(Foundcomment::getId);

        
        if ( !fc_foundid.isEmpty() ) wrapper.eq(Foundcomment::getFc_foundid,fc_foundid); 
        if ( !fc_status.isEmpty() ) wrapper.eq(Foundcomment::getFc_status,fc_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Foundcomment::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Foundcomment::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Foundcomment::getMd, md);

        
        IPage<FoundcommentDto> pageParam = foundcommentMapper.selectJoinPage(
        new Page<FoundcommentDto>(Long.parseLong(pg), Long.parseLong(limit)),
        FoundcommentDto.class,
        wrapper);
        List<FoundcommentDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  FoundcommentDto getFoundcommentById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "fc_foundid",defaultValue = "") String fc_foundid,
        @RequestParam(name = "fc_status",defaultValue = "") String fc_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Foundcomment> wrapper = new MPJLambdaWrapper<Foundcomment>();
       
        
        wrapper.selectAll(Foundcomment.class)
            .select(Founditem::getKyufi_title)
            .leftJoin(Founditem.class, Founditem::getId, Foundcomment::getFc_foundid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Foundcomment::getUserid);

        wrapper.orderByDesc(Foundcomment::getId);
        if ( !id.isEmpty() ) wrapper.eq(Foundcomment::getId,id);
        
        if ( !fc_foundid.isEmpty() ) wrapper.eq(Foundcomment::getFc_foundid,fc_foundid); 
        if ( !fc_status.isEmpty() ) wrapper.eq(Foundcomment::getFc_status,fc_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Foundcomment::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Foundcomment::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Foundcomment::getMd, md);


        wrapper.last("LIMIT 1");
        List< FoundcommentDto> resultList = foundcommentMapper.selectJoinList( FoundcommentDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    