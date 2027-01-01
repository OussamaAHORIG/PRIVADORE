
package ma.privadore.api.catalog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = ma.privadore.api.PrivadoreApiApplication.class)
@Transactional
class CategoryRepositoryIntegrationTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Test
    void shouldSaveAndRetrieveCategory() {

        Category category = new Category();

        category.setName("Integration Test Category");
        category.setSlug("integration-test-category");
        category.setDescription("Testing PostgreSQL integration");

        Category savedCategory = categoryRepository.save(category);

        assertNotNull(savedCategory.getId());

        Category retrievedCategory = categoryRepository
                .findById(savedCategory.getId())
                .orElseThrow();

        assertEquals("Integration Test Category", retrievedCategory.getName());
        assertEquals("integration-test-category", retrievedCategory.getSlug());
        assertEquals("Testing PostgreSQL integration", retrievedCategory.getDescription());
        assertNotNull(retrievedCategory.getCreatedAt());
    }

    @Test
    void shouldFindCategoryBySlug() {

        Category category = new Category();

        category.setName("Repository Test");
        category.setSlug("repository-test");

        categoryRepository.save(category);

        Category retrievedCategory = categoryRepository
                .findBySlug("repository-test")
                .orElseThrow();

        assertEquals("Repository Test", retrievedCategory.getName());
        assertEquals("repository-test", retrievedCategory.getSlug());
    }

    @Test
    void shouldReturnEmptyWhenSlugDoesNotExist() {

        assertTrue(
                categoryRepository.findBySlug("non-existing-category").isEmpty()
        );
    }
}
