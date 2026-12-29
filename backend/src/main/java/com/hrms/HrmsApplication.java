package com.hrms;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 玉俊人力管理系统（HRMS）启动类
 * 毕业设计项目：Spring Boot + MyBatis-Plus + MySQL + Vue3
 */
@SpringBootApplication
@MapperScan("com.hrms.mapper")
public class HrmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(HrmsApplication.class, args);
        System.out.println("==========================================");
        System.out.println("  玉俊人力管理系统启动成功！");
        System.out.println("  访问地址：http://localhost:8080");
        System.out.println("  默认账号：admin / 123456");
        System.out.println("==========================================");
    }
}
