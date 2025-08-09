package programmerzamannow.restful.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import programmerzamannow.restful.entity.User;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RateLimiterService {

  private final StringRedisTemplate stringRedisTemplate;

  public static final Duration EXPIRE_TIME = Duration.ofSeconds(10);

  public static final long MAX_REQUESTS = 10L;

  public static final long FIRST_REQUEST = 1L;

  public boolean isAllowed(User user) {

    String key = user.getUsername();

    Long increment = stringRedisTemplate.opsForValue().increment(key);
    Assert.notNull(increment, "Increment value must not be null");

    if (increment == FIRST_REQUEST) {
      stringRedisTemplate.expire(key, EXPIRE_TIME);
    }

    return increment <= MAX_REQUESTS;
  }

}
