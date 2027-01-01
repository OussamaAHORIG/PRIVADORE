
package ma.privadore.api.catalog.size;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SizeRequest(

        @NotBlank(message = "Size name is required")
        @Size(max = 50, message = "Size name must not exceed 50 characters")
        String name,

        @Min(value = 0, message = "Sort order must be zero or greater")
        Integer sortOrder

) {
}