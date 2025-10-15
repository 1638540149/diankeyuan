package com.wy.dataplayback.config;

import com.wy.dataplayback.handler.websocket.LogWebSocketHandler;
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
        registry.addHandler(new LogWebSocketHandler(), "/log/{taskId}").setAllowedOrigins("*"); // 设置跨域请求
    }
}
