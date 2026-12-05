package com.pivothub.business.ym.service.impl;

import com.pivothub.business.ym.service.BusinessYmAuthService;
import com.pivothub.common.exception.AuthException;
import com.pivothub.common.exception.BusinessException;
import com.pivothub.common.feign.SystemMailClient;
import com.pivothub.common.feign.SystemUserClient;
import com.pivothub.commoncore.config.AuthConfig;
import com.pivothub.commoncore.enums.MailCodeScene;
import com.pivothub.commoncore.constants.redis.BusinessRedisConstants;
import com.pivothub.commoncore.util.CacheUtil;
import com.pivothub.commoncore.util.JWTUtil;
import com.pivothub.pojo.dto.system.feign.MailCodeDto;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@Service
public class BusinessYmAuthServiceImpl implements BusinessYmAuthService {
    private static final String TOKEN_TYPE = "ym";

    @Autowired
    private CacheUtil cacheUtil;
    @Autowired
    private AuthConfig authConfig;
    @Autowired
    @Lazy
    private SystemMailClient mailClient;
    @Autowired
    @Lazy
    private SystemUserClient userClient;

    @Override
    public void sendCode(String email) {
        String normalizedEmail = normalizeEmail(email);
        String rateKey = BusinessRedisConstants.YM_MAIL_RATE_LIMIT_KEY_PREFIX + normalizedEmail;
        Long sendCount = cacheUtil.increment(rateKey);
        if (Long.valueOf(1L).equals(sendCount)) {
            cacheUtil.expire(rateKey, BusinessRedisConstants.YM_MAIL_RATE_TTL_SECONDS, TimeUnit.SECONDS);
        }
        if (sendCount == null || sendCount > 1L) {
            throw new BusinessException(400, "验证码发送过于频繁");
        }

        String code = String.format(Locale.ROOT, "%06d", ThreadLocalRandom.current().nextInt(1_000_000));
        String codeKey = BusinessRedisConstants.YM_MAIL_CODE_KEY_PREFIX + normalizedEmail;
        cacheUtil.setHash(codeKey, Map.of("code", code),
                BusinessRedisConstants.YM_MAIL_CODE_TTL_MINUTES, TimeUnit.MINUTES);
        try {
            MailCodeDto dto = new MailCodeDto();
            dto.setEmail(normalizedEmail);
            dto.setScene(MailCodeScene.YM_LOGIN.getValue());
            dto.setCode(code);
            dto.setTtlMinutes(BusinessRedisConstants.YM_MAIL_CODE_TTL_MINUTES);
            if (!Boolean.TRUE.equals(mailClient.sendCodeMail(dto))) {
                throw new BusinessException(503, "验证码邮件发送失败");
            }
        } catch (Exception ex) {
            cacheUtil.deleteIfExists(codeKey);
            cacheUtil.deleteIfExists(rateKey);
            throw new BusinessException(503, "验证码邮件发送失败");
        }
    }

    @Override
    public String login(String email, String code) {
        String normalizedEmail = normalizeEmail(email);
        if (!StringUtils.hasText(code)) {
            throw new BusinessException(400, "验证码不能为空");
        }
        String codeKey = BusinessRedisConstants.YM_MAIL_CODE_KEY_PREFIX + normalizedEmail;
        Object storedValue = cacheUtil.getHash(codeKey).get("code");
        String storedCode = storedValue == null ? null : storedValue.toString();
        if (storedCode == null || !storedCode.equals(code.trim())) {
            recordLoginFailure(normalizedEmail);
            throw new BusinessException(400, "验证码错误或已过期");
        }
        requireEnabledSystemUser(normalizedEmail);
        if (!cacheUtil.deleteIfExists(codeKey)) {
            throw new BusinessException(400, "验证码错误或已过期");
        }
        cacheUtil.deleteIfExists(BusinessRedisConstants.YM_LOGIN_FAILURE_KEY_PREFIX + normalizedEmail);
        Map<String, Object> claims = new HashMap<>();
        claims.put("tokenType", TOKEN_TYPE);
        return JWTUtil.generateToken(normalizedEmail, authConfig.getYmJwtTtl(), authConfig.getYmJwtSecret(), claims);
    }

    @Override
    public String parseEmail(String token) {
        String secret = authConfig.getYmJwtSecret();
        try {
            Claims claims = JWTUtil.parseToken(token, secret);
            if (!TOKEN_TYPE.equals(claims.get("tokenType", String.class))) {
                throw new AuthException("令牌类型无效");
            }
            return normalizeEmail(claims.getSubject());
        } catch (AuthException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AuthException("身份认证失败", ex);
        }
    }

    /** 去除邮箱首尾空白并转为小写，检查 @ 前后均有内容。 */
    private String normalizeEmail(String email) {
        if (!StringUtils.hasText(email)) {
            throw new BusinessException(400, "邮箱不能为空");
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        int at = normalized.indexOf('@');
        if (at <= 0 || at == normalized.length() - 1) {
            throw new BusinessException(400, "邮箱格式不正确");
        }
        return normalized;
    }

    /** 按邮箱累计验证码校验失败次数，从首次失败开始计时，窗口内达到上限时删除当前验证码。 */
    private void recordLoginFailure(String normalizedEmail) {
        String failureKey = BusinessRedisConstants.YM_LOGIN_FAILURE_KEY_PREFIX + normalizedEmail;
        Long failureCount = cacheUtil.increment(failureKey);
        if (Long.valueOf(1L).equals(failureCount)) {
            cacheUtil.expire(failureKey, BusinessRedisConstants.YM_MAIL_CODE_TTL_MINUTES, TimeUnit.MINUTES);
        }
        if (failureCount != null && failureCount >= BusinessRedisConstants.YM_LOGIN_FAILURE_LIMIT) {
            cacheUtil.deleteIfExists(BusinessRedisConstants.YM_MAIL_CODE_KEY_PREFIX + normalizedEmail);
            throw new BusinessException(400, "验证码尝试次数过多");
        }
    }

    /** 按邮箱查询系统账号，仅允许已启用的账号登录。 */
    private void requireEnabledSystemUser(String normalizedEmail) {
        try {
            if (!Boolean.TRUE.equals(userClient.existsEnabledUserByEmail(normalizedEmail))) {
                throw new BusinessException(403, "该邮箱未绑定可用的系统账号");
            }
        } catch (BusinessException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            throw new BusinessException(503, "系统账号校验服务不可用");
        }
    }
}
