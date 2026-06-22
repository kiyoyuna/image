package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Itemcategory;
import com.work.project.dto.ItemcategoryDto;
import com.work.project.mapper.ItemcategoryMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.ItemcategoryService;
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
@RequestMapping("/itemcategory")
public class ItemcategoryController {

    
    @Autowired
    ItemcategoryService itemcategoryService;
    @javax.annotation.Resource
    private ItemcategoryMapper itemcategoryMapper;
    
    @RequestMapping("/store")
    public RetJson createItemcategory(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String ic_remark = jsonObject.getString("ic_remark");
        String xfcic_name = jsonObject.getString("xfcic_name");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Itemcategory itemcategory = new Itemcategory();
        itemcategory.setIc_remark(ic_remark);
        itemcategory.setXfcic_name(xfcic_name);
        itemcategory.setUserid(userid);
        itemcategory.setCd(cd);
        itemcategory.setMd(md);

        itemcategoryService.save(itemcategory);
        return new RetJson<>(0, "success", itemcategory);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeItemcategoryById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Itemcategory> wrapper = new MPJLambdaWrapper<Itemcategory>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = itemcategoryService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearItemcategory(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Itemcategory> wrapper = new MPJLambdaWrapper<Itemcategory>();
       
        
            
            // 执行删除操作
            boolean isDeleted = itemcategoryService.remove(wrapper);
            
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
    public RetJson updateItemcategoryById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String ic_remark = jsonObject.getString("ic_remark");
        String xfcic_name = jsonObject.getString("xfcic_name");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Itemcategory itemcategory = new Itemcategory();
        itemcategory.setIc_remark(ic_remark);
        itemcategory.setXfcic_name(xfcic_name);
        
        itemcategory.setCd(cd);
        itemcategory.setMd(md);

        UpdateWrapper<Itemcategory> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = itemcategoryService.update(itemcategory,updateWrapper);
        return new RetJson<>(0, "success", itemcategory);
    }

    @RequestMapping("/index")
    public RetJson  getItemcategory(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "xfcic_name",defaultValue = "") String xfcic_name,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Itemcategory> wrapper = new MPJLambdaWrapper<Itemcategory>();
       
        wrapper.selectAll(Itemcategory.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Itemcategory::getUserid);


        wrapper.orderByDesc(Itemcategory::getId);

        
        if ( !xfcic_name.isEmpty() ) wrapper.like(Itemcategory::getXfcic_name,xfcic_name);
        if ( !userid.isEmpty() ) wrapper.eq(Itemcategory::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Itemcategory::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Itemcategory::getMd, md);

        
        IPage<ItemcategoryDto> pageParam = itemcategoryMapper.selectJoinPage(
        new Page<ItemcategoryDto>(Long.parseLong(pg), Long.parseLong(limit)),
        ItemcategoryDto.class,
        wrapper);
        List<ItemcategoryDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Itemcategory getItemcategoryById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "xfcic_name",defaultValue = "") String xfcic_name,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Itemcategory> wrapper = new MPJLambdaWrapper<Itemcategory>();
       
        wrapper.selectAll(Itemcategory.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Itemcategory::getUserid);

        wrapper.orderByDesc(Itemcategory::getId);
        if ( !id.isEmpty() ) wrapper.eq(Itemcategory::getId,id);
        
        if ( !xfcic_name.isEmpty() ) wrapper.like(Itemcategory::getXfcic_name,xfcic_name);
        if ( !userid.isEmpty() ) wrapper.eq(Itemcategory::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Itemcategory::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Itemcategory::getMd, md);


        wrapper.last("LIMIT 1");
        List< Itemcategory> resultList = itemcategoryMapper.selectJoinList( Itemcategory.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    