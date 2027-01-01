
package ma.privadore.api.catalog.size;

public record SizeResponse(
        Long id,
        String name,
        Integer sortOrder,
        boolean active
) {
}