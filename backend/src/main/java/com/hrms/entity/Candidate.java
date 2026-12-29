package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
 * 候选人
 */
@Data
@TableName("hr_candidate")
public class Candidate {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 应聘职位ID */
    private Long recruitmentId;

    /** 姓名 */
    private String name;

    /** 性别 */
    private String gender;

    /** 电话 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 学历 */
    private String education;

    /** 工作经验（年） */
    private Integer experienceYears;

    /** 简历摘要 */
    private String resumeSummary;

    /** 状态：待筛选/初筛通过/面试中/已录用/已淘汰 */
    private String status;

    /** 申请日期 */
    private LocalDate applyDate;

    /** 面试日期 */
    private LocalDate interviewDate;

    /** 面试官 */
    private String interviewer;

    /** 面试评价 */
    private String evaluation;

    // ---- 展示字段 ----
    /** 应聘职位名称 */
    @TableField(exist = false)
    private String positionName;
}
