package com.wy.dataplayback.entity;

import com.wy.dataplayback.constant.ResultStatus;
import lombok.Data;

import java.io.Serializable;

/**
 * @Title: Result
 * @Author 王禹
 * @Package org.jeecg.modules.navigation.entity
 * @Date 2024/11/12 15:41
 * @description: 统一返回接口对象
 */
@Data
public class Result<T> implements Serializable {

  private static final long serialVersionUID = 1L;

  /**
   * 成功标志
   */
  private boolean success = true;

  /**
   * 返回代码
   */
  private Integer code = 0;

  /**
   * 返回数据对象 data
   */
  private T data;


  public Result() {
  }

  public Result(Integer code) {
    this.code = code;
  }

  public Result<T> success() {
    this.code = ResultStatus.SUCCESS;
    this.success = true;
    return this;
  }

  public static <T>Result<T> ok() {
    Result<T> result = new Result<>();
    result.setSuccess(true);
    result.setCode(ResultStatus.SUCCESS);
    return result;
  }

  public static <T>Result<T> ok(T data) {
    Result<T> r = new Result<T>();
    r.setSuccess(true);
    r.setCode(ResultStatus.SUCCESS);
    r.setData(data);
    return r;
  }


  public static <T>Result<T> error500() {
    Result<T> r = new Result<T>();
    r.setSuccess(false);
    r.setCode(ResultStatus.INTERNAL_SERVER_ERROR);
    return r;
  }

  public static <T>Result<T> error(Integer code) {
    Result<T> r = new Result<T>();
    r.setCode(code);
    r.setSuccess(false);
    return r;
  }

  /**
   * 无权限访问返回结果
   */
  public static <T> Result<T> noauth() {
    return error(ResultStatus.FORBIDDEN);
  }
}
