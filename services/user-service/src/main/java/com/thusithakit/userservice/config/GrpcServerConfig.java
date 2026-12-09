package com.thusithakit.userservice.config;

import com.thusithakit.userservice.grpc.UserPreferencesGrpcService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcServerConfig {

  private static final Logger log =
      LoggerFactory.getLogger(GrpcServerConfig.class);

  @Bean(initMethod = "start", destroyMethod = "shutdown")
  public Server grpcServer(
      UserPreferencesGrpcService grpcService,
      @Value("${grpc.server.port:9001}") int port
  ) {
    log.info("Configuring gRPC server on port {}", port);

    return ServerBuilder.forPort(port)
        .addService(grpcService)
        .build();
  }
}