package com.consumer.handler.two;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.consumer.entity.Result;
import com.consumer.entity.two.AlgorithmTwoInput;
import com.consumer.entity.two.AlgorithmTwoOutput;
import com.consumer.mapper.TwoInputMapper;
import com.consumer.mapper.TwoOutputMapper;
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

import static com.consumer.utils.RedisConstants.TWO_INPUT_KEY;
import static com.consumer.utils.RedisConstants.TWO_OUTPUT_KEY;

/**
 * @Title: TwoProcessHandler
 * @Author 王禹
 * @Package com.consumer.handler.two
 * @Date 2025/2/19 15:11
 * @description:
 */
@Slf4j
@Component
public class TwoProcessHandler {

    @Autowired
    private TwoInputMapper inputMapper;

    @Autowired
    private TwoOutputMapper outputMapper;

    @Value("${url.DssePredictY}")
    private String dssePredictY;

    @Resource
    private IdWorker worker;

    /*private static final BlockingQueue<List<?>> SAVE_TASKS = new ArrayBlockingQueue<>(1024 * 1024);
    private static final ExecutorService SAVE_EXECUTORS = Executors.newSingleThreadExecutor();

    @PostConstruct
    private void init(){
        SAVE_EXECUTORS.submit(new SaveHandler(inputMapper, outputMapper));
    }

    private class SaveHandler implements Runnable{
        private final TwoInputMapper inputMapper;
        private final TwoOutputMapper outputMapper;

        public SaveHandler(TwoInputMapper inputMapper, TwoOutputMapper outputMapper) {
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
                        if (task.get(0) instanceof AlgorithmTwoInput) {
                            // 处理 List<AlgorithmTwoInput>
                            List<AlgorithmTwoInput> inputList = (List<AlgorithmTwoInput>) task;
                            inputMapper.insert(inputList);
                            log.info("已经将input结果存入数据库");
                        }else if (task.get(0) instanceof AlgorithmTwoOutput){
                            // 处理 List<AlgorithmTwoOutput>
                            List<AlgorithmTwoOutput> outputList = (List<AlgorithmTwoOutput>) task;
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


    public void processMessage(String message) {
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
            TwoInputHandler.sendLog(jsonString);
            log.info("算法二的回放数据转发到websocket");
            // 然后将该消息展平，使用,进行分割。然后形成29行input，保存到数据库
            List<AlgorithmTwoInput> inputList = getInputList(split);
            /*if (!inputList.isEmpty()){
                SAVE_TASKS.add(inputList);
            }*/
            inputMapper.insert(inputList);
            log.info("算法二的回放数据存入数据库");
        } catch (IOException e) {
            log.error("WebSocket发送消息失败", e);
            throw new RuntimeException(e);
        }

        // 调用接口，然后拿到结果，结果一方面也发送数据到前端，另一方面是存储起来
        try {
            String posted = HttpRequestUtils.postSync(dssePredictY, jsonString);
            Result result = JSON.parseObject(JSON.parseObject(posted).get("data").toString(), Result.class);
            log.info("算法二预测结果：timestamp: {},values: [{}, {}, ..., {}, {}]",
                    result.getTimestamp(), result.getValues()[0],result.getValues()[1],
                    result.getValues()[result.getValues().length - 2],result.getValues()[result.getValues().length - 1]);
            TwoOutputHandler.sendLog(JSON.toJSONString(result));
            log.info("算法二的预测数据转发到websocket");
            List<AlgorithmTwoOutput> outputList = getOutputList(result);
            /*SAVE_TASKS.add(outputList);*/
            outputMapper.insert(outputList);
            log.info("算法二的预测数据存入数据库");
        } catch (IOException e) {
            log.error("调用接口失败", e);
            throw new RuntimeException(e);
        }
    }

    private List<AlgorithmTwoOutput> getOutputList(Result result) {
        List<AlgorithmTwoOutput> outputList = new ArrayList<>();

        String timestamp = result.getTimestamp();
        String[] values = result.getValues();

        if (values.length != 30){
            log.error("算法二输出数据的长度错误");
            return outputList;
        }
        int outputCount = 1;
        for (int i = 0; i < values.length; i += 2) {
            AlgorithmTwoOutput output = new AlgorithmTwoOutput();
            output.setId(worker.nextId(TWO_OUTPUT_KEY));
            output.setTime(timestamp);
            output.setNode(outputCount++);
            output.setVmPu(values[i]);
            output.setVaRad(values[i + 1]);

            outputList.add(output);
        }

        return outputList;
    }

    private List<AlgorithmTwoInput> getInputList(String[] split) {
        List<AlgorithmTwoInput> inputList = new ArrayList<>();
        // 首先检查数据长度，用,号进行分割，确保长度是
        if (split.length != 205) {
            log.error("算法二输入数据的长度错误");
            return inputList;
        }

        // 第一列 即下标为0的位置是time
        String time = split[0];
        // 从第二列开始 即下标为1 到 第121列 即下标为 120是节点
        int inputCount = 1;
        for (int i = 1; i < 121; i += 8) {
            AlgorithmTwoInput input = new AlgorithmTwoInput();
            input.setId(worker.nextId(TWO_INPUT_KEY));
            input.setTime(time);
            input.setType(0);
            input.setNum(inputCount++);
            input.setNV(split[i]);
            input.setNStdV(split[i + 1]);
            input.setNRad(split[i + 2]);
            input.setNStdRad(split[i + 3]);
            input.setNP(split[i + 4]);
            input.setNStdP(split[i + 5]);
            input.setNQ(split[i + 6]);
            input.setNStdQ(split[i + 7]);
            inputList.add(input);
        }
        inputCount = 1; // 重置编号
        // 第167列 即下标为166 到末尾是所有的边
        for (int i = 121; i < split.length; i += 6) {
            AlgorithmTwoInput input = new AlgorithmTwoInput();
            input.setId(worker.nextId(TWO_INPUT_KEY));
            input.setTime(time);
            input.setType(1);
            input.setNum(inputCount++);
            input.setEP(split[i]);
            input.setEStdP(split[i + 1]);
            input.setEQ(split[i + 2]);
            input.setEStdQ(split[i + 3]);
            input.setEG(split[i + 4]);
            input.setEB(split[i + 5]);
            inputList.add(input);
        }
        return inputList;
    }
}
