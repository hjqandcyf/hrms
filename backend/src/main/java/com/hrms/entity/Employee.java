package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 员工
 */
@Data
@TableName("hr_employee")
public class Employee {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 工号 */
    private String employeeNo;

    /** 姓名 */
    private String name;

    /** 性别 */
    private String gender;

    /** 出生日期 */
    private LocalDate birthDate;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 身份证号 */
    private String idCard;

    /** 住址 */
    private String address;

    /** 学历 */
    private String education;

    /** 所属部门ID */
    private Long departmentId;

    /** 职位 */
    private String position;

    /** 入职日期 */
    private LocalDate hireDate;

    /** 状态：在职/试用/离职 */
    private String status;

    /** 基本工资 */
    private BigDecimal baseSalary;

    /** 岗位工资 */
    private BigDecimal postSalary;

    /** 绩效奖金 */
    private BigDecimal performanceBonus;

    /** 补贴 */
    private BigDecimal allowance;

    /** 紧急联系人 */
    private String emergencyContact;

    /** 紧急联系电话 */
    private String emergencyPhone;

    /** 备注 */
    private String remark;

    // ---- 展示字段（非数据库字段） ----
    /** 部门名称（由服务层填充） */
    @TableField(exist = false)
    private String departmentName;
}
