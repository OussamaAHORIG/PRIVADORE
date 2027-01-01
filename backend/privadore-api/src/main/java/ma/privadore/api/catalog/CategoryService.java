
package ma.privadore.api.catalog;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponse> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {

        String name = request.name().trim();

        String slug = request.slug();

        if (slug == null || slug.isBlank()) {
            slug = generateSlug(name);
        } else {
            slug = slug.trim();
        }

        if (categoryRepository.existsBySlug(slug)) {
            throw new CategoryAlreadyExistsException(
                    "A category with this slug already exists: " + slug
            );
        }

        Category category = new Category();

        category.setName(name);
        category.setSlug(slug);
        category.setDescription(
                request.description() == null
                        ? null
                        : request.description().trim()
        );

        Category savedCategory = categoryRepository.save(category);

        return toResponse(savedCategory);
    }

    private String generateSlug(String value) {

        String normalized = Normalizer.normalize(
                value,
                Normalizer.Form.NFD
        );

        return normalized
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-+|-+$)", "");
    }
    public CategoryResponse getCategoryById(Long id) {

    Category category = categoryRepository.findById(id)
            .orElseThrow(() -> new CategoryNotFoundException(id));

    return toResponse(category);
    }

    private CategoryResponse toResponse(Category category) {

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.isActive(),
                category.getCreatedAt()
        );
    }
}
