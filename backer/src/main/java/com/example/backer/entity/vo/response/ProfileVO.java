// ProfileVO.java
package com.example.backer.entity.vo.response;

import lombok.Data;
/**
 * 用户资料响应数据传输对象
 *
 * 该VO类用于封装用户个人资料信息返回给前端的响应数据。
 * 包含用户基本信息如用户名、邮箱和账户创建时间等核心字段。
 * 通过Lombok注解自动生成getter、setter等基础方法。
 * 主要用于用户资料查询、个人信息展示等功能的数据封装。
 * 作为响应对象，确保敏感信息（如密码）不会被暴露给前端。
 *
 * @author tyuou2
 * @version 1.0
 * @since 2025
 */
@Data
public class ProfileVO {
    String username;
    String email;
    String createdAt;
}