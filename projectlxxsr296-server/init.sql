
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for authority
-- ----------------------------
DROP TABLE IF EXISTS `authority`;
CREATE TABLE `authority`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `parentId` int(11) NULL DEFAULT NULL COMMENT '父级ID',
  `perName` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限名称',
  `path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '节点路径',
  `perUrl` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '页面路径',
  `perIcon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限图标',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '权限' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of authority
-- ----------------------------
INSERT INTO `authority` VALUES (3, 0, '系统', '0', '/', 'd');
INSERT INTO `authority` VALUES (4, 3, '用户中心', '0,3,', '', '');
INSERT INTO `authority` VALUES (5, 4, '用户管理', '0,3,4', '/user/usermanage', '');
INSERT INTO `authority` VALUES (6, 4, '角色管理', '0,3,4,', '/user/rolemanage', '');
INSERT INTO `authority` VALUES (13, 3, '系统管理', '0,3,', '', '');
INSERT INTO `authority` VALUES (15, 13, '权限设置', '0,3,13,', '/setting/permissionmanage', '');

-- ----------------------------
-- Table structure for role
-- ----------------------------
DROP TABLE IF EXISTS `role`;
CREATE TABLE `role`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `role_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '角色名',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role
-- ----------------------------
INSERT INTO `role` VALUES (1, '管理员', 1, '1');
INSERT INTO `role` VALUES (2, '管理员2', 1, '1');
INSERT INTO `role` VALUES (3, '普通用户', 1, '123');

-- ----------------------------
-- Table structure for role_authority
-- ----------------------------
DROP TABLE IF EXISTS `role_authority`;
CREATE TABLE `role_authority`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `perId` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '权限ID',
  `roleId` int(11) NULL DEFAULT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 69 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '角色权限' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role_authority
-- ----------------------------
INSERT INTO `role_authority` VALUES (52, '7', 1);
INSERT INTO `role_authority` VALUES (53, '12', 1);
INSERT INTO `role_authority` VALUES (54, '4', 1);
INSERT INTO `role_authority` VALUES (55, '6', 1);
INSERT INTO `role_authority` VALUES (56, '5', 1);
INSERT INTO `role_authority` VALUES (57, '6', 2);
INSERT INTO `role_authority` VALUES (63, '4', 4);
INSERT INTO `role_authority` VALUES (64, '6', 4);
INSERT INTO `role_authority` VALUES (65, '5', 4);
INSERT INTO `role_authority` VALUES (66, '7', 3);
INSERT INTO `role_authority` VALUES (67, '12', 3);
INSERT INTO `role_authority` VALUES (68, '8', 3);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `user_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户名',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户头像',
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '手机号',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '邮箱',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `sex` int(11) NULL DEFAULT NULL COMMENT '性别',
  `role_id` int(11) NULL DEFAULT NULL COMMENT '角色',
  `status` int(11) NULL DEFAULT NULL COMMENT '状态',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '备注',
  `is_super` int(11) NULL DEFAULT NULL COMMENT '是否超级管理员',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user - 默认密码162534
-- ----------------------------
INSERT INTO `user` VALUES (1, 'super', 'http://localhost:3000/20231127152557090.jpg', '17628197244', '17628197244@163.com', '$2a$10$xD0QTnShOHQrySxPwNZPkODQZo1gZmAdxGZ/DiUl7fAwpEdqHnDO6', 0, 1, 0, NULL, 1);

SET FOREIGN_KEY_CHECKS = 1;
