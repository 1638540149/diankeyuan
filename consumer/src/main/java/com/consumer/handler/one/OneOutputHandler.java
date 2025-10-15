package com.consumer.handler.one;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author 王禹
 * @version 1.0
 * @classNAME: LogWebSocketHandler
 * @DATE: 2023/5/8
 * @since 1.0
 */
@Slf4j
@Component
public class OneOutputHandler extends TextWebSocketHandler {
    private static final List<WebSocketSession> sessions = new ArrayList<>(); // 存储所有连接的会话

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("新的WebSocket连接已建立: {}", session.getId());
        sessions.add(session); // 当有新连接接入时，将会话存储起来
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("WebSocket连接已关闭: {}", session.getId());
        sessions.remove(session); // 当连接关闭时，将会话从存储集合中移除
    }

    public static void sendLog(String data) throws IOException {

        for (WebSocketSession session : sessions) { // 循环遍历所有连接的会话，并发送日志
            session.sendMessage(new TextMessage(data));
            log.info("已发送信息到: {}", session.getId());
        }
    }
}
