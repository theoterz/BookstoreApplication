package com.bookstore.integration;

import com.redis.testcontainers.RedisContainer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class BaseIntegrationTest
{

  @Container
  @ServiceConnection
  static PostgreSQLContainer<?> postgreSQLContainer =
          new PostgreSQLContainer<>(DockerImageName.parse("postgres"));

  @Container
  @ServiceConnection
  static RedisContainer redisContainer = new RedisContainer(DockerImageName.parse("redis:latest"));

  static
  {
    postgreSQLContainer.start();
    redisContainer.start();
  }

}
