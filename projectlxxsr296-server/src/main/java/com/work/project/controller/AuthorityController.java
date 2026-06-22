package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.Authority;
import com.work.project.dto.AuthorityDto;
import com.work.project.mapper.AuthorityMapper;
import com.work.project.response.GetResponse;
import com.work.project.response.RetJson;
import com.work.project.service.AuthorityService;
import com.work.project.util.WebSiteData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import com.work.project.util.TreeConverter;

//@ResponseBody /* 此注解表示该类下的所有方法返回的数据都是直接写给浏览器的，而不是跳转页面 */
//@Controller
// 快速日志打印
@Slf4j
@RestController /* == @ResponseBody 和 @Controller */
@RequestMapping("/authority")
public class AuthorityController {

    @Autowired
    AuthorityService authorityService;
    @Resource
    private AuthorityMapper authorityMapper;


    @PostMapping("/store")
    public RetJson createAuthority(@RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));
        Integer parentId = jsonObject.getInteger("parentId");
        String perName = jsonObject.getString("perName");
        String path = jsonObject.getString("path");
        String perUrl = jsonObject.getString("perUrl");
        String perIcon = jsonObject.getString("perIcon");
        
        Authority authority = new Authority();
        authority.setParentId(parentId);
        authority.setPath(path);
        authority.setPerIcon(perIcon);
        authority.setPerName(perName);
        authority.setPerUrl(perUrl);

        authorityService.save(authority);
        return new RetJson<>(0, "success", jsonObject);
    }


    @RequestMapping("/destroy")
    public RetJson removeAuthorityById(@RequestParam("id") String id) {
        MPJLambdaWrapper<Authority> wrapper = new MPJLambdaWrapper<>();
        wrapper.eq("id", id);
        boolean isDeleted = authorityService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }


    @RequestMapping("/update")
    public RetJson updateAuthorityById(@RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        Integer parentId = jsonObject.getInteger("parentId");
        String perName = jsonObject.getString("perName");
        String path = jsonObject.getString("path");
        String perUrl = jsonObject.getString("perUrl");
        String perIcon = jsonObject.getString("perIcon");

        Authority authority = new Authority();
        authority.setParentId(parentId);
        authority.setPath(path);
        authority.setPerIcon(perIcon);
        authority.setPerName(perName);
        authority.setPerUrl(perUrl);

        UpdateWrapper<Authority> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = authorityService.update(authority,updateWrapper);
        return new RetJson<>(0, "success", isUpdate);
    }


    @RequestMapping("/index")
    public RetJson  getAuthority(@RequestParam(name = "pg", defaultValue = "1") String pg,@RequestParam(name = "limit", defaultValue = "999") String limit ) {

        MPJLambdaWrapper<Authority> wrapper = new MPJLambdaWrapper<Authority>();
        wrapper.orderByDesc(Authority::getId);

        IPage<AuthorityDto> pageParam = authorityMapper.selectJoinPage(
                new Page<AuthorityDto>(Long.parseLong(pg), Long.parseLong(limit)),
                AuthorityDto.class,
                wrapper);


        List<AuthorityDto> records = pageParam.getRecords();//数据list集合

        List<AuthorityDto> filterPermissions = records.stream()
                .map(item -> {
                    item.setName(item.getPerName());
                    item.setUrl(item.getPerUrl());
                    // item.setIcon(item.getPerIcon());
                    return item;
                })
                .collect(Collectors.toList());

        List<TreeConverter.TreeNode> permissionsData = TreeConverter.convertToTree(filterPermissions);
        // 分页查询 end
        return new RetJson<>(0, "success", permissionsData.get(0).getChildren());
    }

    @RequestMapping("/show")
    public  RetJson getAuthorityById(@RequestParam("id") Integer id) {
        MPJLambdaWrapper<Authority> wrapper = new MPJLambdaWrapper<Authority>();
        wrapper.eq(Authority::getId,id);
        wrapper.orderByDesc(Authority::getId);
        return new RetJson<>(0, "success", authorityService.getOne(wrapper));
    }


}
    
    