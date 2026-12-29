package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 薪资记录
 */
@Data
@TableName("hr_salary")
public class Salary {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 员工ID */
    private Long employeeId;

    /** 薪资月份 yyyy-MM */
    private String month;

    /** 基本工资 */
    private BigDecimal baseSalary;

    /** 岗位工资 */
    private BigDecimal postSalary;

    /** 绩效奖金 */
    private BigDecimal performanceBonus;

    /** 加班费 */
    private BigDecimal overtimePay;

    /** 补贴 */
    private BigDecimal allowance;

    /** 社保扣款 */
    private BigDecimal socialSecurity;

    /** 个人所得税 */
    private BigDecimal tax;

    /** 其他扣款 */
    private BigDecimal otherDeduction;

    /** 分红/奖金 */
    private BigDecimal bonus;

    /** 迟到/缺勤扣款 */
    private BigDecimal lateDeduction;

    /** 应发工资 */
    private BigDecimal gross;

    /** 实发工资 */
    private BigDecimal actual;

    /** 状态：待发放/已发放 */
    private String status;

    /** 发放日期 */
    private LocalDate issuedDate;

    /** 备注 */
    private String remark;

    // ---- 展示字段 ----
    /** 员工姓名 */
    @TableField(exist = false)
    private String employeeName;

    /** 员工工号 */
    @TableField(exist = false)
    private String employeeNo;

    /** 部门名称 */
    @TableField(exist = false)
    private String departmentName;
}
