package com.pivothub.system.service.impl;

import org.springframework.beans.factory.annotation.Autowired;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.pivothub.common.exception.AuthException;
import com.pivothub.commoncore.config.AuthConfig;
import com.pivothub.commoncore.constants.auth.TokenConstants;
import com.pivothub.commoncore.constants.redis.SystemRedisConstants;
import com.pivothub.commoncore.util.CacheUtil;
import com.pivothub.commoncore.util.JWTUtil;
import com.pivothub.commoncore.util.SecureEncryptionUtil;
import com.pivothub.pojo.dto.system.EmailLoginDto;
import com.pivothub.pojo.dto.system.TokenDto;
import com.pivothub.commoncore.enums.ClientType;
import com.pivothub.pojo.po.system.SysUser;
import com.pivothub.pojo.po.system.SysRole;
import com.pivothub.pojo.vo.TokenVo;
import com.pivothub.system.service.AuthSessionService;
import com.pivothub.system.service.SystemAuthService;
import com.pivothub.system.service.SystemConfigService;
import com.pivothub.pojo.dto.redis.system.TokenRedisDto;
import com.pivothub.system.mapper.SysUserMapper;
import com.pivothub.system.mapper.SysRoleMapper;
import com.pivothub.system.service.MailCodeService;
import com.pivothub.system.service.UserProfileService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.pivothub.commoncore.constants.system.SystemSettingsConstants.QUICK_CODE;
import static com.pivothub.commoncore.constants.system.SystemSettingsConstants.QUICK_EMAILS;
import static com.pivothub.commoncore.constants.system.SystemSettingsConstants.QUICK_ENABLED;

@Service
public class SystemAuthServiceImpl implements SystemAuthService {
    @Autowired
    private AuthConfig authConfig;
    @Autowired
    private AuthSessionService authSessionService;
    @Autowired
    private MailCodeService mailCodeService;
    @Autowired
    private SystemConfigService systemConfigService;
    @Autowired
    private CacheUtil cacheUtil;
    @Autowired
    private UserProfileService userProfileService;
    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TokenVo loginByEmail(EmailLoginDto dto) {
        String email = normalizeEmail(dto.getEmail());
        ClientType clientType = ClientType.fromValue(dto.getClientType());
        boolean mailVerified = mailCodeService.verifyAndConsume(email, "login", dto.getCode());
        if (!mailVerified && !matchesQuickLogin(email, dto.getCode())) {
            throw new IllegalArgumentException("验证码错误或已过期");
        }
        SysUser user = userMapper.selectByEmail(email);
        if (!mailVerified && (user == null || !email.equalsIgnoreCase(user.getEmail()))) {
            throw new IllegalArgumentException("验证码错误或已过期");
        }
        if (user == null) {
            user = registerByEmail(email);
        }
        assertEnabled(user);
        TokenRedisDto pair = issue(user.getUuid(), clientType);
        authSessionService.replaceLogin(user.getUuid(), clientType, pair.getAccessToken(), pair.getRefreshToken(), user);
        userProfileService.refreshCache(user.getUuid());
        return toVo(pair, clientType);
    }

    @Override
    public boolean matchesQuickLogin(String email, String code) {
        if (!StringUtils.hasText(email) || code == null || !code.matches("[0-9]{6}")) {
            return false;
        }
        if (!"true".equals(systemConfigService.getConfigValue(QUICK_ENABLED))) {
            return false;
        }
        String emails = systemConfigService.getConfigValue(QUICK_EMAILS);
        if (!StringUtils.hasText(emails)) {
            return false;
        }
        String normalizedEmail = normalizeEmail(email);
        if (Arrays.stream(emails.split(",")).map(String::trim).noneMatch(normalizedEmail::equalsIgnoreCase)) {
            return false;
        }
        String configuredCode = systemConfigService.getConfigValue(QUICK_CODE);
        if (configuredCode == null || !configuredCode.matches("[0-9]{6}")) {
            return false;
        }
        String key = SystemRedisConstants.QUICK_LOGIN_ATTEMPTS;
        Long attempts = cacheUtil.increment(key);
        if (Long.valueOf(1L).equals(attempts)) {
            cacheUtil.expire(key, 10L, TimeUnit.MINUTES);
        }
        if (attempts == null || attempts > 5 || !configuredCode.equals(code)) {
            return false;
        }
        cacheUtil.deleteIfExists(key);
        return true;
    }

