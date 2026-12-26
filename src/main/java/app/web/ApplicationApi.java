package app.web;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import app.application.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
@RestController
@RequestMapping("/api/applications")
@ConditionalOnProperty(name="tracker.database-ready",havingValue="true")
public class ApplicationApi {
 private final ApplicationService service;
 public ApplicationApi(ApplicationService service){this.service=service;}
 public record StatusChange(@NotNull ApplicationStatus status){}
 @GetMapping public List<JobApplication> all(){return service.all();}
 @PostMapping public JobApplication create(@Valid @RequestBody JobApplication item){return service.create(item);}
 @PutMapping("/{id}") public JobApplication update(@PathVariable long id,@Valid @RequestBody JobApplication item){return service.update(id,item);}
 @DeleteMapping("/{id}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void delete(@PathVariable long id){service.delete(id);}
 @PatchMapping("/{id}/status") public JobApplication status(@PathVariable long id,@Valid @RequestBody StatusChange change){return service.status(id,change.status());}
}
