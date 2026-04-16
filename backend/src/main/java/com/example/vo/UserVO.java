package com.example.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户信息")
public class UserVO {
    private Long id;

    private String openid;

    private String phone;

    private String nickname;

    private String avatar;

    private Integer gender;

    private Integer growValue;

    private Integer memberLevel;

    private Integer status;
}
