package com.consumer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.consumer.entity.one.AlgorithmOneInput;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

/**
 * @Title: NodeMapper
 * @Author 王禹
 * @Package com.consumer.mapper
 * @Date 2025/1/7 11:11
 * @description:
 */
@Mapper
@Component
public interface OneInputMapper extends BaseMapper<AlgorithmOneInput> {
}
