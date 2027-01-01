
package ma.privadore.api.catalog.color;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/colors")
public class ColorController {

    private final ColorService colorService;

    public ColorController(ColorService colorService) {
        this.colorService = colorService;
    }

    @GetMapping
    public List<ColorResponse> getAllColors() {
        return colorService.getAllColors();
    }

    @GetMapping("/{id}")
    public ColorResponse getColorById(@PathVariable Long id) {
        return colorService.getColorById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ColorResponse createColor(
            @Valid @RequestBody ColorRequest request
    ) {
        return colorService.createColor(request);
    }

    @PutMapping("/{id}")
    public ColorResponse updateColor(
            @PathVariable Long id,
            @Valid @RequestBody ColorRequest request
    ) {
        return colorService.updateColor(id, request);
    }

    @PatchMapping("/{id}/active")
    public ColorResponse updateColorStatus(
            @PathVariable Long id,
            @RequestParam boolean active
    ) {
        return colorService.updateColorStatus(id, active);
    }
}