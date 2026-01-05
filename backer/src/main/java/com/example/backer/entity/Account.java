package com.example.backer.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @version 1.0
 * {@code @description:} 用户
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(name = "用户信息")
public class Account {

    @Schema(description = "用户id")
    private Integer accountId;

    @Schema(description = "姓名")
    private String username;

    @Schema(description = "密码")
    private String password;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "角色 >> 0：管理员 1：老师 2：学生")
    private Integer role;

    @Schema(description = "用户学号/工号")
    private String accountNumber;

    @Schema(description = "用户头像")
    private String picture;
}
