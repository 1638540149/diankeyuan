package com.wy.dataplayback.service.impl;

import com.wy.dataplayback.entity.ParamsDTO;
import com.wy.dataplayback.service.DataPlayBackService;
import com.wy.dataplayback.task.TaskManager;
import com.wy.dataplayback.utils.FileUtil;
import com.wy.dataplayback.utils.kafka.KafkaUtil;
import com.wy.dataplayback.utils.WebSocketUtil;
import com.wy.dataplayback.utils.netty.NettyClient;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.Callback;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.text.ParseException;
import java.util.List;
import java.util.Map;

import static com.wy.dataplayback.utils.kafka.KafkaUtil.getProducer;

/**
 * @Title: DataPlayBackImpl
 * @Author 王禹
 * @Package com.wy.dataplayback.service
 * @Date 2025/1/5 16:56
 * @description:
 */
@Slf4j
@Service
public class DataPlayBackServiceImpl implements DataPlayBackService {

    @Override
    public void sendByTimeToKafka(ParamsDTO paramsDTO, TaskManager taskManager) throws InterruptedException, IOException, ParseException {
        // 1. 获取生产者
        String taskId = paramsDTO.getTaskId();
        Producer<String, String> producer = getProducer(paramsDTO);
        if (producer == null) {
            return;
        }

        // 2. 获取数据列和时间间隔列
        WebSocketUtil.success(taskId,"开始准备数据");
        Map<String, List> map = FileUtil.getDataByTime(paramsDTO);
        if (map.isEmpty()){
            WebSocketUtil.error(taskId,"数据准备失败");
            taskManager.stop();
            // 并返回
            return;
        }
        List<String> dataList = map.get("data");
        List<Long> intervalList = map.get("interval");
        List<String> first = map.get("first");
        WebSocketUtil.success(taskId,"数据准备完成");
        WebSocketUtil.success(taskId,"开始回放");
        // 3. 循环发送数据，并Thread.sleep()
        if (paramsDTO.getFirstRow() == 0) {
            // 发送第一行数据
            producer.send(new ProducerRecord<>(paramsDTO.getTopic(), first.get(0)), new Callback() {
                @Override
                public void onCompletion(RecordMetadata recordMetadata, Exception e) {
                    if (e != null) {
                        WebSocketUtil.error(taskId,"回放失败");
                        log.error(e.getMessage());
                    }else {
                        WebSocketUtil.success(taskId,"回放成功-" + first.get(0));
                    }
                }
            });
            Thread.sleep(intervalList.get(0));

        }
        // 循环发送数据
        int count = 0;//用来记录当前间隔
        for (String data : dataList){
            // 发送前检查线程状态
            // 检查 TaskManager 状态
            if (taskManager.isPaused()) {
                synchronized (taskManager.getPauseLock()) {
                    // 任务处于暂停状态，进入等待
                    while (taskManager.isPaused()) {
                        taskManager.getPauseLock().wait(); // 等待恢复
                    }
                }
            }

            // 检查是否需要取消任务
            if (taskManager.isStopped()) {
                // 任务被取消，直接退出
                return;
            }
            producer.send(new ProducerRecord<>(paramsDTO.getTopic(), data), new Callback() {
                @Override
                public void onCompletion(RecordMetadata recordMetadata, Exception e) {
                    if (e != null) {
                        WebSocketUtil.error(taskId,"回放失败");
                        log.error(e.getMessage());
                    }else {
                        WebSocketUtil.success(taskId,"回放成功-" + data);
                    }
                }
            });
            // 发送完睡眠
            if (count == intervalList.size() - 1) {
                // 说明已经发送到最后一个了
                continue;
            }else {
                Thread.sleep(intervalList.get(count++));
            }

            // 检查暂停状态
            if (taskManager.isPaused()) {
                synchronized (taskManager.getPauseLock()) {
                    // 如果处于暂停状态，进入循环等待
                    while (taskManager.isPaused()) {
                        taskManager.getPauseLock().wait();
                    }
                }
            }

            // 检查是否被取消
            if (taskManager.isStopped()) {
                return; // 如果任务取消，直接退出
            }
        }
        // 发送完毕后
        Thread.sleep(1000);
        WebSocketUtil.success(taskId,"数据回放成功，关闭连接，共回放：" + dataList.size() + " 条数据");
        // 4. 关闭生产者
        KafkaUtil.closeProducer(producer);
    }

