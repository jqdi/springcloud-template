-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(64) NOT NULL DEFAULT '' COMMENT '名称',
  `code` varchar(32) NOT NULL DEFAULT '' COMMENT '编码',
  `value` varchar(512) NOT NULL DEFAULT '' COMMENT '值',
  `config_remark` varchar(255) NOT NULL DEFAULT '' COMMENT '参数备注',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uniq_code`(`code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '参数配置表';

INSERT INTO `sys_config` (`id`, `name`, `code`, `value`, `config_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1, '主框架页-默认皮肤样式名称', 'sys.index.skinName', 'skin-blue', '蓝色 skin-blue、绿色 skin-green、紫色 skin-purple、红色 skin-red、黄色 skin-yellow', '', '2026-01-31 16:55:40', '1', '2026-01-31 16:55:46', '1');
INSERT INTO `sys_config` (`id`, `name`, `code`, `value`, `config_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (2, '用户管理-账号初始密码', 'sys.user.initPassword', '123456', '初始化密码 123456', '', '2026-01-31 16:55:40', '1', '2026-01-31 16:55:46', '1');
INSERT INTO `sys_config` (`id`, `name`, `code`, `value`, `config_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (3, '主框架页-侧边栏主题', 'sys.index.sideTheme', 'theme-dark', '深色主题theme-dark，浅色主题theme-light', '', '2026-01-31 16:55:40', '1', '2026-01-31 16:55:46', '1');
INSERT INTO `sys_config` (`id`, `name`, `code`, `value`, `config_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (4, '账号自助-验证码开关', 'sys.account.captchaEnabled', 'true', '是否开启验证码功能（true开启，false关闭）', '', '2026-01-31 16:55:40', '1', '2026-01-31 16:55:46', '1');
INSERT INTO `sys_config` (`id`, `name`, `code`, `value`, `config_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (5, '账号自助-是否开启用户注册功能', 'sys.account.registerUser', 'false', '是否开启注册用户功能（true开启，false关闭）', '', '2026-01-31 16:55:40', '1', '2026-01-31 16:55:46', '1');
INSERT INTO `sys_config` (`id`, `name`, `code`, `value`, `config_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (6, '用户登录-黑名单列表', 'sys.login.blackIPList', '', '设置登录IP黑名单限制，多个匹配项以;分隔，支持匹配（*通配、网段）', '', '2026-01-31 16:55:40', '1', '2026-01-31 16:55:46', '1');
INSERT INTO `sys_config` (`id`, `name`, `code`, `value`, `config_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (7, '用户管理-初始密码修改策略', 'sys.account.initPasswordModify', '1', '0：初始密码修改策略关闭，没有任何提示，1：提醒用户，如果未修改初始密码，则在登录时就会提醒修改密码对话框', '', '2026-01-31 16:55:40', '1', '2026-01-31 16:55:46', '1');
INSERT INTO `sys_config` (`id`, `name`, `code`, `value`, `config_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (8, '用户管理-账号密码更新周期', 'sys.account.passwordValidateDays', '0', '密码更新周期（填写数字，数据初始化值为0不限制，若修改必须为大于0小于365的正整数），如果超过这个周期登录系统时，则在登录时就会提醒修改密码对话框', '', '2026-01-31 16:55:40', '1', '2026-01-31 16:55:46', '1');


-- 参数配置国际化翻译表
DROP TABLE IF EXISTS `sys_config_i18n`;
CREATE TABLE `sys_config_i18n` (
  `id` int(11) unsigned NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `sys_config_id` int(11) NOT NULL COMMENT 'sys_config.id',
  `locale` varchar(8) NOT NULL DEFAULT '' COMMENT '地区编码',
  `value` varchar(512) NOT NULL DEFAULT '' COMMENT '值',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_sysconfigid_locale` (`sys_config_id`,`locale`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='参数配置-国际化';

-- ----------------------------
-- Table structure for sys_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `parent_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT '父部门id',
  `parent_ids` varchar(255) NOT NULL DEFAULT '' COMMENT '父部门id列表',
  `name` varchar(32) NOT NULL DEFAULT '' COMMENT '部门名称',
  `order_num` int(4) NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `status` varchar(8) NOT NULL DEFAULT '' COMMENT '部门状态(ON:正常,OFF:停用)',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '部门表';

INSERT INTO `sys_dept` (`id`, `parent_id`, `parent_ids`, `name`, `order_num`, `status`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (100, 0, '0', 'Spring科技', 0, 'ON', '', '2026-02-01 16:22:05', 1, '2026-12-24 22:01:32', 1);
INSERT INTO `sys_dept` (`id`, `parent_id`, `parent_ids`, `name`, `order_num`, `status`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (101, 100, '0,100', '深圳总公司', 1, 'ON', '', '2026-02-01 16:22:05', 1, '2026-02-01 16:24:24', 1);
INSERT INTO `sys_dept` (`id`, `parent_id`, `parent_ids`, `name`, `order_num`, `status`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (102, 100, '0,100', '长沙分公司', 2, 'ON', '', '2026-02-01 16:22:05', 1, '2026-02-01 16:24:24', 1);
INSERT INTO `sys_dept` (`id`, `parent_id`, `parent_ids`, `name`, `order_num`, `status`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (103, 101, '0,100,101', '研发部门', 1, 'ON', '', '2026-02-01 16:22:05', 1, '2026-02-01 16:24:24', 1);
INSERT INTO `sys_dept` (`id`, `parent_id`, `parent_ids`, `name`, `order_num`, `status`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (104, 101, '0,100,101', '市场部门', 2, 'ON', '', '2026-02-01 16:22:05', 1, '2026-02-01 16:24:24', 1);
INSERT INTO `sys_dept` (`id`, `parent_id`, `parent_ids`, `name`, `order_num`, `status`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (105, 101, '0,100,101', '测试部门', 3, 'ON', '', '2026-02-01 16:22:05', 1, '2026-02-01 16:24:24', 1);
INSERT INTO `sys_dept` (`id`, `parent_id`, `parent_ids`, `name`, `order_num`, `status`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (106, 101, '0,100,101', '财务部门', 4, 'ON', '', '2026-02-01 16:22:05', 1, '2026-02-01 16:24:24', 1);
INSERT INTO `sys_dept` (`id`, `parent_id`, `parent_ids`, `name`, `order_num`, `status`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (107, 101, '0,100,101', '运维部门', 5, 'ON', '', '2026-02-01 16:22:05', 1, '2026-02-01 16:24:24', 1);
INSERT INTO `sys_dept` (`id`, `parent_id`, `parent_ids`, `name`, `order_num`, `status`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (108, 102, '0,100,102', '市场部门', 1, 'ON', '', '2026-02-01 16:22:05', 1, '2026-02-01 16:24:24', 1);
INSERT INTO `sys_dept` (`id`, `parent_id`, `parent_ids`, `name`, `order_num`, `status`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (109, 102, '0,100,102', '财务部门', 2, 'ON', '', '2026-02-01 16:22:05', 1, '2026-02-01 16:24:24', 1);

DROP TABLE IF EXISTS `sys_user_dept`;
CREATE TABLE `sys_user_dept`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT '用户ID(user_info.id)',
  `dept_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID(sys_dept.id)',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uniq_userid_deptid` (`user_id`,`dept_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户和部门关联表';

-- ----------------------------
-- Table structure for sys_dict_type
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `dict_name` varchar(32) NOT NULL DEFAULT '' COMMENT '字典名称',
  `dict_type` varchar(32) NOT NULL DEFAULT '' COMMENT '字典类型',
  `status` varchar(8) NOT NULL DEFAULT '0' COMMENT '状态(ON:正常,OFF:停用)',
  `dict_remark` varchar(255) NOT NULL DEFAULT '' COMMENT '字典备注',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uniq_dicttype`(`dict_type`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '字典类型表';

INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1, '用户性别', 'sys_user_sex', 'ON', '用户性别列表', '', '2026-02-01 12:50:53', 1, '2026-02-01 14:55:13', 1);
INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (2, '菜单状态', 'sys_show_hide', 'ON', '菜单状态列表', '', '2026-02-01 12:50:53', 1, '2026-02-01 14:55:13', 1);
INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (3, '系统开关', 'sys_normal_disable', 'ON', '系统开关列表', '', '2026-02-01 12:50:53', 1, '2026-02-01 14:55:13', 1);
INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (4, '任务状态', 'sys_job_status', 'ON', '任务状态列表', '', '2026-02-01 12:50:53', 1, '2026-02-01 14:55:13', 1);
INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (5, '任务分组', 'sys_job_group', 'ON', '任务分组列表', '', '2026-02-01 12:50:53', 1, '2026-02-01 14:55:13', 1);
INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (6, '系统是否', 'sys_yes_no', 'ON', '系统是否列表', '', '2026-02-01 12:50:53', 1, '2026-02-01 14:55:13', 1);
INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (7, '通知类型', 'sys_notice_type', 'ON', '通知类型列表', '', '2026-02-01 12:50:53', 1, '2026-02-01 14:55:13', 1);
INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (8, '通知状态', 'sys_notice_status', 'ON', '通知状态列表', '', '2026-02-01 12:50:53', 1, '2026-02-01 14:55:13', 1);
INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (9, '操作类型', 'sys_oper_type', 'ON', '操作类型列表', '', '2026-02-01 12:50:53', 1, '2026-02-01 14:55:13', 1);
INSERT INTO `sys_dict_type` (`id`, `dict_name`, `dict_type`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (10, '系统状态', 'sys_common_status', 'ON', '登录状态列表', '', '2026-02-01 12:50:53', 1, '2026-02-01 14:55:13', 1);

-- ----------------------------
-- Table structure for sys_dict_data
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `dict_type` varchar(32) NOT NULL DEFAULT '' COMMENT '字典类型',
  `dict_code` varchar(32) NOT NULL DEFAULT '' COMMENT '字典编码',
  `dict_value` varchar(255) NOT NULL DEFAULT '' COMMENT '字典值',
  `dict_sort` int(4) NOT NULL DEFAULT 0 COMMENT '字典排序',
  `is_default` char(1) NULL DEFAULT 'N' COMMENT '是否默认(Y:是,N:否)',
  `status` varchar(8) NULL DEFAULT '0' COMMENT '状态(ON:正常,OFF:停用)',
  `dict_remark` varchar(255) NOT NULL DEFAULT '' COMMENT '字典备注',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uniq_dicttype_dictcode`(`dict_type`, `dict_code`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '字典数据表';

INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (31, 'sys_user_sex', '0', '男', 1, 'Y', 'ON', '性别男', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:33:29', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (32, 'sys_user_sex', '1', '女', 2, 'N', 'ON', '性别女', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (33, 'sys_user_sex', '2', '未知', 3, 'N', 'ON', '性别未知', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (34, 'sys_show_hide', '0', '显示', 1, 'Y', 'ON', '显示菜单', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (35, 'sys_show_hide', '1', '隐藏', 2, 'N', 'ON', '隐藏菜单', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (36, 'sys_normal_disable', '0', '正常', 1, 'Y', 'ON', '正常状态', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (37, 'sys_normal_disable', '1', '停用', 2, 'N', 'ON', '停用状态', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (38, 'sys_job_status', '0', '正常', 1, 'Y', 'ON', '正常状态', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (39, 'sys_job_status', '1', '暂停', 2, 'N', 'ON', '停用状态', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (40, 'sys_job_group', 'DEFAULT', '默认', 1, 'Y', 'ON', '默认分组', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (41, 'sys_job_group', 'SYSTEM', '系统', 2, 'N', 'ON', '系统分组', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (42, 'sys_yes_no', 'Y', '是', 1, 'Y', 'ON', '系统默认是', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (43, 'sys_yes_no', 'N', '否', 2, 'N', 'ON', '系统默认否', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (44, 'sys_notice_type', '1', '通知', 1, 'Y', 'ON', '通知', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (45, 'sys_notice_type', '2', '公告', 2, 'N', 'ON', '公告', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:21', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (46, 'sys_notice_status', '0', '正常', 1, 'Y', 'ON', '正常状态', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (47, 'sys_notice_status', '1', '关闭', 2, 'N', 'ON', '关闭状态', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (48, 'sys_oper_type', '0', '其他', 99, 'N', 'ON', '其他操作', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (49, 'sys_oper_type', '1', '新增', 1, 'N', 'ON', '新增操作', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (50, 'sys_oper_type', '2', '修改', 2, 'N', 'ON', '修改操作', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (51, 'sys_oper_type', '3', '删除', 3, 'N', 'ON', '删除操作', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (52, 'sys_oper_type', '4', '授权', 4, 'N', 'ON', '授权操作', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (53, 'sys_oper_type', '5', '导出', 5, 'N', 'ON', '导出操作', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (54, 'sys_oper_type', '6', '导入', 6, 'N', 'ON', '导入操作', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (55, 'sys_oper_type', '7', '强退', 7, 'N', 'ON', '强退操作', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (56, 'sys_oper_type', '8', '生成代码', 8, 'N', 'ON', '生成操作', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (57, 'sys_oper_type', '9', '清空数据', 9, 'N', 'ON', '清空操作', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:22:22', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (58, 'sys_common_status', '0', '成功', 1, 'N', 'ON', '正常状态', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:33:01', 1);
INSERT INTO `sys_dict_data` (`id`, `dict_type`, `dict_code`, `dict_value`, `dict_sort`, `is_default`, `status`, `dict_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (59, 'sys_common_status', '1', '失败', 2, 'N', 'ON', '停用状态', '', '2026-02-01 12:55:59', 1, '2026-02-01 15:33:04', 1);

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `parent_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT '父菜单ID',
  `icon` varchar(128) NOT NULL DEFAULT '' COMMENT '菜单图标',
  `menu_name` varchar(64) NOT NULL DEFAULT '' COMMENT '菜单名称',
  `order_num` int(4) NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `path` varchar(200) NOT NULL DEFAULT '' COMMENT '路由地址',
  `redirect` varchar(255) NOT NULL DEFAULT '' COMMENT '重定向',
  `component` varchar(255) NOT NULL DEFAULT '' COMMENT '组件路径',
  `query` varchar(255) NOT NULL DEFAULT '' COMMENT '路由参数',
  `menu_type` char(1) NOT NULL DEFAULT '' COMMENT '菜单类型(M:目录,C:菜单,F:按钮)',
  `status` varchar(8) NOT NULL DEFAULT 'OFF' COMMENT '菜单状态(ON:正常,OFF:停用)',
  `visible` tinyint(4) NOT NULL DEFAULT 0 COMMENT '显示状态(1:显示,0:隐藏)',
  `perms` varchar(128) NOT NULL DEFAULT '' COMMENT '权限标识',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '菜单权限表';

INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1, 0, 'system', '系统管理', 1, 'system', 'noRedirect', '', '', 'M', 'ON', 1, '', '系统管理目录', now(), 1, '2026-01-18 20:52:41', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (2, 0, 'monitor', '系统监控', 2, 'monitor', 'noRedirect', '', '', 'M', 'ON', 1, '', '系统监控目录', now(), 1, '2026-01-18 20:53:57', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (3, 0, 'tool', '系统工具', 3, 'tool', 'noRedirect', '', '', 'M', 'ON', 1, '', '系统工具目录', now(), 1, '2026-01-18 23:15:46', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (4, 0, 'guide', 'Spring官网', 4, 'https://staging.spring.io/', '', '', 'menuBlank', 'C', 'ON', 1, '', 'Spring官网地址', now(), 1, '2026-01-18 23:16:19', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (100, 1, 'user', '用户管理', 1, 'user', '', 'system/user/index', '', 'C', 'ON', 1, 'system:user:view', '用户管理菜单', now(), 1, '2026-01-18 20:54:05', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (101, 1, 'peoples', '角色管理', 2, 'role', '', 'system/role/index', '', 'C', 'ON', 1, 'system:role:view', '角色管理菜单', now(), 1, '2026-01-18 20:54:33', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (102, 1, 'tree-table', '菜单管理', 3, 'menu', '', 'system/menu/index', '', 'C', 'ON', 1, 'system:menu:view', '菜单管理菜单', now(), 1, '2026-01-18 20:54:42', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (103, 1, 'tree', '部门管理', 4, 'dept', '', 'system/dept/index', '', 'C', 'ON', 1, 'system:dept:view', '部门管理菜单', now(), 1, '2026-01-18 20:54:50', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (104, 1, 'post', '岗位管理', 5, 'post', '', 'system/post/index', '', 'C', 'ON', 1, 'system:post:view', '岗位管理菜单', now(), 1, '2026-01-18 20:54:05', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (105, 1, 'dict', '字典管理', 6, 'dict', '', 'system/dict/index', '', 'C', 'ON', 1, 'system:dict:view', '字典管理菜单', now(), 1, '2026-01-18 20:55:11', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (106, 1, 'edit', '参数设置', 7, 'config', '', 'system/config/index', '', 'C', 'ON', 1, 'system:config:view', '参数设置菜单', now(), 1, '2026-01-18 20:55:12', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (107, 1, 'message', '通知公告', 8, 'notice', '', 'system/notice/index', '', 'C', 'ON', 1, 'system:notice:view', '通知公告菜单', now(), 1, '2026-01-18 20:55:17', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (108, 1, 'log', '日志管理', 9, 'log', '', '#', '', 'M', 'ON', 1, '', '日志管理菜单', now(), 1, '2026-01-18 23:15:56', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (109, 2, 'online', '在线用户', 1, 'online', '', 'monitor/online/index', '', 'C', 'ON', 1, 'monitor:online:view', '在线用户菜单', now(), 1, '2026-01-18 20:54:11', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (110, 2, 'job', '定时任务', 2, 'job', '', 'monitor/job/index', '', 'C', 'ON', 1, 'monitor:job:view', '定时任务菜单', now(), 1, '2026-01-18 20:54:11', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (111, 2, 'druid', '数据监控', 3, 'data', '', 'monitor/data/index', '', 'C', 'ON', 1, 'monitor:data:view', '数据监控菜单', now(), 1, '2026-01-18 20:56:17', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (112, 2, 'server', '服务监控', 4, 'server', '', 'monitor/server/index', '', 'C', 'ON', 1, 'monitor:server:view', '服务监控菜单', now(), 1, '2026-01-18 20:54:11', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (113, 2, 'redis', '缓存监控', 5, 'cache', '', 'monitor/cache/index', '', 'C', 'ON', 1, 'monitor:cache:view', '缓存监控菜单', now(), 1, '2026-01-18 20:56:25', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (114, 3, 'build', '表单构建', 1, 'build', '', 'tool/build/index', '', 'C', 'ON', 1, 'tool:build:view', '表单构建菜单', now(), 1, '2026-01-18 20:54:11', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (115, 3, 'code', '代码生成', 2, 'gen', '', 'tool/gen/index', '', 'C', 'ON', 1, 'tool:gen:view', '代码生成菜单', now(), 1, '2026-01-18 20:57:10', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (116, 3, 'swagger', '系统接口', 3, 'swagger', '', 'tool/swagger/index', '', 'C', 'ON', 1, 'tool:swagger:view', '系统接口菜单', now(), 1, '2026-01-18 20:54:11', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (500, 108, 'form', '操作日志', 1, 'operlog', '', 'monitor/operlog/index', '', 'C', 'ON', 1, 'monitor:operlog:view', '操作日志菜单', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (501, 108, 'logininfor', '登录日志', 2, 'logininfor', '', 'monitor/logininfor/index', '', 'C', 'ON', 1, 'monitor:logininfor:view', '登录日志菜单', now(), 1, '2026-01-18 20:54:11', 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1000, 100, '#', '用户查询', 1, '#', '', '', '', 'F', 'ON', 1, 'system:user:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1001, 100, '#', '用户新增', 2, '#', '', '', '', 'F', 'ON', 1, 'system:user:add', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1002, 100, '#', '用户修改', 3, '#', '', '', '', 'F', 'ON', 1, 'system:user:edit', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1003, 100, '#', '用户删除', 4, '#', '', '', '', 'F', 'ON', 1, 'system:user:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1004, 100, '#', '用户导出', 5, '#', '', '', '', 'F', 'ON', 1, 'system:user:export', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1005, 100, '#', '用户导入', 6, '#', '', '', '', 'F', 'ON', 1, 'system:user:import', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1006, 100, '#', '重置密码', 7, '#', '', '', '', 'F', 'ON', 1, 'system:user:resetPwd', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1007, 101, '#', '角色查询', 1, '#', '', '', '', 'F', 'ON', 1, 'system:role:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1008, 101, '#', '角色新增', 2, '#', '', '', '', 'F', 'ON', 1, 'system:role:add', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1009, 101, '#', '角色修改', 3, '#', '', '', '', 'F', 'ON', 1, 'system:role:edit', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1010, 101, '#', '角色删除', 4, '#', '', '', '', 'F', 'ON', 1, 'system:role:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1011, 101, '#', '角色导出', 5, '#', '', '', '', 'F', 'ON', 1, 'system:role:export', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1012, 102, '#', '菜单查询', 1, '#', '', '', '', 'F', 'ON', 1, 'system:menu:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1013, 102, '#', '菜单新增', 2, '#', '', '', '', 'F', 'ON', 1, 'system:menu:add', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1014, 102, '#', '菜单修改', 3, '#', '', '', '', 'F', 'ON', 1, 'system:menu:edit', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1015, 102, '#', '菜单删除', 4, '#', '', '', '', 'F', 'ON', 1, 'system:menu:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1016, 103, '#', '部门查询', 1, '#', '', '', '', 'F', 'ON', 1, 'system:dept:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1017, 103, '#', '部门新增', 2, '#', '', '', '', 'F', 'ON', 1, 'system:dept:add', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1018, 103, '#', '部门修改', 3, '#', '', '', '', 'F', 'ON', 1, 'system:dept:edit', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1019, 103, '#', '部门删除', 4, '#', '', '', '', 'F', 'ON', 1, 'system:dept:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1020, 104, '#', '岗位查询', 1, '#', '', '', '', 'F', 'ON', 1, 'system:post:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1021, 104, '#', '岗位新增', 2, '#', '', '', '', 'F', 'ON', 1, 'system:post:add', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1022, 104, '#', '岗位修改', 3, '#', '', '', '', 'F', 'ON', 1, 'system:post:edit', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1023, 104, '#', '岗位删除', 4, '#', '', '', '', 'F', 'ON', 1, 'system:post:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1024, 104, '#', '岗位导出', 5, '#', '', '', '', 'F', 'ON', 1, 'system:post:export', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1025, 105, '#', '字典查询', 1, '#', '', '', '', 'F', 'ON', 1, 'system:dict:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1026, 105, '#', '字典新增', 2, '#', '', '', '', 'F', 'ON', 1, 'system:dict:add', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1027, 105, '#', '字典修改', 3, '#', '', '', '', 'F', 'ON', 1, 'system:dict:edit', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1028, 105, '#', '字典删除', 4, '#', '', '', '', 'F', 'ON', 1, 'system:dict:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1029, 105, '#', '字典导出', 5, '#', '', '', '', 'F', 'ON', 1, 'system:dict:export', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1030, 106, '#', '参数查询', 1, '#', '', '', '', 'F', 'ON', 1, 'system:config:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1031, 106, '#', '参数新增', 2, '#', '', '', '', 'F', 'ON', 1, 'system:config:add', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1032, 106, '#', '参数修改', 3, '#', '', '', '', 'F', 'ON', 1, 'system:config:edit', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1033, 106, '#', '参数删除', 4, '#', '', '', '', 'F', 'ON', 1, 'system:config:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1034, 106, '#', '参数导出', 5, '#', '', '', '', 'F', 'ON', 1, 'system:config:export', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1035, 107, '#', '公告查询', 1, '#', '', '', '', 'F', 'ON', 1, 'system:notice:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1036, 107, '#', '公告新增', 2, '#', '', '', '', 'F', 'ON', 1, 'system:notice:add', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1037, 107, '#', '公告修改', 3, '#', '', '', '', 'F', 'ON', 1, 'system:notice:edit', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1038, 107, '#', '公告删除', 4, '#', '', '', '', 'F', 'ON', 1, 'system:notice:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1039, 500, '#', '操作查询', 1, '#', '', '', '', 'F', 'ON', 1, 'monitor:operlog:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1040, 500, '#', '操作删除', 2, '#', '', '', '', 'F', 'ON', 1, 'monitor:operlog:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1041, 500, '#', '详细信息', 3, '#', '', '', '', 'F', 'ON', 1, 'monitor:operlog:detail', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1042, 500, '#', '日志导出', 4, '#', '', '', '', 'F', 'ON', 1, 'monitor:operlog:export', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1043, 501, '#', '登录查询', 1, '#', '', '', '', 'F', 'ON', 1, 'monitor:logininfor:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1044, 501, '#', '登录删除', 2, '#', '', '', '', 'F', 'ON', 1, 'monitor:logininfor:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1045, 501, '#', '日志导出', 3, '#', '', '', '', 'F', 'ON', 1, 'monitor:logininfor:export', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1046, 501, '#', '账户解锁', 4, '#', '', '', '', 'F', 'ON', 1, 'monitor:logininfor:unlock', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1047, 109, '#', '在线查询', 1, '#', '', '', '', 'F', 'ON', 1, 'monitor:online:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1048, 109, '#', '批量强退', 2, '#', '', '', '', 'F', 'ON', 1, 'monitor:online:batchForceLogout', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1049, 109, '#', '单条强退', 3, '#', '', '', '', 'F', 'ON', 1, 'monitor:online:forceLogout', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1050, 110, '#', '任务查询', 1, '#', '', '', '', 'F', 'ON', 1, 'monitor:job:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1051, 110, '#', '任务新增', 2, '#', '', '', '', 'F', 'ON', 1, 'monitor:job:add', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1052, 110, '#', '任务修改', 3, '#', '', '', '', 'F', 'ON', 1, 'monitor:job:edit', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1053, 110, '#', '任务删除', 4, '#', '', '', '', 'F', 'ON', 1, 'monitor:job:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1054, 110, '#', '状态修改', 5, '#', '', '', '', 'F', 'ON', 1, 'monitor:job:changeStatus', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1055, 110, '#', '任务详细', 6, '#', '', '', '', 'F', 'ON', 1, 'monitor:job:detail', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1056, 110, '#', '任务导出', 7, '#', '', '', '', 'F', 'ON', 1, 'monitor:job:export', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1057, 115, '#', '生成查询', 1, '#', '', '', '', 'F', 'ON', 1, 'tool:gen:list', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1058, 115, '#', '生成修改', 2, '#', '', '', '', 'F', 'ON', 1, 'tool:gen:edit', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1059, 115, '#', '生成删除', 3, '#', '', '', '', 'F', 'ON', 1, 'tool:gen:remove', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1060, 115, '#', '预览代码', 4, '#', '', '', '', 'F', 'ON', 1, 'tool:gen:preview', '', now(), 1, now(), 1);
INSERT INTO `sys_menu` (`id`, `parent_id`, `icon`, `menu_name`, `order_num`, `path`, `redirect`, `component`, `query`, `menu_type`, `status`, `visible`, `perms`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1061, 115, '#', '生成代码', 5, '#', '', '', '', 'F', 'ON', 1, 'tool:gen:code', '', now(), 1, now(), 1);


-- ----------------------------
-- Table structure for sys_oper_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(11) NOT NULL COMMENT 'user_info.id',
  `title` varchar(64) NOT NULL DEFAULT '' COMMENT '模块标题',
  `business_type` int(2) NOT NULL DEFAULT 0 COMMENT '业务类型(0:其它,1:新增,2:修改,3:删除)',
  `method` varchar(128) NOT NULL DEFAULT '' COMMENT '方法名称',
  `request_method` varchar(10) NOT NULL DEFAULT '' COMMENT '请求方式',
  `oper_url` varchar(255) NOT NULL DEFAULT '' COMMENT '请求URL',
  `oper_ip` varchar(128) NOT NULL DEFAULT '' COMMENT '主机地址',
  `oper_location` varchar(255) NOT NULL DEFAULT '' COMMENT '操作地点',
  `oper_param` varchar(2000) NOT NULL DEFAULT '' COMMENT '请求参数',
  `json_result` varchar(2000) NOT NULL DEFAULT '' COMMENT '返回参数',
  `status` int(1) NOT NULL DEFAULT 0 COMMENT '操作状态(0:正常,1:异常)',
  `error_msg` varchar(2000) NOT NULL DEFAULT '' COMMENT '错误消息',
  `cost_time` int(11) NOT NULL DEFAULT 0 COMMENT '耗时(毫秒)',
  `oper_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_businesstype`(`business_type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_createtime`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '操作日志记录';

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `role_name` varchar(32) NOT NULL DEFAULT '' COMMENT '角色名称',
  `role_key` varchar(128) NOT NULL DEFAULT '' COMMENT '角色权限字符串',
  `role_sort` int(4) NOT NULL DEFAULT 0 COMMENT '显示顺序',
  `data_scope` char(1) NULL DEFAULT '1' COMMENT '数据范围(1：全部数据权限 2：自定数据权限 3：本部门数据权限 4：本部门及以下数据权限)',
  `status` varchar(8) NOT NULL DEFAULT '' COMMENT '角色状态(ON:正常,OFF:停用)',
  `role_remark` varchar(255) NOT NULL DEFAULT '' COMMENT '角色备注',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '角色信息表';

INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `role_sort`, `data_scope`, `status`, `role_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (1, '超级管理员', 'admin', 1, '1', 'ON', '超级管理员', '', now(), 1, now(), 1);
INSERT INTO `sys_role` (`id`, `role_name`, `role_key`, `role_sort`, `data_scope`, `status`, `role_remark`, `remark`, `create_time`, `create_by`, `update_time`, `update_by`) VALUES (2, '普通角色', 'common', 2, '2', 'ON', '普通角色', '', now(), 1, now(), 1);

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT '用户ID',
  `role_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT '角色ID',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uniq_userid_roleid`(`user_id`, `role_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '用户和角色关联表';

INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`, `remark`, `create_time`, `update_time`) VALUES (1, 1, 1, '', now(), now());

-- ----------------------------
-- Table structure for sys_role_dept
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_dept`;
CREATE TABLE `sys_role_dept`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `role_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT '角色ID',
  `dept_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT '部门ID',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uniq_roleid_deptid`(`role_id`, `dept_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '角色和菜单关联表';

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu`  (
  `id` int(11) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'id',
  `role_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT '角色ID',
  `menu_id` int(11) UNSIGNED NOT NULL DEFAULT 0 COMMENT '菜单ID',
  `remark` varchar(255) NULL COMMENT '备注',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by` int(11) NOT NULL DEFAULT '0' COMMENT '创建人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `update_by` int(11) NOT NULL DEFAULT '0' COMMENT '更新人',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uniq_roleid_menuid`(`role_id`, `menu_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COMMENT = '角色和菜单关联表';

INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (2, 2, 1, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (3, 2, 2, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (4, 2, 3, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (5, 2, 4, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (6, 2, 100, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (7, 2, 101, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (8, 2, 102, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (9, 2, 103, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (10, 2, 104, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (11, 2, 105, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (12, 2, 106, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (13, 2, 107, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (14, 2, 108, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (15, 2, 109, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (16, 2, 110, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (17, 2, 111, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (18, 2, 112, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (19, 2, 113, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (20, 2, 114, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (21, 2, 115, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (22, 2, 116, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (23, 2, 500, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (24, 2, 501, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (25, 2, 1000, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (26, 2, 1001, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (27, 2, 1002, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (28, 2, 1003, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (29, 2, 1004, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (30, 2, 1005, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (31, 2, 1006, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (32, 2, 1007, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (33, 2, 1008, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (34, 2, 1009, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (35, 2, 1010, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (36, 2, 1011, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (37, 2, 1012, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (38, 2, 1013, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (39, 2, 1014, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (40, 2, 1015, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (41, 2, 1016, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (42, 2, 1017, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (43, 2, 1018, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (44, 2, 1019, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (45, 2, 1020, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (46, 2, 1021, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (47, 2, 1022, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (48, 2, 1023, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (49, 2, 1024, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (50, 2, 1025, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (51, 2, 1026, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (52, 2, 1027, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (53, 2, 1028, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (54, 2, 1029, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (55, 2, 1030, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (56, 2, 1031, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (57, 2, 1032, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (58, 2, 1033, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (59, 2, 1034, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (60, 2, 1035, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (61, 2, 1036, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (62, 2, 1037, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (63, 2, 1038, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (64, 2, 1039, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (65, 2, 1040, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (66, 2, 1041, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (67, 2, 1042, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (68, 2, 1043, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (69, 2, 1044, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (70, 2, 1045, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (71, 2, 1046, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (72, 2, 1047, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (73, 2, 1048, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (74, 2, 1049, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (75, 2, 1050, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (76, 2, 1051, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (77, 2, 1052, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (78, 2, 1053, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (79, 2, 1054, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (80, 2, 1055, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (81, 2, 1056, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (82, 2, 1057, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (83, 2, 1058, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (84, 2, 1059, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (85, 2, 1060, '', now(), now());
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`, `remark`, `create_time`, `update_time`) VALUES (86, 2, 1061, '', now(), now());
