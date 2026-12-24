-- 本地联调短信配置：手机号修改（MEMBER_UPDATE_MOBILE, scene=2）、手机号注册（MEMBER_REGISTER, scene=5）
-- 本地关闭真实短信发送，验证码固定为 9999（见 application.yaml yudao.sms-code.begin-code/end-code）
INSERT INTO system_sms_channel (id, signature, code, status, remark, api_key, api_secret, creator, updater, deleted)
SELECT 1, 'Ome', 'DEBUG_DING_TALK', 0, '本地调试短信渠道', 'local-debug-key', 'local-debug-secret', '1', '1', b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_sms_channel WHERE id = 1);

INSERT INTO system_sms_template (id, type, status, code, name, content, params, remark, api_template_id, channel_id, channel_code, creator, updater, deleted)
SELECT 1, 1, 0, 'user-update-mobile', '修改手机号验证码', '您的验证码是{code}，用于修改手机号', '["code"]', '本地调试模板', '', 1, 'DEBUG_DING_TALK', '1', '1', b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_sms_template WHERE code = 'user-update-mobile');

INSERT INTO system_sms_template (id, type, status, code, name, content, params, remark, api_template_id, channel_id, channel_code, creator, updater, deleted)
SELECT 2, 1, 0, 'user-sms-register', '手机号注册验证码', '您的验证码是{code}，用于注册账号', '["code"]', '本地调试模板', '', 1, 'DEBUG_DING_TALK', '1', '1', b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_sms_template WHERE code = 'user-sms-register');

INSERT INTO system_sms_template (id, type, status, code, name, content, params, remark, api_template_id, channel_id, channel_code, creator, updater, deleted)
SELECT 3, 1, 0, 'user-sms-login', '手机号登录验证码', '您的验证码是{code}，用于登录账号', '["code"]', '本地调试模板', '', 1, 'DEBUG_DING_TALK', '1', '1', b'0'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM system_sms_template WHERE code = 'user-sms-login');
