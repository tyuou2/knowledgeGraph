package com.example.backer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.backer.entity.Account;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author ChenJunyu
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-13
 */
@Mapper
public interface AccountMapper extends BaseMapper<Account> {

    /**
     * 根据角色查询所有用户
     */
    List<Account> getAllAccountByRole(Integer role);

    /**
     * 根据角色查询用户总人数
     */
    Integer getCountByRole(Integer role);

    /**
     * 根据用户id查询用户
     */
    Account getAccountById(Integer accountId);

    /**
     * 根据学号/工号查询用户
     */
    Account getAccountByNumber(String accountNumber);

    /**
     * 根据行政班模糊查询学生
     */
    List<Account> getStudentByAdministrativeClass(String year, String major, String classNumber);

    /**
     * 根据用户名模糊查询用户
     */
    List<Account> getAccountByName(String username);

    /**
     * 根据角色和用户名模糊查询用户
     */
    List<Account> getAccountByRoleAndName(Integer role, String username);

    /**
     * 根据用户id删除用户
     */
    int deleteAccountById(Integer accountId);

    /**
     * 新增用户
     */
    int addAccount(Account account);

    /**
     * 修改用户（用户id不变）
     */
    int updateAccount(Account account);

    /**
     * 根据用户id查询用户所在教学班名称
     */
    List<String> getAllClassByAccountId(Integer accountId);
}
