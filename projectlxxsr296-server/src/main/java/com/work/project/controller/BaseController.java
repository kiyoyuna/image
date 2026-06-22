package com.work.project.controller;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import com.work.project.bean.Authority;
import com.work.project.bean.Role_Authority;
import com.work.project.bean.User;
import com.work.project.bean.Backup;
import com.work.project.dto.AuthorityDto;
import com.work.project.dto.Role_AuthorityDto;
import com.work.project.mapper.AuthorityMapper;
import com.work.project.mapper.Role_AuthorityMapper;
import com.work.project.mapper.BackupMapper;
import com.work.project.mapper.UserMapper;
import com.work.project.response.GetResponse;
import com.work.project.response.RetJson;
import com.work.project.service.AuthorityService;
import com.work.project.service.Role_AuthorityService;
import com.work.project.service.BackupService;
import com.work.project.util.AlipayUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import com.work.project.util.TreeConverter;
import com.work.project.util.WebSiteData;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.time.LocalDateTime;
import java.sql.ResultSet;
import java.sql.Statement;

//@ResponseBody /* 此注解表示该类下的所有方法返回的数据都是直接写给浏览器的，而不是跳转页面 */
//@Controller
// 快速日志打印
@Slf4j
@RestController /* == @ResponseBody 和 @Controller */
@RequestMapping("/basic")
public class BaseController {

  @Autowired
  AuthorityService authorityService;
  @Resource
  private AuthorityMapper authorityMapper;

  @Autowired
  Role_AuthorityService role_authorityService;
  @Resource
  private Role_AuthorityMapper role_authorityMapper;

  @Autowired
  BackupService backupService;
  @Resource
  private BackupMapper backupMapper;

  @Resource
  private UserMapper userMapper;

  @Autowired
  private org.apache.ibatis.session.SqlSessionFactory sqlSessionFactory;

