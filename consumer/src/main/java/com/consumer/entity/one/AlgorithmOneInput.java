package com.consumer.entity.one;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Title: Node
 * @Author 王禹
 * @Package com.consumer.entity
 * @Date 2025/1/7 9:43
 * @description:
 */
@Data
@TableName("algorithm_one_input")
public class AlgorithmOneInput {
    @TableId
    private Long id; // id 字段为自增主键

    @TableField("time")
    private String time; // time 字段是 datetime 类型，映射为 LocalDateTime 类型

    @TableField("node")
    private Integer node; // node 字段是 int 类型，映射为 Integer 类型

    @TableField("r")
    private String r; // r 字段是 varchar(255)，映射为 String 类型

    @TableField("x")
    private String x; // x 字段是 varchar(255)，映射为 String 类型

    @TableField("b")
    private String b; // b 字段是 varchar(255)，映射为 String 类型

    @TableField("tao")
    private String tao; // tao 字段是 varchar(255)，映射为 String 类型

    @TableField("theta")
    private String theta; // theta 字段是 varchar(255)，映射为 String 类型

    @TableField("pds")
    private String pds; // pds 字段是 varchar(255)，映射为 String 类型

    @TableField("qds")
    private String qds; // qds 字段是 varchar(255)，映射为 String 类型

    @TableField("gss")
    private String gss; // gss 字段是 varchar(255)，映射为 String 类型

    @TableField("bss")
    private String bss; // bss 字段是 varchar(255)，映射为 String 类型

    @TableField("pgs")
    private String pgs; // pgs 字段是 varchar(255)，映射为 String 类型

    @TableField("vgs")
    private String vgs; // vgs 字段是 varchar(255)，映射为 String 类型

    @TableField("is1")
    private String is1; // is1 字段是 varchar(255)，映射为 String 类型

    @TableField("is2")
    private String is2; // is2 字段是 varchar(255)，映射为 String 类型

    @TableField("pdt")
    private String pdt; // pdt 字段是 varchar(255)，映射为 String 类型

    @TableField("qdt")
    private String qdt; // qdt 字段是 varchar(255)，映射为 String 类型

    @TableField("gst")
    private String gst; // gst 字段是 varchar(255)，映射为 String 类型

    @TableField("bst")
    private String bst; // bst 字段是 varchar(255)，映射为 String 类型

    @TableField("pgt")
    private String pgt; // pgt 字段是 varchar(255)，映射为 String 类型

    @TableField("vgt")
    private String vgt; // vgt 字段是 varchar(255)，映射为 String 类型

    @TableField("it1")
    private String it1; // it1 字段是 varchar(255)，映射为 String 类型

    @TableField("it2")
    private String it2; // it2 字段是 varchar(255)，映射为 String 类型
}
