package com.wy.dataplayback.handler.websocket;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.io.ResolverUtil;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author 王禹
 * @version 1.0
 * @classNAME: LogWebSocketHandler
 * @DATE: 2023/5/8
 * @since 1.0
 */
@Slf4j
@Component
public class LogWebSocketHandler extends TextWebSocketHandler {
    private static final List<WebSocketSession> sessions = new ArrayList<>(); // 存储所有连接的会话

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);// 当有新连接接入时，将会话存储起来
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session); // 当连接关闭时，将会话从存储集合中移除
    }

    /**
     * 发送日志信息到所有连接的客户端 确保只有一个线程能够调用这个方法
     * @param text
     * @throws IOException
     */
    public static synchronized void sendLog(String text) throws IOException {
        // 循环遍历所有连接的会话，并发送日志
        Iterator<WebSocketSession> iterator = sessions.iterator();
        while (iterator.hasNext()) {
            WebSocketSession session = iterator.next();
            // 判断是否断开连接
            if (!session.isOpen()) {
                iterator.remove(); // 安全地移除已关闭的会话
            } else {
                session.sendMessage(new TextMessage(text)); // 向打开的会话发送消息
            }
        }
    }
}
