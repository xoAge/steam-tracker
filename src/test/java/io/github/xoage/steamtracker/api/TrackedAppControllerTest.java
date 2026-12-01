package io.github.xoage.steamtracker.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.xoage.steamtracker.catalog.AppCatalogService;
import io.github.xoage.steamtracker.support.InMemoryTrackedAppCatalog;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class TrackedAppControllerTest {

    private static final String PROBLEM_JSON = "application/problem+json";

    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new TrackedAppController(new AppCatalogService(new InMemoryTrackedAppCatalog())))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();

    private void track(String json) throws Exception {
        mvc.perform(post("/apps").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void createsApp() throws Exception {
        mvc.perform(post("/apps").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appId\":730,\"name\":\"Counter-Strike 2\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/apps/730"))
                .andExpect(jsonPath("$.appId").value(730))
                .andExpect(jsonPath("$.name").value("Counter-Strike 2"))
                .andExpect(jsonPath("$.enabled").value(true));
    }

    @Test
    void rejectsBlankName() throws Exception {
        mvc.perform(post("/apps").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appId\":730,\"name\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON));
    }

    @Test
    void rejectsMissingAppId() throws Exception {
        mvc.perform(post("/apps").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"X\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsNegativeAppId() throws Exception {
        mvc.perform(post("/apps").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"appId\":-5,\"name\":\"X\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        mvc.perform(post("/apps").contentType(MediaType.APPLICATION_JSON).content("{не json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsApps() throws Exception {
        track("{\"appId\":730,\"name\":\"CS2\"}");
        track("{\"appId\":570,\"name\":\"Dota 2\"}");

        mvc.perform(get("/apps"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].appId").value(570))
                .andExpect(jsonPath("$[1].appId").value(730));
    }

    @Test
    void getsOneApp() throws Exception {
        track("{\"appId\":730,\"name\":\"CS2\"}");

        mvc.perform(get("/apps/730"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("CS2"));
    }

    @Test
    void unknownAppIsNotFoundProblem() throws Exception {
        mvc.perform(get("/apps/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deleteDisablesApp() throws Exception {
        track("{\"appId\":730,\"name\":\"CS2\"}");

        mvc.perform(delete("/apps/730")).andExpect(status().isNoContent());

        mvc.perform(get("/apps/730")).andExpect(jsonPath("$.enabled").value(false));
    }

    @Test
    void deleteUnknownAppIsNotFound() throws Exception {
        mvc.perform(delete("/apps/999")).andExpect(status().isNotFound());
    }
}
