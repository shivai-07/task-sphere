package com.shashank.example.tasksphere.usersservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;



@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = {
        "com.shashank.example.tasksphere.usersservice",
        "com.shashank.example.tasksphere.commonutility"
})
@EnableJpaAuditing
public class UsersServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UsersServiceApplication.class, args);
    }

}
