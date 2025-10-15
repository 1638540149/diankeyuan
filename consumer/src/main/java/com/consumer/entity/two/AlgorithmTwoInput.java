package com.consumer.entity.two;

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
@TableName("algorithm_two_input")
public class AlgorithmTwoInput {
    @TableId
    private Long id; // id

    @TableField("time")
    private String time;

    @TableField("type")
    private Integer type;

    @TableField("num")
    private Integer num;

    @TableField("n_v")
    private String nV;

    @TableField("n_std_v")
    private String nStdV;

    @TableField("n_rad")
    private String nRad;

    @TableField("n_std_rad")
    private String nStdRad;

    @TableField("n_p")
    private String nP;

    @TableField("n_std_p")
    private String nStdP;

    @TableField("n_q")
    private String nQ;

    @TableField("n_std_q")
    private String nStdQ;

    @TableField("e_p")
    private String eP;

    @TableField("e_std_p")
    private String eStdP;

    @TableField("e_q")
    private String eQ;

    @TableField("e_std_q")
    private String eStdQ;

    @TableField("e_g")
    private String eG;

    @TableField("e_b")
    private String eB;
}
