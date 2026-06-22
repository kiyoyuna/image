package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Claimapply;
import com.work.project.bean.User;
import com.work.project.bean.Arbitration;
import com.work.project.dto.ArbitrationDto;
import com.work.project.mapper.ArbitrationMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.ArbitrationService;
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
@RequestMapping("/arbitration")
public class ArbitrationController {

    
    @Autowired
    ArbitrationService arbitrationService;
    @javax.annotation.Resource
    private ArbitrationMapper arbitrationMapper;
    
    @RequestMapping("/store")
    public RetJson createArbitration(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer ar_claimid = jsonObject.getInteger("ar_claimid");
        String ar_reason = jsonObject.getString("ar_reason");
        String ar_evidence = jsonObject.getString("ar_evidence");
        Integer ar_status = jsonObject.getInteger("ar_status");
        String ar_result = jsonObject.getString("ar_result");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Arbitration arbitration = new Arbitration();
        arbitration.setAr_claimid(ar_claimid);
        arbitration.setAr_reason(ar_reason);
        arbitration.setAr_evidence(ar_evidence);
        arbitration.setAr_status(ar_status);
        arbitration.setAr_result(ar_result);
        arbitration.setUserid(userid);
        arbitration.setCd(cd);
        arbitration.setMd(md);

        arbitrationService.save(arbitration);
        return new RetJson<>(0, "success", arbitration);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeArbitrationById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Arbitration> wrapper = new MPJLambdaWrapper<Arbitration>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = arbitrationService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearArbitration(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Arbitration> wrapper = new MPJLambdaWrapper<Arbitration>();
       
        
            
            // 执行删除操作
            boolean isDeleted = arbitrationService.remove(wrapper);
            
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
    public RetJson updateArbitrationById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer ar_claimid = jsonObject.getInteger("ar_claimid");
        String ar_reason = jsonObject.getString("ar_reason");
        String ar_evidence = jsonObject.getString("ar_evidence");
        Integer ar_status = jsonObject.getInteger("ar_status");
        String ar_result = jsonObject.getString("ar_result");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Arbitration arbitration = new Arbitration();
        arbitration.setAr_claimid(ar_claimid);
        arbitration.setAr_reason(ar_reason);
        arbitration.setAr_evidence(ar_evidence);
        arbitration.setAr_status(ar_status);
        arbitration.setAr_result(ar_result);
        
        arbitration.setCd(cd);
        arbitration.setMd(md);

        UpdateWrapper<Arbitration> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = arbitrationService.update(arbitration,updateWrapper);
        return new RetJson<>(0, "success", arbitration);
    }

    @RequestMapping("/index")
    public RetJson  getArbitration(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ar_claimid",defaultValue = "") String ar_claimid,
        @RequestParam(name = "ar_status",defaultValue = "") String ar_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Arbitration> wrapper = new MPJLambdaWrapper<Arbitration>();
       
        
        wrapper.selectAll(Arbitration.class)
            .select(Claimapply::getDihca_reason)
            .leftJoin(Claimapply.class, Claimapply::getId, Arbitration::getAr_claimid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Arbitration::getUserid);


        wrapper.orderByDesc(Arbitration::getId);

        
        if ( !ar_claimid.isEmpty() ) wrapper.eq(Arbitration::getAr_claimid,ar_claimid); 
        if ( !ar_status.isEmpty() ) wrapper.eq(Arbitration::getAr_status,ar_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Arbitration::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Arbitration::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Arbitration::getMd, md);

        
        IPage<ArbitrationDto> pageParam = arbitrationMapper.selectJoinPage(
        new Page<ArbitrationDto>(Long.parseLong(pg), Long.parseLong(limit)),
        ArbitrationDto.class,
        wrapper);
        List<ArbitrationDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  ArbitrationDto getArbitrationById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ar_claimid",defaultValue = "") String ar_claimid,
        @RequestParam(name = "ar_status",defaultValue = "") String ar_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Arbitration> wrapper = new MPJLambdaWrapper<Arbitration>();
       
        
        wrapper.selectAll(Arbitration.class)
            .select(Claimapply::getDihca_reason)
            .leftJoin(Claimapply.class, Claimapply::getId, Arbitration::getAr_claimid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Arbitration::getUserid);

        wrapper.orderByDesc(Arbitration::getId);
        if ( !id.isEmpty() ) wrapper.eq(Arbitration::getId,id);
        
        if ( !ar_claimid.isEmpty() ) wrapper.eq(Arbitration::getAr_claimid,ar_claimid); 
        if ( !ar_status.isEmpty() ) wrapper.eq(Arbitration::getAr_status,ar_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Arbitration::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Arbitration::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Arbitration::getMd, md);


        wrapper.last("LIMIT 1");
        List< ArbitrationDto> resultList = arbitrationMapper.selectJoinList( ArbitrationDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    