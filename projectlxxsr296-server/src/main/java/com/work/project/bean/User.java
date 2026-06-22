package com.work.project.bean;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.stereotype.Component;
import java.util.Date;
// lombok 的注解 用于帮我们生成类的 toString 方法
@ToString
// lombok 的注解 用于帮我们生成已有属性的getter setter 方法
@Data
// lombok 的注解 用于生成全参构造器
@AllArgsConstructor
// lombok 的注解 用于生成无参构造器
@NoArgsConstructor
// 实现bean的注入
@Component
public class User {
    // bean 里面的所有属性对应数据库里面的字段
    @TableId(value = "id",type = IdType.AUTO)
    private Integer id;
    private String user_name; // 用户名
    private String avatar; // 用户头像
    private String phone; // 手机号
    private String email; // 邮箱
    private String password; // 密码
    private Integer sex; // 性别
    private Integer role_id; // 角色ID
    private Integer status; // 状态
    private String remark; // 备注
    private Integer is_super; // 是否超级管理员
}
