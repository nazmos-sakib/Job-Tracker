package app.application;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.*;
@Entity
@Table(name="job_application")
public class JobApplication {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotNull @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE) private LocalDate applicationDate;
 @NotBlank @Size(max=200) private String jobTitle;
 @NotBlank @Size(max=200) private String companyName;
 @NotNull @Enumerated(EnumType.STRING) private JobType jobType;
 @Size(max=200) private String location;
 @Size(max=200) private String contactPerson;
 @Size(max=200) private String jobId;
 @Column(nullable=false) private Instant statusUpdatedOn;
 @Transient private ApplicationStatus previousStatus;
 @Size(max=2000) @Pattern(regexp="(?i)^$|^https?://[^\\s]+$") private String jobPostingUrl;
 @NotNull @Enumerated(EnumType.STRING) private ApplicationMethod applicationMethod;
 @NotNull @Enumerated(EnumType.STRING) private ApplicationStatus status;
 @Size(max=10000) @Column(columnDefinition="text") private String notes;
 @Column(nullable=false,updatable=false) private Instant createdAt;
 @Column(nullable=false) private Instant updatedAt;
 @PrePersist void created(){createdAt=updatedAt=statusUpdatedOn=Instant.now();}
 @PostLoad @PostPersist void rememberStatus(){previousStatus=status;}
 @PreUpdate void updated(){updatedAt=Instant.now();if(previousStatus!=status) statusUpdatedOn=updatedAt;}
 public String getContactPerson(){return contactPerson;} public void setContactPerson(String v){contactPerson=v;}
 public String getJobId(){return jobId;} public void setJobId(String v){jobId=v;}
 public Instant getStatusUpdatedOn(){return statusUpdatedOn;}
 public Long getId(){return id;}
 public LocalDate getApplicationDate(){return applicationDate;} public void setApplicationDate(LocalDate v){applicationDate=v;}
 public String getJobTitle(){return jobTitle;} public void setJobTitle(String v){jobTitle=v;}
 public String getCompanyName(){return companyName;} public void setCompanyName(String v){companyName=v;}
 public JobType getJobType(){return jobType;} public void setJobType(JobType v){jobType=v;}
 public String getLocation(){return location;} public void setLocation(String v){location=v;}
 public String getJobPostingUrl(){return jobPostingUrl;} public void setJobPostingUrl(String v){jobPostingUrl=v;}
 public ApplicationMethod getApplicationMethod(){return applicationMethod;} public void setApplicationMethod(ApplicationMethod v){applicationMethod=v;}
 public ApplicationStatus getStatus(){return status;} public void setStatus(ApplicationStatus v){status=v;}
 public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;}
 public void copyFields(JobApplication v){contactPerson=v.contactPerson;jobId=v.jobId;applicationDate=v.applicationDate;jobTitle=v.jobTitle;companyName=v.companyName;jobType=v.jobType;location=v.location;jobPostingUrl=v.jobPostingUrl;applicationMethod=v.applicationMethod;status=v.status;notes=v.notes;}
}
