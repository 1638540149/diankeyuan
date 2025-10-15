package com.wy.dataplayback.utils;

import com.wy.dataplayback.handler.websocket.LogWebSocketHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @Title: WebSocketUtil
 * @Author 王禹
 * @Package com.wy.dataplayback.utils
 * @Date 2025/1/5 13:31
 * @description:
 */
@Component
public class WebSocketUtil {
    /**
     * 发送日志
     * @param log
     */
    public static void sendLog(String taskId, String log) {
        try {
            LogWebSocketHandler.sendLog(taskId+ "," + log); // 向所有连接的会话发送日志
        } catch (IOException e) {
            e.printStackTrace();

        }
    }

    public static void success(String taskId, String log){
        try {
            LogWebSocketHandler.sendLog(taskId + "," + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date()) + " [success] - : " + log); // 向所有连接的会话发送日志
        } catch (IOException e) {
            e.printStackTrace();

        }
    }

    public static void error(String taskId, String log){
        try {
            LogWebSocketHandler.sendLog(taskId + "," + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date()) + " [error] - : " + log); // 向所有连接的会话发送日志
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
