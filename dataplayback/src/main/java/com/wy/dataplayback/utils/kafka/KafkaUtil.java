package com.wy.dataplayback.utils.kafka;

import com.wy.dataplayback.entity.ParamsDTO;
import com.wy.dataplayback.utils.WebSocketUtil;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.KafkaAdminClient;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.apache.kafka.clients.admin.ListTopicsResult;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.stereotype.Component;

import javax.crypto.interfaces.PBEKey;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * @Title: KafkaUtil
 * @Author 王禹
 * @Package com.wy.dataplayback.utils
 * @Date 2025/1/5 16:51
 * @description:
 */
@Component
public class KafkaUtil {
    private static Map<String, Object> getProperties(ParamsDTO paramsDTO){
        Map<String, Object> producerConfig = new HashMap<>();
        producerConfig.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, paramsDTO.getAddress() + ":" + paramsDTO.getPort()); // 指定 Kafka 服务器的 IP 和端口
        producerConfig.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerConfig.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        return producerConfig;
    }

    private static boolean testConnection(ParamsDTO paramsDTO){
        Map<String, Object> properties = getProperties(paramsDTO);
        try (AdminClient client = KafkaAdminClient.create(properties)) {
            ListTopicsResult topics = client.listTopics(new ListTopicsOptions().timeoutMs(5000));
            Set<String> names = topics.names().get();
            WebSocketUtil.success(paramsDTO.getTaskId(),"Kafka连接成功，连接的地址为：" + paramsDTO.getAddress() + ":" + paramsDTO.getPort());
            return true;
        } catch (Exception e){
            WebSocketUtil.error(paramsDTO.getTaskId(),"Kafka连接失败，请重新尝试！");
            return false;
        }
    }

    public static Producer<String, String> getProducer(ParamsDTO paramsDTO){
        // 1. 判断是否能连接
        if (!testConnection(paramsDTO)){
            return null;
        }
        // 2. 创建生产者
        Map<String, Object> properties = getProperties(paramsDTO);
        return new KafkaProducer<>(properties);
    }

    public static void closeProducer(Producer<String, String> producer){
        if (producer != null){
            producer.close();
        }
    }
}
