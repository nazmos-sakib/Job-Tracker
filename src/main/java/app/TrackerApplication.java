package app;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
public class TrackerApplication {
 private static String[] arguments;
 public static void main(String[] args) { arguments=args; SpringApplication.run(TrackerApplication.class,args); }
 public static void restart(org.springframework.context.ConfigurableApplicationContext context) {
  Thread thread=new Thread(()->{
   try{Thread.sleep(1000);}catch(InterruptedException e){Thread.currentThread().interrupt();return;}
   context.close();
   SpringApplication.run(TrackerApplication.class,arguments==null?new String[0]:arguments);
  },"tracker-restart");
  thread.setDaemon(false);thread.start();
 }
}
