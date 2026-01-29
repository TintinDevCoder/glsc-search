package com.dd.glsc.search;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class GlscSearchApplication {

    public static void main(String[] args) {
        SpringApplication.run(GlscSearchApplication.class, args);
    }

}
