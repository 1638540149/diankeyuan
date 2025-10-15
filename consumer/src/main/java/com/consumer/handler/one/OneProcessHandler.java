package com.consumer.handler.one;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.consumer.entity.Result;
import com.consumer.entity.one.AlgorithmOneInput;
import com.consumer.entity.one.AlgorithmOneOutput;
import com.consumer.mapper.OneInputMapper;
import com.consumer.mapper.OneOutputMapper;
import com.consumer.utils.HttpRequestUtils;
import com.consumer.utils.IdWorker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static com.consumer.utils.RedisConstants.ONE_INPUT_KEY;
import static com.consumer.utils.RedisConstants.ONE_OUTPUT_KEY;

/**
 * @Title: ProcessHandler
 * @Author 王禹
 * @Package com.consumer.utils
 * @Date 2025/2/19 10:04
 * @description:
 */
@Slf4j
@Component
public class OneProcessHandler {

    @Autowired
    private OneInputMapper inputMapper;

    @Autowired
    private OneOutputMapper outputMapper;

    @Value("${url.PredictY}")
    private String predictYUrl;

    @Resource
    private IdWorker worker;

    /*private static final BlockingQueue<List<?>> SAVE_TASKS = new ArrayBlockingQueue(1024 * 1024);
    private static final ExecutorService SAVE_EXECUTORS = Executors.newSingleThreadExecutor();

    @PostConstruct
    private void init(){
        SAVE_EXECUTORS.submit(new SaveHandler(inputMapper, outputMapper));
    }

    private class SaveHandler implements Runnable {

        private final OneInputMapper inputMapper;
        private final OneOutputMapper outputMapper;

        public SaveHandler(OneInputMapper inputMapper, OneOutputMapper outputMapper) {
            this.inputMapper = inputMapper;
            this.outputMapper = outputMapper;
        }

        @Override
        public void run() {
            try {
                // 获取队列中的任务
                List<?> task = SAVE_TASKS.take();

                // 判断数据类型并调用不同的mapper保存
                if (task instanceof List<?>){
                    if (!task.isEmpty()){
                        if (task.get(0) instanceof AlgorithmOneInput) {
                            // 处理 List<AlgorithmOneInput>
                            List<AlgorithmOneInput> inputList = (List<AlgorithmOneInput>) task;
                            inputMapper.insert(inputList);
                            log.info("已经将input结果存入数据库");
                        }else if (task.get(0) instanceof AlgorithmOneOutput){
                            // 处理 List<AlgorithmOneOutput>
                            List<AlgorithmOneOutput> outputList = (List<AlgorithmOneOutput>) task;
                            outputMapper.insert(outputList);
                            log.info("已经将output结果存入数据库");
                        }
                    }
                }
            } catch (InterruptedException e) {
                log.error("保存数据库出现错误", e);
            }
        }
    }*/

    public void processMessage(String message){
        // 处理消息
        JSONObject jsonObject = new JSONObject();
        String[] split = message.split(",");
        String timestamp = split[0];
        jsonObject.put("timestamp", timestamp);
        String[] values = Arrays.copyOfRange(split, 1, split.length);
        jsonObject.put("values", values);
        String jsonString = jsonObject.toJSONString();
        // 拿到消息 先使用WebSocket发送到前端
        try {
            OneInputHandler.sendLog(jsonString);
            log.info("算法一的回放数据转发到websocket");
            // 然后将该消息展平，使用,进行分割。然后形成41个input，保存到数据库
            List<AlgorithmOneInput> inputList = getInputList(split);
            /*if (!inputList.isEmpty()){
                SAVE_TASKS.add(inputList);
            }*/
            inputMapper.insert(inputList);
            log.info("算法一的回放数据存入数据库");
        } catch (IOException e) {
            log.error("WebSocket发送消息失败", e);
            throw new RuntimeException(e);
        }

        // 调用接口，然后拿到结果，结果一方面也发送数据到前端，另一方面是存储起来
        try {
            String posted = HttpRequestUtils.postSync(predictYUrl, jsonString);
            Result result = JSON.parseObject(JSON.parseObject(posted).get("data").toString(), Result.class);
            log.info("算法一预测结果：timestamp: {},values: [{}, {}, ..., {}, {}]",
                    result.getTimestamp(), result.getValues()[0],result.getValues()[1],
                    result.getValues()[result.getValues().length - 2],result.getValues()[result.getValues().length - 1]);
            OneOutputHandler.sendLog(JSON.toJSONString(result));
            log.info("算法一的预测数据转发到websocket");
            List<AlgorithmOneOutput> outputList = getOutputList(result);
            // SAVE_TASKS.add(outputList);
            outputMapper.insert(outputList);
            log.info("算法一的预测数据存入数据库");
        } catch (IOException e) {
            log.error("调用接口失败", e);
            throw new RuntimeException(e);
        }
    }

    private List<AlgorithmOneInput> getInputList(String[] split){
        List<AlgorithmOneInput> inputList = new ArrayList<>();
        // 检查数组长度是否符合要求，确保每个input对应21个数据
        if (split.length != 862) {
            log.error("算法一输入数据的长度错误");
            return inputList;
        }
        int inputCount = 1;
        for (int i = 1; i < split.length; i+= 21) {
            AlgorithmOneInput input = new AlgorithmOneInput();
            // 生成全局唯一ID
            long id = worker.nextId(ONE_INPUT_KEY);
            input.setId(id);
            input.setTime(split[0]);
            input.setNode(inputCount++);
            input.setR(split[i]);
            input.setX(split[i + 1]);
            input.setB(split[i + 2]);
            input.setTao(split[i + 3]);
            input.setTheta(split[i + 4]);
            input.setPds(split[i + 5]);
            input.setQds(split[i + 6]);
            input.setGss(split[i + 7]);
            input.setBss(split[i + 8]);
            input.setPgs(split[i + 9]);
            input.setVgs(split[i + 10]);
            input.setIs1(split[i + 11]);
            input.setIs2(split[i + 12]);
            input.setPdt(split[i + 13]);
            input.setQdt(split[i + 14]);
            input.setGst(split[i + 15]);
            input.setBst(split[i + 16]);
            input.setPgt(split[i + 17]);
            input.setVgt(split[i + 18]);
            input.setIt1(split[i + 19]);
            input.setIt2(split[i + 20]);

            inputList.add(input);
        }

        return inputList;
    }

    private List<AlgorithmOneOutput> getOutputList(Result result){
        String timestamp = result.getTimestamp();
        String[] values = result.getValues();

        List<AlgorithmOneOutput> outputList = new ArrayList<>();
        if (values.length > 1 && values.length % 8 == 0) {
            int outputCount = 1;
            for (int i = 0; i < values.length; i+= 8) {
                AlgorithmOneOutput output = new AlgorithmOneOutput();
                output.setId(worker.nextId(ONE_OUTPUT_KEY));
                output.setTime(timestamp);
                output.setNode(outputCount++);
                output.setPref(values[i]);
                output.setPimf(values[i + 1]);
                output.setIref(values[i + 2]);
                output.setIimf(values[i + 3]);
                output.setPret(values[i + 4]);
                output.setPimt(values[i + 5]);
                output.setIret(values[i + 6]);
                output.setIrmt(values[i + 7]);

                outputList.add(output);
            }
        }

        return outputList;
    }
}