    @Override
    public void sendByRecordsToKafka(ParamsDTO paramsDTO, TaskManager taskManager) throws IOException, InterruptedException {
        // 1. 获取连接
        Producer<String, String> producer = getProducer(paramsDTO);
        if (producer == null) {
            return;
        }
        // 2. 获取数据
        String taskId = paramsDTO.getTaskId();
        List<String> dataList = FileUtil.getDataByRecords(paramsDTO);
        WebSocketUtil.success(taskId,"数据准备完成");
        WebSocketUtil.success(taskId,"开始回放");

        // 3. 循环发送数据
        // 判断是按批发送还是逐一发送
        if (paramsDTO.getBatch() == 1){
            // 逐一发送
            // 检查暂停状态
            int count = 0;
            for (int i = 0; i < dataList.size(); i++) {
                if (taskManager.isPaused()) {
                    synchronized (taskManager.getPauseLock()) {
                        // 如果处于暂停状态，进入循环等待
                        while (taskManager.isPaused()) {
                            taskManager.getPauseLock().wait();
                        }
                    }
                }
                // 检查是否被取消
                if (taskManager.isStopped()) {
                    return; // 如果任务取消，直接退出
                }

                producer.send(new ProducerRecord<>(paramsDTO.getTopic(), dataList.get(i)), new Callback() {
                    @Override
                    public void onCompletion(RecordMetadata recordMetadata, Exception e) {
                        if (e != null) {
                            WebSocketUtil.error(taskId,"回放失败");
                            log.error(e.getMessage());
                        }
                    }
                });
                count++;
                if (dataList.size() <= 100) {
                    WebSocketUtil.success(taskId,"逐条回放成功， 共回放" + count + "条数据");
                    count = 0;
                } else if (dataList.size() <= 1000) {
                    if (count % 10 == 0) {
                        WebSocketUtil.success(taskId,"逐条回放成功， 共回放" + count + "条数据");
                        count = 0;
                    }
                } else {
                    if (count % 1000 == 0) {
                        WebSocketUtil.success(taskId,"逐条回放成功， 共回放" + count + "条数据");
                        count = 0;
                    }
                }
                //根据时间规则的参数，让当前线程睡眠
                Thread.sleep((long) (paramsDTO.getInterval() * 1000));
                // 检查暂停状态
                if (taskManager.isPaused()) {
                    synchronized (taskManager.getPauseLock()) {
                        // 如果处于暂停状态，进入循环等待
                        while (taskManager.isPaused()) {
                            taskManager.getPauseLock().wait();
                        }
                    }
                }
                // 检查是否被取消
                if (taskManager.isStopped()) {
                    return; // 如果任务取消，直接退出
                }
            }
            if (count != 0){
                WebSocketUtil.success(taskId,"逐条回放完毕，共回放" + count +"条数据");
            }
        }else if (paramsDTO.getBatch() > 1){
            // 批量发送
            int batchSize = paramsDTO.getBatch(); // 每批次的消息
            int totalCount = dataList.size(); // 总数据量
            int sendCount = 0; // 已发送的数据量
            while (sendCount < totalCount) {
                if (taskManager.isPaused()) {
                    synchronized (taskManager.getPauseLock()) {
                        // 如果处于暂停状态，进入循环等待
                        while (taskManager.isPaused()) {
                            taskManager.getPauseLock().wait();
                        }
                    }
                }
                // 检查是否被取消
                if (taskManager.isStopped()) {
                    return; // 如果任务取消，直接退出
                }

                // 逐条发送每一条数据
                int count = 0;
                int end = Math.min(sendCount + batchSize, totalCount);  // 本次发送的最后一条数据的索引
                for (int j = sendCount; j < end; j++) {
                    producer.send(new ProducerRecord<>(paramsDTO.getTopic(), dataList.get(j)), new Callback() {
                        @Override
                        public void onCompletion(RecordMetadata recordMetadata, Exception e) {
                            if (e != null) {
                                WebSocketUtil.error(taskId,"回放失败");
                                log.error(e.getMessage());
                            }
                        }
                    });
                    count++;
                }

                // 更新sendCount，指向下一个批次的起始位置
                sendCount = end;  // 直接将sendCount更新为end，不需要额外的逻辑

                WebSocketUtil.success(taskId,"批量回放完毕，成功回放" + count + "条数据");
                Thread.sleep((long) (paramsDTO.getInterval() * 1000));
                if (taskManager.isPaused()) {
                    synchronized (taskManager.getPauseLock()) {
                        // 如果处于暂停状态，进入循环等待
                        while (taskManager.isPaused()) {
                            taskManager.getPauseLock().wait();
                        }
                    }
                }

                // 检查是否被取消
                if (taskManager.isStopped()) {
                    return; // 如果任务取消，直接退出
                }
            }
        }

        WebSocketUtil.success(taskId,"数据回放成功，关闭连接，共回放：" + dataList.size() + " 条数据");
        // 4. 关闭连接
        KafkaUtil.closeProducer(producer);
    }

