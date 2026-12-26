package app.setup;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
@ConditionalOnProperty(name="tracker.database-ready",havingValue="false",matchIfMissing=true)
public class SetupHome {
 @GetMapping("/") String home(){return "redirect:/setup";}
}
