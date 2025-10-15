package com.wy.dataplayback.service;

import com.wy.dataplayback.entity.ParamsDTO;
import com.wy.dataplayback.task.TaskManager;

import java.io.IOException;
import java.text.ParseException;

/**
 * @Title: DataPlayBackService
 * @Author 王禹
 * @Package com.wy.dataplayback.service
 * @Date 2025/1/5 16:56
 * @description:
 */
public interface DataPlayBackService {
    void sendByTimeToKafka(ParamsDTO paramsDTO, TaskManager taskManager) throws InterruptedException, IOException, ParseException;
    void sendByRecordsToKafka(ParamsDTO paramsDTO, TaskManager taskManager) throws IOException, InterruptedException;

    void sendByTimeToNetty(ParamsDTO paramsDTO, TaskManager taskManager) throws InterruptedException, IOException, ParseException;
    void sendByRecordsToNetty(ParamsDTO paramsDTO, TaskManager taskManager) throws IOException, InterruptedException;
}
