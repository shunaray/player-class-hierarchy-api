package com.example.playerclasses;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@SpringBootApplication
@EnableAspectJAutoProxy
public class HierarchicalPlayerClassApplication {

    public static void main(String[] args) {
        SpringApplication.run(HierarchicalPlayerClassApplication.class, args);
    }
}
