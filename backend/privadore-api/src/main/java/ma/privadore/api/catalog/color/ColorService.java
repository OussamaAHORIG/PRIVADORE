
package ma.privadore.api.catalog.color;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class ColorService {

    private final ColorRepository colorRepository;

    public ColorService(ColorRepository colorRepository) {
        this.colorRepository = colorRepository;
    }

    public List<ColorResponse> getAllColors() {

        return colorRepository.findAll(
                Sort.by(Sort.Direction.ASC, "name")
        ).stream()
                .map(this::toResponse)
                .toList();
    }

    public ColorResponse getColorById(Long id) {

        Color color = findColor(id);

        return toResponse(color);
    }

    @Transactional
    public ColorResponse createColor(ColorRequest request) {

        String name = request.name().trim();

        if (colorRepository.existsByName(name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A color with this name already exists"
            );
        }

        Color color = new Color();

        color.setName(name);
        color.setHexCode(normalizeHexCode(request.hexCode()));

        Color savedColor = colorRepository.save(color);

        return toResponse(savedColor);
    }

    @Transactional
    public ColorResponse updateColor(Long id, ColorRequest request) {

        Color color = findColor(id);

        String name = request.name().trim();

        if (colorRepository.existsByNameAndIdNot(name, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A color with this name already exists"
            );
        }

        color.setName(name);
        color.setHexCode(normalizeHexCode(request.hexCode()));

        return toResponse(colorRepository.save(color));
    }

    @Transactional
    public ColorResponse updateColorStatus(Long id, boolean active) {

        Color color = findColor(id);

        color.setActive(active);

        return toResponse(colorRepository.save(color));
    }

    private Color findColor(Long id) {

        return colorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Color not found with ID: " + id
                ));
    }

    private String normalizeHexCode(String hexCode) {

        if (hexCode == null || hexCode.isBlank()) {
            return null;
        }

        return hexCode.trim().toUpperCase(Locale.ROOT);
    }

    private ColorResponse toResponse(Color color) {

        return new ColorResponse(
                color.getId(),
                color.getName(),
                color.getHexCode(),
                color.isActive()
        );
    }
}