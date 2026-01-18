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

