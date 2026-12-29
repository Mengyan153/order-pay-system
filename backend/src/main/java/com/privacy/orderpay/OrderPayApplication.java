package com.privacy.orderpay;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableAsync
@EnableScheduling
@SpringBootApplication
@MapperScan("com.privacy.orderpay.mapper")
public class OrderPayApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderPayApplication.class, args);
    }
}
