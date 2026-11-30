package nl.novi.youbike_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.springframework.http.MediaType.APPLICATION_JSON;

@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
@SpringBootTest
public class CyclistControllerIntegrationTest {
    @Autowired
    MockMvc mockMvc;

    @Test
    void createCyclist_shouldCreateCorrectCyclist() throws Exception {
        String requestJson = """
                {
                    "password" : "1234567890",
                    "email" : "test1@test.com",
                    "name" : "Test1 Cyclist",
                    "cityCountryLocation": {
                        "city" : "testCity",
                        "countryCode" : "BE"
                    }
                }
                """;

        String responseJson = """
                {
                    "email" : "test1@test.com",
                    "name" : "Test1 Cyclist",
                    "cityCountryLocation": {
                        "city" : "testCity",
                        "countryCode" : "BE"
                    }
                }
                """;

        this.mockMvc
                .perform(MockMvcRequestBuilders.post("/cyclists")
                .contentType(APPLICATION_JSON)
                .content(requestJson))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andExpect(MockMvcResultMatchers.content().json(responseJson));
    }

    @Test
    void createCyclistWithTooShortPassword_shouldReturnBadRequest() throws Exception {
        String requestJson = """
                {
                    "password" : "123456789",
                    "email" : "test2@test.com",
                    "name" : "Test2 Cyclist",
                    "cityCountryLocation": {
                        "city" : "testCity",
                        "countryCode" : "BE"
                    }
                }
                """;

        this.mockMvc
                .perform(MockMvcRequestBuilders.post("/cyclists")
                .contentType(APPLICATION_JSON)
                .content(requestJson))
                .andDo(MockMvcResultHandlers.print())
                .andExpect(MockMvcResultMatchers.status().isBadRequest())
                .andExpect(MockMvcResultMatchers.jsonPath("$.password").value("Password address must be at least 10 characters long most 100 characters long."));
    }
}
