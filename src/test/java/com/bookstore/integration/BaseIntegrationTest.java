package com.bookstore.integration;

import com.bookstore.data.fakers.CustomFaker;
import com.redis.testcontainers.RedisContainer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.DockerImageName;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BaseIntegrationTest {

  protected static final String HOST = "http://localhost:";

  protected final CustomFaker faker = new CustomFaker();

  @Container @ServiceConnection
  static PostgreSQLContainer<?> postgreSQLContainer =
      new PostgreSQLContainer<>(DockerImageName.parse("postgres"));

  @Container @ServiceConnection
  static RedisContainer redisContainer = new RedisContainer(DockerImageName.parse("redis:latest"));

  static {
    postgreSQLContainer.start();
    redisContainer.start();
  }
}
