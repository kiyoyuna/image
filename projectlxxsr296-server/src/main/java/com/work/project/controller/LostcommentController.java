package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Lostitem;
import com.work.project.bean.User;
import com.work.project.bean.Lostcomment;
import com.work.project.dto.LostcommentDto;
import com.work.project.mapper.LostcommentMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.LostcommentService;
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
@RequestMapping("/lostcomment")
public class LostcommentController {

    
    @Autowired
    LostcommentService lostcommentService;
    @javax.annotation.Resource
    private LostcommentMapper lostcommentMapper;
    
    @RequestMapping("/store")
    public RetJson createLostcomment(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer lc_lostid = jsonObject.getInteger("lc_lostid");
        String lc_content = jsonObject.getString("lc_content");
        Integer lc_status = jsonObject.getInteger("lc_status");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Lostcomment lostcomment = new Lostcomment();
        lostcomment.setLc_lostid(lc_lostid);
        lostcomment.setLc_content(lc_content);
        lostcomment.setLc_status(lc_status);
        lostcomment.setUserid(userid);
        lostcomment.setCd(cd);
        lostcomment.setMd(md);

        lostcommentService.save(lostcomment);
        return new RetJson<>(0, "success", lostcomment);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeLostcommentById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Lostcomment> wrapper = new MPJLambdaWrapper<Lostcomment>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = lostcommentService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearLostcomment(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Lostcomment> wrapper = new MPJLambdaWrapper<Lostcomment>();
       
        
            
            // 执行删除操作
            boolean isDeleted = lostcommentService.remove(wrapper);
            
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
    public RetJson updateLostcommentById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer lc_lostid = jsonObject.getInteger("lc_lostid");
        String lc_content = jsonObject.getString("lc_content");
        Integer lc_status = jsonObject.getInteger("lc_status");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Lostcomment lostcomment = new Lostcomment();
        lostcomment.setLc_lostid(lc_lostid);
        lostcomment.setLc_content(lc_content);
        lostcomment.setLc_status(lc_status);
        
        lostcomment.setCd(cd);
        lostcomment.setMd(md);

        UpdateWrapper<Lostcomment> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = lostcommentService.update(lostcomment,updateWrapper);
        return new RetJson<>(0, "success", lostcomment);
    }

    @RequestMapping("/index")
    public RetJson  getLostcomment(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "lc_lostid",defaultValue = "") String lc_lostid,
        @RequestParam(name = "lc_status",defaultValue = "") String lc_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Lostcomment> wrapper = new MPJLambdaWrapper<Lostcomment>();
       
        
        wrapper.selectAll(Lostcomment.class)
            .select(Lostitem::getIazli_title)
            .leftJoin(Lostitem.class, Lostitem::getId, Lostcomment::getLc_lostid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Lostcomment::getUserid);


        wrapper.orderByDesc(Lostcomment::getId);

        
        if ( !lc_lostid.isEmpty() ) wrapper.eq(Lostcomment::getLc_lostid,lc_lostid); 
        if ( !lc_status.isEmpty() ) wrapper.eq(Lostcomment::getLc_status,lc_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Lostcomment::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Lostcomment::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Lostcomment::getMd, md);

        
        IPage<LostcommentDto> pageParam = lostcommentMapper.selectJoinPage(
        new Page<LostcommentDto>(Long.parseLong(pg), Long.parseLong(limit)),
        LostcommentDto.class,
        wrapper);
        List<LostcommentDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  LostcommentDto getLostcommentById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "lc_lostid",defaultValue = "") String lc_lostid,
        @RequestParam(name = "lc_status",defaultValue = "") String lc_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Lostcomment> wrapper = new MPJLambdaWrapper<Lostcomment>();
       
        
        wrapper.selectAll(Lostcomment.class)
            .select(Lostitem::getIazli_title)
            .leftJoin(Lostitem.class, Lostitem::getId, Lostcomment::getLc_lostid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Lostcomment::getUserid);

        wrapper.orderByDesc(Lostcomment::getId);
        if ( !id.isEmpty() ) wrapper.eq(Lostcomment::getId,id);
        
        if ( !lc_lostid.isEmpty() ) wrapper.eq(Lostcomment::getLc_lostid,lc_lostid); 
        if ( !lc_status.isEmpty() ) wrapper.eq(Lostcomment::getLc_status,lc_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Lostcomment::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Lostcomment::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Lostcomment::getMd, md);


        wrapper.last("LIMIT 1");
        List< LostcommentDto> resultList = lostcommentMapper.selectJoinList( LostcommentDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    