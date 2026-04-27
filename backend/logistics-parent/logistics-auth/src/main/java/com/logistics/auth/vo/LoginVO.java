package com.logistics.auth.vo;

import lombok.Data;

@Data
public class LoginVO {
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private Long tenantId;
    private String token;
    private String refreshToken;
}
