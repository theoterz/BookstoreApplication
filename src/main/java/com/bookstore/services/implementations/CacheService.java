package com.bookstore.services.implementations;

import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CacheService {

  private final RedisTemplate<String, String> redisTemplate;

  public void clearCache(String keyName) {
    // Using Redis' KEYS command with a wildcard pattern to delete matching keys
    Set<String> keys = redisTemplate.keys(String.format("%s*", keyName));
    for (String key : keys) {
      redisTemplate.delete(key);
    }
  }
}
