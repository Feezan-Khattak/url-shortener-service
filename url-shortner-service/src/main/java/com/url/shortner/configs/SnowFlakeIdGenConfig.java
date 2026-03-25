package com.url.shortner.configs;

import lib.idgen.InMemoryWorkerIdProvider;
import lib.idgen.SnowflakeIdGenerator;
import lib.idgen.WorkerIdProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SnowFlakeIdGenConfig {

   /* For Redis - you can use this setup by adding the redis dependency in the pom file
   @Bean
   public SnowflakeIdGenerator idGenerator(StringRedisTemplate redisTemplate) {
      WorkerIdProvider workerIdProvider = new RedisWorkerIdProvider(redisTemplate);

      long datacenterId = 1;
      long customEpoch = 1700000000000L;

      return new SnowflakeIdGenerator(datacenterId, workerIdProvider, customEpoch);
   }
   */

   @Bean
   public SnowflakeIdGenerator idGenerator() {
      WorkerIdProvider workerIdProvider = new InMemoryWorkerIdProvider(1);

      return new SnowflakeIdGenerator(1, workerIdProvider, 1700000000000L);
   }
}
