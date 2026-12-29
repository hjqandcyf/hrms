package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 培训计划
 */
@Data
@TableName("hr_training")
public class Training {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 培训主题 */
    private String title;

    /** 类型：内训/外训/线上 */
    private String type;

    /** 讲师 */
    private String lecturer;

    /** 开始日期 */
    private LocalDate startDate;

    /** 结束日期 */
    private LocalDate endDate;

    /** 培训地点 */
    private String location;

    /** 培训内容 */
    private String content;

    /** 培训费用 */
    private BigDecimal cost;

    /** 状态：计划中/进行中/已完成 */
    private String status;

    // ---- 展示字段 ----
    /** 参训人数 */
    @TableField(exist = false)
    private Long recordCount;
}
