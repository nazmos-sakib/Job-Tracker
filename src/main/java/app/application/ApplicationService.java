package app.application;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
@Service
@Transactional
@ConditionalOnProperty(name="tracker.database-ready",havingValue="true")
public class ApplicationService {
 private final ApplicationRepository repository;
 public ApplicationService(ApplicationRepository repository){this.repository=repository;}
 @Transactional(readOnly=true) public List<JobApplication> all(){return repository.findAll();}
 @Transactional(readOnly=true) public JobApplication get(long id){return repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Application not found"));}
 public JobApplication create(JobApplication form){JobApplication item=new JobApplication();item.copyFields(form);return repository.saveAndFlush(item);}
 public JobApplication update(long id,JobApplication form){JobApplication item=get(id);item.copyFields(form);return repository.saveAndFlush(item);}
 public void delete(long id){repository.delete(get(id));}
 public JobApplication status(long id,ApplicationStatus status){JobApplication item=get(id);item.setStatus(status);return repository.saveAndFlush(item);}
}
