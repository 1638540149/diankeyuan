package com.wy.dataplayback;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.wy.dataplayback.mapper")
public class DataplaybackApplication {

	public static void main(String[] args) {
		SpringApplication.run(DataplaybackApplication.class, args);
	}

}
