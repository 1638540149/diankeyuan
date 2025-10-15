package com.consumer;

import com.consumer.entity.one.AlgorithmOneInput;
import com.consumer.entity.one.AlgorithmOneOutput;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Lazy;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

@SpringBootTest
class ConsumerApplicationTests {

    @Test
    void contextLoads() {
        List<AlgorithmOneInput> list = new ArrayList<>();
        list.add(new AlgorithmOneInput());

        System.out.println(list.get(0) instanceof AlgorithmOneInput);
    }

    @Test
    void lieshu() throws Exception{
        BufferedReader reader = new BufferedReader(new FileReader("G:\\diankeyuan\\data\\graph_data.csv"));
        String line = reader.readLine();

        String[] split = line.split(",");
        System.out.println(split.length);

        System.out.println(split[0]);
        System.out.println(split[120]);
        System.out.println(split[121]);

        reader.close();
    }
}
