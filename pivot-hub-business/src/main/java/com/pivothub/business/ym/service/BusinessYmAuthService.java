package com.pivothub.business.ym.service;

public interface BusinessYmAuthService {
    /**
     * 向指定邮箱发送 ym 登录验证码。
     *
     * @param email 登录邮箱
     */
    void sendCode(String email);

    /**
     * 使用邮箱验证码登录并签发 ym Token。
     *
     * @param email 登录邮箱
     * @param code 邮箱验证码
     * @return ym 访问 Token
     */
    String login(String email, String code);

    /**
     * 校验 ym Token 并解析已认证邮箱。
     *
     * @param token ym 访问 Token
     * @return 规范化邮箱
     */
    String parseEmail(String token);
}
