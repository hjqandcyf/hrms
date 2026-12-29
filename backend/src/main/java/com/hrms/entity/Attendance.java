package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 考勤记录
 */
@Data
@TableName("hr_attendance")
public class Attendance {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 员工ID */
    private Long employeeId;

    /** 日期 */
    private LocalDate date;

    /** 上班打卡时间（HH:mm） */
    private String checkIn;

    /** 下班打卡时间（HH:mm） */
    private String checkOut;

    /** 工作时长（小时） */
    private BigDecimal workHours;

    /** 状态：正常/迟到/早退/缺勤/请假 */
    private String status;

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
