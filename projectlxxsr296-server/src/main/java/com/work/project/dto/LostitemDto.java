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

public class LostitemDto {
    
    private Integer id;
    private Integer li_categoryid;
    private String li_cover;
    private String li_imgs;
    private String li_color;
    private String li_brand;
    private String li_mark;
    private String li_lostplace;
    private String li_losttime;
    private String li_contact;
    private Integer li_status;
    private Integer li_aiextracted;
    private String iazli_title;
    private Integer userid;
    private String cd;
    private String md;
    
    private String username;
    private String useravatar;
    
    private String xfcic_name;
}