 // 数据库备份
@RequestMapping("/backup")
public RetJson backupDatabase(HttpServletRequest request) {
    java.sql.Connection connection = null;
    try {
        // 获取数据库连接
        javax.sql.DataSource dataSource = sqlSessionFactory.getConfiguration().getEnvironment().getDataSource();
        connection = dataSource.getConnection();

        // 动态获取数据库中的所有表名，排除系统表
        List<String> tableNames = getDatabaseTables(connection);
        StringBuilder sqlBuilder = new StringBuilder();

        int totalTables = 0;
        int totalRecords = 0;

        for (String tableName : tableNames) {
            try {
                // 获取表数据
                List<Map<String, Object>> tableData = getTableData(connection, tableName);

                if (!tableData.isEmpty()) {
                    // 只生成INSERT语句，不生成DELETE语句
                    for (Map<String, Object> row : tableData) {
                        String columns = row.keySet().stream()
                            .map(key -> "`" + key + "`")
                            .collect(Collectors.joining(", "));

                        String values = row.values().stream()
                            .map(value -> formatValueForSQL(value))
                            .collect(Collectors.joining(", "));

                        String insertSQL = String.format("INSERT INTO `%s` (%s) VALUES (%s);",
                            tableName, columns, values);
                        sqlBuilder.append(insertSQL).append("\n");
                        totalRecords++;
                    }
                    totalTables++;
                }
            } catch (Exception e) {
                System.err.println("备份表 " + tableName + " 失败: " + e.getMessage());
            }
        }

        String sqlContent = sqlBuilder.toString();

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String cd = now.format(formatter);

        // 创建备份记录
        Backup backup = new Backup();
        backup.setCd(cd);
        backup.setBackdata(sqlContent);

        boolean isSaved = backupService.save(backup);

        if (isSaved) {
            return new RetJson<>(0, String.format("数据库备份成功，共备份 %d 个表的 %d 条记录",
                totalTables, totalRecords), backup.getId());
        } else {
            return new RetJson<>(1, "备份保存失败", null);
        }

    } catch (Exception e) {
        e.printStackTrace();
        return new RetJson<>(1, "备份失败: " + e.getMessage(), null);
    } finally {
        if (connection != null) {
            try {
                connection.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

// 数据库恢复
@RequestMapping("/restore")
public RetJson restoreDatabase(HttpServletRequest request, @RequestParam("id") Integer backupId) {
  java.sql.Connection connection = null;
  java.sql.Statement statement = null;
  try {
    // 获取备份数据
    Backup backup = backupService.getById(backupId);
    if (backup == null) {
      return new RetJson<>(1, "备份记录不存在", null);
    }

    // 获取数据库连接
    javax.sql.DataSource dataSource = sqlSessionFactory.getConfiguration().getEnvironment().getDataSource();
    connection = dataSource.getConnection();
    statement = connection.createStatement();

    String sqlContent = backup.getBackdata();
    String[] sqlStatements = sqlContent.split("\n");

    int successCount = 0;
    int totalCount = 0;

    // 需要排除的表
    Set<String> excludedTables = new HashSet<>();
    excludedTables.add("backup");
    excludedTables.add("syslog");

    System.out.println("=== 开始数据库恢复 ===");
    System.out.println("备份ID: " + backupId);
    System.out.println("备份时间: " + backup.getCd());
    System.out.println("排除的表: " + excludedTables);

    // 先获取所有需要恢复的表名（排除指定表）
    Set<String> tablesToRestore = new HashSet<>();
    Set<String> skippedTables = new HashSet<>();
    Map<String, Integer> tableRecordCounts = new HashMap<>();

    for (String sql : sqlStatements) {
      String trimmedSql = sql.trim().toLowerCase();
      if (trimmedSql.startsWith("insert into `")) {
        // 提取表名
        String tableName = trimmedSql.substring("insert into `".length(), trimmedSql.indexOf("`", "insert into `".length()));

        // 检查是否在排除列表中
        if (!excludedTables.contains(tableName)) {
          tablesToRestore.add(tableName);
          tableRecordCounts.put(tableName, tableRecordCounts.getOrDefault(tableName, 0) + 1);
        } else {
          skippedTables.add(tableName);
        }
      }
    }

    System.out.println("=== 将要恢复的表 ===");
    for (String table : tablesToRestore) {
      System.out.println("表名: " + table + ", 记录数: " + tableRecordCounts.get(table));
    }

    if (!skippedTables.isEmpty()) {
      System.out.println("=== 跳过的表 ===");
      for (String table : skippedTables) {
        System.out.println("表名: " + table);
      }
    }

    // 先清空所有需要恢复的表（排除指定表）
    System.out.println("=== 开始清空表数据 ===");
    for (String tableName : tablesToRestore) {
      try {
        String deleteSQL = "DELETE FROM `" + tableName + "`";
        statement.execute(deleteSQL);
        System.out.println("✓ 清空表: " + tableName);
      } catch (Exception e) {
        System.err.println("✗ 清空表失败: " + tableName + ", 错误: " + e.getMessage());
      }
    }

    // 再执行INSERT语句（排除指定表）
    System.out.println("=== 开始插入数据 ===");
    Map<String, Integer> tableSuccessCounts = new HashMap<>();

    for (String sql : sqlStatements) {
      sql = sql.trim();
      if (sql.isEmpty()) {
        continue;
      }

      // 检查是否为需要排除的表的INSERT语句
      String lowerSql = sql.toLowerCase();
      if (lowerSql.startsWith("insert into `")) {
        String tableName = lowerSql.substring("insert into `".length(), lowerSql.indexOf("`", "insert into `".length()));
        if (excludedTables.contains(tableName)) {
          System.out.println("✗ 跳过备份表: " + tableName);
          continue; // 跳过备份表和相关日志表的恢复
        }
      }

      try {
        statement.execute(sql);
        successCount++;

        // 统计每个表的成功插入数
        if (lowerSql.startsWith("insert into `")) {
          String tableName = lowerSql.substring("insert into `".length(), lowerSql.indexOf("`", "insert into `".length()));
          tableSuccessCounts.put(tableName, tableSuccessCounts.getOrDefault(tableName, 0) + 1);
        }

      } catch (Exception e) {
        System.err.println("✗ 执行SQL失败: " + sql);
        System.err.println("   错误信息: " + e.getMessage());
      }
      totalCount++;
    }

    System.out.println("=== 恢复结果统计 ===");
    for (String table : tablesToRestore) {
      int expected = tableRecordCounts.getOrDefault(table, 0);
      int actual = tableSuccessCounts.getOrDefault(table, 0);
      String status = expected == actual ? "✓" : "✗";
      System.out.println(status + " 表名: " + table + ", 预期: " + expected + " 条, 实际: " + actual + " 条");
    }

    System.out.println("=== 数据库恢复完成 ===");
    System.out.println("总SQL语句: " + totalCount + " 条");
    System.out.println("成功执行: " + successCount + " 条");
    System.out.println("成功率: " + (totalCount > 0 ? String.format("%.2f", (successCount * 100.0 / totalCount)) : 0) + "%");

    return new RetJson<>(0, "数据库恢复完成，成功执行 " + successCount + "/" + totalCount + " 条SQL语句", null);

  } catch (Exception e) {
    e.printStackTrace();
    return new RetJson<>(1, "恢复失败: " + e.getMessage(), null);
  } finally {
    if (statement != null) {
      try {
        statement.close();
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
    if (connection != null) {
      try {
        connection.close();
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }
}
  // 动态获取数据库中的所有表名
  private List<String> getDatabaseTables(java.sql.Connection connection) {
    List<String> tableNames = new ArrayList<>();
    try {
      java.sql.DatabaseMetaData metaData = connection.getMetaData();
      String catalog = connection.getCatalog(); // 当前数据库名
      String schema = connection.getSchema();   // 当前schema

      try (java.sql.ResultSet tables = metaData.getTables(catalog, schema, null, new String[]{"TABLE"})) {
        while (tables.next()) {
          String tableName = tables.getString("TABLE_NAME");
          // 排除系统表（根据实际情况调整）
          if (!tableName.toLowerCase().contains("schema") &&
            !tableName.toLowerCase().contains("qrtz") && // 排除quartz表
            !tableName.toLowerCase().contains("act_")&&
          !tableName.equalsIgnoreCase("backup") &&
            !tableName.equalsIgnoreCase("syslog")
          ) { // 排除activiti表
            tableNames.add(tableName);
          }
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
      // 如果元数据获取失败，回退到手动指定
      tableNames.addAll(Arrays.asList(
        "user", "authority", "role_authority", "role",
        "syslog", "sysconfig", "backup"
        // 添加你的其他业务表...
      ));
    }
    return tableNames;
  }

  // 获取表数据
  private List<Map<String, Object>> getTableData(java.sql.Connection connection, String tableName) {
    List<Map<String, Object>> result = new ArrayList<>();
    java.sql.Statement statement = null;
    java.sql.ResultSet resultSet = null;

    try {
      statement = connection.createStatement();
      String sql = "SELECT * FROM `" + tableName + "`";
      resultSet = statement.executeQuery(sql);

      java.sql.ResultSetMetaData metaData = resultSet.getMetaData();
      int columnCount = metaData.getColumnCount();

      while (resultSet.next()) {
        Map<String, Object> row = new HashMap<>();
        for (int i = 1; i <= columnCount; i++) {
          String columnName = metaData.getColumnName(i);
          Object value = resultSet.getObject(i);
          row.put(columnName, value);
        }
        result.add(row);
      }
    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      if (resultSet != null) {
        try {
          resultSet.close();
        } catch (Exception e) {
          e.printStackTrace();
        }
      }
      if (statement != null) {
        try {
          statement.close();
        } catch (Exception e) {
          e.printStackTrace();
        }
      }
    }
    return result;
  }
  // 获取备份列表
  @RequestMapping("/backuplist")
  public RetJson getBackupList(HttpServletRequest request,
                               @RequestParam(name = "pg", defaultValue = "1") String pg,
                               @RequestParam(name = "limit", defaultValue = "10") String limit) {

    QueryWrapper<Backup> wrapper = new QueryWrapper<>();
    wrapper.orderByDesc("cd");

    IPage<Backup> pageParam = backupService.page(
      new Page<>(Long.parseLong(pg), Long.parseLong(limit)),
      wrapper
    );

    List<Backup> records = pageParam.getRecords();
    long total = pageParam.getTotal();
    long getCurrent = pageParam.getCurrent();

    GetResponse result = new GetResponse(getCurrent, total, records);
    return new RetJson<>(0, "success", result);
  }



  // 格式化SQL值

private String formatValueForSQL(Object value) {
    if (value == null) {
        return "NULL";
    } else if (value instanceof String) {
        String strValue = value.toString();
        // 只转义单引号，不添加外层单引号
        return "'" + strValue.replace("'", "''") + "'";
    } else if (value instanceof java.util.Date) {
        return "'" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(value) + "'";
    } else if (value instanceof java.sql.Date) {
        return "'" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(value) + "'";
    } else if (value instanceof java.time.LocalDateTime) {
        return "'" + ((java.time.LocalDateTime) value).format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "'";
    } else if (value instanceof Boolean) {
        return ((Boolean) value) ? "1" : "0";
    } else {
        return value.toString();
    }
}

  @RequestMapping("/getwebsiteinfo")
  public RetJson getWebsiteInfo(HttpServletRequest request){
    try {
      Integer userId = (Integer) request.getAttribute("user_id");
      String userName = (String) request.getAttribute("user_name");
      String avatar = (String) request.getAttribute("avatar");
      Integer is_super = (Integer) request.getAttribute("is_super");
      String phone = (String) request.getAttribute("phone");
      String email = (String) request.getAttribute("email");
      Integer role_id = (Integer) request.getAttribute("role_id");
      Integer sex = (Integer) request.getAttribute("sex");

      User user = new User();
      user.setId(userId);
      user.setUser_name(userName);
      user.setAvatar(avatar);
      user.setPhone(phone);
      user.setEmail(email);
      user.setSex(sex);
      user.setRole_id(role_id);
      user.setIs_super(is_super);

      System.out.println("当前登录用户: " + user);

      MPJLambdaWrapper<Role_Authority> wrapper = new MPJLambdaWrapper<Role_Authority>();
      wrapper.eq(Role_Authority::getRoleId,role_id);
      wrapper.orderByDesc(Role_Authority::getId);

      IPage<Role_AuthorityDto> pageParam = role_authorityMapper.selectJoinPage(
        new Page<Role_AuthorityDto>(Long.parseLong("1"), Long.parseLong("999")),
        Role_AuthorityDto.class,
        wrapper);
      List<Role_AuthorityDto> records = pageParam.getRecords();

      // 角色拥有权限Id数组
      List<String> perIds = records.stream()
        .map(Role_AuthorityDto::getPerId)
        .collect(Collectors.toList());

      System.out.println("用户权限ID列表: " + perIds);

      MPJLambdaWrapper<Authority> authoritywrapper = new MPJLambdaWrapper<Authority>();
      IPage<AuthorityDto> authorityPageParam = authorityMapper.selectJoinPage(
        new Page<AuthorityDto>(Long.parseLong("1"), Long.parseLong("999")),
        AuthorityDto.class,
        authoritywrapper);

      List<AuthorityDto> allPermissions = authorityPageParam.getRecords();
      System.out.println("所有权限数量: " + allPermissions.size());

      List<AuthorityDto> filterPermissions = new ArrayList<>();

      if (user.getIs_super() == 1) {
        // 超级管理员拥有所有权限
        filterPermissions = allPermissions.stream()
          .map(item -> {
            item.setName(item.getPerName());
            item.setUrl(item.getPerUrl());
            return item;
          })
          .collect(Collectors.toList());
      } else {
        // 普通用户只拥有分配的权限
        filterPermissions = allPermissions.stream()
          .filter(item -> perIds.contains(String.valueOf(item.getId())) || item.getId() == 3)
          .map(item -> {
            item.setName(item.getPerName());
            item.setUrl(item.getPerUrl());
            return item;
          })
          .collect(Collectors.toList());
      }

      System.out.println("过滤后的权限数量: " + filterPermissions.size());

      // 检查权限数据是否为空
      if (filterPermissions.isEmpty()) {
        System.out.println("警告: 用户没有任何权限");
        // 返回基础信息，菜单为空
        WebSiteData websiteData = new WebSiteData();
        websiteData.setMenu(new ArrayList<>()); // 设置空菜单
        websiteData.setCurrentUser(user);
        return new RetJson<>(0, "success", websiteData);
      }

      List<TreeConverter.TreeNode> filteredPermissionsData = TreeConverter.convertToTree(filterPermissions);

      // 检查树形数据是否为空
      if (filteredPermissionsData == null || filteredPermissionsData.isEmpty()) {
        System.out.println("警告: 树形转换后数据为空");
        WebSiteData websiteData = new WebSiteData();
        websiteData.setMenu(new ArrayList<>());
        websiteData.setCurrentUser(user);
        return new RetJson<>(0, "success", websiteData);
      }

      // 检查是否有子节点
      if (filteredPermissionsData.get(0).getChildren() == null) {
        System.out.println("警告: 根节点没有子节点");
        WebSiteData websiteData = new WebSiteData();
        websiteData.setMenu(new ArrayList<>());
        websiteData.setCurrentUser(user);
        return new RetJson<>(0, "success", websiteData);
      }

      WebSiteData websiteData = new WebSiteData();
      websiteData.setMenu(filteredPermissionsData.get(0).getChildren());
      websiteData.setCurrentUser(user);
      return new RetJson<>(0, "success", websiteData);

    } catch (Exception e) {
      e.printStackTrace();
      // 发生异常时返回基础用户信息
      User user = new User();
      user.setId((Integer) request.getAttribute("user_id"));
      user.setUser_name((String) request.getAttribute("user_name"));

      WebSiteData websiteData = new WebSiteData();
      websiteData.setMenu(new ArrayList<>());
      websiteData.setCurrentUser(user);
      return new RetJson<>(0, "菜单加载失败，但用户信息正常", websiteData);
    }
  }
  // 文件上传
  @RequestMapping("/uploadsinglefile")
  public RetJson uploadSingleFile(@RequestParam("file") MultipartFile file,
                                  @RequestParam(value = "module", required = false, defaultValue = "") String module) {
    if (file.isEmpty()) {
      return new RetJson<>(500, "error", "请选择上传的文件");
    }

    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmm");
    String extname = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf('.') + 1);
    String filename = dateFormat.format(new Date()) + new Random().nextInt(100000) + "." + extname;

    File uploadDir = new File("./upload" + (module.isEmpty() ? "" : "/" + module));
    if (!uploadDir.exists()) {
      uploadDir.mkdirs();
    }

    File destFile = new File(uploadDir.getAbsolutePath() + "/" + filename);

    try {
      file.transferTo(destFile);
      String fileUrl = "http://localhost:8080/upload" + (module.isEmpty() ? "" : "/" + module) + "/" + filename;
      System.out.println("上传单个文件成功: " + filename);
      return new RetJson<>(0, "success", fileUrl);

    } catch (IOException e) {
      e.printStackTrace();
      return new RetJson<>(500, "error", "文件上传失败");

    }
  }

  //
  @RequestMapping("/alipay")
  public RetJson doAliPay(@RequestBody() JSONObject jsonParam) throws AlipayApiException {
    JSONObject jsonObject = JSONObject.parseObject(String.valueOf(jsonParam));

    String outTradeNo = jsonObject.getString("ordernum");
    String totalAmount = jsonObject.getString("ordertotal");
    String subject = jsonObject.getString("ordertitle");
    String retururl = jsonObject.getString("retururl");

    if (subject == null) {
      subject = "商品支付测试";
    }

    // 调用AlipayUtil工具类生成支付链接
    String paymentLink = AlipayUtil.generatePaymentLink(outTradeNo, totalAmount, subject,retururl);
    return new RetJson<>(0, "success", paymentLink);

  }
}
