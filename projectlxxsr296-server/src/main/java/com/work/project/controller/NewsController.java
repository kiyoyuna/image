package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.News;
import com.work.project.dto.NewsDto;
import com.work.project.mapper.NewsMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.NewsService;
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
@RequestMapping("/news")
public class NewsController {

    
    @Autowired
    NewsService newsService;
    @javax.annotation.Resource
    private NewsMapper newsMapper;
    
    @RequestMapping("/store")
    public RetJson createNews(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String ne_title = jsonObject.getString("ne_title");
        String ne_excerpt = jsonObject.getString("ne_excerpt");
        String ne_cover = jsonObject.getString("ne_cover");
        String ne_content = jsonObject.getString("ne_content");
        Integer ne_status = jsonObject.getInteger("ne_status");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        News news = new News();
        news.setNe_title(ne_title);
        news.setNe_excerpt(ne_excerpt);
        news.setNe_cover(ne_cover);
        news.setNe_content(ne_content);
        news.setNe_status(ne_status);
        news.setUserid(userid);
        news.setCd(cd);
        news.setMd(md);

        newsService.save(news);
        return new RetJson<>(0, "success", news);
    }
    
    @RequestMapping("/destroy")
    public RetJson removeNewsById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<News> wrapper = new MPJLambdaWrapper<News>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = newsService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearNews(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<News> wrapper = new MPJLambdaWrapper<News>();
       
        
            
            // 执行删除操作
            boolean isDeleted = newsService.remove(wrapper);
            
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
    public RetJson updateNewsById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String ne_title = jsonObject.getString("ne_title");
        String ne_excerpt = jsonObject.getString("ne_excerpt");
        String ne_cover = jsonObject.getString("ne_cover");
        String ne_content = jsonObject.getString("ne_content");
        Integer ne_status = jsonObject.getInteger("ne_status");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        News news = new News();
        news.setNe_title(ne_title);
        news.setNe_excerpt(ne_excerpt);
        news.setNe_cover(ne_cover);
        news.setNe_content(ne_content);
        news.setNe_status(ne_status);
        
        news.setCd(cd);
        news.setMd(md);

        UpdateWrapper<News> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = newsService.update(news,updateWrapper);
        return new RetJson<>(0, "success", news);
    }

    @RequestMapping("/index")
    public RetJson  getNews(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ne_title",defaultValue = "") String ne_title,
        @RequestParam(name = "ne_status",defaultValue = "") String ne_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<News> wrapper = new MPJLambdaWrapper<News>();
       
        wrapper.selectAll(News.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, News::getUserid);


        wrapper.orderByDesc(News::getId);

        
        if ( !ne_title.isEmpty() ) wrapper.like(News::getNe_title,ne_title);
        if ( !ne_status.isEmpty() ) wrapper.eq(News::getNe_status,ne_status); 
        if ( !userid.isEmpty() ) wrapper.eq(News::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(News::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(News::getMd, md);

        
        IPage<NewsDto> pageParam = newsMapper.selectJoinPage(
        new Page<NewsDto>(Long.parseLong(pg), Long.parseLong(limit)),
        NewsDto.class,
        wrapper);
        List<NewsDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  News getNewsById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "ne_title",defaultValue = "") String ne_title,
        @RequestParam(name = "ne_status",defaultValue = "") String ne_status,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<News> wrapper = new MPJLambdaWrapper<News>();
       
        wrapper.selectAll(News.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, News::getUserid);

        wrapper.orderByDesc(News::getId);
        if ( !id.isEmpty() ) wrapper.eq(News::getId,id);
        
        if ( !ne_title.isEmpty() ) wrapper.like(News::getNe_title,ne_title);
        if ( !ne_status.isEmpty() ) wrapper.eq(News::getNe_status,ne_status); 
        if ( !userid.isEmpty() ) wrapper.eq(News::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(News::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(News::getMd, md);


        wrapper.last("LIMIT 1");
        List< News> resultList = newsMapper.selectJoinList( News.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    