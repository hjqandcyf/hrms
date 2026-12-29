package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

/**
 * 招聘职位
 */
@Data
@TableName("hr_recruitment")
public class Recruitment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 招聘职位 */
    private String position;

    /** 所属部门ID */
    private Long departmentId;

    /** 招聘人数 */
    private Integer headcount;

    /** 薪资下限（K） */
    private Integer salaryMin;

    /** 薪资上限（K） */
    private Integer salaryMax;

    /** 任职要求 */
    private String requirement;

    /** 发布日期 */
    private LocalDate publishDate;

    /** 状态：招聘中/已结束 */
    private String status;

    // ---- 展示字段 ----
    /** 部门名称 */
    @TableField(exist = false)
    private String departmentName;

    /** 候选人总数 */
    @TableField(exist = false)
    private Long candidateCount;

    /** 已录用人数 */
    @TableField(exist = false)
    private Long hiredCount;
}
