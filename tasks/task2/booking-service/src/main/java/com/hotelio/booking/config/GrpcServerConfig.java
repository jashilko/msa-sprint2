package com.hotelio.booking.config;

import com.hotelio.booking.grpc.BookingGrpcService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class GrpcServerConfig {

    @Value("${grpc.server.port:9090}")
    private int port;

    @Bean(destroyMethod = "shutdown")
    public Server grpcServer(BookingGrpcService bookingGrpcService)
            throws IOException {

        return ServerBuilder.forPort(port)
                .addService(bookingGrpcService)
                .build()
                .start();
    }
}