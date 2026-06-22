package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.User;
import com.work.project.bean.Systemnotification;
import com.work.project.dto.SystemnotificationDto;
import com.work.project.mapper.SystemnotificationMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.SystemnotificationService;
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
@RequestMapping("/systemnotification")
public class SystemnotificationController {


    @Autowired
    SystemnotificationService systemnotificationService;
    @javax.annotation.Resource
    private SystemnotificationMapper systemnotificationMapper;

    @RequestMapping("/store")
    public RetJson createSystemnotification(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));



                Integer sn_userid = jsonObject.getInteger("sn_userid");
        Integer sn_type = jsonObject.getInteger("sn_type");
        String sn_title = jsonObject.getString("sn_title");
        String sn_content = jsonObject.getString("sn_content");
        Integer sn_bizid = jsonObject.getInteger("sn_bizid");
        String sn_biztype = jsonObject.getString("sn_biztype");
        Integer sn_readstatus = jsonObject.getInteger("sn_readstatus");
        Integer userid = (Integer) request.getAttribute("user_id");

    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Systemnotification systemnotification = new Systemnotification();
        systemnotification.setSn_userid(sn_userid);
        systemnotification.setSn_type(sn_type);
        systemnotification.setSn_title(sn_title);
        systemnotification.setSn_content(sn_content);
        systemnotification.setSn_bizid(sn_bizid);
        systemnotification.setSn_biztype(sn_biztype);
        systemnotification.setSn_readstatus(sn_readstatus);
        systemnotification.setUserid(userid);
        systemnotification.setCd(cd);
        systemnotification.setMd(md);

        systemnotificationService.save(systemnotification);
        return new RetJson<>(0, "success", systemnotification);
    }

    @RequestMapping("/destroy")
    public RetJson removeSystemnotificationById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Systemnotification> wrapper = new MPJLambdaWrapper<Systemnotification>();


        wrapper.eq("id",id);
        boolean isDeleted = systemnotificationService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }


    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearSystemnotification(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Systemnotification> wrapper = new MPJLambdaWrapper<Systemnotification>();



            // 执行删除操作
            boolean isDeleted = systemnotificationService.remove(wrapper);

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
    public RetJson updateSystemnotificationById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer sn_userid = jsonObject.getInteger("sn_userid");
        Integer sn_type = jsonObject.getInteger("sn_type");
        String sn_title = jsonObject.getString("sn_title");
        String sn_content = jsonObject.getString("sn_content");
        Integer sn_bizid = jsonObject.getInteger("sn_bizid");
        String sn_biztype = jsonObject.getString("sn_biztype");
        Integer sn_readstatus = jsonObject.getInteger("sn_readstatus");

        String cd = jsonObject.getString("cd");

    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Systemnotification systemnotification = new Systemnotification();
        systemnotification.setSn_userid(sn_userid);
        systemnotification.setSn_type(sn_type);
        systemnotification.setSn_title(sn_title);
        systemnotification.setSn_content(sn_content);
        systemnotification.setSn_bizid(sn_bizid);
        systemnotification.setSn_biztype(sn_biztype);
        systemnotification.setSn_readstatus(sn_readstatus);

        systemnotification.setCd(cd);
        systemnotification.setMd(md);

        UpdateWrapper<Systemnotification> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = systemnotificationService.update(systemnotification,updateWrapper);
        return new RetJson<>(0, "success", systemnotification);
    }

    @RequestMapping("/index")
    public RetJson  getSystemnotification(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit,

        @RequestParam(name = "sn_userid",defaultValue = "") String sn_userid,
        @RequestParam(name = "sn_type",defaultValue = "") String sn_type,
        @RequestParam(name = "sn_title",defaultValue = "") String sn_title,
        @RequestParam(name = "sn_bizid",defaultValue = "") String sn_bizid,
        @RequestParam(name = "sn_biztype",defaultValue = "") String sn_biztype,
        @RequestParam(name = "sn_readstatus",defaultValue = "") String sn_readstatus,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {

        MPJLambdaWrapper<Systemnotification> wrapper = new MPJLambdaWrapper<Systemnotification>();


        wrapper.selectAll(Systemnotification.class)
            .leftJoin(User.class, User::getId, Systemnotification::getSn_userid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Systemnotification::getUserid);


        wrapper.orderByDesc(Systemnotification::getId);


        if ( !sn_userid.isEmpty() ) wrapper.eq(Systemnotification::getSn_userid,sn_userid);
        if ( !sn_type.isEmpty() ) wrapper.eq(Systemnotification::getSn_type,sn_type);
        if ( !sn_title.isEmpty() ) wrapper.like(Systemnotification::getSn_title,sn_title);
        if ( !sn_bizid.isEmpty() ) wrapper.eq(Systemnotification::getSn_bizid,sn_bizid);
        if ( !sn_biztype.isEmpty() ) wrapper.like(Systemnotification::getSn_biztype,sn_biztype);
        if ( !sn_readstatus.isEmpty() ) wrapper.eq(Systemnotification::getSn_readstatus,sn_readstatus);
        if ( !userid.isEmpty() ) wrapper.eq(Systemnotification::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Systemnotification::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Systemnotification::getMd, md);


        IPage<SystemnotificationDto> pageParam = systemnotificationMapper.selectJoinPage(
        new Page<SystemnotificationDto>(Long.parseLong(pg), Long.parseLong(limit)),
        SystemnotificationDto.class,
        wrapper);
        List<SystemnotificationDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);

    }


    @RequestMapping("/show")
    public  SystemnotificationDto getSystemnotificationById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit,

        @RequestParam(name = "sn_userid",defaultValue = "") String sn_userid,
        @RequestParam(name = "sn_type",defaultValue = "") String sn_type,
        @RequestParam(name = "sn_title",defaultValue = "") String sn_title,
        @RequestParam(name = "sn_bizid",defaultValue = "") String sn_bizid,
        @RequestParam(name = "sn_biztype",defaultValue = "") String sn_biztype,
        @RequestParam(name = "sn_readstatus",defaultValue = "") String sn_readstatus,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {

        MPJLambdaWrapper<Systemnotification> wrapper = new MPJLambdaWrapper<Systemnotification>();


        wrapper.selectAll(Systemnotification.class)
            .leftJoin(User.class, User::getId, Systemnotification::getSn_userid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Systemnotification::getUserid);

        wrapper.orderByDesc(Systemnotification::getId);
        if ( !id.isEmpty() ) wrapper.eq(Systemnotification::getId,id);

        if ( !sn_userid.isEmpty() ) wrapper.eq(Systemnotification::getSn_userid,sn_userid);
        if ( !sn_type.isEmpty() ) wrapper.eq(Systemnotification::getSn_type,sn_type);
        if ( !sn_title.isEmpty() ) wrapper.like(Systemnotification::getSn_title,sn_title);
        if ( !sn_bizid.isEmpty() ) wrapper.eq(Systemnotification::getSn_bizid,sn_bizid);
        if ( !sn_biztype.isEmpty() ) wrapper.like(Systemnotification::getSn_biztype,sn_biztype);
        if ( !sn_readstatus.isEmpty() ) wrapper.eq(Systemnotification::getSn_readstatus,sn_readstatus);
        if ( !userid.isEmpty() ) wrapper.eq(Systemnotification::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Systemnotification::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Systemnotification::getMd, md);


        wrapper.last("LIMIT 1");
        List< SystemnotificationDto> resultList = systemnotificationMapper.selectJoinList( SystemnotificationDto.class, wrapper);

        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {

            return null;
        }

    }


}

