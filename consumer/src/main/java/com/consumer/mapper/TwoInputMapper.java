package com.consumer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.consumer.entity.two.AlgorithmTwoInput;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Component;

/**
 * @Title: TwoInputMapper
 * @Author 王禹
 * @Package com.consumer.mapper
 * @Date 2025/2/19 15:09
 * @description:
 */
@Mapper
@Component
public interface TwoInputMapper extends BaseMapper<AlgorithmTwoInput> {
}
