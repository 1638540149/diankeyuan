package com.wy.dataplayback.utils;

import com.wy.dataplayback.entity.ParamsDTO;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Title: FileUtil
 * @Author 王禹
 * @Package com.wy.dataplayback.utils
 * @Date 2025/1/5 16:50
 * @description:
 */
@Component
public class FileUtil {

    @Value("${filePath}")
    private String filePathValue;

    private static String filePath;

    public static List<String> getDataByRecords(ParamsDTO paramsDTO) throws IOException {
        // 根据起始行和结束行来封装数据即可
        int index = 1; //第一行
        List<String> data = new ArrayList<>();
        File file = new File(filePath + "/" + paramsDTO.getFile());
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = reader.readLine()) != null) {
            if (index >= paramsDTO.getStartRow() && index <= paramsDTO.getEndRow()) {
                if (!"".equals(paramsDTO.getColumn().trim())) {
                    // 如果指定了列，则只添加指定列的数据
                    data.add(getDataByColumn(line, paramsDTO, paramsDTO.getTimeStampCol()));
                }else {
                    // 如果没有指定列，则添加所有列的数据
                    data.add(line);
                }
            }
            // 如果index 大于 终止行就可以直接退出了
            if (index > paramsDTO.getEndRow()){
                break;
            }
            index++;
        }
        reader.close();

        return data;
    }

    @PostConstruct
    public void init() {
        filePath = filePathValue;
    }


    /**
     * 以时间戳
     * @param paramsDTO
     * @return
     */
    public static Map<String, List> getDataByTime(ParamsDTO paramsDTO) throws IOException, ParseException {
        Map<String, List> map = new HashMap<>();
        List<String> data = new ArrayList<>();
        List<Long> intervalList = new ArrayList<>();
        List<String> firstList = new ArrayList<>();

        // 1. 根据paramsDTO.getFile() 获取文件名，到filePath中获取数据
        File file = new File(filePath + "/" + paramsDTO.getFile());
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line = reader.readLine();

        // 1.1 判断是否包含第一行，包含第一行则将第一行添加到 firstList
        if (paramsDTO.getFirstRow() == 0){
            // 0: 是 1: 否
            if (!"".equals(paramsDTO.getColumn().trim())) {
                // 如果指定了列，则只添加指定列的数据
                firstList.add(getDataByColumn(line, paramsDTO, paramsDTO.getTimeStampCol()));
            }else {
                // 如果没有指定列，则添加所有列的数据
                firstList.add(line);
            }
            map.put("first", firstList);
        }

        // 2. 判断获取时间戳的方式，如果是自动，则先判断时间戳所在列，否则直接获取时间戳所在列
        Integer timeStampIndex = 0;
        if (paramsDTO.getGetTimeStamp() == 0){
            // 自动获取时间戳列
            timeStampIndex = getTimeStampIndex(paramsDTO);
            if (timeStampIndex == -1){
                WebSocketUtil.sendLog(paramsDTO.getTaskId(),"时间戳格式不匹配，请重新输入！");
                return null;
            }
        }else if (paramsDTO.getGetTimeStamp() == 1){
            // 手动指定时间戳列  用户指定的是 第x列，所以需要减1 例如：第一列、第二列
            timeStampIndex = paramsDTO.getTimeStampCol() - 1;
        }
        // set一下paramsDTO的 后续集合排序的时候用到
        paramsDTO.setTimeStampCol(timeStampIndex);

        // 3. 根据paramsDTO.getStartTime() 和 paramsDTO.getEndTime() 获取开始时间和结束时间的时间戳，然后获取文件中符合该时间段内的所有数据
        long startTime = getTime(paramsDTO.getStartTime(), "yyyy-MM-dd HH:mm:ss");
        long endTime = getTime(paramsDTO.getEndTime(), "yyyy-MM-dd HH:mm:ss");

        while ((line = reader.readLine()) != null){
            String[] split = line.split(",");
            String fileTimeStr = split[timeStampIndex];
            // 判断是否包含双引号，如果包含 则去掉双引号然后再转化为long
            if (isContainQuotation(fileTimeStr)) {
                fileTimeStr = fileTimeStr.replace("\"", "").replace("“", "");
            }
            long fileTime = getTime(fileTimeStr, paramsDTO.getFormat());
            if (fileTime >= startTime && fileTime <= endTime){
                // 如果在起始时间和终止时间内， 将数据添加到data中，
                if (!"".equals(paramsDTO.getColumn().trim())) {
                    // 如果指定了列，则只添加指定列的数据
                    data.add(getDataByColumn(line, paramsDTO, timeStampIndex));
                }else {
                    // 如果没有指定列，则添加所有列的数据
                    data.add(line);
                }
            }
        }
        reader.close();
        // 根据时间戳进行排序
        data.sort(new TransactionComparator(paramsDTO));
        map.put("data", data);

        // 4. 根据每一条数据的时间戳和上一条数据的时间戳，计算数据的时间间隔 interval = 当前时间戳 - 上一条数据的时间戳 第一条数据跳过
        for (int i = 1; i < data.size(); i++) {
            String beforeTime = data.get(i - 1).split(",")[timeStampIndex];
            String currentTime = data.get(i).split(",")[timeStampIndex];
            // 判断是否包含双引号，如果包含 则去掉双引号然后再转化为long
            if (isContainQuotation(beforeTime) || isContainQuotation(currentTime)) {
                beforeTime = beforeTime.replace("\"", "").replace("“", "");
                currentTime = currentTime.replace("\"", "").replace("“", "");
            }
            long before = getTime(beforeTime, paramsDTO.getFormat());
            long current = getTime(currentTime, paramsDTO.getFormat());
            intervalList.add(current - before);
        }

        // 5. 根据回放速率来适当增加或减少对应的间隔， 大于0的 则说明加速，就要 interval / 回放速率，小于0的 则说明减速，就要 interval * 回放速率
        for (int i = 0; i < intervalList.size(); i++) {
            Double speed = paramsDTO.getSpeed();
            if (intervalList.get(i) == null || intervalList.get(i) <= 0) {
                // 如果间隔值无效，则跳过该项
                continue;
            }

            if (speed > 0) {
                Long newInterval = (long) ( intervalList.get(i) / speed);
                intervalList.set(i, newInterval);
            }else if (speed == 1) {
                // 配速等于1 无需操作
            }else if (speed < 0) {
                // 无需操作
            }
        }
        // 6. 将数据和时间间隔存入map中
        map.put("interval", intervalList);
        return map;
    }


    /**
     * 获取时间戳所在列
     * @param paramsDTO
     * @return
     * @throws IOException
     * @throws ParseException
     */
    private static Integer getTimeStampIndex(ParamsDTO paramsDTO) throws IOException, ParseException {
        Integer timeStampIndex = -1;
        // 读取文件，如果文件只有一行，就获取第一行，如果文件行数大于1行，获取第二行
        File file = new File(filePath + "/" + paramsDTO.getFile());
        BufferedReader reader = new BufferedReader(new FileReader(file));
        String format = paramsDTO.getFormat();

        String line = reader.readLine(); // 获取第一行
        if ((line = reader.readLine()) != null){
            // 直接获取第二行
            timeStampIndex = parseLineToFind(line, format);
        }else {
            // 文件只有一行，那么解析第一行 与第二行解析的方式一致
            timeStampIndex = parseLineToFind(line, format);
        }

        return timeStampIndex;
    }

    /**
     * 判断当前行是否包含时间戳列
     * @param line
     * @param format
     * @return
     * @throws ParseException
     */
    private static Integer parseLineToFind(String line, String format) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
        dateFormat.setLenient(false); // 设置严格解析
        Integer timeStampIndex = -1;

        String[] split = line.split(",");
        // 应该是都解析出来了，但是都出现问题了
        int i = 0;
        for (; i < split.length; i++) {
            try {
                dateFormat.parse(split[i]);
                timeStampIndex = i; // 说明解析成功了， 将i 赋值给timeStampIndex并返回
                break;
            } catch (ParseException e) {
                // 如果解析失败，说明不是时间戳，继续循环
            }
        }
        if (i == split.length){
            // 说明没有找到时间戳
            timeStampIndex = -1;
        }

        return timeStampIndex;
    }

    /**
     * 判断字段是否包含双引号，如果包含则需要去掉
     * @param data
     * @return
     */
    private static boolean isContainQuotation(String data){
        return data.contains("\"") || data.contains("“");
    }

    /**
     * 根据格式来获取时间
     * @param time
     * @param format
     * @return
     * @throws ParseException
     */
    private static Long getTime(String time, String format) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
        return dateFormat.parse(time).getTime();
    }

    /**
     * 根据待回放的数据列来获取数据
     *
     * @param paramsDTO
     * @param line
     * @param timeStampIndex
     * @return
     */
    private static String getDataByColumn(String line, ParamsDTO paramsDTO, Integer timeStampIndex){
        String[] lineSplit = line.split(",");
        String[] columns = paramsDTO.getColumn().split(",");
        StringBuffer sb = new StringBuffer();

        boolean hasTimeColumn = false; // 用来判断是否有包含时间列，如果不包含，则默认在最前面添加时间列

        // columns 需要减一
        for (int i = 0; i < columns.length - 1; i++) {
            sb.append(lineSplit[Integer.parseInt(columns[i]) - 1]).append(",");
            if (timeStampIndex == Integer.parseInt(columns[i]) - 1){
                hasTimeColumn = true;
            }
        }
        sb.append(lineSplit[Integer.parseInt(columns[columns.length - 1]) - 1]);

        if (!hasTimeColumn && paramsDTO.getMethod() == 0){
            // 只有以时间戳回放的方式才需要时间戳，并加上
            sb.insert(0, lineSplit[paramsDTO.getTimeStampCol()] + ",");
            // 更新时间戳列位置
            paramsDTO.setTimeStampCol(0);
        }

        return sb.toString();
    }

    /**
     * 根据时间戳来排序
     */
    private static class TransactionComparator implements Comparator<String> {
        private ParamsDTO paramsDTO;
        // 不提供无参数构造
        private TransactionComparator(){}
        public TransactionComparator(ParamsDTO paramsDTO){
            this.paramsDTO = paramsDTO;
        }

        @Override
        public int compare(String record1, String record2) {
            String time1 = record1.split(",")[paramsDTO.getTimeStampCol()];
            String time2 = record2.split(",")[paramsDTO.getTimeStampCol()];

            Long t1 = null;
            Long t2 = null;
            if (isContainQuotation(time1) || isContainQuotation(time2)){
                // 如果包含双引号，则去掉
                time1 = time1.replace("\"", "").replace("“", "");
                time2 = time2.replace("\"", "").replace("“", "");
            }
            try {
                 t1 = getTime(time1, paramsDTO.getFormat());
                 t2 = getTime(time2, paramsDTO.getFormat());
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }

            return (int) (t1 - t2);
        }
    }

}