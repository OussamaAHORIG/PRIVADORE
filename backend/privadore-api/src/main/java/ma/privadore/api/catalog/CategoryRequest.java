
package ma.privadore.api.catalog;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CategoryRequest(

        @NotBlank(message = "Category name is required")
        @Size(max = 120, message = "Category name must not exceed 120 characters")
        String name,

        @Pattern(
                regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$",
                message = "Slug must contain lowercase letters, numbers and hyphens only"
        )
        @Size(max = 140, message = "Slug must not exceed 140 characters")
        String slug,

        @Size(max = 2000, message = "Description must not exceed 2000 characters")
        String description

) {
}
