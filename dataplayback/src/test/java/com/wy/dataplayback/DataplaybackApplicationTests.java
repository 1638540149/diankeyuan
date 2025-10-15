package com.wy.dataplayback;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@SpringBootTest
class DataplaybackApplicationTests {
	private final static ExecutorService THREAD_POOLS = Executors.newCachedThreadPool();
	private class Handled implements Runnable {

		@Override
		public void run() {

		}
	}
	@Test
	void contextLoads() {
		Future<?> future = THREAD_POOLS.submit(new Handled());

	}

}
