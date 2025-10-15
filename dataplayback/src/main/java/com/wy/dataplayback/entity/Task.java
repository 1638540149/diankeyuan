package com.wy.dataplayback.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @Title: Task
 * @Author 王禹
 * @Package com.wy.dataplayback.entity
 * @Date 2025/2/24 11:01
 * @description:
 */
@Data
@TableName("task")
public class Task {
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("taskId")
    private String taskId; //任务ID

    @TableField("taskStartTime")
    private String taskStartTime;

    @TableField("taskEndTime")
    private String taskEndTime;

    @TableField("getTimeStamp")
    private Integer getTimeStamp; //0: 自动获取时间戳列 1: 手动指定时间戳列

    @TableField("timeStampCol")
    private Integer timeStampCol; // 时间戳列

    @TableField("format")
    private String format; //时间戳格式

    @TableField("column")
    private String column; //待回放的数据列 (多个列用逗号分隔， 如果为空，默认回放所有数据列)

    @TableField("method")
    private Integer method; // 0: 以时间戳回放 1: 以记录条数回放

    @TableField("file")
    private String file; //文件名称（到配置文件中的filePath中获取文件）

    @TableField("startTime")
    private String startTime; //起始时间

    @TableField("endTime")
    private String endTime; //终止时间

    @TableField("speed")
    private Double speed; //回放速率

    @TableField("firstRow")
    private Integer firstRow; // 是否包含第一行 0: 是 1: 否

    @TableField("startRow")
    private Integer startRow; //起始行

    @TableField("endRow")
    private Integer endRow; //终止行

    @TableField("interval")
    private Double interval; //回放间隔

    @TableField("batch")
    private Integer batch; //每次回放的行数

    @TableField("type")
    private Integer type; //回放目标的类型  0: Netty 1: Kafka

    @TableField("address")
    private String address; //回放目标的地址

    @TableField("port")
    private Integer port; //回放目标的端口

    @TableField("topic")
    private String topic; //回放目标的topic
}
