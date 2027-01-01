
package ma.privadore.api.catalog.size;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SizeRepository extends JpaRepository<Size, Long> {

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);
}