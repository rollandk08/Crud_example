package security;
import java.util.concurrent.ConcurrentHashMap;
/** Límite local por IP: cinco intentos fallidos cada cinco minutos. */
public final class LoginThrottle {
 private record Attempt(long start,int count) { }
 private final ConcurrentHashMap<String,Attempt> attempts=new ConcurrentHashMap<>();
 public synchronized boolean acquire(String key) {
  long now=System.currentTimeMillis();
  attempts.entrySet().removeIf(e -> now-e.getValue().start()>300000);
  if(attempts.size()>=10000 && !attempts.containsKey(key)) return false;
  Attempt a=attempts.get(key);
  if(a!=null && a.count()>=5) return false;
  attempts.put(key,new Attempt(a==null?now:a.start(),a==null?1:a.count()+1)); return true;
 }
 public void success(String key){attempts.remove(key);}
}
