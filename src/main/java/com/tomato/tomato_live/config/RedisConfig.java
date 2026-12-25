
package com.tomato.tomato_live.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.script.DefaultRedisScript;

@Configuration
public class RedisConfig {

    @Bean
    public DefaultRedisScript<Long> riderLocationUpdateScript() {

        DefaultRedisScript<Long> script =
                new DefaultRedisScript<>();


        script.setScriptText("""
                local current = redis.call(
                    'ZSCORE', KEYS[3], ARGV[1]
                )

                if current and
                   tonumber(current) > tonumber(ARGV[4]) then
                    return 0
                end

                redis.call(
                    'GEOADD',
                    KEYS[1],
                    ARGV[2],
                    ARGV[3],
                    ARGV[1]
                )

                redis.call(
                    'HSET',
                    KEYS[2],
                    'longitude', ARGV[2],
                    'latitude', ARGV[3],
                    'updated_at', ARGV[4]
                )

                redis.call(
                    'ZADD',
                    KEYS[3],
                    ARGV[4],
                    ARGV[1]
                )

                redis.call(
                    'EXPIRE',
                    KEYS[2],
                    ARGV[5]
                )

                return 1
                """);


        script.setResultType(Long.class);

        return script;
    }

    @Bean
    public DefaultRedisScript<Long> staleRiderCleanupScript() {

        DefaultRedisScript<Long> script =
                new DefaultRedisScript<>();


        script.setScriptText("""
                local staleRiders = redis.call(
                    'ZRANGEBYSCORE',
                    KEYS[2],
                    '-inf',
                    '(' .. ARGV[1],
                    'LIMIT',
                    0,
                    ARGV[2]
                )

                for _, riderId in ipairs(staleRiders) do

                    redis.call(
                        'ZREM',
                        KEYS[1],
                        riderId
                    )

                    redis.call(
                        'ZREM',
                        KEYS[2],
                        riderId
                    )

                end

                return #staleRiders
                """);


        script.setResultType(Long.class);

        return script;
    }

}
