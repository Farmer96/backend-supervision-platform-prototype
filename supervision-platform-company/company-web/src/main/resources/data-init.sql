
-- ----------------------------
-- 初始化-用户信息表数据
-- ----------------------------
insert into sys_user (id, dept_id, user_name, nick_name, email, avatar, phonenumber, password, sex, status, del_flag,
                      login_ip, login_date, creator_id, creator, create_time, updater_id, updater, update_time, remark)
values (1, null, 'admin', 'admin', 'system@howso.cn', null, '11111111111',
        '$2a$10$KKaacyoEw.Rf1pINBUlgMOE/f2ByEW4ECXMpnboLABGLRuuqOL8Ai', '1', '0', '0', '127.0.0.1', null, 1, 'admin',
        now(), 1, 'admin',
        now(), '管理员');

-- ----------------------------
-- 初始化-角色信息表数据
-- ----------------------------
insert into sys_role (id, role_name, role_key, role_sort, data_scope, menu_check_strictly, dept_check_strictly, status,
                      del_flag, creator_id, creator, create_time, updater_id, updater, update_time,
                      remark)
values ('1', '超级管理员', 'admin', 1, 1, true, true, '0', '0', 1, 'admin',
        now(), 1, 'admin',
        now(), '超级管理员');

-- ----------------------------
-- 初始化-用户和角色关联表数据
-- ----------------------------
insert into sys_user_role
values ('1', '1');

-- ----------------------------
-- 初始化-配置
-- ----------------------------
INSERT INTO "public"."sys_config" ("id", "create_time", "creator", "creator_id", "is_del", "update_time", "updater", "updater_id", "config_key", "config_name", "config_type", "config_value", "remark") VALUES (1, '2025-10-09 07:41:33.705813', 'admin', 1, NULL, '2025-10-09 07:41:33.705813', 'admin', 1, 'sys.user.initPassword', '用户管理-账号初始密码', 'Y', 'hs@!23..', '初始化密码 hs@!23..');
INSERT INTO "public"."sys_config" ("id", "create_time", "creator", "creator_id", "is_del", "update_time", "updater", "updater_id", "config_key", "config_name", "config_type", "config_value", "remark") VALUES (2, '2025-10-09 07:41:33.705813', 'admin', 1, NULL, '2025-10-28 18:02:03.056374', 'admin', 1, 'car.collect.duration', '车辆采集有效数据时长', 'Y', '2', '配置车辆采集有效数据时长（大于等于配置的采集时长，单位秒）');
INSERT INTO "public"."sys_config" ("id", "create_time", "creator", "creator_id", "is_del", "update_time", "updater", "updater_id", "config_key", "config_name", "config_type", "config_value", "remark") VALUES (4, '2025-10-09 07:41:33.705813', 'admin', 1, NULL, '2025-10-28 18:03:21.107316', 'admin', 1, 'task.error.count', '任务累计异常次数判断', 'Y', '20', '判断任务累计次数，超过配置次数暂停任务');
INSERT INTO "public"."sys_config" ("id", "create_time", "creator", "creator_id", "is_del", "update_time", "updater", "updater_id", "config_key", "config_name", "config_type", "config_value", "remark") VALUES (3, '2025-10-09 07:41:33.705813', 'admin', 1, NULL, '2025-10-28 18:03:23.280969', 'admin', 1, 'car.error.count', '车辆状态采集判断', 'Y', '5', '车辆异常次数超过配置值，则停止采集');
INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, creator_id, creator, create_time,
                        updater_id, updater, update_time, remark)
VALUES  (5, '是否开启图形验证码', 'sys.account.captchaOnOff', 'false', 'Y', 1, 'admin',
        now(), 1, 'admin',
        now(),
        '是否开启图形验证码（true开启，false关闭）');

-- ----------------------------
-- 初始化-菜单信息表数据
-- ----------------------------
insert into sys_menu (id, menu_name, parent_id, order_num, path, component, query, is_frame, is_cache, menu_type,
                      visible, status, perms, icon,
                      creator_id, creator, create_time, updater_id, updater, update_time, remark)
