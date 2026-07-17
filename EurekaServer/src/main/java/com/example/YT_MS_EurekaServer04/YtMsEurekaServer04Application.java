package com.example.YT_MS_EurekaServer04;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class YtMsEurekaServer04Application {

	public static void main(String[] args) {
		SpringApplication.run(YtMsEurekaServer04Application.class, args);
	}

}
