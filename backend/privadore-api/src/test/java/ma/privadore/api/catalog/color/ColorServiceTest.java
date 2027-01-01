
package ma.privadore.api.catalog.color;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ColorServiceTest {

    @Mock
    private ColorRepository colorRepository;

    private ColorService colorService;

    @BeforeEach
    void setUp() {
        colorService = new ColorService(colorRepository);
    }

    @Test
    void shouldCreateColorSuccessfully() {

        ColorRequest request = new ColorRequest("Black", "#000000");

        when(colorRepository.existsByName("Black"))
                .thenReturn(false);

        when(colorRepository.save(any(Color.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ColorResponse response = colorService.createColor(request);

        assertEquals("Black", response.name());
        assertEquals("#000000", response.hexCode());
        assertTrue(response.active());

        verify(colorRepository).save(any(Color.class));
    }

    @Test
    void shouldNormalizeHexCodeToUppercase() {

        ColorRequest request = new ColorRequest("Red", "#ff0000");

        when(colorRepository.existsByName("Red"))
                .thenReturn(false);

        when(colorRepository.save(any(Color.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ColorResponse response = colorService.createColor(request);

        assertEquals("#FF0000", response.hexCode());
    }

    @Test
    void shouldAllowColorWithoutHexCode() {

        ColorRequest request = new ColorRequest("Special", null);

        when(colorRepository.existsByName("Special"))
                .thenReturn(false);

        when(colorRepository.save(any(Color.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ColorResponse response = colorService.createColor(request);

        assertNull(response.hexCode());
    }

    @Test
    void shouldRejectDuplicateColor() {

        ColorRequest request = new ColorRequest("Black", "#000000");

        when(colorRepository.existsByName("Black"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> colorService.createColor(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(colorRepository, never()).save(any(Color.class));
    }

    @Test
    void shouldReturnColorWhenIdExists() {

        Color color = new Color();
        color.setName("Black");
        color.setHexCode("#000000");

        when(colorRepository.findById(1L))
                .thenReturn(Optional.of(color));

        ColorResponse response = colorService.getColorById(1L);

        assertEquals("Black", response.name());
        assertEquals("#000000", response.hexCode());
    }

    @Test
    void shouldThrow404WhenColorDoesNotExist() {

        when(colorRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> colorService.getColorById(999L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void shouldUpdateColorSuccessfully() {

        Color color = new Color();
        color.setName("Red");

        when(colorRepository.findById(1L))
                .thenReturn(Optional.of(color));

        when(colorRepository.existsByNameAndIdNot("Navy Blue", 1L))
                .thenReturn(false);

        when(colorRepository.save(any(Color.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ColorResponse response = colorService.updateColor(
                1L,
                new ColorRequest("Navy Blue", "#000080")
        );

        assertEquals("Navy Blue", response.name());
        assertEquals("#000080", response.hexCode());
    }

    @Test
    void shouldRejectDuplicateNameWhenUpdatingColor() {

        Color color = new Color();
        color.setName("Red");

        when(colorRepository.findById(1L))
                .thenReturn(Optional.of(color));

        when(colorRepository.existsByNameAndIdNot("Black", 1L))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> colorService.updateColor(
                        1L,
                        new ColorRequest("Black", "#000000")
                )
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(colorRepository, never()).save(any(Color.class));
    }

    @Test
    void shouldDeactivateColorSuccessfully() {

        Color color = new Color();
        color.setName("Black");

        when(colorRepository.findById(1L))
                .thenReturn(Optional.of(color));

        when(colorRepository.save(any(Color.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ColorResponse response = colorService.updateColorStatus(1L, false);

        assertFalse(response.active());
    }
}
