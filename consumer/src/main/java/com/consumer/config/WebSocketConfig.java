package com.consumer.config;

import com.consumer.handler.one.OneInputHandler;
import com.consumer.handler.one.OneOutputHandler;
import com.consumer.handler.two.TwoInputHandler;
import com.consumer.handler.two.TwoOutputHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * @author 王禹
 * @version 1.0
 * @classNAME: WebSocketConfig
 * @DATE: 2023/5/8
 * @since 1.0
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        // 算法一的输入输出
        registry.addHandler(new OneInputHandler(), "/one/input").setAllowedOrigins("*"); // 设置跨域请求
        registry.addHandler(new OneOutputHandler(), "/one/output").setAllowedOrigins("*"); // 设置跨域请求

        // 算法二的输入输出
        registry.addHandler(new TwoInputHandler(), "/two/input").setAllowedOrigins("*"); // 设置跨域请求
        registry.addHandler(new TwoOutputHandler(), "/two/output").setAllowedOrigins("*"); // 设置跨域请求
    }
}
