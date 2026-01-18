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
INSERT INTO sys_config (id, config_name, config_key, config_value, config_type, creator_id, creator, create_time,
                        updater_id, updater, update_time, remark)
VALUES (1, '用户管理-账号初始密码', 'sys.user.initPassword', 'hs@!23..', 'Y', 1, 'admin',
        now(), 1, 'admin',
        now(),
        '初始化密码 hs@!23..')
     , (2, '账号自助-是否开启用户注册功能', 'sys.account.registerUser', 'false', 'Y', 1, 'admin',
        now(), 1, 'admin',
        now(),
        '是否开启注册用户功能（true开启，false关闭）')
     , (3, '是否开启图形验证码', 'sys.account.captchaOnOff', 'false', 'Y', 1, 'admin',
        now(), 1, 'admin',
        now(),
        '是否开启图形验证码（true开启，false关闭）');

-- ----------------------------
-- 初始化-菜单信息表数据
-- ----------------------------
INSERT INTO sys_menu (id, create_time, creator, creator_id, update_time, updater, updater_id, component, icon,
                             is_cache, is_frame, menu_name, menu_type, order_num, parent_id, parent_name, "path", perms,
                             query, remark, status, visible)
VALUES (1, '2025-04-14 17:53:09.857', 'admin', 1, NULL, NULL, NULL, 'BasicLayout', NULL, NULL, NULL, '首页', 'M', 1, 0,
        NULL, '/', NULL, NULL, NULL, '0', NULL),
       (2, '2025-04-14 17:54:23.052', 'admin', 1, NULL, NULL, NULL, NULL, NULL, NULL, NULL, '政府大屏', 'C', NULL, 1,
        NULL, 'redirect-large-screen', NULL, NULL, NULL, '0', NULL),
       (3, '2025-04-14 17:54:52.117', 'admin', 1, NULL, NULL, NULL, 'BasicLayout', NULL, NULL, NULL, '运营情况', 'M', 2,
        0, NULL, '/operation', NULL, NULL, NULL, '0', NULL),
       (4, '2025-04-14 17:55:40.627', 'admin', 1, NULL, NULL, NULL, 'operation/busine-list/BusineList', NULL, NULL,
        NULL, '企业列表', 'C', 1, 3, NULL, 'busine-list', NULL, NULL, NULL, '0', NULL),
       (5, '2025-04-14 17:56:07.742', 'admin', 1, NULL, NULL, NULL, 'operation/task-phase/TaskPhase', NULL, NULL, NULL,
        '业务环节', 'C', 2, 3, NULL, 'task-phase', NULL, NULL, NULL, '0', NULL),
       (6, '2025-04-14 17:56:33.147', 'admin', 1, NULL, NULL, NULL, 'operation/vehicle-info/VehicleInfo', NULL, NULL,
        NULL, '车辆信息', 'C', 3, 3, NULL, 'vehicle-info', NULL, NULL, NULL, '0', NULL),
       (7, '2025-04-14 17:56:54.777', 'admin', 1, NULL, NULL, NULL, 'operation/fence-list/FenceList', NULL, NULL, NULL,
        '围栏列表', 'C', 4, 3, NULL, 'fence-list', NULL, NULL, NULL, '0', NULL),
       (8, '2025-04-14 17:57:52.987', 'admin', 1, NULL, NULL, NULL, 'BasicLayout', NULL, NULL, NULL, '审批', 'M', 3, 0,
        NULL, '/approval', NULL, NULL, NULL, '0', NULL),
       (9, '2025-04-14 17:59:01.707', 'admin', 1, NULL, NULL, NULL, 'approval/busine-approval/BusineApproval', NULL,
        NULL, NULL, '业务审批', 'C', NULL, 8, NULL, 'busine-approval', NULL, NULL, NULL, '0', NULL),
       (10, '2025-04-14 17:59:45.122', 'admin', 1, NULL, NULL, NULL, 'BasicLayout', NULL, NULL, NULL, '异常申述', 'M',
        4, 0, NULL, '/exception-description', NULL, NULL, NULL, '0', NULL),
       (11, '2025-04-14 18:00:44.458', 'admin', 1, NULL, NULL, NULL,
        'exception-description/exception-event/ExceptionEvent', NULL, NULL, NULL, '异常事件', 'C', NULL, 10, NULL,
        'exception-event', NULL, NULL, NULL, '0', NULL),
       (12, '2025-04-14 18:01:22.787', 'admin', 1, NULL, NULL, NULL, 'BasicLayout', NULL, NULL, NULL, '系统管理', 'M',
        5, 0, NULL, '/system', NULL, NULL, NULL, '0', NULL),
       (13, '2025-04-14 18:02:01.708', 'admin', 1, NULL, NULL, NULL, 'system/account/Account', NULL, NULL, NULL,
        '账号管理', 'C', 1, 12, NULL, 'account', NULL, NULL, NULL, '0', NULL),
       (14, '2025-04-14 18:02:19.203', 'admin', 1, NULL, NULL, NULL, 'system/role/Role', NULL, NULL, NULL, '角色管理',
        'C', 2, 12, null, 'role', NULL, NULL, NULL, '0', NULL),
       (15, '2025-04-14 18:02:39.762', 'admin', 1, NULL, NULL, NULL, 'system/base-type/BaseType', NULL, NULL, NULL,
        '基础类型', 'C', 3, 12, NULL, 'base-type', NULL, NULL, NULL, '0', NULL);

