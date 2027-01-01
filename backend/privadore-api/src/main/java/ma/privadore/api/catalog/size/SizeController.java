
package ma.privadore.api.catalog.size;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sizes")
public class SizeController {

    private final SizeService sizeService;

    public SizeController(SizeService sizeService) {
        this.sizeService = sizeService;
    }

    @GetMapping
    public List<SizeResponse> getAllSizes() {
        return sizeService.getAllSizes();
    }

    @GetMapping("/{id}")
    public SizeResponse getSizeById(@PathVariable Long id) {
        return sizeService.getSizeById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SizeResponse createSize(
            @Valid @RequestBody SizeRequest request
    ) {
        return sizeService.createSize(request);
    }

    @PutMapping("/{id}")
    public SizeResponse updateSize(
            @PathVariable Long id,
            @Valid @RequestBody SizeRequest request
    ) {
        return sizeService.updateSize(id, request);
    }

    @PatchMapping("/{id}/active")
    public SizeResponse updateSizeStatus(
            @PathVariable Long id,
            @RequestParam boolean active
    ) {
        return sizeService.updateSizeStatus(id, active);
    }
}