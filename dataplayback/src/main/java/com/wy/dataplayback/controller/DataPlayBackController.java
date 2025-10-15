package com.wy.dataplayback.controller;

import com.wy.dataplayback.constant.ResultStatus;
import com.wy.dataplayback.entity.ParamsDTO;
import com.wy.dataplayback.entity.Result;
import com.wy.dataplayback.service.DataPlayBackService;
import com.wy.dataplayback.task.TaskManager;
import com.wy.dataplayback.utils.WebSocketUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * @Title: DataPlayBack
 * @Author 王禹
 * @Package com.wy.dataplayback.controller
 * @Date 2025/1/5 11:53
 * @description:
 */
@Slf4j
@Controller
@RequestMapping("/dataPlayBack")
public class DataPlayBackController {

    // 用于保存任务ID和TaskManager的映射
    private final Map<String, TaskManager> taskMap = new ConcurrentHashMap<>();

    @Autowired
    private DataPlayBackService dataPlayBackService;

    @RequestMapping(value = "/start", method = RequestMethod.POST)
    @ResponseBody
    public Result<String> play(ParamsDTO paramsDTO) {
        String taskId = paramsDTO.getTaskId();  // 获取任务ID
        log.info("开始回放，任务ID: {}", taskId);
        // 检查当前任务是否已经存在
        TaskManager taskManager = null;
        if (taskMap.containsKey(taskId)){
            TaskManager containTaskManager = taskMap.get(taskId);
            // 如果是已经stopped，则可以重新运行
            if (!containTaskManager.isStopped()){
                WebSocketUtil.error(taskId, "回放失败，当前已有回放中的数据，任务ID: " + taskId);
                return Result.error(ResultStatus.FAIL);
            }
            taskManager = containTaskManager;
        }else {

            taskManager = new TaskManager(dataPlayBackService);
            taskMap.put(taskId, taskManager);
        }
        taskManager.start(paramsDTO); // 启动任务

        return Result.ok();
    }

    @RequestMapping(value = "/changeState/{taskId}/{state}", method = RequestMethod.GET)
    @ResponseBody
    public Result<String> changeState(@PathVariable String taskId,@PathVariable String state) {
        TaskManager taskManager = taskMap.get(taskId);
        if (taskManager == null) {
            if ("stop".equals(state)){
                return Result.ok();
            }else {
                WebSocketUtil.error(taskId, "任务ID " + taskId + " 不存在");
                return Result.error(ResultStatus.FAIL);
            }
        }

        // 先判断线程运行的状态，再进行相应操作
        switch (state){
            case "stop":
                if (taskManager.isRunning()) {
                    taskManager.stop();
                    taskMap.remove(taskId);
                    WebSocketUtil.success(taskId,"取消回放");
                    log.info("取消回放");
                }
                break;
            case "pause":
                if (taskManager.isRunning() && !taskManager.isPaused()) {
                    taskManager.pause();
                    WebSocketUtil.success(taskId,"暂停回放");
                    log.info("暂停回放");
                } else {
                    WebSocketUtil.error(taskId,"暂停回放失败");
                    log.info("暂停回放失败");
                    return Result.error(ResultStatus.FAIL);
                }
                break;
            case "resume":
                if (taskManager.isRunning() && taskManager.isPaused()) {
                    taskManager.resume();
                    WebSocketUtil.success(taskId,"继续回放");
                    log.info("继续回放");
                } else {
                    WebSocketUtil.error(taskId,"继续回放失败");
                    log.info("继续回放失败");
                    return Result.error(ResultStatus.FAIL);
                }
                break;
            default:
                return Result.error(ResultStatus.FAIL);
        }
        return Result.ok();
    }

    @RequestMapping(value = "/getStatus/{taskId}", method = RequestMethod.GET)
    @ResponseBody
    public Result<String> getStatus(@PathVariable String taskId) {
        TaskManager taskManager = taskMap.get(taskId);
        if (taskManager == null) {
            WebSocketUtil.error(taskId, "任务ID " + taskId + " 不存在");
            return Result.ok("stopped");
        }

        if (taskManager.isRunning() && !taskManager.isPaused()) {
            return Result.ok("running");
        }else if (taskManager.isRunning() && taskManager.isPaused()) {
            return Result.ok("paused");
        }else if (taskManager.isStopped()){
            return Result.ok("stopped");
        }else {
            // 都是false的话 就是没有任务运行
            return Result.ok("stopped");
        }
    }
}