--字典类型
insert into sys_dict_type (id, create_time, creator, creator_id, update_time, updater, updater_id, dict_name, dict_type, remark, status)
values  (91, '2025-04-18 16:36:23.605587', null, null, null, null, null, '异常事件申诉状态', 'event_appeal_status', null, '0'),
        (92, '2025-04-18 16:36:24.115386', null, null, null, null, null, '任务日志文件类型', 'task_file_type', null, '0'),
        (93, '2025-04-18 16:36:24.590123', null, null, null, null, null, '围栏状态', 'wl_status', null, '0'),
        (94, '2025-04-18 16:36:25.061093', null, null, null, null, null, '企业类型', 'company_type', null, '0'),
        (95, '2025-04-18 16:36:25.419848', null, null, null, null, null, '企业资质上报状态', 'aptitude_report_status', null, '0'),
        (96, '2025-04-18 16:36:25.799965', null, null, null, null, null, '异常事件状态', 'event_status', null, '0'),
        (97, '2025-04-18 16:36:26.169854', null, null, null, null, null, '企业资质审核状态', 'aptitude_approval_status', null, '0'),
        (98, '2025-04-18 16:36:26.580371', null, null, null, null, null, '异常事件处理状态', 'event_process_status', null, '0'),
        (99, '2025-04-18 16:36:26.940112', null, null, null, null, null, '企业合规状态', 'company_status', null, '0'),
        (100, '2025-04-18 16:36:27.301825', null, null, null, null, null, '流程类型', 'flow_business_type', null, '0'),
        (101, '2025-04-18 16:36:27.769877', null, null, null, null, null, '业务类型', 'business_type', null, '0'),
        (102, '2025-04-18 16:36:28.455462', null, null, null, null, null, '任务状态', 'task_status', null, '0'),
        (103, '2025-04-18 16:36:29.016961', null, null, null, null, null, '异常事件上报状态', 'event_report_status', null, '0'),
        (104, '2025-04-18 16:36:29.400021', null, null, null, null, null, '企业资质情况', 'company_aptitude_status', null, '0'),
        (105, '2025-04-18 16:36:29.889915', null, null, null, null, null, '企业采集开关', 'company_switch', null, '0'),
        (106, '2025-04-18 16:36:30.257015', null, null, null, null, null, '任务日志校验码', 'task_data_validation', null, '0'),
        (107, '2025-03-28 17:26:03.981713', 'admin', 1, null, null, null, '任务类型', 'task_type', null, '0'),
        (108, '2025-03-28 17:26:03.981713', 'admin', 1, null, null, null, '任务周期', 'task_cycle', null, '0'),
        (110, '2025-04-23 15:54:11.334913', 'admin', 1, null, null, null, '任务日志异常类型', 'task_log_error_type', null, '0'),
        (20, '2025-03-28 17:22:10.288568', 'admin', 1, null, null, null, '流程状态', 'process_status', null, '0'),
        (21, '2025-03-28 17:19:08.714767', 'admin', 1, null, null, null, '围栏类型', 'wl_type', null, '0'),
        (3, '2025-03-28 17:09:33.081042', 'admin', 1, null, null, null, '车辆类型', 'car_type', null, '0'),
        (26, '2025-04-18 16:07:56.586065', 'admin', 1, '2025-04-25 16:18:21.535831', 'admin', 1, '子任务状态', 'task_child_status', null, '0');

