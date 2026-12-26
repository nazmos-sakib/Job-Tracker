package app.setup;
import app.TrackerApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
@Controller
public class SetupController {
 private final ConfigurableApplicationContext context;
 private final boolean ready;
 public SetupController(ConfigurableApplicationContext context,@Value("${tracker.database-ready:false}") boolean ready){this.context=context;this.ready=ready;}
 @GetMapping("/setup") String setup(Model model){
  model.addAttribute("url","jdbc:postgresql://192.168.2.100:2412/jobtracker");
  model.addAttribute("username","");
  return "setup";
 }
 @PostMapping("/setup") String save(@RequestParam String url,@RequestParam String username,@RequestParam String password,Model model){
  model.addAttribute("url",url);model.addAttribute("username",username);
  try{
   if(username.isBlank() || password.isBlank()) throw new IllegalArgumentException("Enter a database username and password.");
   DatabaseSettings.test(url,username,password);
   DatabaseSettings.save(url,username,password);
  }catch(IllegalArgumentException e){model.addAttribute("error",e.getMessage());return "setup";}
   catch(Exception e){model.addAttribute("error","Could not verify or save the connection. Check the host, credentials, permissions and job_application schema.");return "setup";}
  TrackerApplication.restart(context);return "restarting";
 }
}
