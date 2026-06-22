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

public class PrivatemessageDto {
    
    private Integer id;
    private Integer pm_receiverid;
    private Integer pm_itemid;
    private Integer pm_itemtype;
    private String pm_content;
    private String pm_imgs;
    private Integer pm_readstatus;
    private Integer userid;
    private String cd;
    private String md;
    
    private String username;
    private String useravatar;
    
}
