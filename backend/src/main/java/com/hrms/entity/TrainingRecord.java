package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 培训记录（员工参训情况）
 */
@Data
@TableName("hr_training_record")
public class TrainingRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 培训ID */
    private Long trainingId;

    /** 员工ID */
    private Long employeeId;

    /** 出勤情况：出勤/请假/缺勤 */
    private String attendance;

    /** 考核成绩 */
    private Integer score;

    /** 学员反馈 */
    private String feedback;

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
