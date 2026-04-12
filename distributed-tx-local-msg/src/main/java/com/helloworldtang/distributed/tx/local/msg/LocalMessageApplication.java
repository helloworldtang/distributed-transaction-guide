package com.helloworldtang.distributed.tx.local.msg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LocalMessageApplication {
    public static void main(String[] args) {
        SpringApplication.run(LocalMessageApplication.class, args);
    }
}
