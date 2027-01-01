
package ma.privadore.api.catalog.color;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ColorRepository extends JpaRepository<Color, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);
}