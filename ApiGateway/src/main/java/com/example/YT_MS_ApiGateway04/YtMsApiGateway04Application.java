package com.example.YT_MS_ApiGateway04;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class YtMsApiGateway04Application {

	public static void main(String[] args) {
		SpringApplication.run(YtMsApiGateway04Application.class, args);
	}

}
