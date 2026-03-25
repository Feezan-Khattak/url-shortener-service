package lib.idgen;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.util.UUID;

public class RedisWorkerIdProvider implements WorkerIdProvider {

   private static final int MAX_WORKER_ID = 31;
   private static final String KEY_PREFIX = "snowflake:worker:";

   private final StringRedisTemplate redisTemplate;
   private final String instanceId;

   private long workerId;

   public RedisWorkerIdProvider(StringRedisTemplate redisTemplate) {
      this.redisTemplate = redisTemplate;
      this.instanceId = UUID.randomUUID().toString();
      init();
   }

   private void init() {
      for (int i = 0; i <= MAX_WORKER_ID; i++) {
         String key = KEY_PREFIX + i;

         Boolean success = redisTemplate.opsForValue()
             .setIfAbsent(key, instanceId, Duration.ofMinutes(5));

         if (Boolean.TRUE.equals(success)) {
            this.workerId = i;
            startRenewal(key);
            return;
         }
      }

      throw new RuntimeException("No workerId available");
   }

   private void startRenewal(String key) {
      Thread thread = new Thread(() -> {
         while (true) {
            try {
               Thread.sleep(60_000);
               redisTemplate.expire(key, Duration.ofMinutes(5));
            } catch (Exception ignored) {}
         }
      });
      thread.setDaemon(true);
      thread.start();
   }

   @Override
   public long getWorkerId() {
      return workerId;
   }
}