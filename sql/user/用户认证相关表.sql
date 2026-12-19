
-- ----------------------------
-- Table structure for user_info
-- ----------------------------
DROP TABLE IF EXISTS `user_info`;
CREATE TABLE `user_info` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `nickname` varchar(32) DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',

  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户信息表';

INSERT INTO `user_info` (`id`, `nickname`, `avatar`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1, '管理员', 'https://vue.ruoyi.vip/static/img/profile.473f5971.jpg', NULL, '2026-12-19 18:46:18', 1, '2026-12-19 18:47:12', 1);

-- ----------------------------
-- Table structure for user_oauth
-- ----------------------------
DROP TABLE IF EXISTS `user_oauth`;
CREATE TABLE `user_oauth` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(11) NOT NULL COMMENT 'user_info.id',
  `identity_type` varchar(32) NOT NULL COMMENT '账号类型(mobile:手机号,wx-unionid:微信unionid,wx-openid-miniapp:微信小程序openid,wx-openid-mp:微信公众号openid,email:邮箱,username:用户名,sina:新浪微博,qq:QQ)',
  `identifier` varchar(64) NOT NULL COMMENT '手机号、邮箱、用户名或第三方应用的唯一标识',
  `certificate` varchar(255) DEFAULT NULL COMMENT '凭证(站内的保存密码，站外的不保存或保存token)',

  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uniq_ui_it` (`user_id`,`identity_type`),
  UNIQUE KEY `uniq_identifier_it` (`identifier`,`identity_type`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户认证表';

INSERT INTO `user_oauth` (`id`, `user_id`, `identity_type`, `identifier`, `certificate`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1, 1, 'username', 'admin', '', NULL, '2026-01-17 14:49:26', 1, '2026-12-19 18:52:11', 1);

DROP TABLE IF EXISTS `user_client`;
CREATE TABLE `user_client` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(11) NOT NULL COMMENT 'user_info.id',
  `client_type` varchar(16) DEFAULT NULL COMMENT '客户端类型(MANAGE:管理端,USER:用户端,MERCHANT:商户端,RIDER:骑手端)',
  `remark` varchar(255) NULL COMMENT '备注',

  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uniq_ui_ct` (`user_id`,`client_type`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='用户客户端表';

INSERT INTO `user_client` (`id`, `user_id`, `client_type`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1, 1, 'MANAGE', '', '2026-12-19 18:07:13', 1, '2026-12-19 18:52:24', 1);

DROP TABLE IF EXISTS `user_password`;
CREATE TABLE `user_password`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(11) UNSIGNED NOT NULL COMMENT 'user_info.id',
  `password` varchar(128) NOT NULL DEFAULT '' COMMENT '密码',
  `expire_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '过期时间',
  `expire_login_times` int(11) NOT NULL DEFAULT 0 COMMENT '过期后登录次数',

  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_userid`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '用户密码表';

INSERT INTO `user_password` (`id`, `user_id`, `password`, `expire_time`, `expire_login_times`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1, 1, 'e10adc3949ba59abbe56e057f20f883e', '9999-12-31 23:59:59', 0, '', '2026-12-19 18:39:35', 1, '2026-12-19 18:49:38', 1);

-- ----------------------------
-- Table structure for login_record
-- ----------------------------
DROP TABLE IF EXISTS `login_record`;
CREATE TABLE `login_record`  (
  `id` int(10) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT 'user_info.id',
  `login_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
  `username` varchar(32) NOT NULL DEFAULT '' COMMENT '登录账户',
  `device` varchar(16) NOT NULL DEFAULT '' COMMENT '设备(ADMIN:admin端)',
  `platform` varchar(32) NOT NULL DEFAULT '' COMMENT '平台',
  `operator` varchar(32) NOT NULL DEFAULT '' COMMENT '操作系统',
  `version` varchar(32) NOT NULL DEFAULT '' COMMENT '版本',
  `deviceid` varchar(32) NOT NULL DEFAULT '' COMMENT '设备ID',
  `channel` varchar(32) NOT NULL DEFAULT '' COMMENT '渠道',
  `ip` varchar(32) NOT NULL DEFAULT '' COMMENT 'ip',
  `address` varchar(255) NOT NULL DEFAULT '' COMMENT '登录地区(根据ip获得)',
  `source` varchar(32) NOT NULL DEFAULT '' COMMENT '来源',
  `lang` varchar(32) NOT NULL DEFAULT '' COMMENT '语言',

  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_userid`(`user_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '用户登录日志表';
