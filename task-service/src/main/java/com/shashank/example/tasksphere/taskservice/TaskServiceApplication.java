package com.shashank.example.tasksphere.taskservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = {
        "com.shashank.example.tasksphere.commonutility",
        "com.shashank.example.tasksphere.taskservice"
})
@EnableJpaAuditing
public class TaskServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskServiceApplication.class, args);
    }
}
