package com.work.project;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import java.awt.Desktop;
import java.net.URI;
import java.util.Arrays;
import java.util.List;

@SpringBootApplication
@MapperScan("com.work.project.mapper")
public class MainApp {

  public static void main(String[] args) {
    SpringApplication.run(MainApp.class, args);
  }

  @Bean
  public CommandLineRunner browserOpener(BrowserConfig browserConfig) {
    return args -> {
      Thread.sleep(browserConfig.getDelay());
      BrowserUtil.openMultipleBrowsers(browserConfig.getUrls());
    };
  }
}

/**
 * 浏览器配置类
 */
@Configuration
class BrowserConfig {

  @Value("${browser.open.delay:1500}")
  private int delay;

  /**
   * 获取要打开的URL列表
   * 可以从配置文件中读取，或者使用默认值
   */
  public List<String> getUrls() {
  
    return Arrays.asList(
      "http://localhost:3302"
    );
  }

  public int getDelay() {
    return delay;
  }
}

/**
 * 浏览器工具类
 */
class BrowserUtil {

  /**
   * 打开多个浏览器窗口
   */
  public static void openMultipleBrowsers(List<String> urls) {
    if (urls == null || urls.isEmpty()) {
      System.out.println("没有配置要打开的URL");
      return;
    }

    System.out.println("正在打开 " + urls.size() + " 个浏览器窗口...");

    for (int i = 0; i < urls.size(); i++) {
      String url = urls.get(i);
      try {
        System.out.println((i + 1) + "/" + urls.size() + " 打开: " + url);
        openSingleBrowser(url);

        // 延迟避免同时打开太多窗口
        if (i < urls.size() - 1) {
          Thread.sleep(800);
        }
      } catch (Exception e) {
        System.err.println("无法打开URL: " + url + " - " + e.getMessage());
      }
    }

    System.out.println("所有URL打开操作完成");
  }

  /**
   * 打开单个浏览器窗口
   */
  public static void openSingleBrowser(String url) {
    try {
      if (Desktop.isDesktopSupported()) {
        Desktop desktop = Desktop.getDesktop();
        if (desktop.isSupported(Desktop.Action.BROWSE)) {
          desktop.browse(new URI(url));
          return;
        }
      }
      openByCommand(url);
    } catch (Exception e) {
      System.err.println("打开浏览器失败: " + url);
    }
  }

  /**
   * 命令行方式打开浏览器
   */
  private static void openByCommand(String url) {
    try {
      String os = System.getProperty("os.name").toLowerCase();
      Runtime runtime = Runtime.getRuntime();

      if (os.contains("win")) {
        runtime.exec(new String[]{"cmd", "/c", "start", "", url});
      } else if (os.contains("mac")) {
        runtime.exec(new String[]{"open", url});
      } else {
        runtime.exec(new String[]{"xdg-open", url});
      }
    } catch (Exception e) {
      System.err.println("命令行打开失败: " + e.getMessage());
    }
  }
}
