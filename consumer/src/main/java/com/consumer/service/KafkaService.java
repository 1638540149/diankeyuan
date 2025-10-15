package com.consumer.service;

import com.consumer.handler.one.OneProcessHandler;
import com.consumer.handler.two.TwoProcessHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @Title: KafkaService
 * @Author 王禹
 * @Package com.consumer.service
 * @Date 2025/1/7 10:09
 * @description:
 */
@Service
@Slf4j
@EnableKafka
public class KafkaService {

    @Resource
    private OneProcessHandler oneProcessHandler;

    @Resource
    private TwoProcessHandler twoProcessHandler;

    private final static ExecutorService THREAD_POOLS = Executors.newCachedThreadPool();

    private class Handle implements Runnable{

        private String topic;
        private String message;

        public Handle(String topic, String message) {
            this.topic = topic;
            this.message = message;
        }

        @Override
        public void run() {
            switch (topic){
                case "electron.one":
                    oneProcessHandler.processMessage(message);
                    break;
                case "electron.two":
                    twoProcessHandler.processMessage(message);
                    break;
                default:
                    log.error("主题错误");
            }
        }
    }

    /*@KafkaListener( topics = "electron", groupId = "group1")
    public void test(String message) {
        log.info("接收到消息：" + message);
    }*/

    // 监听Topic
    @KafkaListener( topicPattern = "electron.*", groupId = "group1")
    public void one(String message, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        String[] split = message.split(",");
        log.info("采集到消息：[" + split[0] + "," + split[1] + ",...," + split[split.length - 2] + "," + split[split.length - 1] + "]，来自主题：" + topic);
        /*switch (topic){
            case "electron.one":
                oneProcessHandler.processMessage(message);
                break;
            case "electron.two":
                twoProcessHandler.processMessage(message);
                break;
            default:
                log.error("主题错误");
        }*/
        THREAD_POOLS.submit(new Handle(topic, message));
    }
}
