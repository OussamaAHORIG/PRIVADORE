package ma.privadore.api.catalog;

import java.time.Instant;

public record CategoryResponse(
        Long id,
        String name,
        String slug,
        String description,
        boolean active,
        Instant createdAt
) {
}