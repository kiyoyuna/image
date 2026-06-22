package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.work.project.bean.Itemcategory;
import com.work.project.bean.User;
import com.work.project.bean.Lostitem;
import com.work.project.dto.LostitemDto;
import com.work.project.mapper.LostitemMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.LostitemService;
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
@RequestMapping("/lostitem")
public class LostitemController {

    
    @Autowired
    LostitemService lostitemService;
    @javax.annotation.Resource
    private LostitemMapper lostitemMapper;
    
    @RequestMapping("/store")
    public RetJson createLostitem(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                Integer li_categoryid = jsonObject.getInteger("li_categoryid");
        String li_cover = jsonObject.getString("li_cover");
        String li_imgs = jsonObject.getString("li_imgs");
        String li_color = jsonObject.getString("li_color");
        String li_brand = jsonObject.getString("li_brand");
        String li_mark = jsonObject.getString("li_mark");
        String li_lostplace = jsonObject.getString("li_lostplace");
        String li_losttime = jsonObject.getString("li_losttime");
        String li_contact = jsonObject.getString("li_contact");
        Integer li_status = jsonObject.getInteger("li_status");
        Integer li_aiextracted = jsonObject.getInteger("li_aiextracted");
        String iazli_title = jsonObject.getString("iazli_title");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Lostitem lostitem = new Lostitem();
        lostitem.setLi_categoryid(li_categoryid);
        lostitem.setLi_cover(li_cover);
        lostitem.setLi_imgs(li_imgs);
        lostitem.setLi_color(li_color);
        lostitem.setLi_brand(li_brand);
        lostitem.setLi_mark(li_mark);
        lostitem.setLi_lostplace(li_lostplace);
        lostitem.setLi_losttime(li_losttime);
        lostitem.setLi_contact(li_contact);
        lostitem.setLi_status(li_status);
        lostitem.setLi_aiextracted(li_aiextracted);
        lostitem.setIazli_title(iazli_title);
        lostitem.setUserid(userid);
        lostitem.setCd(cd);
        lostitem.setMd(md);

        lostitemService.save(lostitem);
        return new RetJson<>(0, "success", lostitem);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeLostitemById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Lostitem> wrapper = new MPJLambdaWrapper<Lostitem>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = lostitemService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearLostitem(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Lostitem> wrapper = new MPJLambdaWrapper<Lostitem>();
       
        
            
            // 执行删除操作
            boolean isDeleted = lostitemService.remove(wrapper);
            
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
    public RetJson updateLostitemById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                Integer li_categoryid = jsonObject.getInteger("li_categoryid");
        String li_cover = jsonObject.getString("li_cover");
        String li_imgs = jsonObject.getString("li_imgs");
        String li_color = jsonObject.getString("li_color");
        String li_brand = jsonObject.getString("li_brand");
        String li_mark = jsonObject.getString("li_mark");
        String li_lostplace = jsonObject.getString("li_lostplace");
        String li_losttime = jsonObject.getString("li_losttime");
        String li_contact = jsonObject.getString("li_contact");
        Integer li_status = jsonObject.getInteger("li_status");
        Integer li_aiextracted = jsonObject.getInteger("li_aiextracted");
        String iazli_title = jsonObject.getString("iazli_title");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Lostitem lostitem = new Lostitem();
        lostitem.setLi_categoryid(li_categoryid);
        lostitem.setLi_cover(li_cover);
        lostitem.setLi_imgs(li_imgs);
        lostitem.setLi_color(li_color);
        lostitem.setLi_brand(li_brand);
        lostitem.setLi_mark(li_mark);
        lostitem.setLi_lostplace(li_lostplace);
        lostitem.setLi_losttime(li_losttime);
        lostitem.setLi_contact(li_contact);
        lostitem.setLi_status(li_status);
        lostitem.setLi_aiextracted(li_aiextracted);
        lostitem.setIazli_title(iazli_title);
        
        lostitem.setCd(cd);
        lostitem.setMd(md);

        UpdateWrapper<Lostitem> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = lostitemService.update(lostitem,updateWrapper);
        return new RetJson<>(0, "success", lostitem);
    }

    @RequestMapping("/index")
    public RetJson  getLostitem(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "li_categoryid",defaultValue = "") String li_categoryid,
        @RequestParam(name = "li_color",defaultValue = "") String li_color,
        @RequestParam(name = "li_brand",defaultValue = "") String li_brand,
        @RequestParam(name = "li_lostplace",defaultValue = "") String li_lostplace,
        @RequestParam(name = "li_losttime",defaultValue = "") String li_losttime,
        @RequestParam(name = "li_contact",defaultValue = "") String li_contact,
        @RequestParam(name = "li_status",defaultValue = "") String li_status,
        @RequestParam(name = "li_aiextracted",defaultValue = "") String li_aiextracted,
        @RequestParam(name = "iazli_title",defaultValue = "") String iazli_title,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Lostitem> wrapper = new MPJLambdaWrapper<Lostitem>();
       
        
        wrapper.selectAll(Lostitem.class)
            .select(Itemcategory::getXfcic_name)
            .leftJoin(Itemcategory.class, Itemcategory::getId, Lostitem::getLi_categoryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Lostitem::getUserid);


        wrapper.orderByDesc(Lostitem::getId);

        
        if ( !li_categoryid.isEmpty() ) wrapper.eq(Lostitem::getLi_categoryid,li_categoryid); 
        if ( !li_color.isEmpty() ) wrapper.like(Lostitem::getLi_color,li_color);
        if ( !li_brand.isEmpty() ) wrapper.like(Lostitem::getLi_brand,li_brand);
        if ( !li_lostplace.isEmpty() ) wrapper.like(Lostitem::getLi_lostplace,li_lostplace);
        if ( !li_losttime.isEmpty() ) wrapper.like(Lostitem::getLi_losttime,li_losttime);
        if ( !li_contact.isEmpty() ) wrapper.like(Lostitem::getLi_contact,li_contact);
        if ( !li_status.isEmpty() ) wrapper.eq(Lostitem::getLi_status,li_status); 
        if ( !li_aiextracted.isEmpty() ) wrapper.eq(Lostitem::getLi_aiextracted,li_aiextracted); 
        if ( !iazli_title.isEmpty() ) wrapper.like(Lostitem::getIazli_title,iazli_title);
        if ( !userid.isEmpty() ) wrapper.eq(Lostitem::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Lostitem::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Lostitem::getMd, md);

        
        IPage<LostitemDto> pageParam = lostitemMapper.selectJoinPage(
        new Page<LostitemDto>(Long.parseLong(pg), Long.parseLong(limit)),
        LostitemDto.class,
        wrapper);
        List<LostitemDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  LostitemDto getLostitemById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "li_categoryid",defaultValue = "") String li_categoryid,
        @RequestParam(name = "li_color",defaultValue = "") String li_color,
        @RequestParam(name = "li_brand",defaultValue = "") String li_brand,
        @RequestParam(name = "li_lostplace",defaultValue = "") String li_lostplace,
        @RequestParam(name = "li_losttime",defaultValue = "") String li_losttime,
        @RequestParam(name = "li_contact",defaultValue = "") String li_contact,
        @RequestParam(name = "li_status",defaultValue = "") String li_status,
        @RequestParam(name = "li_aiextracted",defaultValue = "") String li_aiextracted,
        @RequestParam(name = "iazli_title",defaultValue = "") String iazli_title,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Lostitem> wrapper = new MPJLambdaWrapper<Lostitem>();
       
        
        wrapper.selectAll(Lostitem.class)
            .select(Itemcategory::getXfcic_name)
            .leftJoin(Itemcategory.class, Itemcategory::getId, Lostitem::getLi_categoryid)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Lostitem::getUserid);

        wrapper.orderByDesc(Lostitem::getId);
        if ( !id.isEmpty() ) wrapper.eq(Lostitem::getId,id);
        
        if ( !li_categoryid.isEmpty() ) wrapper.eq(Lostitem::getLi_categoryid,li_categoryid); 
        if ( !li_color.isEmpty() ) wrapper.like(Lostitem::getLi_color,li_color);
        if ( !li_brand.isEmpty() ) wrapper.like(Lostitem::getLi_brand,li_brand);
        if ( !li_lostplace.isEmpty() ) wrapper.like(Lostitem::getLi_lostplace,li_lostplace);
        if ( !li_losttime.isEmpty() ) wrapper.like(Lostitem::getLi_losttime,li_losttime);
        if ( !li_contact.isEmpty() ) wrapper.like(Lostitem::getLi_contact,li_contact);
        if ( !li_status.isEmpty() ) wrapper.eq(Lostitem::getLi_status,li_status); 
        if ( !li_aiextracted.isEmpty() ) wrapper.eq(Lostitem::getLi_aiextracted,li_aiextracted); 
        if ( !iazli_title.isEmpty() ) wrapper.like(Lostitem::getIazli_title,iazli_title);
        if ( !userid.isEmpty() ) wrapper.eq(Lostitem::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Lostitem::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Lostitem::getMd, md);


        wrapper.last("LIMIT 1");
        List< LostitemDto> resultList = lostitemMapper.selectJoinList( LostitemDto.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    