    @Override
    public void sendByTimeToNetty(ParamsDTO paramsDTO, TaskManager taskManager) throws InterruptedException, IOException, ParseException {
        // 1. 获取生产者
        NettyClient nettyClient = new NettyClient(paramsDTO.getAddress(), paramsDTO.getPort());
        String taskId = paramsDTO.getTaskId();
        try {
            nettyClient.start();
            WebSocketUtil.success(taskId,"Netty连接成功，连接的服务端地址为：" + nettyClient.getChannel().remoteAddress());
        }catch (InterruptedException e){
            WebSocketUtil.error(taskId,"Netty连接失败，请重新尝试！");
            return;
        }


        // 2. 获取数据列和时间间隔列
        WebSocketUtil.success(taskId,"开始准备数据");
        Map<String, List> map = FileUtil.getDataByTime(paramsDTO);
        if (map.isEmpty()){
            WebSocketUtil.error(taskId,"数据准备失败");
            taskManager.stop();
            // 并返回
            return;
        }
        List<String> dataList = map.get("data");
        List<Long> intervalList = map.get("interval");
        List<String> first = map.get("first");
        WebSocketUtil.success(taskId,"数据准备完成");
        WebSocketUtil.success(taskId,"开始回放");
        // 3. 循环发送数据，并Thread.sleep()
        if (paramsDTO.getFirstRow() == 0) {
            // 发送第一行数据
            ChannelFuture channelFuture = nettyClient.getChannel().writeAndFlush(first.get(0));
            channelFuture.addListener(new ChannelFutureListener() {
                @Override
                public void operationComplete(ChannelFuture channelFuture) throws Exception {
                    if (!channelFuture.isSuccess()) {
                        WebSocketUtil.error(taskId,"回放失败");
                    }else {
                        WebSocketUtil.success(taskId,"回放成功-" + first.get(0));
                    }
                }
            });
            Thread.sleep(intervalList.get(0));

        }
        // 循环发送数据
        int count = 0;//用来记录当前间隔
        for (String data : dataList){
            // 发送前检查线程状态
            // 检查 TaskManager 状态
            if (taskManager.isPaused()) {
                synchronized (taskManager.getPauseLock()) {
                    // 任务处于暂停状态，进入等待
                    while (taskManager.isPaused()) {
                        taskManager.getPauseLock().wait(); // 等待恢复
                    }
                }
            }

            // 检查是否需要取消任务
            if (taskManager.isStopped()) {
                // 任务被取消，直接退出
                return;
            }
            ChannelFuture channelFuture = nettyClient.getChannel().writeAndFlush(data);
            channelFuture.addListener(new ChannelFutureListener() {
                @Override
                public void operationComplete(ChannelFuture channelFuture) throws Exception {
                    if (!channelFuture.isSuccess()) {
                        WebSocketUtil.error(taskId,"回放失败");
                    }else {
                        WebSocketUtil.success(taskId,"回放成功-" + first.get(0));
                    }
                }
            });
            // 发送完睡眠
            if (count == intervalList.size() - 1) {
                // 说明已经发送到最后一个了
                continue;
            }else {
                Thread.sleep(intervalList.get(count++));
            }

            // 检查暂停状态
            if (taskManager.isPaused()) {
                synchronized (taskManager.getPauseLock()) {
                    // 如果处于暂停状态，进入循环等待
                    while (taskManager.isPaused()) {
                        taskManager.getPauseLock().wait();
                    }
                }
            }
            // 检查是否被取消
            if (taskManager.isStopped()) {
                return; // 如果任务取消，直接退出
            }
        }
        // 发送完毕后
        WebSocketUtil.success(taskId,"数据回放成功，关闭连接，共回放：" + dataList.size() + " 条数据");
        // 4. 关闭生产者
        nettyClient.stop();
    }

