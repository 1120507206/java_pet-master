package com.gk.study;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author lengqin1024(微信)
 * @email net936@163.com
 */
@SpringBootApplication
public class MySpringApplication {

    public static void main(String[] args) {
        try {
            SpringApplication.run(MySpringApplication.class, args);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("应用启动失败: " + e.getMessage());
        }
    }

}
