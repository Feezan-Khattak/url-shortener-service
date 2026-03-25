package lib.idgen;

public class SnowflakeIdGenerator {
   private final long epoch;
   private final long datacenterId;
   private final long workerId;

   private static final long DATA_CENTER_BITS = 5L;
   private static final long WORKER_BITS = 5L;
   private static final long SEQUENCE_BITS = 12L;

   private static final long WORKER_SHIFT = SEQUENCE_BITS;
   private static final long DATACENTER_SHIFT = SEQUENCE_BITS + WORKER_BITS;
   private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_BITS + DATA_CENTER_BITS;

   private static final long SEQUENCE_MASK = ~(-1L << SEQUENCE_BITS);

   private long sequence = 0L;
   private long lastTimestamp = -1L;

   public SnowflakeIdGenerator(long datacenterId, WorkerIdProvider workerIdProvider, long epoch) {
      this.datacenterId = datacenterId;
      this.workerId = workerIdProvider.getWorkerId();
      this.epoch = epoch;
   }

   public synchronized long nextId() {
      long timestamp = System.currentTimeMillis();

      if (timestamp < lastTimestamp) {
         long diff = lastTimestamp - timestamp;

         if (diff <= 5) {
            timestamp = waitUntil(lastTimestamp);
         } else {
            throw new RuntimeException("Clock moved backwards");
         }
      }

      if (timestamp == lastTimestamp) {
         sequence = (sequence + 1) & SEQUENCE_MASK;

         if (sequence == 0) {
            timestamp = waitNextMillis(lastTimestamp);
         }
      } else {
         sequence = 0;
      }

      lastTimestamp = timestamp;

      return ((timestamp - epoch) << TIMESTAMP_SHIFT)
             | (datacenterId << DATACENTER_SHIFT)
             | (workerId << WORKER_SHIFT)
             | sequence;
   }

   private long waitNextMillis(long lastTimestamp) {
      long timestamp = System.currentTimeMillis();
      while (timestamp <= lastTimestamp) {
         timestamp = System.currentTimeMillis();
      }
      return timestamp;
   }

   private long waitUntil(long target) {
      long timestamp = System.currentTimeMillis();
      while (timestamp < target) {
         timestamp = System.currentTimeMillis();
      }
      return timestamp;
   }
}