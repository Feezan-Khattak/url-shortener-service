package lib.idgen;

public class InMemoryWorkerIdProvider implements WorkerIdProvider {

   private final long workerId;

   public InMemoryWorkerIdProvider(long workerId) {
      this.workerId = workerId;
   }

   @Override
   public long getWorkerId() {
      return workerId;
   }
}
