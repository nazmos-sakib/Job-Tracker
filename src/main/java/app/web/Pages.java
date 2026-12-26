package app.web;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import app.application.*;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
@Controller
@ConditionalOnProperty(name="tracker.database-ready",havingValue="true")
public class Pages {
 private final ApplicationService service;
 public Pages(ApplicationService service){this.service=service;}
 @GetMapping("/") String home(){return "home";}
 @ModelAttribute("types") JobType[] types(){return JobType.values();}
 @ModelAttribute("methods") ApplicationMethod[] methods(){return ApplicationMethod.values();}
 @ModelAttribute("statuses") ApplicationStatus[] statuses(){return ApplicationStatus.values();}
 @GetMapping("/applications/new") String add(Model model){model.addAttribute("item",new JobApplication());return "form";}
 @GetMapping("/applications/{id}/edit") String edit(@PathVariable long id,Model model){model.addAttribute("item",service.get(id));model.addAttribute("editId",id);return "form";}
 @PostMapping("/applications/save") String save(@RequestParam(required=false) Long id,@Valid @ModelAttribute("item") JobApplication item,BindingResult errors,Model model,RedirectAttributes flash){
  if(errors.hasErrors()){model.addAttribute("editId",id);return "form";}
  if(id==null) service.create(item); else service.update(id,item);
  flash.addFlashAttribute("message","Application saved.");return "redirect:/";
 }
}
