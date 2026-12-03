package vn.rikkei.helpdesk.ai;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "llm.base-url=http://127.0.0.1:1/v1",
        "llm.api-key=test-key"
})
@AutoConfigureMockMvc
class AiTriageValidationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void invalidInputReturns400BeforeCallingModel() throws Exception {
        mvc.perform(post("/api/ai/triage")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"subject\":\" \",\"body\":\"Nội dung\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"));
    }
}
