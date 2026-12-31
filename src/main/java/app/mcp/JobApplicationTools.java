//MCP Tool: A Java function exposed to an agent

package app.mcp;

import app.application.ApplicationMethod;
import app.application.ApplicationService;
import app.application.ApplicationStatus;
import app.application.JobApplication;
import app.application.JobType;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Set;
import java.util.stream.Collectors;

@Component
// Register the tool only when the database is available.
@ConditionalOnProperty(
        name = "tracker.database-ready", //DatabaseEnvironment.java 
        havingValue = "true"
)
public class JobApplicationTools {

    private final ApplicationService applicationService;
    private final Validator validator;

    public JobApplicationTools(
            ApplicationService applicationService,
            Validator validator) {

        this.applicationService = applicationService;
        this.validator = validator;
    }

    @Tool(
            name = "add_job_application",
            description = """
                    Record a job application that the user has
                    already submitted.

                    This operation creates a new database record.
                    The initial status is always APPLIED.

                    Only use this tool when the user has confirmed
                    that the application was submitted.

                    Do not invent missing information.
                    Ask for missing required fields.

                    Do not repeat a successful insertion.
                    """
    )
    public String addJobApplication(

            @ToolParam(
                    description = "Application date in YYYY-MM-DD format"
            )
            String applicationDate,

            @ToolParam(
                    description = "Job title, maximum 200 characters"
            )
            String jobTitle,

            @ToolParam(
                    description = "Company name, maximum 200 characters"
            )
            String companyName,

            @ToolParam(
                    description = """
                            Job category. Use JAVA, ANDROID,
                            IT_SUPPORT, PLC_PROGRAMMING or
                            EMBEDDED_SYSTEMS.
                            """
            )
            JobType jobType,

            @ToolParam(
                    description = """
                            Application method. Use LINKED_IN,
                            INDEED, STEPSTONE, SELF_PORTAL,
                            LINKEDIN_EASY_APPLY, GLASS_DOOR,
                            EMAIL or OTHER.
                            """
            )
            ApplicationMethod applicationMethod,

            @ToolParam(
                    description = "Job location",
                    required = false
            )
            String location,

            @ToolParam(
                    description = "Original HTTP or HTTPS job posting URL",
                    required = false
            )
            String jobPostingUrl,

            @ToolParam(
                    description = "Recruiter or contact person",
                    required = false
            )
            String contactPerson,

            @ToolParam(
                    description = "Employer's job reference number",
                    required = false
            )
            String jobId,

            @ToolParam(
                    description = "Additional notes about the application",
                    required = false
            )
            String notes
    ) {

        if (applicationDate == null || applicationDate.isBlank()) {
            throw new IllegalArgumentException(
                    "Application date is required."
            );
        }

        LocalDate parsedDate;

        try {

            parsedDate = LocalDate.parse(applicationDate.trim());

        } catch (DateTimeParseException exception) {

            throw new IllegalArgumentException(
                    "Invalid application date. Use YYYY-MM-DD."
            );
        }

        JobApplication application = new JobApplication();

        application.setApplicationDate(parsedDate);
        application.setJobTitle(clean(jobTitle));
        application.setCompanyName(clean(companyName));
        application.setJobType(jobType);
        application.setApplicationMethod(applicationMethod);

        application.setStatus(ApplicationStatus.APPLIED);

        application.setLocation(clean(location));
        application.setJobPostingUrl(clean(jobPostingUrl));
        application.setContactPerson(clean(contactPerson));
        application.setJobId(clean(jobId));
        application.setNotes(clean(notes));

        validateApplication(application);

        try {

            JobApplication saved =
                    applicationService.create(application);

            return "Job application created successfully. ID: "
                    + saved.getId()
                    + ", status: "
                    + saved.getStatus();

        } catch (DataAccessException exception) {

            throw new IllegalStateException(
                    "Database operation failed. "
                    + "Verify the application before retrying."
            );
        }
    }

    private void validateApplication(JobApplication application) {

        Set<ConstraintViolation<JobApplication>> violations =
                validator.validate(application);

        if (!violations.isEmpty()) {

            String errors = violations.stream()

                    .map(violation ->
                            violation.getPropertyPath()
                            + " "
                            + violation.getMessage()
                    )

                    .sorted()

                    .collect(Collectors.joining("; "));

            throw new IllegalArgumentException(
                    "Invalid job application: " + errors
            );
        }
    }

    private String clean(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}