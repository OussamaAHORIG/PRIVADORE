
package ma.privadore.api.catalog.color;

public record ColorResponse(
        Long id,
        String name,
        String hexCode,
        boolean active
) {
}