    @Override
    public TokenVo refresh(TokenDto dto) {
        String userId;
        ClientType clientType;
        try {
            Claims claims = JWTUtil.parseToken(dto.getRefreshToken(), authConfig.getJwtRefreshSecret());
            requireTokenType(claims, TokenConstants.TOKEN_TYPE_REFRESH);
            if (claims.getExpiration() == null) {
                throw new AuthException("刷新令牌有效期无效");
            }
            userId = decryptUserId(claims.getSubject());
            if (!StringUtils.hasText(userId)) {
                throw new AuthException("令牌中的用户信息无效");
            }
            clientType = ClientType.fromValue(claims.get("clientType", Integer.class));
        } catch (JwtException | IllegalArgumentException | IllegalStateException ex) {
            throw new AuthException("刷新令牌无效或已过期", ex);
        }
        if (!authSessionService.verifyRefresh(userId, clientType, dto.getRefreshToken())) {
            throw new AuthException("登录已过期");
        }
        SysUser user = userProfileService.getUser(userId);
        if (user == null) {
            throw new AuthException("用户不存在");
        }
        if (user.getStatus() != null && user.getStatus() != 1) {
            throw new AuthException("用户已禁用");
        }
        TokenRedisDto pair = issue(userId, clientType);
        if (!authSessionService.rotateRefresh(userId, clientType, dto.getRefreshToken(), pair, user)) {
            throw new AuthException("刷新令牌已失效");
        }
        userProfileService.refreshCache(userId);
        return toVo(pair, clientType);
    }

    @Override
    public void logout(String userId, ClientType clientType) {
        authSessionService.revokeSession(userId, clientType);
    }

    private SysUser registerByEmail(String email) {
        SysUser user = new SysUser();
        user.setUuid(IdWorker.getIdStr());
        user.setCode("U" + user.getUuid());
        user.setNickname("用户" + user.getUuid().substring(0, Math.min(8, user.getUuid().length())));
        user.setEmail(email);
        user.setStatus(1);
        // 注册时赋予默认角色（defa=1 且启用），无默认角色则保持空角色
        SysRole defaultRole = roleMapper.selectDefaultRole();
        if (defaultRole != null) {
            user.setRoleId(defaultRole.getUuid());
        }
        try {
            if (userMapper.insertUser(user) != 1) {
                throw new IllegalStateException("用户注册失败");
            }
            return user;
        } catch (DuplicateKeyException ex) {
            SysUser existing = userMapper.selectByEmail(email);
            if (existing == null) {
                throw ex;
            }
            return existing;
        }
    }

    private TokenRedisDto issue(String userId, ClientType clientType) {
        try {
            String subject = SecureEncryptionUtil.encrypt(userId, authConfig.getJwtIdSecret());
            Map<String, Object> claims = new HashMap<>();
            claims.put("clientType", clientType.getValue());
            claims.put("tokenType", TokenConstants.TOKEN_TYPE_ACCESS);
            String access = JWTUtil.generateToken(subject, required(authConfig.getJwtAccessTime()),
                    authConfig.getJwtAccessSecret(), claims);
            Map<String, Object> refreshClaims = new HashMap<>();
            refreshClaims.put("clientType", clientType.getValue());
            refreshClaims.put("tokenType", TokenConstants.TOKEN_TYPE_REFRESH);
            String refresh = JWTUtil.generateToken(subject, required(authConfig.getJwtRefreshTime()),
                    authConfig.getJwtRefreshSecret(), refreshClaims);
            return new TokenRedisDto(access, refresh);
        } catch (Exception ex) {
            throw new IllegalStateException("令牌生成失败", ex);
        }
    }

    private TokenVo toVo(TokenRedisDto pair, ClientType clientType) {
        return new TokenVo(pair.getAccessToken(), pair.getRefreshToken(),
                required(authConfig.getJwtAccessTime()) / 1000,
                required(authConfig.getJwtRefreshTime()) / 1000,
                clientType.getValue());
    }

    private String decryptUserId(String subject) {
        try {
            return SecureEncryptionUtil.decrypt(subject, authConfig.getJwtIdSecret());
        } catch (Exception ex) {
            throw new AuthException("令牌中的用户信息无效", ex);
        }
    }

    private void requireTokenType(Claims claims, String expected) {
        if (claims == null || !expected.equals(String.valueOf(claims.get("tokenType")))) {
            throw new AuthException("令牌类型无效");
        }
    }

    private void assertEnabled(SysUser user) {
        if (user.getStatus() != null && user.getStatus() != 1) {
            throw new IllegalArgumentException("用户已禁用");
        }
    }

    private String normalizeEmail(String email) {
        if (!StringUtils.hasText(email)) {
            throw new IllegalArgumentException("邮箱不能为空");
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private long required(Long value) {
        if (value == null || value <= 0) {
            throw new IllegalStateException("令牌有效期未配置");
        }
        return value;
    }
}
