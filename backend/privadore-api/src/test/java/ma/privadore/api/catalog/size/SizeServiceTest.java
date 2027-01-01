
package ma.privadore.api.catalog.size;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SizeServiceTest {

    @Mock
    private SizeRepository sizeRepository;

    private SizeService sizeService;

    @BeforeEach
    void setUp() {
        sizeService = new SizeService(sizeRepository);
    }

    @Test
    void shouldCreateSizeSuccessfully() {

        SizeRequest request = new SizeRequest("XL", 3);

        when(sizeRepository.existsByName("XL"))
                .thenReturn(false);

        when(sizeRepository.save(any(Size.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SizeResponse response = sizeService.createSize(request);

        assertEquals("XL", response.name());
        assertEquals(3, response.sortOrder());
        assertTrue(response.active());

        verify(sizeRepository).existsByName("XL");
        verify(sizeRepository).save(any(Size.class));
    }

    @Test
    void shouldUseDefaultSortOrderWhenMissing() {

        SizeRequest request = new SizeRequest("M", null);

        when(sizeRepository.existsByName("M"))
                .thenReturn(false);

        when(sizeRepository.save(any(Size.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SizeResponse response = sizeService.createSize(request);

        assertEquals(0, response.sortOrder());
    }

    @Test
    void shouldRejectDuplicateSize() {

        SizeRequest request = new SizeRequest("XL", 3);

        when(sizeRepository.existsByName("XL"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> sizeService.createSize(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(sizeRepository, never()).save(any(Size.class));
    }

    @Test
    void shouldReturnSizeWhenIdExists() {

        Size size = new Size();
        size.setName("L");
        size.setSortOrder(2);

        when(sizeRepository.findById(1L))
                .thenReturn(Optional.of(size));

        SizeResponse response = sizeService.getSizeById(1L);

        assertEquals("L", response.name());
        assertEquals(2, response.sortOrder());
    }

    @Test
    void shouldThrow404WhenSizeDoesNotExist() {

        when(sizeRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> sizeService.getSizeById(999L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void shouldUpdateSizeSuccessfully() {

        Size size = new Size();
        size.setName("L");
        size.setSortOrder(2);

        when(sizeRepository.findById(1L))
                .thenReturn(Optional.of(size));

        when(sizeRepository.existsByNameAndIdNot("XL", 1L))
                .thenReturn(false);

        when(sizeRepository.save(any(Size.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SizeResponse response = sizeService.updateSize(
                1L,
                new SizeRequest("XL", 3)
        );

        assertEquals("XL", response.name());
        assertEquals(3, response.sortOrder());
    }

    @Test
    void shouldRejectDuplicateNameWhenUpdatingSize() {

        Size size = new Size();
        size.setName("L");

        when(sizeRepository.findById(1L))
                .thenReturn(Optional.of(size));

        when(sizeRepository.existsByNameAndIdNot("XL", 1L))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> sizeService.updateSize(
                        1L,
                        new SizeRequest("XL", 3)
                )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(sizeRepository, never()).save(any(Size.class));
    }

    @Test
    void shouldDeactivateSizeSuccessfully() {

        Size size = new Size();
        size.setName("XL");

        when(sizeRepository.findById(1L))
                .thenReturn(Optional.of(size));

        when(sizeRepository.save(any(Size.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        SizeResponse response = sizeService.updateSizeStatus(1L, false);

        assertFalse(response.active());
    }
}
