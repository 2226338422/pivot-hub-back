package com.pivothub.commoncore.constants.redis;

/** system 认证、用户资料和邮箱验证码 Redis key 常量。 */
public class SystemRedisConstants {
    public static final String KEY_SYSTEM_UNITE_PREFIX = "pivot:system:";
    /** Web/App 登录会话 key 前缀，后接 clientType:userId。 */
    public static final String AUTH_SESSION_KEY_PREFIX = KEY_SYSTEM_UNITE_PREFIX + "auth:session:";
    /** 不区分 Web/App 的用户资料 key 前缀，后接 userId。 */
    public static final String USER_PROFILE_KEY_PREFIX = KEY_SYSTEM_UNITE_PREFIX + "user:";
    /** 邮箱验证码辅助 key 前缀，后接 scene:email。 */
    public static final String MAIL_CODE_KEY_PREFIX = KEY_SYSTEM_UNITE_PREFIX + "mail:code:";
    /** 邮箱验证码发送限流 key 前缀，后接 email。 */
    public static final String MAIL_CODE_RATE_LIMIT_KEY_PREFIX = KEY_SYSTEM_UNITE_PREFIX + "mail:rate:";
    public static final String QUICK_LOGIN_ATTEMPTS = KEY_SYSTEM_UNITE_PREFIX + "auth:quick-login:attempts";
    public static final Long MAIL_CODE_TTL = 5L;
    /** 邮件模板缓存 key 前缀，后接模板编码。 */
    public static final String MAIL_TEMPLATE_KEY_PREFIX = KEY_SYSTEM_UNITE_PREFIX + "mail:template:";
    /** 邮件模板缓存时长，单位：小时。 */
    public static final Long MAIL_TEMPLATE_TTL_HOURS = 6L;
    /** 通知投递锁 key 前缀，后接 eventId:userId:channel。 */
    public static final String NOTIFY_DELIVERY_LOCK_KEY_PREFIX = KEY_SYSTEM_UNITE_PREFIX + "notify:delivery:";
}
