package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Carousel;
import com.work.project.dto.CarouselDto;
import com.work.project.mapper.CarouselMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.CarouselService;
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
@RequestMapping("/carousel")
public class CarouselController {

    
    @Autowired
    CarouselService carouselService;
    @javax.annotation.Resource
    private CarouselMapper carouselMapper;
    
    @RequestMapping("/store")
    public RetJson createCarousel(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String ca_title = jsonObject.getString("ca_title");
        String ca_cover = jsonObject.getString("ca_cover");
        String ca_excerpt = jsonObject.getString("ca_excerpt");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Carousel carousel = new Carousel();
        carousel.setCa_title(ca_title);
        carousel.setCa_cover(ca_cover);
        carousel.setCa_excerpt(ca_excerpt);
        carousel.setUserid(userid);
        carousel.setCd(cd);
        carousel.setMd(md);

        carouselService.save(carousel);
        return new RetJson<>(0, "success", carousel);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeCarouselById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Carousel> wrapper = new MPJLambdaWrapper<Carousel>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = carouselService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearCarousel(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Carousel> wrapper = new MPJLambdaWrapper<Carousel>();
       
        
            
            // 执行删除操作
            boolean isDeleted = carouselService.remove(wrapper);
            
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
    public RetJson updateCarouselById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String ca_title = jsonObject.getString("ca_title");
        String ca_cover = jsonObject.getString("ca_cover");
        String ca_excerpt = jsonObject.getString("ca_excerpt");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Carousel carousel = new Carousel();
        carousel.setCa_title(ca_title);
        carousel.setCa_cover(ca_cover);
        carousel.setCa_excerpt(ca_excerpt);
        
        carousel.setCd(cd);
        carousel.setMd(md);

        UpdateWrapper<Carousel> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = carouselService.update(carousel,updateWrapper);
        return new RetJson<>(0, "success", carousel);
    }

    @RequestMapping("/index")
    public RetJson  getCarousel(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ca_title",defaultValue = "") String ca_title,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Carousel> wrapper = new MPJLambdaWrapper<Carousel>();
       
        wrapper.selectAll(Carousel.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Carousel::getUserid);


        wrapper.orderByDesc(Carousel::getId);

        
        if ( !ca_title.isEmpty() ) wrapper.like(Carousel::getCa_title,ca_title);
        if ( !userid.isEmpty() ) wrapper.eq(Carousel::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Carousel::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Carousel::getMd, md);

        
        IPage<CarouselDto> pageParam = carouselMapper.selectJoinPage(
        new Page<CarouselDto>(Long.parseLong(pg), Long.parseLong(limit)),
        CarouselDto.class,
        wrapper);
        List<CarouselDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Carousel getCarouselById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ca_title",defaultValue = "") String ca_title,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Carousel> wrapper = new MPJLambdaWrapper<Carousel>();
       
        wrapper.selectAll(Carousel.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Carousel::getUserid);

        wrapper.orderByDesc(Carousel::getId);
        if ( !id.isEmpty() ) wrapper.eq(Carousel::getId,id);
        
        if ( !ca_title.isEmpty() ) wrapper.like(Carousel::getCa_title,ca_title);
        if ( !userid.isEmpty() ) wrapper.eq(Carousel::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Carousel::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Carousel::getMd, md);


        wrapper.last("LIMIT 1");
        List< Carousel> resultList = carouselMapper.selectJoinList( Carousel.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    