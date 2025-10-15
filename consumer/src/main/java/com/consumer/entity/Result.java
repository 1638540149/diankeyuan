package com.consumer.entity;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

/**
 * @Title: Result
 * @Author 王禹
 * @Package com.consumer.entity
 * @Date 2025/1/9 15:32
 * @description:
 */
@Data
public class Result {

    @JSONField(name = "timestamp")
    private String timestamp;

    @JSONField(name = "values")
    private String[] values;
}
