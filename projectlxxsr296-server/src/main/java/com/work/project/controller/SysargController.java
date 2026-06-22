package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Sysarg;
import com.work.project.dto.SysargDto;
import com.work.project.mapper.SysargMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.SysargService;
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
@RequestMapping("/sysarg")
public class SysargController {

    
    @Autowired
    SysargService sysargService;
    @javax.annotation.Resource
    private SysargMapper sysargMapper;
    
    @RequestMapping("/store")
    public RetJson createSysarg(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String confkey = jsonObject.getString("confkey");
        String confname = jsonObject.getString("confname");
        String confvalue = jsonObject.getString("confvalue");
        String conftype = jsonObject.getString("conftype");
        String confdesc = jsonObject.getString("confdesc");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Sysarg sysarg = new Sysarg();
        sysarg.setConfkey(confkey);
        sysarg.setConfname(confname);
        sysarg.setConfvalue(confvalue);
        sysarg.setConftype(conftype);
        sysarg.setConfdesc(confdesc);
        sysarg.setCd(cd);
        sysarg.setMd(md);

        sysargService.save(sysarg);
        return new RetJson<>(0, "success", sysarg);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeSysargById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Sysarg> wrapper = new MPJLambdaWrapper<Sysarg>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = sysargService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearSysarg(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Sysarg> wrapper = new MPJLambdaWrapper<Sysarg>();
       
        
            
            // 执行删除操作
            boolean isDeleted = sysargService.remove(wrapper);
            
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
    public RetJson updateSysargById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String confkey = jsonObject.getString("confkey");
        String confname = jsonObject.getString("confname");
        String confvalue = jsonObject.getString("confvalue");
        String conftype = jsonObject.getString("conftype");
        String confdesc = jsonObject.getString("confdesc");
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Sysarg sysarg = new Sysarg();
        sysarg.setConfkey(confkey);
        sysarg.setConfname(confname);
        sysarg.setConfvalue(confvalue);
        sysarg.setConftype(conftype);
        sysarg.setConfdesc(confdesc);
        sysarg.setCd(cd);
        sysarg.setMd(md);

        UpdateWrapper<Sysarg> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = sysargService.update(sysarg,updateWrapper);
        return new RetJson<>(0, "success", sysarg);
    }

    @RequestMapping("/index")
    public RetJson  getSysarg(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "confkey",defaultValue = "") String confkey,
        @RequestParam(name = "confname",defaultValue = "") String confname,
        @RequestParam(name = "conftype",defaultValue = "") String conftype,
        @RequestParam(name = "confdesc",defaultValue = "") String confdesc,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Sysarg> wrapper = new MPJLambdaWrapper<Sysarg>();
       
        wrapper.selectAll(Sysarg.class);


        wrapper.orderByDesc(Sysarg::getId);

        
        if ( !confkey.isEmpty() ) wrapper.like(Sysarg::getConfkey,confkey);
        if ( !confname.isEmpty() ) wrapper.like(Sysarg::getConfname,confname);
        if ( !conftype.isEmpty() ) wrapper.eq(Sysarg::getConftype,conftype); 
        if ( !confdesc.isEmpty() ) wrapper.like(Sysarg::getConfdesc,confdesc);
        if ( !cd.isEmpty() ) wrapper.ge(Sysarg::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Sysarg::getMd, md);

        
        IPage<SysargDto> pageParam = sysargMapper.selectJoinPage(
        new Page<SysargDto>(Long.parseLong(pg), Long.parseLong(limit)),
        SysargDto.class,
        wrapper);
        List<SysargDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Sysarg getSysargById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "confkey",defaultValue = "") String confkey,
        @RequestParam(name = "confname",defaultValue = "") String confname,
        @RequestParam(name = "conftype",defaultValue = "") String conftype,
        @RequestParam(name = "confdesc",defaultValue = "") String confdesc,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Sysarg> wrapper = new MPJLambdaWrapper<Sysarg>();
       
        wrapper.selectAll(Sysarg.class);

        wrapper.orderByDesc(Sysarg::getId);
        if ( !id.isEmpty() ) wrapper.eq(Sysarg::getId,id);
        
        if ( !confkey.isEmpty() ) wrapper.like(Sysarg::getConfkey,confkey);
        if ( !confname.isEmpty() ) wrapper.like(Sysarg::getConfname,confname);
        if ( !conftype.isEmpty() ) wrapper.eq(Sysarg::getConftype,conftype); 
        if ( !confdesc.isEmpty() ) wrapper.like(Sysarg::getConfdesc,confdesc);
        if ( !cd.isEmpty() ) wrapper.ge(Sysarg::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Sysarg::getMd, md);


        wrapper.last("LIMIT 1");
        List< Sysarg> resultList = sysargMapper.selectJoinList( Sysarg.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    