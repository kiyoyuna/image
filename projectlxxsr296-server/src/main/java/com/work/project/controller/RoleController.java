package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.Role;
import com.work.project.bean.Role_Authority;
import com.work.project.bean.User;
import com.work.project.dto.RoleDto;
import com.work.project.dto.Role_AuthorityDto;
import com.work.project.dto.UserDto;
import com.work.project.mapper.RoleMapper;
import com.work.project.mapper.Role_AuthorityMapper;
import com.work.project.response.GetResponse;
import com.work.project.response.RetJson;
import com.work.project.service.RoleService;
import com.work.project.service.Role_AuthorityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;

//@ResponseBody /* 此注解表示该类下的所有方法返回的数据都是直接写给浏览器的，而不是跳转页面 */
//@Controller
// 快速日志打印
@Slf4j
@RestController /* == @ResponseBody 和 @Controller */
@RequestMapping("/role")
public class RoleController {

    @Autowired
    RoleService roleService;
    @Resource
    private RoleMapper roleMapper;

    @Autowired
    Role_AuthorityService role_authorityService;
    @Resource
    private Role_AuthorityMapper role_authorityMapper;


    @PostMapping("/store")
    public RetJson createRole(@RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));
        String role_name = jsonObject.getString("role_name");
        Integer status = jsonObject.getInteger("status");
        String remark = jsonObject.getString("remark");
        Role role = new Role();
        role.setRole_name(role_name);
        role.setStatus(status);
        role.setRemark(remark);

        roleService.save(role);
        return new RetJson<>(0, "success", jsonObject);
    }


    @RequestMapping("/destroy")
    public RetJson removeRoleById(@RequestParam("id") String id) {
        MPJLambdaWrapper<Role> wrapper = new MPJLambdaWrapper<>();
        wrapper.eq("id", id);
        boolean isDeleted = roleService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }


    @RequestMapping("/update")
    public RetJson updateRoleById(@RequestParam("id") Integer id, @RequestBody() JSONObject jsonParam){
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

        String role_name = jsonObject.getString("role_name");
        Integer status = jsonObject.getInteger("status");
        String remark = jsonObject.getString("remark");

        Role role = new Role();
        role.setRole_name(role_name);
        role.setStatus(status);
        role.setRemark(remark);

        UpdateWrapper<Role> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id",id);
        boolean isUpdate = roleService.update(role,updateWrapper);
        return new RetJson<>(0, "success", isUpdate);
    }


    @RequestMapping("/index")
    public RetJson  getRole(@RequestParam(name = "pg", defaultValue = "1") String pg,@RequestParam(name = "limit", defaultValue = "999") String limit ) {

        if ( limit == null ) limit = "10";
        if ( pg == null ) pg = "1";

        MPJLambdaWrapper<Role> wrapper = new MPJLambdaWrapper<Role>();
        wrapper.orderByDesc(Role::getId);

        IPage<RoleDto> pageParam = roleMapper.selectJoinPage(
                new Page<RoleDto>(Long.parseLong(pg), Long.parseLong(limit)),
                RoleDto.class,
                wrapper);
        List<RoleDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);
    }


    @RequestMapping("/show")
    public  RetJson getRoleById(@RequestParam("id") Integer id) {
        MPJLambdaWrapper<Role> wrapper = new MPJLambdaWrapper<Role>();
        wrapper.eq(Role::getId,id);
        wrapper.orderByDesc(Role::getId);
        return new RetJson<>(0, "success", roleService.getOne(wrapper));
    }

    @RequestMapping("/getrolepermission")
    public  RetJson getRolePermission(@RequestParam("roleId") Integer roleId) {

        MPJLambdaWrapper<Role_Authority> wrapper = new MPJLambdaWrapper<Role_Authority>();
        wrapper.eq(Role_Authority::getRoleId,roleId);
        wrapper.orderByDesc(Role_Authority::getId);

        IPage<Role_AuthorityDto> pageParam = role_authorityMapper.selectJoinPage(
                new Page<Role_AuthorityDto>(Long.parseLong("1"), Long.parseLong("999")),
                Role_AuthorityDto.class,
                wrapper);
        List<Role_AuthorityDto> records = pageParam.getRecords();//数据list集合
        long total = pageParam.getTotal();//获取总记录数
        long getCurrent = pageParam.getCurrent();
        // 分页查询 end
        GetResponse result = new GetResponse(getCurrent,  total,records);
        return new RetJson<>(0, "success", result);

    }

    @RequestMapping("/insertrolepermission")
    public RetJson insertRolePermission(@RequestBody() JSONObject jsonParam) {
        JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));
        Integer roleId = jsonObject.getInteger("roleId");
        Integer perId = jsonObject.getInteger("perId");
        Role_Authority role_authority = new Role_Authority();
        role_authority.setRoleId(roleId);
        role_authority.setPerId(perId);
        role_authorityService.save(role_authority);
        return new RetJson<>(0, "success", jsonObject);
    }

    @RequestMapping("/deleterolepermission")
    public RetJson deleteRolePermission(@RequestParam("roleId") String roleId) {
        MPJLambdaWrapper<Role_Authority> wrapper = new MPJLambdaWrapper<>();
        wrapper.eq("roleId", roleId);
        boolean isDeleted = role_authorityService.remove(wrapper);
        return new RetJson<>(0, "success", isDeleted);
    }

}
    
    