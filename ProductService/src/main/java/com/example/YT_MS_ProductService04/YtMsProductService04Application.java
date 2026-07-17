package com.example.YT_MS_ProductService04;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class YtMsProductService04Application {

	public static void main(String[] args) {
		SpringApplication.run(YtMsProductService04Application.class, args);
	}
}