--字典
insert into sys_dict_data (id, create_time, creator, creator_id, update_time, updater, updater_id, css_class, dict_label, dict_sort, dict_type, dict_value, is_default, list_class, remark, status)
values  (378, '2025-03-28 17:11:52.875680', 'admin', 1, null, null, null, null, '量产车', 0, 'car_type', '1001', '0', null, null, '0'),
        (367, '2025-04-02 10:05:37.023304', 'admin', 1, null, null, null, null, '采集任务', null, 'task_type', '401', null, null, null, '0'),
        (308, '2025-04-18 16:36:23.780043', null, null, null, null, null, null, '未申诉', 0, 'event_appeal_status', '0', 'N', null, null, '0'),
        (368, '2025-04-02 10:03:39.306544', 'admin', 1, null, null, null, null, '30', null, 'task_cycle', '501', null, null, null, '0'),
        (369, '2025-04-02 10:05:37.023304', 'admin', 1, null, null, null, null, '90', null, 'task_cycle', '502', null, null, null, '0'),
        (370, '2025-04-02 10:06:00.468083', 'admin', 1, null, null, null, null, '180', null, 'task_cycle', '503', null, null, null, '0'),
        (371, '2025-04-02 10:05:37.023304', 'admin', 1, null, null, null, null, '365', null, 'task_cycle', '504', null, null, null, '0'),
        (372, '2025-04-02 10:06:00.468083', 'admin', 1, null, null, null, null, ' 永久', null, 'task_cycle', '505', null, null, null, '0'),
        (373, '2025-04-02 10:06:00.468083', 'admin', 1, null, null, null, null, '混合任务', null, 'task_type', '402', null, null, null, '0'),
        (49, '2025-04-02 09:55:47.512354', 'admin', 1, null, null, null, null, '申请中', 0, 'process_status', '301', '0', null, null, '0'),
        (375, '2025-04-23 15:56:56.087299', 'admin', 1, null, null, null, null, '轨迹数据异常', null, 'task_log_error_type', '10', null, null, null, '0'),
        (376, '2025-04-23 15:57:05.529182', 'admin', 1, null, null, null, null, '视频数据异常', null, 'task_log_error_type', '20', null, null, null, '0'),
        (42, '2025-04-14 14:38:07.502177', 'admin', 1, null, null, null, null, '测试', null, null, 'ce', null, null, null, '0'),
        (43, '2025-04-14 15:05:06.742621', 'admin', 1, null, null, null, null, 'cesyx', null, null, 'ce_ce', null, null, null, '0'),
        (50, '2025-04-02 09:57:29.855192', 'admin', 1, null, null, null, null, '申请驳回', null, 'process_status', '302', null, null, null, '0'),
        (51, '2025-04-02 09:57:45.635310', 'admin', 1, null, null, null, null, '申请通过', null, 'process_status', '303', null, null, null, '0'),
        (52, '2025-03-28 17:11:52.875680', 'admin', 1, null, null, null, null, '众包1.0', 0, 'wl_type', '101', '0', null, null, '0'),
        (53, '2025-03-28 18:04:56.541968', 'admin', 1, null, null, null, null, '众包2.0', 1, 'wl_type', '102', '0', null, null, '0'),
        (54, '2025-03-28 18:17:01.061016', 'admin', 1, null, null, null, null, '其他', 2, 'wl_type', '103', null, null, null, '0'),
        (328, '2025-04-18 16:36:26.415580', null, null, null, null, null, null, '不合规', 0, 'aptitude_approval_status', '2', 'N', null, null, '0'),
        (329, '2025-04-18 16:36:26.740344', null, null, null, null, null, null, '未处理', 0, 'event_process_status', '0', 'N', null, null, '0'),
        (330, '2025-04-18 16:36:26.790029', null, null, null, null, null, null, '已处理', 0, 'event_process_status', '1', 'N', null, null, '0'),
        (331, '2025-04-18 16:36:27.089963', null, null, null, null, null, null, '异常', 0, 'company_status', '0', 'N', null, null, '0'),
        (332, '2025-04-18 16:36:27.136804', null, null, null, null, null, null, '合规', 0, 'company_status', '1', 'N', null, null, '0'),
        (333, '2025-04-18 16:36:27.455345', null, null, null, null, null, null, '电子围栏', 0, 'flow_business_type', 'electronic_fence', 'N', null, null, '0'),
        (334, '2025-04-18 16:36:27.505376', null, null, null, null, null, null, '任务', 0, 'flow_business_type', 'task', 'N', null, null, '0'),
        (335, '2025-04-18 16:36:27.555317', null, null, null, null, null, null, '企业资质审批', 0, 'flow_business_type', 'company', 'N', null, null, '0'),
        (336, '2025-04-18 16:36:27.609988', null, null, null, null, null, null, '异常申诉审批', 0, 'flow_business_type', 'event_appeal', 'N', null, null, '0'),
        (337, '2025-04-18 16:36:27.925449', null, null, null, null, null, null, '采集', 0, 'business_type', '1', 'N', null, null, '0'),
        (338, '2025-04-18 16:36:27.974955', null, null, null, null, null, null, '处理', 0, 'business_type', '2', 'N', null, null, '0'),
        (339, '2025-04-18 16:36:28.030338', null, null, null, null, null, null, '存储', 0, 'business_type', '3', 'N', null, null, '0'),
        (340, '2025-04-18 16:36:28.080511', null, null, null, null, null, null, '传输', 0, 'business_type', '4', 'N', null, null, '0'),
        (341, '2025-04-18 16:36:28.145469', null, null, null, null, null, null, '使用', 0, 'business_type', '5', 'N', null, null, '0'),
        (342, '2025-04-18 16:36:28.204888', null, null, null, null, null, null, '分享', 0, 'business_type', '6', 'N', null, null, '0'),
        (343, '2025-04-18 16:36:28.261274', null, null, null, null, null, null, '出境', 0, 'business_type', '7', 'N', null, null, '0'),
        (344, '2025-04-18 16:36:28.309932', null, null, null, null, null, null, '销毁', 0, 'business_type', '8', 'N', null, null, '0'),
        (345, '2025-04-18 16:36:28.616812', null, null, null, null, null, null, '未初始化', 0, 'task_status', '601', 'N', null, null, '0'),
        (346, '2025-04-18 16:36:28.670194', null, null, null, null, null, null, '审批中', 0, 'task_status', '602', 'N', null, null, '0'),
        (347, '2025-04-18 16:36:28.720335', null, null, null, null, null, null, '待进行', 0, 'task_status', '603', 'N', null, null, '0'),
        (348, '2025-04-18 16:36:28.765409', null, null, null, null, null, null, '进行中', 0, 'task_status', '604', 'N', null, null, '0'),
        (349, '2025-04-18 16:36:28.820600', null, null, null, null, null, null, '已暂停', 0, 'task_status', '605', 'N', null, null, '0'),
        (350, '2025-04-18 16:36:28.875382', null, null, null, null, null, null, '已结束', 0, 'task_status', '606', 'N', null, null, '0'),
        (351, '2025-04-18 16:36:29.170355', null, null, null, null, null, null, '未上报', 0, 'event_report_status', '0', 'N', null, null, '0'),
        (352, '2025-04-18 16:36:29.225435', null, null, null, null, null, null, '已上报', 0, 'event_report_status', '1', 'N', null, null, '0'),
        (353, '2025-04-18 16:36:29.560606', null, null, null, null, null, null, '未上传', 0, 'company_aptitude_status', '-1', 'N', null, null, '0'),
        (354, '2025-04-18 16:36:29.615461', null, null, null, null, null, null, '待审核', 0, 'company_aptitude_status', '0', 'N', null, null, '0'),
        (355, '2025-04-18 16:36:29.669904', null, null, null, null, null, null, '合规', 0, 'company_aptitude_status', '1', 'N', null, null, '0'),
        (356, '2025-04-18 16:36:29.721809', null, null, null, null, null, null, '异常', 0, 'company_aptitude_status', '2', 'N', null, null, '0'),
        (357, '2025-04-18 16:36:30.055480', null, null, null, null, null, null, '关', 0, 'company_switch', '0', 'N', null, null, '0'),
        (358, '2025-04-18 16:36:30.106586', null, null, null, null, null, null, '开', 0, 'company_switch', '1', 'N', null, null, '0'),
        (359, '2025-04-18 16:36:30.426242', null, null, null, null, null, null, '车辆违规采集', 0, 'task_data_validation', '900', 'N', null, null, '0'),
        (360, '2025-04-18 16:36:30.475462', null, null, null, null, null, null, '采集轨迹点没有在围栏范围', 0, 'task_data_validation', '1000', 'N', null, null, '0'),
        (361, '2025-04-18 16:36:30.525047', null, null, null, null, null, null, '轨迹点没有进行加偏', 0, 'task_data_validation', '1001', 'N', null, null, '0'),
        (362, '2025-04-18 16:36:30.586129', null, null, null, null, null, null, '轨迹错误', 0, 'task_data_validation', '1002', 'N', null, null, '0'),
        (379, '2025-03-28 18:04:56.541968', 'admin', 1, null, null, null, null, '测试车', 0, 'car_type', '1002', '0', null, null, '0'),
        (380, '2025-03-28 18:17:01.061016', 'admin', 1, null, null, null, null, '商用车', null, 'car_type', '1003', null, null, null, '0'),
        (381, '2025-04-25 16:14:07.216847', 'admin', 1, null, null, null, null, '异常', null, null, '0', null, null, null, '1'),
        (382, '2025-04-25 16:14:15.055810', 'admin', 1, null, null, null, null, '正常', null, null, '1', null, null, null, '1'),
        (383, '2025-04-25 16:14:58.876376', 'admin', 1, null, null, null, null, '异常', null, null, '0', null, null, null, '1'),
        (384, '2025-04-25 16:15:05.616877', 'admin', 1, null, null, null, null, '正常', null, null, '1', null, null, null, '1'),
        (385, '2025-04-25 16:15:16.115134', 'admin', 1, null, null, null, null, '正常', null, null, '1', null, null, null, '1'),
        (386, '2025-04-25 16:15:23.403786', 'admin', 1, null, null, null, null, '异常', null, null, '0', null, null, null, '1'),
        (309, '2025-04-18 16:36:23.844950', null, null, null, null, null, null, '已申诉', 0, 'event_appeal_status', '3', 'N', null, null, '0'),
        (310, '2025-04-18 16:36:23.904914', null, null, null, null, null, null, '申诉成功', 0, 'event_appeal_status', '1', 'N', null, null, '0'),
        (311, '2025-04-18 16:36:23.965003', null, null, null, null, null, null, '申诉失败', 0, 'event_appeal_status', '2', 'N', null, null, '0'),
        (312, '2025-04-18 16:36:24.279946', null, null, null, null, null, null, '轨迹', 0, 'task_file_type', '300', 'N', null, null, '0'),
        (313, '2025-04-18 16:36:24.335204', null, null, null, null, null, null, '图片', 0, 'task_file_type', '301', 'N', null, null, '0'),
        (314, '2025-04-18 16:36:24.388589', null, null, null, null, null, null, '视频', 0, 'task_file_type', '302', 'N', null, null, '0'),
        (315, '2025-04-18 16:36:24.435405', null, null, null, null, null, null, '点云', 0, 'task_file_type', '303', 'N', null, null, '0'),
        (317, '2025-04-18 16:36:24.810346', null, null, null, null, null, null, '已使用', 0, 'wl_status', '202', 'N', null, null, '0'),
        (318, '2025-04-18 16:36:24.864931', null, null, null, null, null, null, '未使用', 0, 'wl_status', '203', 'N', null, null, '0'),
        (320, '2025-04-18 16:36:25.205817', null, null, null, null, null, null, '车企', 0, 'company_type', '1000', 'N', null, null, '0'),
        (321, '2025-04-18 16:36:25.269943', null, null, null, null, null, null, '服务商', 0, 'company_type', '1001', 'N', null, null, '0'),
        (322, '2025-04-18 16:36:25.589862', null, null, null, null, null, null, '未报备', 0, 'aptitude_report_status', '0', 'N', null, null, '0'),
        (323, '2025-04-18 16:36:25.638742', null, null, null, null, null, null, '已报备', 0, 'aptitude_report_status', '1', 'N', null, null, '0'),
        (324, '2025-04-18 16:36:25.974904', null, null, null, null, null, null, '异常', 0, 'event_status', '0', 'N', null, null, '0'),
        (325, '2025-04-18 16:36:26.024930', null, null, null, null, null, null, '正常', 0, 'event_status', '1', 'N', null, null, '0'),
        (326, '2025-04-18 16:36:26.311187', null, null, null, null, null, null, '待审核', 0, 'aptitude_approval_status', '0', 'N', null, null, '0'),
        (327, '2025-04-18 16:36:26.360016', null, null, null, null, null, null, '合规', 0, 'aptitude_approval_status', '1', 'N', null, null, '0'),
        (363, '2025-04-18 16:36:30.635623', null, null, null, null, null, null, '视频没有进行脱密', 0, 'task_data_validation', '2000', 'N', null, null, '0'),
        (364, '2025-04-18 16:36:30.684922', null, null, null, null, null, null, '视频没有进行加密', 0, 'task_data_validation', '2001', 'N', null, null, '0'),
        (365, '2025-04-18 16:36:30.741606', null, null, null, null, null, null, '图片没有进行脱密', 0, 'task_data_validation', '3000', 'N', null, null, '0'),
        (366, '2025-04-18 16:36:30.800229', null, null, null, null, null, null, '图片没有进行加密', 0, 'task_data_validation', '3001', 'N', null, null, '0'),
        (374, '2025-04-23 15:55:40.300757', 'admin', 1, null, null, null, null, '全局异常', null, 'task_log_error_type', '90', null, null, null, '0'),
        (377, '2025-04-23 15:57:11.992355', 'admin', 1, null, null, null, null, '图片数据异常', null, 'task_log_error_type', '30', null, null, null, '0'),
        (387, '2025-04-25 16:17:17.896849', 'admin', 1, null, null, null, null, '异常', null, null, '0', null, null, null, '1'),
        (388, '2025-04-25 16:18:13.746793', 'admin', 1, null, null, null, null, '正常', null, null, '1', null, null, null, '1'),
        (389, '2025-04-25 16:18:36.579252', 'admin', 1, null, null, null, null, '正常', null, 'task_child_status', '1', null, null, null, '1'),
        (390, '2025-04-25 16:18:44.987714', 'admin', 1, null, null, null, null, '异常', null, 'task_child_status', '0', null, null, null, '1');

--流程
insert into flow_config (id, workflow_code, node_code, node_name, approve_user_id, create_time, creator, creator_id, update_time, updater, updater_id, company_id, approve_role)
values  (1, 'common_workflow', 'Draft', '起草', -1, '2025-03-26 17:11:10.000000', null, null, null, null, null, 1, null),
        (2, 'common_workflow', 'node_1', '节点1', 1, '2025-03-26 17:11:10.000000', null, null, null, null, null, 1, 'admin');