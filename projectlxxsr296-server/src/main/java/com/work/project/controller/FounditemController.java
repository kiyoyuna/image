package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Itemcategory;
import com.work.project.bean.User;
import com.work.project.bean.Founditem;
import com.work.project.dto.FounditemDto;
import com.work.project.mapper.FounditemMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.FounditemService;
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
@RequestMapping("/founditem")
public class FounditemController {

    
    @Autowired
    FounditemService founditemService;
    @javax.annotation.Resource
    private FounditemMapper founditemMapper;
    
    @RequestMapping("/store")
    public RetJson createFounditem(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer fi_categoryid = jsonObject.getInteger("fi_categoryid");
        String fi_cover = jsonObject.getString("fi_cover");
        String fi_imgs = jsonObject.getString("fi_imgs");
        String fi_color = jsonObject.getString("fi_color");
        String fi_brand = jsonObject.getString("fi_brand");
        String fi_mark = jsonObject.getString("fi_mark");
        String fi_foundplace = jsonObject.getString("fi_foundplace");
        String fi_foundtime = jsonObject.getString("fi_foundtime");
        String fi_contact = jsonObject.getString("fi_contact");
        Integer fi_status = jsonObject.getInteger("fi_status");
        Integer fi_aiextracted = jsonObject.getInteger("fi_aiextracted");
        String kyufi_title = jsonObject.getString("kyufi_title");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Founditem founditem = new Founditem();
        founditem.setFi_categoryid(fi_categoryid);
        founditem.setFi_cover(fi_cover);
        founditem.setFi_imgs(fi_imgs);
        founditem.setFi_color(fi_color);
        founditem.setFi_brand(fi_brand);
        founditem.setFi_mark(fi_mark);
        founditem.setFi_foundplace(fi_foundplace);
        founditem.setFi_foundtime(fi_foundtime);
        founditem.setFi_contact(fi_contact);
        founditem.setFi_status(fi_status);
        founditem.setFi_aiextracted(fi_aiextracted);
        founditem.setKyufi_title(kyufi_title);
        founditem.setUserid(userid);
        founditem.setCd(cd);
        founditem.setMd(md);

        founditemService.save(founditem);
        return new RetJson<>(0, "success", founditem);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeFounditemById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Founditem> wrapper = new MPJLambdaWrapper<Founditem>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = founditemService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearFounditem(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Founditem> wrapper = new MPJLambdaWrapper<Founditem>();
       
        
            
            // 执行删除操作
            boolean isDeleted = founditemService.remove(wrapper);
            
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
    public RetJson updateFounditemById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer fi_categoryid = jsonObject.getInteger("fi_categoryid");
        String fi_cover = jsonObject.getString("fi_cover");
        String fi_imgs = jsonObject.getString("fi_imgs");
        String fi_color = jsonObject.getString("fi_color");
        String fi_brand = jsonObject.getString("fi_brand");
        String fi_mark = jsonObject.getString("fi_mark");
        String fi_foundplace = jsonObject.getString("fi_foundplace");
        String fi_foundtime = jsonObject.getString("fi_foundtime");
        String fi_contact = jsonObject.getString("fi_contact");
        Integer fi_status = jsonObject.getInteger("fi_status");
        Integer fi_aiextracted = jsonObject.getInteger("fi_aiextracted");
        String kyufi_title = jsonObject.getString("kyufi_title");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Founditem founditem = new Founditem();
        founditem.setFi_categoryid(fi_categoryid);
        founditem.setFi_cover(fi_cover);
        founditem.setFi_imgs(fi_imgs);
        founditem.setFi_color(fi_color);
        founditem.setFi_brand(fi_brand);
        founditem.setFi_mark(fi_mark);
        founditem.setFi_foundplace(fi_foundplace);
        founditem.setFi_foundtime(fi_foundtime);
        founditem.setFi_contact(fi_contact);
        founditem.setFi_status(fi_status);
        founditem.setFi_aiextracted(fi_aiextracted);
        founditem.setKyufi_title(kyufi_title);
        
        founditem.setCd(cd);
        founditem.setMd(md);

        UpdateWrapper<Founditem> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = founditemService.update(founditem,updateWrapper);
        return new RetJson<>(0, "success", founditem);
    }

    @RequestMapping("/index")
    public RetJson  getFounditem(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "fi_categoryid",defaultValue = "") String fi_categoryid,
        @RequestParam(name = "fi_color",defaultValue = "") String fi_color,
        @RequestParam(name = "fi_brand",defaultValue = "") String fi_brand,
        @RequestParam(name = "fi_foundplace",defaultValue = "") String fi_foundplace,
        @RequestParam(name = "fi_foundtime",defaultValue = "") String fi_foundtime,
        @RequestParam(name = "fi_contact",defaultValue = "") String fi_contact,
        @RequestParam(name = "fi_status",defaultValue = "") String fi_status,
        @RequestParam(name = "fi_aiextracted",defaultValue = "") String fi_aiextracted,
        @RequestParam(name = "kyufi_title",defaultValue = "") String kyufi_title,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Founditem> wrapper = new MPJLambdaWrapper<Founditem>();
       
        
        wrapper.selectAll(Founditem.class)
            .select(Itemcategory::getXfcic_name)
            .leftJoin(Itemcategory.class, Itemcategory::getId, Founditem::getFi_categoryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Founditem::getUserid);


        wrapper.orderByDesc(Founditem::getId);

        
        if ( !fi_categoryid.isEmpty() ) wrapper.eq(Founditem::getFi_categoryid,fi_categoryid); 
        if ( !fi_color.isEmpty() ) wrapper.like(Founditem::getFi_color,fi_color);
        if ( !fi_brand.isEmpty() ) wrapper.like(Founditem::getFi_brand,fi_brand);
        if ( !fi_foundplace.isEmpty() ) wrapper.like(Founditem::getFi_foundplace,fi_foundplace);
        if ( !fi_foundtime.isEmpty() ) wrapper.like(Founditem::getFi_foundtime,fi_foundtime);
        if ( !fi_contact.isEmpty() ) wrapper.like(Founditem::getFi_contact,fi_contact);
        if ( !fi_status.isEmpty() ) wrapper.eq(Founditem::getFi_status,fi_status); 
        if ( !fi_aiextracted.isEmpty() ) wrapper.eq(Founditem::getFi_aiextracted,fi_aiextracted); 
        if ( !kyufi_title.isEmpty() ) wrapper.like(Founditem::getKyufi_title,kyufi_title);
        if ( !userid.isEmpty() ) wrapper.eq(Founditem::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Founditem::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Founditem::getMd, md);

        
        IPage<FounditemDto> pageParam = founditemMapper.selectJoinPage(
        new Page<FounditemDto>(Long.parseLong(pg), Long.parseLong(limit)),
        FounditemDto.class,
        wrapper);
        List<FounditemDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  FounditemDto getFounditemById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "fi_categoryid",defaultValue = "") String fi_categoryid,
        @RequestParam(name = "fi_color",defaultValue = "") String fi_color,
        @RequestParam(name = "fi_brand",defaultValue = "") String fi_brand,
        @RequestParam(name = "fi_foundplace",defaultValue = "") String fi_foundplace,
        @RequestParam(name = "fi_foundtime",defaultValue = "") String fi_foundtime,
        @RequestParam(name = "fi_contact",defaultValue = "") String fi_contact,
        @RequestParam(name = "fi_status",defaultValue = "") String fi_status,
        @RequestParam(name = "fi_aiextracted",defaultValue = "") String fi_aiextracted,
        @RequestParam(name = "kyufi_title",defaultValue = "") String kyufi_title,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Founditem> wrapper = new MPJLambdaWrapper<Founditem>();
       
        
        wrapper.selectAll(Founditem.class)
            .select(Itemcategory::getXfcic_name)
            .leftJoin(Itemcategory.class, Itemcategory::getId, Founditem::getFi_categoryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Founditem::getUserid);

