
package ma.privadore.api.catalog;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ma.privadore.api.catalog.Category;
import ma.privadore.api.catalog.CategoryAlreadyExistsException;
import ma.privadore.api.catalog.CategoryNotFoundException;
import ma.privadore.api.catalog.CategoryRepository;
import ma.privadore.api.catalog.CategoryRequest;
import ma.privadore.api.catalog.CategoryResponse;
import ma.privadore.api.catalog.CategoryService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    private CategoryService categoryService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(categoryRepository);
    }

    @Test
    void shouldCreateCategorySuccessfully() {

        CategoryRequest request = new CategoryRequest(
                "T-Shirts",
                "t-shirts",
                "Men's T-Shirts"
        );

        when(categoryRepository.existsBySlug("t-shirts"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> {
                    Category category = invocation.getArgument(0);
                    return category;
                });

        CategoryResponse response =
                categoryService.createCategory(request);

        assertNotNull(response);
        assertEquals("T-Shirts", response.name());
        assertEquals("t-shirts", response.slug());
        assertEquals("Men's T-Shirts", response.description());
        assertTrue(response.active());

        verify(categoryRepository).existsBySlug("t-shirts");
        verify(categoryRepository).save(any(Category.class));
    }
    @Test
    void shouldGenerateSlugAutomaticallyWhenSlugIsMissing() {

        CategoryRequest request = new CategoryRequest(
                "Polo Shirts",
                null,
                "Men's polo shirts"
        );

        when(categoryRepository.existsBySlug("polo-shirts"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response =
                categoryService.createCategory(request);

        assertEquals("Polo Shirts", response.name());
        assertEquals("polo-shirts", response.slug());

        verify(categoryRepository).existsBySlug("polo-shirts");
        verify(categoryRepository).save(any(Category.class));
    }
    @Test
    void shouldThrowExceptionWhenSlugAlreadyExists() {

        CategoryRequest request = new CategoryRequest(
                "T-Shirts",
                "t-shirts",
                "Duplicate category"
        );

        when(categoryRepository.existsBySlug("t-shirts"))
                .thenReturn(true);

        assertThrows(
                CategoryAlreadyExistsException.class,
                () -> categoryService.createCategory(request)
        );

        verify(categoryRepository).existsBySlug("t-shirts");

        verify(categoryRepository, never())
                .save(any(Category.class));
    }
    @Test
    void shouldReturnCategoryWhenIdExists() {

        Category category = new Category();

        category.setName("T-Shirts");
        category.setSlug("t-shirts");
        category.setDescription("Men's T-Shirts");

        when(categoryRepository.findById(1L))
                .thenReturn(java.util.Optional.of(category));

        CategoryResponse response =
                categoryService.getCategoryById(1L);

        assertNotNull(response);
        assertEquals("T-Shirts", response.name());
        assertEquals("t-shirts", response.slug());

        verify(categoryRepository).findById(1L);
    }
    @Test
    void shouldThrowExceptionWhenCategoryDoesNotExist() {

        when(categoryRepository.findById(999L))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
                CategoryNotFoundException.class,
                () -> categoryService.getCategoryById(999L)
        );

        verify(categoryRepository).findById(999L);
    }
}