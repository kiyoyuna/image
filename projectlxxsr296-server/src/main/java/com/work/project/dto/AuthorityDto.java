package com.work.project.dto;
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
public class AuthorityDto {
    private Long id;
    private Long parentId; // 父级ID
    private String perName; // 权限名称
    private String path; // 节点路径
    private String perUrl; // 页面路径
    private String perIcon; // 权限图标

    private String name;
    private String url;
    private String icon;

}
