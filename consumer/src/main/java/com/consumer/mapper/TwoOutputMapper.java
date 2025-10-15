package com.consumer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.consumer.entity.two.AlgorithmTwoOutput;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

/**
 * @Title: TwoOutputMapper
 * @Author 王禹
 * @Package com.consumer.mapper
 * @Date 2025/2/19 15:10
 * @description:
 */
@Mapper
@Component
public interface TwoOutputMapper extends BaseMapper<AlgorithmTwoOutput> {
}
