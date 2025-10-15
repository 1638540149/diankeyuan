package com.wy.dataplayback.constant;

/**
 * @Title: ResultStatus
 * @Author 王禹
 * @Package org.jeecg.modules.navigation.constant
 * @Date 2024/11/12 15:34
 * @description: 结果状态码
 */
public interface ResultStatus {

  /**
   * 成功
   */
  public static final Integer SUCCESS = 200;

  /**
   * 无权访问
   */
  public static final Integer FORBIDDEN = 403;

  /**
   * 未授权
   */
  public static final Integer UNAUTHORIZED = 401;

  /**
   * 未找到
   */
  public static final Integer NOT_FOUND = 404;

  /**
   * 服务器内部错误
   */
  public static final Integer INTERNAL_SERVER_ERROR = 500;

  /**
   * 请求方法不支持
   */
  public static final Integer METHOD_NOT_ALLOWED = 405;

  /**
   * 请求的Accept格式不支持
   */
  public static final Integer NOT_ACCEPTABLE = 406;

  /**
   * 请求体超过服务器限制
   */
  public static final Integer PAYLOAD_TOO_LARGE = 413;

  /**
   * 请求的URI超过服务器允许的最大长度
   */
  public static final Integer URI_TOO_LONG = 414;

  /**
   * 请求的Content-Type媒体类型不支持
   */
  public static final Integer UNSUPPORTED_MEDIA_TYPE = 415;

  /**
   * 请求频率过高，触发限流
   */
  public static final Integer TOO_MANY_REQUESTS = 429;

  /**
   * 方法执行失败
   */
  public static final Integer FAIL = 1000;
}
