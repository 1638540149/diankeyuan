package com.wy.dataplayback.task;

import com.wy.dataplayback.entity.ParamsDTO;
import com.wy.dataplayback.service.DataPlayBackService;
import com.wy.dataplayback.utils.WebSocketUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.text.ParseException;

/**
 * @Title: TaskManager
 * @Author 王禹
 * @Package com.wy.dataplayback.task
 * @Date 2025/1/5 15:45
 * @description:
 */
@Slf4j
@Component
public class TaskManager {
    // 用来控制线程状态
    private volatile boolean running = false;
    private volatile boolean paused = false;
    private volatile boolean stopped = false;
    private Thread taskThread;

    // 用于控制暂停的锁
    private final Object pauseLock = new Object();
    private final DataPlayBackService dataPlayBackService;

    // 构造器注入
    @Autowired
    public TaskManager(DataPlayBackService dataPlayBackService) {
        this.dataPlayBackService = dataPlayBackService;
    }


    public void start(ParamsDTO paramsDTO) {
        // 启动线程
        running = true;
        paused = false;
        stopped = false;

        String taskId = paramsDTO.getTaskId();

        taskThread = new Thread(() -> {
            // 根据回放方式、发送目的地类型选择不同的方法
            try {
                if (paramsDTO.getMethod() == 0){
                    // 0 表示以时间戳回放
                    if (paramsDTO.getType() == 0){
                        dataPlayBackService.sendByTimeToNetty(paramsDTO, this);
                    }else if (paramsDTO.getType() == 1){
                        dataPlayBackService.sendByTimeToKafka(paramsDTO, this);
                    }
                }else if (paramsDTO.getMethod() == 1){
                    if (paramsDTO.getType() == 0){
                        dataPlayBackService.sendByRecordsToNetty(paramsDTO, this);
                    }else if (paramsDTO.getType() == 1){
                        dataPlayBackService.sendByRecordsToKafka(paramsDTO, this);
                    }
                }
                // 完事之后也要停掉当前线程
                stop();
            } catch (InterruptedException e) {
                log.error(e.getMessage());
                // 中断线程
                stop();
            } catch (IOException e) {
                WebSocketUtil.error(taskId,"回放失败");
                log.error(e.getMessage());
                // 中断线程
                stop();
            } catch (ParseException e) {
                WebSocketUtil.error(taskId,"回放失败");
                log.error(e.getMessage());
                // 中断线程
                stop();
            } catch (NumberFormatException e){
                WebSocketUtil.error(taskId,"回放失败");
                log.error(e.getMessage());
                // 中断线程
                stop();
            }catch (Exception e){
                WebSocketUtil.error(taskId,"回放失败");
                log.error(e.getMessage());
                // 中断线程
                stop();
            }
        });

        taskThread.start(); // 启动线程

    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        synchronized (pauseLock) {
            paused = false;
            pauseLock.notifyAll(); // 唤醒被暂停的线程
        }
    }

    public void stop() {
        running = false;
        stopped = true;

        if (taskThread != null) {
            taskThread.interrupt(); // 中断线程
        }
    }

    public boolean isRunning(){
        return running;
    }

    public boolean isPaused(){
        return paused;
    }
    public boolean isStopped(){
        return stopped;
    }

    public Object getPauseLock() {
        return pauseLock;
    }
}
