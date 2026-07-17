package com.example.YT_MS_OrderService04;

import com.example.ProductServiceGrpc;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.grpc.client.ImportGrpcClients;

@SpringBootApplication
@EnableDiscoveryClient

public class YtMsOrderService04Application {

	public static void main(String[] args) {
		SpringApplication.run(YtMsOrderService04Application.class, args);
	}

}
