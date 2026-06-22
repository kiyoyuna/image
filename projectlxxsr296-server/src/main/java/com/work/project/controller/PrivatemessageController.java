package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.User;
import com.work.project.bean.Privatemessage;
import com.work.project.dto.PrivatemessageDto;
import com.work.project.mapper.PrivatemessageMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.PrivatemessageService;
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
@RequestMapping("/privatemessage")
public class PrivatemessageController {


    @Autowired
    PrivatemessageService privatemessageService;
    @javax.annotation.Resource
    private PrivatemessageMapper privatemessageMapper;

    @RequestMapping("/store")
    public RetJson createPrivatemessage(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));



                Integer pm_receiverid = jsonObject.getInteger("pm_receiverid");
        Integer pm_itemid = jsonObject.getInteger("pm_itemid");
        Integer pm_itemtype = jsonObject.getInteger("pm_itemtype");
        String pm_content = jsonObject.getString("pm_content");
        String pm_imgs = jsonObject.getString("pm_imgs");
        Integer pm_readstatus = jsonObject.getInteger("pm_readstatus");
        Integer userid = (Integer) request.getAttribute("user_id");

    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Privatemessage privatemessage = new Privatemessage();
        privatemessage.setPm_receiverid(pm_receiverid);
        privatemessage.setPm_itemid(pm_itemid);
        privatemessage.setPm_itemtype(pm_itemtype);
        privatemessage.setPm_content(pm_content);
        privatemessage.setPm_imgs(pm_imgs);
        privatemessage.setPm_readstatus(pm_readstatus);
        privatemessage.setUserid(userid);
        privatemessage.setCd(cd);
        privatemessage.setMd(md);

        privatemessageService.save(privatemessage);
        return new RetJson<>(0, "success", privatemessage);
    }

    @RequestMapping("/destroy")
    public RetJson removePrivatemessageById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Privatemessage> wrapper = new MPJLambdaWrapper<Privatemessage>();


        wrapper.eq("id",id);
        boolean isDeleted = privatemessageService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }


    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearPrivatemessage(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Privatemessage> wrapper = new MPJLambdaWrapper<Privatemessage>();



            // 执行删除操作
            boolean isDeleted = privatemessageService.remove(wrapper);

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
    public RetJson updatePrivatemessageById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer pm_receiverid = jsonObject.getInteger("pm_receiverid");
        Integer pm_itemid = jsonObject.getInteger("pm_itemid");
        Integer pm_itemtype = jsonObject.getInteger("pm_itemtype");
        String pm_content = jsonObject.getString("pm_content");
        String pm_imgs = jsonObject.getString("pm_imgs");
        Integer pm_readstatus = jsonObject.getInteger("pm_readstatus");

        String cd = jsonObject.getString("cd");

    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Privatemessage privatemessage = new Privatemessage();
        privatemessage.setPm_receiverid(pm_receiverid);
        privatemessage.setPm_itemid(pm_itemid);
        privatemessage.setPm_itemtype(pm_itemtype);
        privatemessage.setPm_content(pm_content);
        privatemessage.setPm_imgs(pm_imgs);
        privatemessage.setPm_readstatus(pm_readstatus);

        privatemessage.setCd(cd);
        privatemessage.setMd(md);

        UpdateWrapper<Privatemessage> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = privatemessageService.update(privatemessage,updateWrapper);
        return new RetJson<>(0, "success", privatemessage);
    }

    @RequestMapping("/index")
    public RetJson  getPrivatemessage(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit,

        @RequestParam(name = "pm_receiverid",defaultValue = "") String pm_receiverid,
        @RequestParam(name = "pm_itemid",defaultValue = "") String pm_itemid,
        @RequestParam(name = "pm_itemtype",defaultValue = "") String pm_itemtype,
        @RequestParam(name = "pm_readstatus",defaultValue = "") String pm_readstatus,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {

        MPJLambdaWrapper<Privatemessage> wrapper = new MPJLambdaWrapper<Privatemessage>();


        wrapper.selectAll(Privatemessage.class)

            .leftJoin(User.class, User::getId, Privatemessage::getPm_receiverid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Privatemessage::getUserid);


        wrapper.orderByDesc(Privatemessage::getId);


        if ( !pm_receiverid.isEmpty() ) wrapper.eq(Privatemessage::getPm_receiverid,pm_receiverid);
        if ( !pm_itemid.isEmpty() ) wrapper.eq(Privatemessage::getPm_itemid,pm_itemid);
        if ( !pm_itemtype.isEmpty() ) wrapper.eq(Privatemessage::getPm_itemtype,pm_itemtype);
        if ( !pm_readstatus.isEmpty() ) wrapper.eq(Privatemessage::getPm_readstatus,pm_readstatus);
        if ( !userid.isEmpty() ) wrapper.eq(Privatemessage::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Privatemessage::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Privatemessage::getMd, md);


        IPage<PrivatemessageDto> pageParam = privatemessageMapper.selectJoinPage(
        new Page<PrivatemessageDto>(Long.parseLong(pg), Long.parseLong(limit)),
        PrivatemessageDto.class,
        wrapper);
        List<PrivatemessageDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);

    }


    @RequestMapping("/show")
    public  PrivatemessageDto getPrivatemessageById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit,

        @RequestParam(name = "pm_receiverid",defaultValue = "") String pm_receiverid,
        @RequestParam(name = "pm_itemid",defaultValue = "") String pm_itemid,
        @RequestParam(name = "pm_itemtype",defaultValue = "") String pm_itemtype,
        @RequestParam(name = "pm_readstatus",defaultValue = "") String pm_readstatus,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {

        MPJLambdaWrapper<Privatemessage> wrapper = new MPJLambdaWrapper<Privatemessage>();


        wrapper.selectAll(Privatemessage.class)
            .leftJoin(User.class, User::getId, Privatemessage::getPm_receiverid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Privatemessage::getUserid);

        wrapper.orderByDesc(Privatemessage::getId);
        if ( !id.isEmpty() ) wrapper.eq(Privatemessage::getId,id);

        if ( !pm_receiverid.isEmpty() ) wrapper.eq(Privatemessage::getPm_receiverid,pm_receiverid);
        if ( !pm_itemid.isEmpty() ) wrapper.eq(Privatemessage::getPm_itemid,pm_itemid);
        if ( !pm_itemtype.isEmpty() ) wrapper.eq(Privatemessage::getPm_itemtype,pm_itemtype);
        if ( !pm_readstatus.isEmpty() ) wrapper.eq(Privatemessage::getPm_readstatus,pm_readstatus);
        if ( !userid.isEmpty() ) wrapper.eq(Privatemessage::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Privatemessage::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Privatemessage::getMd, md);


        wrapper.last("LIMIT 1");
        List< PrivatemessageDto> resultList = privatemessageMapper.selectJoinList( PrivatemessageDto.class, wrapper);

        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {

            return null;
        }

    }


}

