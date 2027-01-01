
package ma.privadore.api.catalog.color;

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

@WebMvcTest(ColorController.class)
@Import(SecurityConfig.class)
class ColorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ColorService colorService;

    @Test
    void shouldGetAllColors() throws Exception {
        when(colorService.getAllColors()).thenReturn(List.of(
                new ColorResponse(1L, "Black", "#000000", true),
                new ColorResponse(2L, "White", "#FFFFFF", true)
        ));

        mockMvc.perform(get("/api/v1/colors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Black"));
    }

    @Test
    void shouldGetColorById() throws Exception {
        when(colorService.getColorById(1L))
                .thenReturn(new ColorResponse(1L, "Black", "#000000", true));

        mockMvc.perform(get("/api/v1/colors/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Black"));
    }

    @Test
    void shouldCreateColor() throws Exception {
        when(colorService.createColor(any(ColorRequest.class)))
                .thenReturn(new ColorResponse(1L, "Black", "#000000", true));

        mockMvc.perform(post("/api/v1/colors")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Black",
                                    "hexCode": "#000000"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Black"))
                .andExpect(jsonPath("$.hexCode").value("#000000"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldRejectInvalidColorRequest() throws Exception {
        mockMvc.perform(post("/api/v1/colors")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "",
                                    "hexCode": "INVALID"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(colorService);
    }

    @Test
    void shouldUpdateColor() throws Exception {
        when(colorService.updateColor(eq(1L), any(ColorRequest.class)))
                .thenReturn(new ColorResponse(1L, "Navy", "#000080", true));

        mockMvc.perform(put("/api/v1/colors/1")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Navy",
                                    "hexCode": "#000080"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Navy"))
                .andExpect(jsonPath("$.hexCode").value("#000080"));
    }

    @Test
    void shouldDeactivateColor() throws Exception {
        when(colorService.updateColorStatus(1L, false))
                .thenReturn(new ColorResponse(1L, "Black", "#000000", false));

        mockMvc.perform(patch("/api/v1/colors/1/active")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("active", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }
}
