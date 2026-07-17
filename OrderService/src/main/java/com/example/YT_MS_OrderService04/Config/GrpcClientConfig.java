package com.example.YT_MS_OrderService04.Config;

import com.example.ProductServiceGrpc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;

@Configuration
public class GrpcClientConfig {

    @Bean
    ProductServiceGrpc.ProductServiceBlockingStub productServiceBlockingStub(GrpcChannelFactory channels) {
        return ProductServiceGrpc.newBlockingStub(channels.createChannel("dns:///product-service:9090"));
    }

    @Bean
    ProductServiceGrpc.ProductServiceStub productServiceStub(GrpcChannelFactory channels) {
        return ProductServiceGrpc.newStub(channels.createChannel("dns:///product-service:9090"));
    }
}