    @Override
    public void sendByRecordsToNetty(ParamsDTO paramsDTO, TaskManager taskManager) throws IOException, InterruptedException {
        // 1. 获取连接
        NettyClient nettyClient = new NettyClient(paramsDTO.getAddress(), paramsDTO.getPort());
        String taskId = paramsDTO.getTaskId();
        try {
            nettyClient.start();
            WebSocketUtil.success(taskId,"Netty连接成功，连接的服务端地址为：" + nettyClient.getChannel().remoteAddress());
        }catch (InterruptedException e){
            WebSocketUtil.error(taskId,"Netty连接失败，请重新尝试！");
            return;
        }

        // 2. 获取数据
        List<String> dataList = FileUtil.getDataByRecords(paramsDTO);
        WebSocketUtil.success(taskId,"数据准备完成");
        WebSocketUtil.success(taskId,"开始回放");
        // 3. 循环发送数据
        // 判断是按批发送还是逐一发送
        if (paramsDTO.getBatch() == 1){
            // 逐一发送
            int count = 0;
            for (int i = 0; i < dataList.size(); i++) {
                // 检查暂停状态
                if (taskManager.isPaused()) {
                    synchronized (taskManager.getPauseLock()) {
                        // 如果处于暂停状态，进入循环等待
                        while (taskManager.isPaused()) {
                            taskManager.getPauseLock().wait();
                        }
                    }
                }

                // 检查是否被取消
                if (taskManager.isStopped()) {
                    return; // 如果任务取消，直接退出
                }
                ChannelFuture channelFuture = nettyClient.getChannel().writeAndFlush(dataList.get(i));
                channelFuture.addListener(new ChannelFutureListener() {
                    @Override
                    public void operationComplete(ChannelFuture channelFuture) throws Exception {
                        if (!channelFuture.isSuccess()) {
                            WebSocketUtil.error(taskId,"回放失败");
                        }
                    }
                });

                count++;
                if (dataList.size() < 100){
                    WebSocketUtil.success(taskId,"逐条回放成功， 共回放" + count + "条数据");
                    count = 0;
                } else if (dataList.size() <= 1000) {
                    if (count % 10 == 0) {
                        WebSocketUtil.success(taskId,"逐条回放成功， 共回放" + count + "条数据");
                        count = 0;
                    }
                } else {
                    if (count % 1000 == 0) {
                        WebSocketUtil.success(taskId,"逐条回放成功， 共回放" + count + "条数据");
                        count = 0;
                    }
                }
                //根据时间规则的参数，让当前线程睡眠
                Thread.sleep((long) (paramsDTO.getInterval() * 1000));
                // 检查暂停状态
                if (taskManager.isPaused()) {
                    synchronized (taskManager.getPauseLock()) {
                        // 如果处于暂停状态，进入循环等待
                        while (taskManager.isPaused()) {
                            taskManager.getPauseLock().wait();
                        }
                    }
                }

                // 检查是否被取消
                if (taskManager.isStopped()) {
                    return; // 如果任务取消，直接退出
                }
            }
            if (count != 0){
                WebSocketUtil.success(taskId,"逐条回放完毕，共回放" + count +"条数据");
            }
        }else if (paramsDTO.getBatch() > 1){
            // 批量发送
            int batchSize = paramsDTO.getBatch(); // 每批次的消息
            int totalCount = dataList.size(); // 总数据量
            int sendCount = 0; // 已发送的数据量
            while (sendCount < totalCount) {
                if (taskManager.isPaused()) {
                    synchronized (taskManager.getPauseLock()) {
                        // 如果处于暂停状态，进入循环等待
                        while (taskManager.isPaused()) {
                            taskManager.getPauseLock().wait();
                        }
                    }
                }
                // 检查是否被取消
                if (taskManager.isStopped()) {
                    return; // 如果任务取消，直接退出
                }
                // 逐条发送每一条数据
                int end = Math.min(sendCount + batchSize, totalCount);
                int count = 0;
                for (int j = sendCount; j < end; j++) {
                    ChannelFuture channelFuture = nettyClient.getChannel().writeAndFlush(dataList.get(j));
                    channelFuture.addListener(new ChannelFutureListener() {
                        @Override
                        public void operationComplete(ChannelFuture channelFuture) throws Exception {
                            if (!channelFuture.isSuccess()) {
                                WebSocketUtil.error(taskId,"回放失败");
                            }
                        }
                    });
                    count++;
                }
                // 更新sendCount，指向下一个批次的起始位置
                sendCount = end;
                WebSocketUtil.success(taskId,"批量回放完毕，成功回放" + count + "条数据");
                Thread.sleep((long) (paramsDTO.getInterval() * 1000));
                if (taskManager.isPaused()) {
                    synchronized (taskManager.getPauseLock()) {
                        // 如果处于暂停状态，进入循环等待
                        while (taskManager.isPaused()) {
                            taskManager.getPauseLock().wait();
                        }
                    }
                }
                // 检查是否被取消
                if (taskManager.isStopped()) {
                    return; // 如果任务取消，直接退出
                }
            }
        }
        Thread.sleep(1000);
        WebSocketUtil.success(taskId,"数据回放成功，关闭连接，共回放：" + dataList.size() + " 条数据");
        // 4. 关闭连接
        nettyClient.stop();
    }
}
