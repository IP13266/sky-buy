package com.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_login_log")
public class LoginLogEntity {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String phone;

    private Integer loginType;

    private String ip;

    private String userAgent;

    private Integer status;

    private String failReason;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
