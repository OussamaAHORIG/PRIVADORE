
package ma.privadore.api.catalog.color;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ColorRequest(

        @NotBlank(message = "Color name is required")
        @Size(max = 60, message = "Color name must not exceed 60 characters")
        String name,

        @Pattern(
                regexp = "^#[0-9A-Fa-f]{6}$",
                message = "Hex code must be a valid color code such as #000000"
        )
        String hexCode

) {
}