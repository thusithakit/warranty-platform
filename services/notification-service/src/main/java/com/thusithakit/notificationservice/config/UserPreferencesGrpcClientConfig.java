package com.thusithakit.notificationservice.config;

import com.thusithakit.contracts.user.v1.UserPreferencesServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserPreferencesGrpcClientConfig {

  @Bean(destroyMethod = "shutdown")
  public ManagedChannel userServiceChannel(
      @Value("${app.grpc.user-service.host}") String host,
      @Value("${app.grpc.user-service.port}") int port
  ) {
    return ManagedChannelBuilder
        .forAddress(host, port)
        .usePlaintext()
        .build();
  }

  @Bean
  public UserPreferencesServiceGrpc.UserPreferencesServiceBlockingStub
  userPreferencesBlockingStub(ManagedChannel userServiceChannel) {

    return UserPreferencesServiceGrpc.newBlockingStub(userServiceChannel);
  }
}