package com.cbec;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 跨境电商多店铺订单与报关管理系统 · 启动类
 * 端口 8080，数据库 new_027（见 application.yml）
 */
@SpringBootApplication
@MapperScan("com.cbec.mapper")
public class CbecApplication {

    public static void main(String[] args) {
        SpringApplication.run(CbecApplication.class, args);
    }
}
