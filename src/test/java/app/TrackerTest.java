package app;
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
}
