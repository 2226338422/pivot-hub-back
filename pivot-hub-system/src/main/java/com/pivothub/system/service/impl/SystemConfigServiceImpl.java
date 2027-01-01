package com.pivothub.system.service.impl;

import com.pivothub.common.exception.SystemException;
import com.pivothub.common.util.TLUtil;
import com.pivothub.commoncore.enums.SystemConfigType;
import com.pivothub.pojo.dto.system.SystemConfigItemDto;
import com.pivothub.pojo.vo.system.SystemConfigGroupVo;
import com.pivothub.pojo.vo.system.SystemConfigOptionVo;
import com.pivothub.pojo.vo.system.SystemConfigVo;
import com.pivothub.system.mapper.SysConfigMapper;
import com.pivothub.system.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SystemConfigServiceImpl implements SystemConfigService {
    private static final DateTimeFormatter DATETIME_FORMAT = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss").withResolverStyle(ResolverStyle.STRICT);

    @Autowired
    private SysConfigMapper sysConfigMapper;

    @Override
    public List<SystemConfigGroupVo> listAuthorizedConfigs() {
        List<SystemConfigGroupVo> groups = sysConfigMapper.selectAuthorizedConfigGroups(TLUtil.get(TLUtil.USER_ID));
        for (SystemConfigGroupVo group : groups) {
            for (SystemConfigVo config : group.getConfigs()) {
                config.setConfigValue(effectiveConfigValue(config));
            }
        }
        return groups;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveConfigs(List<SystemConfigItemDto> items) {
        String userId = TLUtil.get(TLUtil.USER_ID);
        Map<String, SystemConfigVo> configs = sysConfigMapper.selectAuthorizedConfigGroups(userId).stream()
                .flatMap(group -> group.getConfigs().stream())
                .collect(Collectors.toMap(SystemConfigVo::getConfigKey, Function.identity()));
        Map<String, SystemConfigVo> updates = new LinkedHashMap<>();
        for (SystemConfigItemDto item : items) {
            if (item == null) {
                continue;
            }
            String key = item.getKey();
            String value = item.getValue();
            SystemConfigVo config = configs.get(key);
            SystemConfigType type = config == null ? null : SystemConfigType.findByValue(config.getConfigType());
            if (type == null) {
                throw new SystemException(403, "无权修改系统配置：" + key);
            }
            if (type == SystemConfigType.SINGLE_SELECT || type == SystemConfigType.MULTI_SELECT) {
                if (CollectionUtils.isEmpty(config.getOptions())) {
                    throw new SystemException(400, "该配置暂无可用选项");
                }
                Set<String> allowed = config.getOptions().stream()
                        .map(SystemConfigOptionVo::getValue).collect(Collectors.toSet());
                if (type == SystemConfigType.SINGLE_SELECT && !allowed.contains(value)) {
                    throw new SystemException(400, "请选择有效的配置选项");
                }
                if (type == SystemConfigType.MULTI_SELECT && !value.isEmpty()) {
                    List<String> selected = Arrays.stream(value.split(",", -1)).distinct().toList();
                    if (!allowed.containsAll(selected)) {
                        throw new SystemException(400, "多选配置包含无效或已禁用的选项");
                    }
                    value = String.join(",", selected);
                }
                config.setConfigValue(value);
            } else {
                config.setConfigValue(normalizeConfigValue(type, value));
            }
            updates.put(key, config);
        }
        List<SystemConfigVo> updateList = new ArrayList<>(updates.values());
        if (!updateList.isEmpty()
                && sysConfigMapper.batchUpdateAuthorizedConfigs(updateList, userId) != updateList.size()) {
            throw new SystemException(403, "无权修改部分系统配置");
        }
    }

    private String normalizeConfigValue(SystemConfigType type, String value) {
        String trimmed = value.trim();
        if (type == SystemConfigType.DATETIME) {
            if (trimmed.isEmpty()) {
                return "";
            }
            try {
                LocalDateTime.parse(trimmed, DATETIME_FORMAT);
                return trimmed;
            } catch (DateTimeParseException ex) {
                throw new SystemException(400, "日期时间配置值须符合 yyyy-MM-dd HH:mm:ss 格式");
            }
        }
        try {
            return switch (type) {
                case CUSTOM_MULTI_SELECT -> Arrays.stream(value.split("(?U)[,，\\s]+"))
                        .filter(tag -> !tag.isEmpty())
                        .distinct()
                        .collect(Collectors.joining(","));
                case SWITCH -> {
                    if (!"true".equals(trimmed) && !"false".equals(trimmed)) {
                        throw new SystemException(400, "开关配置值须为 true 或 false");
                    }
                    yield trimmed;
                }
                case INTEGER -> Integer.toString(Integer.parseInt(trimmed));
                case DECIMAL -> new BigDecimal(trimmed).toString();
                default -> value;
            };
        } catch (NumberFormatException ex) {
            throw new SystemException(400, "配置值须为有效的" + type.getName());
        }
    }

    @Override
    public String getConfigValue(String key) {
        SystemConfigVo config = sysConfigMapper.selectActiveConfig(key);
        return config == null ? null : effectiveConfigValue(config);
    }

    private String effectiveConfigValue(SystemConfigVo config) {
        String value = config.getConfigValue();
        SystemConfigType type = SystemConfigType.findByValue(config.getConfigType());
        if (type != SystemConfigType.SINGLE_SELECT && type != SystemConfigType.MULTI_SELECT) {
            return value;
        }
        if (!StringUtils.hasText(value) || CollectionUtils.isEmpty(config.getOptions())) {
            return null;
        }
        Set<String> allowed = config.getOptions().stream()
                .map(SystemConfigOptionVo::getValue).collect(Collectors.toSet());
        if (type == SystemConfigType.SINGLE_SELECT) {
            return allowed.contains(value) ? value : null;
        }
        String selected = Arrays.stream(value.split(","))
                .filter(allowed::contains)
                .distinct()
                .collect(Collectors.joining(","));
        return selected.isEmpty() ? null : selected;
    }
}
