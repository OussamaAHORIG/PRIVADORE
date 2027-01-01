
package ma.privadore.api.catalog.size;

import ma.privadore.api.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SizeController.class)
@Import(SecurityConfig.class)
class SizeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SizeService sizeService;

    @Test
    void shouldGetAllSizes() throws Exception {
        when(sizeService.getAllSizes()).thenReturn(List.of(
                new SizeResponse(1L, "S", 1, true),
                new SizeResponse(2L, "M", 2, true)
        ));

        mockMvc.perform(get("/api/v1/sizes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("S"));
    }

    @Test
    void shouldGetSizeById() throws Exception {
        when(sizeService.getSizeById(1L))
                .thenReturn(new SizeResponse(1L, "M", 1, true));

        mockMvc.perform(get("/api/v1/sizes/1"))
                .andExpect(status().isOk())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("M"));
    }

    @Test
    void shouldCreateSize() throws Exception {
        when(sizeService.createSize(any(SizeRequest.class)))
                .thenReturn(new SizeResponse(1L, "XL", 3, true));

        mockMvc.perform(post("/api/v1/sizes")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "XL",
                                    "sortOrder": 3
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("XL"))
                .andExpect(jsonPath("$.sortOrder").value(3))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldRejectInvalidSizeRequest() throws Exception {
        mockMvc.perform(post("/api/v1/sizes")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "",
                                    "sortOrder": -1
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(sizeService);
    }

    @Test
    void shouldUpdateSize() throws Exception {
        when(sizeService.updateSize(eq(1L), any(SizeRequest.class)))
                .thenReturn(new SizeResponse(1L, "XXL", 4, true));

        mockMvc.perform(put("/api/v1/sizes/1")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "XXL",
                                    "sortOrder": 4
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("XXL"))
                .andExpect(jsonPath("$.sortOrder").value(4));
    }

    @Test
    void shouldDeactivateSize() throws Exception {
        when(sizeService.updateSizeStatus(1L, false))
                .thenReturn(new SizeResponse(1L, "M", 1, false));

        mockMvc.perform(patch("/api/v1/sizes/1/active")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("active", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}
