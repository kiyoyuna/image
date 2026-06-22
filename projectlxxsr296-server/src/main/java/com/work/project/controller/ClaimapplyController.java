package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Lostitem;import com.work.project.bean.Founditem;
import com.work.project.bean.User;
import com.work.project.bean.Claimapply;
import com.work.project.dto.ClaimapplyDto;
import com.work.project.mapper.ClaimapplyMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.ClaimapplyService;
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
@RequestMapping("/claimapply")
public class ClaimapplyController {

    
    @Autowired
    ClaimapplyService claimapplyService;
    @javax.annotation.Resource
    private ClaimapplyMapper claimapplyMapper;
    
    @RequestMapping("/store")
    public RetJson createClaimapply(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer ca_lostitemid = jsonObject.getInteger("ca_lostitemid");
        Integer ca_founditemid = jsonObject.getInteger("ca_founditemid");
        String ca_evidence = jsonObject.getString("ca_evidence");
        Integer ca_status = jsonObject.getInteger("ca_status");
        String ca_feedback = jsonObject.getString("ca_feedback");
        String dihca_reason = jsonObject.getString("dihca_reason");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Claimapply claimapply = new Claimapply();
        claimapply.setCa_lostitemid(ca_lostitemid);
        claimapply.setCa_founditemid(ca_founditemid);
        claimapply.setCa_evidence(ca_evidence);
        claimapply.setCa_status(ca_status);
        claimapply.setCa_feedback(ca_feedback);
        claimapply.setDihca_reason(dihca_reason);
        claimapply.setUserid(userid);
        claimapply.setCd(cd);
        claimapply.setMd(md);

        claimapplyService.save(claimapply);
        return new RetJson<>(0, "success", claimapply);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeClaimapplyById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Claimapply> wrapper = new MPJLambdaWrapper<Claimapply>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = claimapplyService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearClaimapply(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Claimapply> wrapper = new MPJLambdaWrapper<Claimapply>();
       
        
            
            // 执行删除操作
            boolean isDeleted = claimapplyService.remove(wrapper);
            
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
    public RetJson updateClaimapplyById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer ca_lostitemid = jsonObject.getInteger("ca_lostitemid");
        Integer ca_founditemid = jsonObject.getInteger("ca_founditemid");
        String ca_evidence = jsonObject.getString("ca_evidence");
        Integer ca_status = jsonObject.getInteger("ca_status");
        String ca_feedback = jsonObject.getString("ca_feedback");
        String dihca_reason = jsonObject.getString("dihca_reason");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Claimapply claimapply = new Claimapply();
        claimapply.setCa_lostitemid(ca_lostitemid);
        claimapply.setCa_founditemid(ca_founditemid);
        claimapply.setCa_evidence(ca_evidence);
        claimapply.setCa_status(ca_status);
        claimapply.setCa_feedback(ca_feedback);
        claimapply.setDihca_reason(dihca_reason);
        
        claimapply.setCd(cd);
        claimapply.setMd(md);

        UpdateWrapper<Claimapply> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = claimapplyService.update(claimapply,updateWrapper);
        return new RetJson<>(0, "success", claimapply);
    }

    @RequestMapping("/index")
    public RetJson  getClaimapply(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ca_lostitemid",defaultValue = "") String ca_lostitemid,
        @RequestParam(name = "ca_founditemid",defaultValue = "") String ca_founditemid,
        @RequestParam(name = "ca_status",defaultValue = "") String ca_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Claimapply> wrapper = new MPJLambdaWrapper<Claimapply>();
       
        
        wrapper.selectAll(Claimapply.class)
            .select(Lostitem::getLi_categoryid,Lostitem::getLi_cover,Lostitem::getLi_imgs,Lostitem::getLi_color,Lostitem::getLi_brand,Lostitem::getLi_mark,Lostitem::getLi_lostplace,Lostitem::getLi_losttime,Lostitem::getLi_contact,Lostitem::getLi_status,Lostitem::getLi_aiextracted,Lostitem::getIazli_title)
            .leftJoin(Lostitem.class, Lostitem::getId, Claimapply::getCa_lostitemid)
            .select(Founditem::getFi_categoryid,Founditem::getFi_cover,Founditem::getFi_imgs,Founditem::getFi_color,Founditem::getFi_brand,Founditem::getFi_mark,Founditem::getFi_foundplace,Founditem::getFi_foundtime,Founditem::getFi_contact,Founditem::getFi_status,Founditem::getFi_aiextracted,Founditem::getKyufi_title)
            .leftJoin(Founditem.class, Founditem::getId, Claimapply::getCa_founditemid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Claimapply::getUserid);


        wrapper.orderByDesc(Claimapply::getId);

        
        if ( !ca_lostitemid.isEmpty() ) wrapper.eq(Claimapply::getCa_lostitemid,ca_lostitemid); 
        if ( !ca_founditemid.isEmpty() ) wrapper.eq(Claimapply::getCa_founditemid,ca_founditemid); 
        if ( !ca_status.isEmpty() ) wrapper.eq(Claimapply::getCa_status,ca_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Claimapply::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Claimapply::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Claimapply::getMd, md);

        
        IPage<ClaimapplyDto> pageParam = claimapplyMapper.selectJoinPage(
        new Page<ClaimapplyDto>(Long.parseLong(pg), Long.parseLong(limit)),
        ClaimapplyDto.class,
        wrapper);
        List<ClaimapplyDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  ClaimapplyDto getClaimapplyById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ca_lostitemid",defaultValue = "") String ca_lostitemid,
        @RequestParam(name = "ca_founditemid",defaultValue = "") String ca_founditemid,
        @RequestParam(name = "ca_status",defaultValue = "") String ca_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Claimapply> wrapper = new MPJLambdaWrapper<Claimapply>();
       
        
        wrapper.selectAll(Claimapply.class)
            .select(Lostitem::getLi_categoryid,Lostitem::getLi_cover,Lostitem::getLi_imgs,Lostitem::getLi_color,Lostitem::getLi_brand,Lostitem::getLi_mark,Lostitem::getLi_lostplace,Lostitem::getLi_losttime,Lostitem::getLi_contact,Lostitem::getLi_status,Lostitem::getLi_aiextracted,Lostitem::getIazli_title)
            .leftJoin(Lostitem.class, Lostitem::getId, Claimapply::getCa_lostitemid)
            .select(Founditem::getFi_categoryid,Founditem::getFi_cover,Founditem::getFi_imgs,Founditem::getFi_color,Founditem::getFi_brand,Founditem::getFi_mark,Founditem::getFi_foundplace,Founditem::getFi_foundtime,Founditem::getFi_contact,Founditem::getFi_status,Founditem::getFi_aiextracted,Founditem::getKyufi_title)
            .leftJoin(Founditem.class, Founditem::getId, Claimapply::getCa_founditemid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Claimapply::getUserid);

        wrapper.orderByDesc(Claimapply::getId);
        if ( !id.isEmpty() ) wrapper.eq(Claimapply::getId,id);
        
        if ( !ca_lostitemid.isEmpty() ) wrapper.eq(Claimapply::getCa_lostitemid,ca_lostitemid); 
        if ( !ca_founditemid.isEmpty() ) wrapper.eq(Claimapply::getCa_founditemid,ca_founditemid); 
        if ( !ca_status.isEmpty() ) wrapper.eq(Claimapply::getCa_status,ca_status); 
        if ( !userid.isEmpty() ) wrapper.eq(Claimapply::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Claimapply::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Claimapply::getMd, md);


        wrapper.last("LIMIT 1");
        List< ClaimapplyDto> resultList = claimapplyMapper.selectJoinList( ClaimapplyDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    