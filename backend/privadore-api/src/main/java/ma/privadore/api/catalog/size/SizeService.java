
package ma.privadore.api.catalog.size;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import org.springframework.data.domain.Sort;

@Service
@Transactional(readOnly = true)
public class SizeService {

    private final SizeRepository sizeRepository;

    public SizeService(SizeRepository sizeRepository) {
        this.sizeRepository = sizeRepository;
    }

    public List<SizeResponse> getAllSizes() {

        return sizeRepository.findAll(
                Sort.by(
                        Sort.Order.asc("sortOrder"),
                        Sort.Order.asc("name")
                )
        ).stream()
                .map(this::toResponse)
                .toList();
    }

    public SizeResponse getSizeById(Long id) {

        Size size = findSize(id);

        return toResponse(size);
    }

    @Transactional
    public SizeResponse createSize(SizeRequest request) {

        String name = request.name().trim();

        if (sizeRepository.existsByName(name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A size with this name already exists"
            );
        }

        Size size = new Size();

        size.setName(name);

        size.setSortOrder(
                request.sortOrder() == null
                        ? 0
                        : request.sortOrder()
        );

        Size savedSize = sizeRepository.save(size);

        return toResponse(savedSize);
    }

    @Transactional
    public SizeResponse updateSize(Long id, SizeRequest request) {

        Size size = findSize(id);

        String name = request.name().trim();

        if (sizeRepository.existsByNameAndIdNot(name, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A size with this name already exists"
            );
        }

        size.setName(name);

        size.setSortOrder(
                request.sortOrder() == null
                        ? 0
                        : request.sortOrder()
        );

        return toResponse(sizeRepository.save(size));
    }

    @Transactional
    public SizeResponse updateSizeStatus(Long id, boolean active) {

        Size size = findSize(id);

        size.setActive(active);

        return toResponse(sizeRepository.save(size));
    }

    private Size findSize(Long id) {

        return sizeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Size not found with ID: " + id
                ));
    }

    private SizeResponse toResponse(Size size) {

        return new SizeResponse(
                size.getId(),
                size.getName(),
                size.getSortOrder(),
                size.isActive()
        );
    }
}