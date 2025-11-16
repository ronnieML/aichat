package com.hes.aichat;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.hes.aichat.mapper")  // 添加这个注解扫描Mapper接口
public class AichatApplication {

	public static void main(String[] args) {
		SpringApplication.run(AichatApplication.class, args);
	}

}
