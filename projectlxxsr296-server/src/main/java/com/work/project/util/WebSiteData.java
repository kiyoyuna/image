package com.work.project.util;

import com.work.project.bean.User;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

public class WebSiteData {
    @JsonProperty("menu")
    private List<TreeConverter.TreeNode> menu;

    @JsonProperty("currentUser")
    private User currentUser;

    @JsonProperty("siteConfig")
    private SiteConfig siteConfig;

    public WebSiteData() {
        // 无参构造函数
    }

    public void setMenu(List<TreeConverter.TreeNode> menu) {
        this.menu = menu;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    // 添加构造方法、getter和setter等根据需要的其他方法

    public static class CurrentUser {
        // CurrentUser 类的属性，根据实际情况添加
    }

    public static class SiteConfig {
        // SiteConfig 类的属性，根据实际情况添加
    }
}
