package com.consumer.entity.two;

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
@TableName("algorithm_two_output")
public class AlgorithmTwoOutput {
    @TableId
    private Long id;

    @TableField("time")
    private String time;

    @TableField("node")
    private Integer node;

    @TableField("vm_pu")
    private String vmPu;

    @TableField("va_rad")
    private String vaRad;
}
