package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.User;
import com.work.project.bean.Post;
import com.work.project.dto.PostDto;
import com.work.project.mapper.PostMapper;
import com.work.project.response.GetResponse;
import com.work.project.service.PostService;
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
@RequestMapping("/post")
public class PostController {

    
    @Autowired
    PostService postService;
    @javax.annotation.Resource
    private PostMapper postMapper;
    
    @RequestMapping("/store")
    public RetJson createPost(HttpServletRequest request, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        

                String po_cover = jsonObject.getString("po_cover");
        String po_content = jsonObject.getString("po_content");
        Integer po_status = jsonObject.getInteger("po_status");
        String hszpo_title = jsonObject.getString("hszpo_title");
        Integer userid = (Integer) request.getAttribute("user_id");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String cd = now.format(formatter);

    ;
        String md = jsonObject.getString("md");


        Post post = new Post();
        post.setPo_cover(po_cover);
        post.setPo_content(po_content);
        post.setPo_status(po_status);
        post.setHszpo_title(hszpo_title);
        post.setUserid(userid);
        post.setCd(cd);
        post.setMd(md);

        postService.save(post);
        return new RetJson<>(0, "success", post);
    }
    
    @RequestMapping("/destroy")
    public RetJson removePostById (HttpServletRequest request, @RequestParam("id") Integer id){
        MPJLambdaWrapper<Post> wrapper = new MPJLambdaWrapper<Post>();
       
        
        wrapper.eq("id",id);
        boolean isDeleted = postService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

    
    /**
     * 清空所有记录
     * @param request HTTP请求
     * @return 操作结果
     */
    @RequestMapping("/clear")
    public RetJson clearPost(HttpServletRequest request) {
        try {
            MPJLambdaWrapper<Post> wrapper = new MPJLambdaWrapper<Post>();
       
        
            
            // 执行删除操作
            boolean isDeleted = postService.remove(wrapper);
            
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
    public RetJson updatePostById(HttpServletRequest request, @RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

                String po_cover = jsonObject.getString("po_cover");
        String po_content = jsonObject.getString("po_content");
        Integer po_status = jsonObject.getInteger("po_status");
        String hszpo_title = jsonObject.getString("hszpo_title");
        
        String cd = jsonObject.getString("cd");
        
    LocalDateTime now = LocalDateTime.now();
    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    String md = now.format(formatter);

    ;

        Post post = new Post();
        post.setPo_cover(po_cover);
        post.setPo_content(po_content);
        post.setPo_status(po_status);
        post.setHszpo_title(hszpo_title);
        
        post.setCd(cd);
        post.setMd(md);

        UpdateWrapper<Post> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = postService.update(post,updateWrapper);
        return new RetJson<>(0, "success", post);
    }

    @RequestMapping("/index")
    public RetJson  getPost(HttpServletRequest request,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "po_status",defaultValue = "") String po_status,
        @RequestParam(name = "hszpo_title",defaultValue = "") String hszpo_title,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
        
        MPJLambdaWrapper<Post> wrapper = new MPJLambdaWrapper<Post>();
       
        wrapper.selectAll(Post.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Post::getUserid);


        wrapper.orderByDesc(Post::getId);

        
        if ( !po_status.isEmpty() ) wrapper.eq(Post::getPo_status,po_status); 
        if ( !hszpo_title.isEmpty() ) wrapper.like(Post::getHszpo_title,hszpo_title);
        if ( !userid.isEmpty() ) wrapper.eq(Post::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Post::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Post::getMd, md);

        
        IPage<PostDto> pageParam = postMapper.selectJoinPage(
        new Page<PostDto>(Long.parseLong(pg), Long.parseLong(limit)),
        PostDto.class,
        wrapper);
        List<PostDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    
    }

    
    @RequestMapping("/show")
    public  Post getPostById(HttpServletRequest request , @RequestParam(name = "id", defaultValue = "1") String id,
        @RequestParam(name = "pg", defaultValue = "1") String pg,
        @RequestParam(name = "limit", defaultValue = "10") String limit, 
    
        @RequestParam(name = "po_status",defaultValue = "") String po_status,
        @RequestParam(name = "hszpo_title",defaultValue = "") String hszpo_title,
        @RequestParam(name = "userid",defaultValue = "") String userid,
        @RequestParam(name = "cd",defaultValue = "") String cd,
        @RequestParam(name = "md",defaultValue = "") String md) {
         
        MPJLambdaWrapper<Post> wrapper = new MPJLambdaWrapper<Post>();
       
        wrapper.selectAll(Post.class)
            .select(User::getUser_name, User::getAvatar)
            .selectAs(User::getUser_name, "username")
            .selectAs(User::getAvatar, "useravatar")
            .leftJoin(User.class, User::getId, Post::getUserid);

        wrapper.orderByDesc(Post::getId);
        if ( !id.isEmpty() ) wrapper.eq(Post::getId,id);
        
        if ( !po_status.isEmpty() ) wrapper.eq(Post::getPo_status,po_status); 
        if ( !hszpo_title.isEmpty() ) wrapper.like(Post::getHszpo_title,hszpo_title);
        if ( !userid.isEmpty() ) wrapper.eq(Post::getUserid,userid);
        if ( !cd.isEmpty() ) wrapper.ge(Post::getCd, cd);

        if ( !md.isEmpty() ) wrapper.ge(Post::getMd, md);


        wrapper.last("LIMIT 1");
        List< Post> resultList = postMapper.selectJoinList( Post.class, wrapper);
        
        if (resultList != null && !resultList.isEmpty()) {
            return resultList.get(0);
        } else {
           
            return null;
        }
        
    }

    
}
    
    