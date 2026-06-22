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

public class ClaimapplyDto {
    
    private Integer id;
    private Integer ca_lostitemid;
    private Integer ca_founditemid;
    private String ca_evidence;
    private Integer ca_status;
    private String ca_feedback;
    private String dihca_reason;
    private Integer userid;
    private String cd;
    private String md;
    
    private String username;
    private String useravatar;
    
    private String li_categoryid;
    private String li_cover;
    private String li_imgs;
    private String li_color;
    private String li_brand;
    private String li_mark;
    private String li_lostplace;
    private String li_losttime;
    private String li_contact;
    private String li_status;
    private String li_aiextracted;
    private String iazli_title;
    private String fi_categoryid;
    private String fi_cover;
    private String fi_imgs;
    private String fi_color;
    private String fi_brand;
    private String fi_mark;
    private String fi_foundplace;
    private String fi_foundtime;
    private String fi_contact;
    private String fi_status;
    private String fi_aiextracted;
    private String kyufi_title;
}
