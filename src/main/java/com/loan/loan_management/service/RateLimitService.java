package com.loan.loan_management.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RateLimitService {

//    private static final int MAX_REQUESTS = 10;
//    private static final Duration WINDOW = Duration.ofMinutes(1);
//
//    private final StringRedisTemplate redisTemplate;
//
//    public boolean isAllowed(final String key) {
//
//        Long currentCount = redisTemplate.opsForValue().increment(key);
//
//        if (currentCount == null) {
//            return false;
//        }
//
//        if (currentCount == 1) {
//            redisTemplate.expire(key, WINDOW);
//        }
//
//        return currentCount <= MAX_REQUESTS;
//    }
    // this above is the fixed limit


    // the below is token bucket
    private static final int CAPACITY = 10;

    /*
     * 1 token is added every second.
     */
    private static final double REFILL_RATE = 0.1;

    private final StringRedisTemplate redisTemplate;

    public boolean isAllowed(final String key) {

        String redisKey = "rate-limit:token-bucket:" + key;

        String script = """
                local bucket = KEYS[1]

                local capacity = tonumber(ARGV[1])
                local refillRate = tonumber(ARGV[2])
                local now = tonumber(ARGV[3])

                local data = redis.call("HMGET", bucket, "tokens", "timestamp")

                local tokens = tonumber(data[1])
                local timestamp = tonumber(data[2])

                if tokens == nil then
                    tokens = capacity
                    timestamp = now
                end

                local elapsed = now - timestamp

                local refilledTokens =
                    math.min(
                        capacity,
                        tokens + (elapsed * refillRate)
                    )

                if refilledTokens >= 1 then

                    refilledTokens = refilledTokens - 1

                    redis.call(
                        "HSET",
                        bucket,
                        "tokens",
                        refilledTokens,
                        "timestamp",
                        now
                    )

                    redis.call(
                        "EXPIRE",
                        bucket,
                        120
                    )

                    return 1

                else

                    redis.call(
                        "HSET",
                        bucket,
                        "tokens",
                        refilledTokens,
                        "timestamp",
                        now
                    )

                    redis.call(
                        "EXPIRE",
                        bucket,
                        120
                    )

                    return 0
                end
                """;

        Long result = redisTemplate.execute(
                org.springframework.data.redis.core.script.RedisScript.of(
                        script,
                        Long.class
                ),
                java.util.List.of(redisKey),
                String.valueOf(CAPACITY),
                String.valueOf(REFILL_RATE),
                String.valueOf(System.currentTimeMillis() / 1000)
        );

        System.out.println(
                "Rate limit result for key " + redisKey + " = " + result
        );

        return Long.valueOf(1).equals(result);
    }
}