values ('1', '企业大屏', '0', '1', '', null, '', 1, 1, 'M', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('11', '企业大屏', '1', '1', 'screen', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('2', '系统设置', '0', '2', '', null, '', 1, 1, 'M', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('21', '账号管理', '2', '1', 'user', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('22', '角色管理', '2', '2', 'role', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('23', '基础类型', '2', '3', 'baseType', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('24', '企业资质', '2', '4', 'qualification', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('3', '业务总览', '0', '3', '', null, '', 1, 1, 'M', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('31', '合规监管', '3', '1', 'supervisionReports', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('32', '车辆管理', '3', '2', 'vehicleList', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('34', '电子围栏', '3', '3', 'electronicFence', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('4', '任务管理', '0', '4', '', null, '', 1, 1, 'M', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('41', '任务列表', '4', '1', 'taskList', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('5', '异常申诉', '0', '5', '', null, '', 1, 1, 'M', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
       ('51', '异常管理', '5', '1', 'exceptionList', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
        ('52', '审查预警', '5', '2', 'review', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), ''),
        ('54', '审查报告', '5', '3', 'reviewReport', null, '', 1, 1, 'C', '0', '0', '', 'system', 1, 'admin', now(), 1, 'admin',
        now(), '');

                

-----
        ---任务表task_sequence
-----
CREATE TABLE IF NOT EXISTS task_sequence
(
    task_type character varying(2) COLLATE pg_catalog."default" NOT NULL,
    date_str character varying(8) COLLATE pg_catalog."default" NOT NULL,
    current_value integer DEFAULT 0,
    CONSTRAINT task_sequence_pkey PRIMARY KEY (task_type, date_str)
)

insert into sys_dict_type (create_time, creator, creator_id,dict_name, dict_type, remark, status)
        values  ('2025-03-28 17:19:08.714767','admin',1,'围栏类型','wl_type','',0);

insert into sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type, dict_value, is_default, status)
	VALUES ('2025-03-28 17:11:52.87568','admin',1,'政府下发围栏',0,'wl_type',101,0,0);
        
insert into sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type, dict_value, is_default, status)
	VALUES ('2025-03-28 18:04:56.541968','admin',1,'自建围栏',1,'wl_type',102,0,0);


insert into sys_dict_type (create_time, creator, creator_id,dict_name, dict_type, remark, status)
values  ('2025-03-28 17:19:08.714767','admin',1,'围栏类型1','wl_type_1','',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 09:59:56.836981','admin',1,'众包1.0-1000',0,'wl_type_1',0,1020,'102',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:00:06.147892','admin',1,'众包2.0-2000',0,'wl_type_1',0,'1021','102',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:00:25.317744','admin',1,'全量轨迹-3001',0,'wl_type_1',0,'1022','102',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:00:43.120285','admin',1,'ADR场景围栏-400X',0,'wl_type_1',0,'1023','102',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:01:02.176653','admin',1,'腾讯采集-600X',0,'wl_type_1',0,'1024','102',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-24 16:14:30.504996','admin',1,'重庆主城',0,'wl_type_1',0,'1010','101',0);



insert into sys_dict_type (create_time, creator, creator_id,dict_name, dict_type,status)
values  ('2025-03-28 17:19:08.714767','admin',1,'围栏类型2','wl_type_2',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'6002-C2L语义采集',0,'wl_type_2',0,'102402','1024',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:45.478887','admin',1,'6003-C2L视频采集',0,'wl_type_2',0,'102403','1024',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:06:47.736822','admin',1,'6001-C2L图像',0,'wl_type_2',0,'102401','1024',0);


insert into sys_dict_type (create_time, creator, creator_id,dict_name, dict_type, remark, status)
        values  ('2025-03-28 17:19:08.714767','admin',1,'文件类型','file_type','',0);

insert into sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type, dict_value, is_default, status)
	VALUES ('2025-03-28 17:11:52.87568','admin',1,'测绘资质证书',0,'file_type',1,0,0);
        
insert into sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type, dict_value, is_default, status)
	VALUES ('2025-03-28 18:04:56.541968','admin',1,'技术检验报告',1,'file_type',2,0,0);

insert into sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type, dict_value, is_default, status)
	VALUES ('2025-03-28 18:04:56.541968','admin',1,'合规技术方案',2,'file_type',3,0,0);

insert into sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type, dict_value, is_default, status)
	VALUES ('2025-03-28 18:04:56.541968','admin',1,'其他资质证书',3,'file_type',4,0,0);


insert into sys_dict_type (create_time, creator, creator_id,dict_name, dict_type,status)
values  ('2025-03-28 17:19:08.714767','admin',1,'任务优先级','problem_priority',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'高',0,'problem_priority',1,'1','',0);
insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'中',1,'problem_priority',2,'2','',0);
insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'低',2,'problem_priority',3,'3','',0);



insert into sys_dict_type (create_time, creator, creator_id,dict_name, dict_type,status)
values  ('2025-03-28 17:19:08.714767','admin',1,'报告类型','report_type',0);

insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'采集合规审查',0,'report_type',1,'1','',0);
insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'传输合规审查',0,'report_type',1,'2','',0);
insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'存储合规审查',0,'report_type',1,'3','',0);
insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'处理合规审查',0,'report_type',1,'4','',0);
insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'使用合规审查',0,'report_type',1,'5','',0);
insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'共享合规审查',0,'report_type',1,'6','',0);
insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'出境合规审查',0,'report_type',1,'7','',0);
insert into  sys_dict_data(create_time, creator, creator_id, dict_label, dict_sort, dict_type,is_default,dict_value, remark,status)
	VALUES ('2025-04-17 10:07:10.714919','admin',1,'销毁合规审查',0,'report_type',1,'8','',0);