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

public class FounditemDto {
    
    private Integer id;
    private Integer fi_categoryid;
    private String fi_cover;
    private String fi_imgs;
    private String fi_color;
    private String fi_brand;
    private String fi_mark;
    private String fi_foundplace;
    private String fi_foundtime;
    private String fi_contact;
    private Integer fi_status;
    private Integer fi_aiextracted;
    private String kyufi_title;
    private Integer userid;
    private String cd;
    private String md;
    
    private String username;
    private String useravatar;
    
    private String xfcic_name;
}
