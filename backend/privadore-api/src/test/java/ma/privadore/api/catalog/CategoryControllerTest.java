
package ma.privadore.api.catalog;

import ma.privadore.api.common.GlobalExceptionHandler;
import ma.privadore.api.config.SecurityConfig;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CategoryController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    private CategoryResponse sampleCategory() {
        return new CategoryResponse(
                1L,
                "T-Shirts",
                "t-shirts",
                "Men's T-Shirts",
                true,
                Instant.parse("2027-01-01T12:00:00Z")
        );
    }

    @Test
    void shouldReturnAllCategories() throws Exception {

        when(categoryService.getAllCategories())
                .thenReturn(List.of(sampleCategory()));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("T-Shirts"))
                .andExpect(jsonPath("$[0].slug").value("t-shirts"));
    }

    @Test
    void shouldReturnCategoryById() throws Exception {

        when(categoryService.getCategoryById(1L))
                .thenReturn(sampleCategory());

        mockMvc.perform(get("/api/v1/categories/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("T-Shirts"));
    }

    @Test
    void shouldReturn404WhenCategoryDoesNotExist() throws Exception {

        when(categoryService.getCategoryById(999L))
                .thenThrow(new CategoryNotFoundException(999L));

        mockMvc.perform(get("/api/v1/categories/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @WithMockUser
    void shouldCreateCategory() throws Exception {

        when(categoryService.createCategory(any(CategoryRequest.class)))
                .thenReturn(sampleCategory());

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "T-Shirts",
                                    "slug": "t-shirts",
                                    "description": "Men's T-Shirts"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("T-Shirts"))
                .andExpect(jsonPath("$.slug").value("t-shirts"));
    }

    @Test
    @WithMockUser
    void shouldRejectCategoryWithoutName() throws Exception {

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "slug": "empty-category",
                                    "description": "Test"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(categoryService);
    }

    @Test
    @WithMockUser
    void shouldReturn409WhenSlugAlreadyExists() throws Exception {

        when(categoryService.createCategory(any(CategoryRequest.class)))
                .thenThrow(new CategoryAlreadyExistsException(
                        "A category with this slug already exists: t-shirts"
                ));

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "T-Shirts",
                                    "slug": "t-shirts"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldRejectUnauthenticatedCategoryCreation() throws Exception {

        mockMvc.perform(post("/api/v1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "T-Shirts",
                                    "slug": "t-shirts"
                                }
                                """))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(categoryService);
    }
}