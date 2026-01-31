package com.shop.apiservice.configuration;


import com.shop.shopcommon.grpc.ProductSearchServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;


@Configuration
public class GrpcClientConfig {
    @Value("${grpc.client.search-service.host:localhost}")
    private String host;

    @Value("${grpc.client.search-service.port:9090}")
    private int port;

    @Bean(destroyMethod = "shutdown") // Đảm bảo đóng kết nối khi stop app
    public ManagedChannel searchServiceChannel() {
        return ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .keepAliveTime(30, TimeUnit.SECONDS)
                .build();
    }

    @Bean
    public ProductSearchServiceGrpc.ProductSearchServiceBlockingStub productSearchStub(ManagedChannel channel) {
        return ProductSearchServiceGrpc.newBlockingStub(channel);
    }
}
