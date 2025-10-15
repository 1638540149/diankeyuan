package com.consumer.utils;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okhttp3.logging.HttpLoggingInterceptor;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * @Title: HttpRequestUtil
 * @Author 王禹
 * @Package org.jeecg.modules.navigation.util
 * @Date 2024/11/14 10:29
 * @description: HTTP请求工具类
 */
@Slf4j
public class HttpRequestUtils {

  private static final OkHttpClient client;

  /**
   * 初始化时，创建连接池
   */
  static {
    // 设置日志拦截器
    /**
     拦截器的等级：
     NONE	    不输出任何日志	                                    不需要日志时                      在生产环境中使用
     BASIC	  请求的基本信息：请求方法、URL、响应状态码	            只需要基本的请求和响应信息          在调试时使用
     HEADERS	请求和响应的头信息	                                需要查看请求和响应的头部信息        适用于需要查看身份认证信息、用户代理、内容类型等的情况
     BODY	    完整的请求和响应信息：包括请求/响应头和请求/响应体内容	  需要查看请求和响应的所有内容        适用于开发和调试阶段，查看完整的请求和响应体内容
     */
    HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
    loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.NONE);

    // 设置连接池，最大连接数位50， 每个主机的最大连接数位5
    ConnectionPool connectionPool = new ConnectionPool(50, 5, TimeUnit.MINUTES);

    //创建OkHttpClient 配置
    client = new OkHttpClient.Builder()
      .connectionPool(connectionPool) // 设置连接池
      .addInterceptor(loggingInterceptor) // 设置日志拦截器
      .connectTimeout(60, TimeUnit.SECONDS) //设置连接超时时间
      .readTimeout(60, TimeUnit.SECONDS) //设置读取超时时
      .writeTimeout(60, TimeUnit.SECONDS) //设置写入超时时间
      .retryOnConnectionFailure(true) //设置失败重试
      .build();
  }

  /**
   * 同步 GET 请求
   * @param url 请求地址
   * @return 响应内容
   * @throws IOException 如果请求失败
   */
  public static String getSync(String url) throws IOException {
    Request request = new Request.Builder()
      .url(url)
      .build();

    //发起同步请求
    try (Response response = client.newCall(request).execute()) {

      if (!response.isSuccessful()){
        log.error("请求{}失败，错误码{}", request.url(), response.code());
        throw new IOException("Unexpected code " + response);
      }
      log.info("请求{}成功", request.url());
      return response.body().string();
    }
  }

  /**
   * 同步 GET 请求，支持多个参数
   * 请求示例： getSync("https://httpbin.org/get", "key1", "value1", "key2", "value2");
   * @param url 请求地址
   * @param params 查询参数，key-value对
   * @return 响应内容
   * @throws IOException 如果请求失败
   */
  public static String getSyncWithParam(String url, String... params) throws IOException{
    //构建带有查询参数的URL
    HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();

    for (int i = 0; i < params.length; i += 2) {
      String key = params[i];
      String value = params[i + 1];
      urlBuilder.addQueryParameter(key, value);
    }

    HttpUrl finalUrl = urlBuilder.build();

    Request request = new Request.Builder()
      .url(finalUrl)
      .build();

    //发起同步请求

    try (Response response = client.newCall(request).execute()) {
      if (!response.isSuccessful()){
        log.error("请求{}失败，错误码{}", request.url(), response.code());
        throw new IOException("Unexpected code " + response);
      }
      log.info("请求{}成功", finalUrl.url());
      return response.body().string();
    }
  }

  /**
   * 同步 POST 请求
   * @param url 请求地址
   * @param jsonBody JSON格式的请求体
   * @return 响应内容
   * @throws IOException 如果请求失败
   */
  public static String postSync(String url, String jsonBody) throws IOException {
    RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8"));
    Request request = new Request.Builder()
      .url(url)
      .post(body)
      .build();
    try (Response response = client.newCall(request).execute()) {
      if (!response.isSuccessful()){
        log.error("请求{}失败，错误码{}", request.url(), response.code());
        throw new IOException("Unexpected code " + response);
      }
      return response.body().string();
    }
  }

  /**
   * 异步 GET 请求
   * @param url 请求的 URL
   * @param callback 请求回调
   */
  public static void getAsync(String url, Callback callback) {
    Request request = new Request.Builder()
      .url(url)
      .build();

    // 发起异步请求
    client.newCall(request).enqueue(callback);
  }

  /**
   * 异步 GET 请求
   * @param url 请求的 URL
   * @param callback 请求回调
   */
  public static void getAsyncWithParam(String url, Callback callback, String... params) {

    //构建带有查询参数的URL
    HttpUrl.Builder urlBuilder = HttpUrl.parse(url).newBuilder();

    for (int i = 0; i < params.length; i += 2) {
      String key = params[i];
      String value = params[i + 1];
      urlBuilder.addQueryParameter(key, value);
    }

    HttpUrl finalUrl = urlBuilder.build();

    Request request = new Request.Builder()
      .url(finalUrl)
      .build();

    // 发起异步请求
    client.newCall(request).enqueue(callback);
  }

  /**
   * 异步 POST 请求
   * @param url 请求的 URL
   * @param jsonBody 请求体 JSON 数据
   * @param callback 请求回调
   */
  public static void postAsync(String url, String jsonBody, Callback callback) {
    RequestBody body = RequestBody.create(jsonBody, MediaType.get("application/json; charset=utf-8"));
    Request request = new Request.Builder()
      .url(url)
      .post(body)
      .build();

    // 发起异步请求
    client.newCall(request).enqueue(callback);
  }


  /**
   * 测试连接池使用的方法
   * @param url
   * @throws IOException
   */
  public static void sendRequest(String url) throws IOException {
    Request request = new Request.Builder()
      .url(url)
      .build();

    try (Response response = client.newCall(request).execute()) {
      System.out.println("Response received for URL: " + url);
      System.out.println("Response code: " + response.code());
    }
  }
}
