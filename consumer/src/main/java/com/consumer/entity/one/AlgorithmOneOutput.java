package com.consumer.entity.one;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Title: Output
 * @Author 王禹
 * @Package com.consumer.entity
 * @Date 2025/1/9 15:33
 * @description:
 */
@Data
@TableName("algorithm_one_output")
public class AlgorithmOneOutput {
    @TableId
    private Long id; // id 字段为自增主键

    @TableField("time")
    private String time; // time 字段是 datetime 类型，映射为 LocalDateTime 类型

    @TableField("node")
    private Integer node; // node 字段是 int 类型，映射为 Integer 类型

    @TableField("pref")
    private String pref; // pref 字段是 varchar 类型，映射为 String 类型

    @TableField("pimf")
    private String pimf; // pimf 字段是 varchar 类型，映射为 String 类型

    @TableField("iref")
    private String iref; // iref 字段是 varchar 类型，映射为 String 类型

    @TableField("iimf")
    private String iimf; // iimf 字段是 varchar 类型，映射为 String 类型

    @TableField("pret")
    private String pret; // pret 字段是 varchar 类型，映射为 String 类型

    @TableField("pimt")
    private String pimt; // pimt 字段是 varchar 类型，映射为 String 类型

    @TableField("iret")
    private String iret; // iret 字段是 varchar 类型，映射为 String 类型

    @TableField("irmt")
    private String irmt; // irmt 字段是 varchar 类型，映射为 String 类型

}
