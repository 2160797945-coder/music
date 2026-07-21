package com.example.online.music;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.online.music.mapper")
public class OnlineMusicApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineMusicApplication.class, args);


        System.out.println("佛祖保佑了");
    }

}

