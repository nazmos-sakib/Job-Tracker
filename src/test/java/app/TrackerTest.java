package app;
import app.application.ApplicationMethod;
import app.application.ApplicationRepository;
import app.application.ApplicationStatus;
import app.application.JobType;
import app.mcp.JobApplicationTools;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest
@AutoConfigureMockMvc
class TrackerTest {
 @Autowired MockMvc mvc;
 @Autowired JobApplicationTools jobApplicationTools;
 @Autowired ApplicationRepository applicationRepository;
 @Test void authenticationAndCsrf() throws Exception {
  mvc.perform(get("/")).andExpect(status().is3xxRedirection());
  mvc.perform(get("/api/applications")).andExpect(status().is3xxRedirection());
  mvc.perform(formLogin().user("tester").password("test-password")).andExpect(authenticated());
  mvc.perform(formLogin().user("tester").password("wrong")).andExpect(unauthenticated());
  mvc.perform(post("/logout").with(user("tester"))).andExpect(status().isForbidden());
 }
 @Test @WithMockUser void createAndUpdate() throws Exception {
  String json="""
   {"applicationDate":"2026-01-10","jobTitle":"Engineer","companyName":"Acme","jobType":"JAVA","applicationMethod":"EMAIL","status":"APPLIED"}
   """;
  String response=mvc.perform(post("/api/applications").with(csrf()).contentType("application/json").content(json))
   .andExpect(status().isOk()).andExpect(jsonPath("$.companyName").value("Acme")).andReturn().getResponse().getContentAsString();
  long id=new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("id").asLong();
  mvc.perform(patch("/api/applications/"+id+"/status").with(csrf()).contentType("application/json").content("{\"status\":\"INTERVIEW\"}"))
   .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("INTERVIEW"));
  mvc.perform(put("/api/applications/"+id).with(csrf()).contentType("application/json").content(json.replace("Acme","Acme Europe")))
   .andExpect(status().isOk()).andExpect(jsonPath("$.companyName").value("Acme Europe"));
  mvc.perform(post("/api/applications").with(csrf()).contentType("application/json").content("{}")).andExpect(status().isBadRequest());
  mvc.perform(patch("/api/applications/999999/status").with(csrf()).contentType("application/json").content("{\"status\":\"OFFER\"}")).andExpect(status().isNotFound());
 }
    @Test
    void mcpRejectsMissingToken() throws Exception {

        mvc.perform(post("/mcp")
                        .contentType("application/json")
                        .content("{}"))

                .andExpect(status().isUnauthorized());
    }
    @Test
    void mcpRejectsInvalidToken() throws Exception {

        mvc.perform(post("/mcp")
                        .header(
                                "Authorization",
                                "Bearer incorrect-token"
                        )
                        .contentType("application/json")
                        .content("{}"))

                .andExpect(status().isUnauthorized());
    }
    @Test
    void mcpCreatesApplication() {

        long countBefore = applicationRepository.count();

        String result = jobApplicationTools.addJobApplication(
                "2026-01-10",
                "Senior Java Developer",
                "MCP Test Company",
                JobType.JAVA,
                ApplicationMethod.LINKED_IN,
                "Munich",
                "https://example.com/jobs/123",
                null,
                "MCP-123",
                "Created through MCP automated test"
        );

        assertTrue(result.contains("successfully"));

        assertEquals(
                countBefore + 1,
                applicationRepository.count()
        );

        var saved = applicationRepository.findAll()
                .stream()

                .filter(application ->
                        "MCP-123".equals(application.getJobId())
                )

                .findFirst()
                .orElseThrow();

        assertEquals(
                "MCP Test Company",
                saved.getCompanyName()
        );

        assertEquals(
                ApplicationStatus.APPLIED,
                saved.getStatus()
        );
    }
    @Test
    void mcpRejectsInvalidApplication() {

        long countBefore = applicationRepository.count();

        assertThrows(
                IllegalArgumentException.class,

                () -> jobApplicationTools.addJobApplication(
                        "2026-01-10",
                        "Java Developer",
                        "",
                        JobType.JAVA,
                        ApplicationMethod.EMAIL,
                        null,
                        null,
                        null,
                        null,
                        null
                )
        );

        assertEquals(
                countBefore,
                applicationRepository.count()
        );
    }
    @Test
    void mcpRejectsInvalidDate() {

        assertThrows(
                IllegalArgumentException.class,

                () -> jobApplicationTools.addJobApplication(
                        "2026-02-31",
                        "Java Developer",
                        "Example Company",
                        JobType.JAVA,
                        ApplicationMethod.EMAIL,
                        null,
                        null,
                        null,
                        null,
                        null
                )
        );
    }
    @Test
    void mcpExposesOnlyInsertionTool() throws Exception {

        String request = """
                {
                "jsonrpc": "2.0",
                "id": 1,
                "method": "tools/list",
                "params": {}
                }
                """;

        mvc.perform(post("/mcp")

                        .header(
                                "Authorization",
                                "Bearer test-mcp-token"
                        )

                        .header(
                                "MCP-Protocol-Version",
                                "2025-06-18"
                        )

                        .contentType("application/json")

                        .accept(
                                "application/json",
                                "text/event-stream"
                        )

                        .content(request))

                .andExpect(status().isOk())

                .andExpect(
                        jsonPath("$.result.tools.length()")
                                .value(1)
                )

                .andExpect(
                        jsonPath("$.result.tools[0].name")
                                .value("add_job_application")
                );
    }
    @Test
    void mcpInsertsThroughHttp() throws Exception {

        long countBefore = applicationRepository.count();

        String request = """
                {
                "jsonrpc": "2.0",
                "id": 2,
                "method": "tools/call",
                "params": {
                    "name": "add_job_application",
                    "arguments": {
                    "applicationDate": "2026-01-10",
                    "jobTitle": "Android Developer",
                    "companyName": "HTTP MCP Test",
                    "jobType": "ANDROID",
                    "applicationMethod": "EMAIL",
                    "jobId": "HTTP-MCP-001"
                    }
                }
                }
                """;

        mvc.perform(post("/mcp")

                        .header(
                                "Authorization",
                                "Bearer test-mcp-token"
                        )

                        .header(
                                "MCP-Protocol-Version",
                                "2025-06-18"
                        )

                        .contentType("application/json")

                        .accept(
                                "application/json",
                                "text/event-stream"
                        )

                        .content(request))

                .andExpect(status().isOk())

                .andExpect(jsonPath("$.error").doesNotExist())

                .andExpect(
                        jsonPath("$.result.content[0].text")
                                .exists()
                );

        assertEquals(
                countBefore + 1,
                applicationRepository.count()
        );
    }
}
