package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 请假申请
 */
@Data
@TableName("hr_leave")
public class Leave {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 员工ID */
    private Long employeeId;

    /** 请假类型：事假/病假/年假/婚假/产假/调休 */
    private String type;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;

    /** 请假天数 */
    private Integer days;

    /** 请假原因 */
    private String reason;

    /** 状态：待审批/已通过/已拒绝/已取消 */
    private String status;

    /** 审批人 */
    private String approver;

    /** 申请时间 */
    private LocalDateTime applyTime;

    /** 审批时间 */
    private LocalDateTime approveTime;

    /** 审批意见 */
    private String note;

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
