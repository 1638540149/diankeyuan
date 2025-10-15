package com.consumer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.consumer.entity.one.AlgorithmOneOutput;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

/**
 * @Title: OutputMapper
 * @Author 王禹
 * @Package com.consumer.mapper
 * @Date 2025/1/9 15:45
 * @description:
 */
@Mapper
@Component
public interface OneOutputMapper extends BaseMapper<AlgorithmOneOutput> {
}
