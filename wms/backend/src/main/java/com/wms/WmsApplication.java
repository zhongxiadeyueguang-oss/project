package com.wms;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.wms.mapper")
public class WmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(WmsApplication.class, args);
        System.out.println("""
                ------------------------------------------------------------
                  WMS 仓储管理系统后端启动成功
                  接口地址: http://localhost:8080/api
                  默认账号: admin / 123456
                ------------------------------------------------------------""");
    }
}
