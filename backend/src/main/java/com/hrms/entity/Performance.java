package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 绩效考核记录
 */
@Data
@TableName("hr_performance")
public class Performance {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 员工ID */
    private Long employeeId;

    /** 考核周期，如 2026-Q3 / 2026年度 */
    private String period;

    /** KPI得分 0-100 */
    private Integer kpiScore;

    /** 工作态度得分 0-100 */
    private Integer attitudeScore;

    /** 团队协作得分 0-100 */
    private Integer teamScore;

    /** 总分（自动计算） */
    private BigDecimal totalScore;

    /** 评级：S/A/B/C/D */
    private String grade;

    /** 绩效奖金（按评级自动计算） */
    private BigDecimal bonus;

    /** 评语 */
    private String comment;

    /** 考核人 */
    private String evaluator;

    /** 考核日期 */
    private LocalDate evaluateDate;

    // ---- 展示字段 ----
    @TableField(exist = false)
    private String employeeName;

    @TableField(exist = false)
    private String employeeNo;

    @TableField(exist = false)
    private String departmentName;
}
