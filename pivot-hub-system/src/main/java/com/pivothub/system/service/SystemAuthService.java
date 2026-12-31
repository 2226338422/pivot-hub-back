package com.pivothub.system.service;

import com.pivothub.commoncore.enums.ClientType;
import com.pivothub.pojo.dto.system.EmailLoginDto;
import com.pivothub.pojo.dto.system.TokenDto;
import com.pivothub.pojo.vo.TokenVo;

public interface SystemAuthService {
    boolean matchesQuickLogin(String email, String code);

    TokenVo loginByEmail(EmailLoginDto dto);

    TokenVo refresh(TokenDto dto);

    void logout(String userId, ClientType clientType);
}