        wrapper.orderByDesc(Founditem::getId);
        if ( !id.isEmpty() ) wrapper.eq(Founditem::getId,id);
        
        if ( !fi_categoryid.isEmpty() ) wrapper.eq(Founditem::getFi_categoryid,fi_categoryid); 
        if ( !fi_color.isEmpty() ) wrapper.like(Founditem::getFi_color,fi_color);
        if ( !fi_brand.isEmpty() ) wrapper.like(Founditem::getFi_brand,fi_brand);
        if ( !fi_foundplace.isEmpty() ) wrapper.like(Founditem::getFi_foundplace,fi_foundplace);
        if ( !fi_foundtime.isEmpty() ) wrapper.like(Founditem::getFi_foundtime,fi_foundtime);
        if ( !fi_contact.isEmpty() ) wrapper.like(Founditem::getFi_contact,fi_contact);
        if ( !fi_status.isEmpty() ) wrapper.eq(Founditem::getFi_status,fi_status); 
        if ( !fi_aiextracted.isEmpty() ) wrapper.eq(Founditem::getFi_aiextracted,fi_aiextracted); 
        if ( !kyufi_title.isEmpty() ) wrapper.like(Founditem::getKyufi_title,kyufi_title);
        if ( !userid.isEmpty() ) wrapper.eq(Founditem::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Founditem::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Founditem::getMd, md);


        wrapper.last("LIMIT 1");
        List< FounditemDto> resultList = founditemMapper.selectJoinList( FounditemDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    