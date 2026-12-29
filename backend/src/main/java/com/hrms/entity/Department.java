package com.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/**
 * 部门
 */
@Data
@TableName("hr_department")
public class Department {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 部门名称 */
    private String name;

    /** 上级部门ID，0 表示根部门 */
    private Long parentId;

    /** 负责人（员工ID） */
    private Long managerId;

    /** 部门描述 */
    private String description;

    /** 成立日期 */
    private LocalDate createdAt;

    // ---- 以下为展示字段（非数据库字段） ----
    /** 负责人姓名（由服务层填充） */
    @TableField(exist = false)
    private String managerName;

    /** 部门员工数（由服务层填充） */
    @TableField(exist = false)
    private Long memberCount;

    /** 子部门（由服务层填充，用于树形展示） */
    @TableField(exist = false)
    private List<Department> children;
}
