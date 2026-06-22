package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Sysmsg;
import com.work.project.dto.SysmsgDto;
import com.work.project.mapper.SysmsgMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.SysmsgService;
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
@RequestMapping("/sysmsg")
public class SysmsgController {

    
    @Autowired
    SysmsgService sysmsgService;
    @javax.annotation.Resource
    private SysmsgMapper sysmsgMapper;
    
    @RequestMapping("/store")
    public RetJson createSysmsg(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer msuserid = jsonObject.getInteger("msuserid");
        String mstitle = jsonObject.getString("mstitle");
        String mscontent = jsonObject.getString("mscontent");
        Integer msstatus = jsonObject.getInteger("msstatus");
        String mstype = jsonObject.getString("mstype");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Sysmsg sysmsg = new Sysmsg();
        sysmsg.setMsuserid(msuserid);
        sysmsg.setMstitle(mstitle);
        sysmsg.setMscontent(mscontent);
        sysmsg.setMsstatus(msstatus);
        sysmsg.setMstype(mstype);
        sysmsg.setUserid(userid);
        sysmsg.setCd(cd);
        sysmsg.setMd(md);

        sysmsgService.save(sysmsg);
        return new RetJson<>(0, "success", sysmsg);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeSysmsgById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Sysmsg> wrapper = new MPJLambdaWrapper<Sysmsg>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = sysmsgService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearSysmsg(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Sysmsg> wrapper = new MPJLambdaWrapper<Sysmsg>();
       
        
            
            // 执行删除操作
            boolean isDeleted = sysmsgService.remove(wrapper);
            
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
    public RetJson updateSysmsgById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer msuserid = jsonObject.getInteger("msuserid");
        String mstitle = jsonObject.getString("mstitle");
        String mscontent = jsonObject.getString("mscontent");
        Integer msstatus = jsonObject.getInteger("msstatus");
        String mstype = jsonObject.getString("mstype");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Sysmsg sysmsg = new Sysmsg();
        sysmsg.setMsuserid(msuserid);
        sysmsg.setMstitle(mstitle);
        sysmsg.setMscontent(mscontent);
        sysmsg.setMsstatus(msstatus);
        sysmsg.setMstype(mstype);
        
        sysmsg.setCd(cd);
        sysmsg.setMd(md);

        UpdateWrapper<Sysmsg> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = sysmsgService.update(sysmsg,updateWrapper);
        return new RetJson<>(0, "success", sysmsg);
    }

    @RequestMapping("/index")
    public RetJson  getSysmsg(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "msuserid",defaultValue = "") String msuserid,
        @RequestParam(name = "mstitle",defaultValue = "") String mstitle,
        @RequestParam(name = "msstatus",defaultValue = "") String msstatus,
        @RequestParam(name = "mstype",defaultValue = "") String mstype,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Sysmsg> wrapper = new MPJLambdaWrapper<Sysmsg>();
       
        wrapper.selectAll(Sysmsg.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Sysmsg::getUserid);


        wrapper.orderByDesc(Sysmsg::getId);

        
        if ( !msuserid.isEmpty() ) wrapper.eq(Sysmsg::getMsuserid,msuserid);
        if ( !mstitle.isEmpty() ) wrapper.like(Sysmsg::getMstitle,mstitle);
        if ( !msstatus.isEmpty() ) wrapper.eq(Sysmsg::getMsstatus,msstatus); 
        if ( !mstype.isEmpty() ) wrapper.like(Sysmsg::getMstype,mstype);
        if ( !userid.isEmpty() ) wrapper.eq(Sysmsg::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Sysmsg::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Sysmsg::getMd, md);

        
        IPage<SysmsgDto> pageParam = sysmsgMapper.selectJoinPage(
        new Page<SysmsgDto>(Long.parseLong(pg), Long.parseLong(limit)),
        SysmsgDto.class,
        wrapper);
        List<SysmsgDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Sysmsg getSysmsgById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "msuserid",defaultValue = "") String msuserid,
        @RequestParam(name = "mstitle",defaultValue = "") String mstitle,
        @RequestParam(name = "msstatus",defaultValue = "") String msstatus,
        @RequestParam(name = "mstype",defaultValue = "") String mstype,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Sysmsg> wrapper = new MPJLambdaWrapper<Sysmsg>();
       
        wrapper.selectAll(Sysmsg.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Sysmsg::getUserid);

        wrapper.orderByDesc(Sysmsg::getId);
        if ( !id.isEmpty() ) wrapper.eq(Sysmsg::getId,id);
        
        if ( !msuserid.isEmpty() ) wrapper.eq(Sysmsg::getMsuserid,msuserid);
        if ( !mstitle.isEmpty() ) wrapper.like(Sysmsg::getMstitle,mstitle);
        if ( !msstatus.isEmpty() ) wrapper.eq(Sysmsg::getMsstatus,msstatus); 
        if ( !mstype.isEmpty() ) wrapper.like(Sysmsg::getMstype,mstype);
        if ( !userid.isEmpty() ) wrapper.eq(Sysmsg::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Sysmsg::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Sysmsg::getMd, md);


        wrapper.last("LIMIT 1");
        List< Sysmsg> resultList = sysmsgMapper.selectJoinList( Sysmsg.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    