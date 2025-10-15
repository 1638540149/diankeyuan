package com.wy.dataplayback.entity;

import lombok.*;

/**
 * @Title: ParamsDTO
 * @Author 王禹
 * @Package com.wy.dataplayback.entity
 * @Date 2025/1/5 11:55
 * @description: POST表单请求参数
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
public class ParamsDTO {
    private String taskId; //任务ID
    private Integer getTimeStamp; //0: 自动获取时间戳列 1: 手动指定时间戳列
    private Integer timeStampCol; // 时间戳列
    private String format; //时间戳格式
    private String column; //待回放的数据列 (多个列用逗号分隔， 如果为空，默认回放所有数据列)
    private Integer method; // 0: 以时间戳回放 1: 以记录条数回放
    private String file; //文件名称（到配置文件中的filePath中获取文件）

    private String startTime; //起始时间
    private String endTime; //终止时间
    private Double speed; //回放速率
    private Integer firstRow; // 是否包含第一行 0: 是 1: 否

    private Integer startRow; //起始行
    private Integer endRow; //终止行
    private Double interval; //回放间隔
    private Integer batch; //每次回放的行数

    private Integer type; //回放目标的类型  0: Netty 1: Kafka
    private String address; //回放目标的地址
    private Integer port; //回放目标的端口
    private String topic; //回放目标的topic
}
