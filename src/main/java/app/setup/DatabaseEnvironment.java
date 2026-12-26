package app.setup;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.*;
import java.util.*;
public class DatabaseEnvironment implements EnvironmentPostProcessor, Ordered {
 public int getOrder(){return Ordered.LOWEST_PRECEDENCE;}
 public void postProcessEnvironment(ConfigurableEnvironment env,SpringApplication app){
  // Test profiles may supply an isolated datasource directly.
  if(env.getProperty("tracker.test-database",Boolean.class,false)) {
   env.getPropertySources().addFirst(new MapPropertySource("trackerReady",Map.of("tracker.database-ready",true)));
   return;
  }
  boolean ready=false;
  Map<String,Object> settings=new HashMap<>();
  try{
   Properties p=DatabaseSettings.load();
   if(p.containsKey("url") && p.containsKey("username") && p.containsKey("password")){
    DatabaseSettings.test(p.getProperty("url"),p.getProperty("username"),p.getProperty("password"));
    settings.put("spring.datasource.url",p.getProperty("url"));
    settings.put("spring.datasource.username",p.getProperty("username"));
    settings.put("spring.datasource.password",p.getProperty("password"));
    ready=true;
   }
  }catch(Exception ignored){ /* Setup remains available when the database is offline. */ }
  settings.put("tracker.database-ready",ready);
  if(!ready) settings.put("spring.autoconfigure.exclude",String.join(",",
   "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration",
   "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration",
   "org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration",
   "org.springframework.boot.autoconfigure.transaction.TransactionAutoConfiguration"));
  env.getPropertySources().addFirst(new MapPropertySource("trackerDatabase",settings));
 }
}
