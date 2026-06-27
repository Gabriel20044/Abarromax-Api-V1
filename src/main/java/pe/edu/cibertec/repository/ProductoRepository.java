package pe.edu.cibertec.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.cibertec.model.Producto;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    boolean existsByCodProducto(String codProducto);

    @Query(
            value = "SELECT p FROM Producto p LEFT JOIN FETCH p.categoria",
            countQuery = "SELECT COUNT(p) FROM Producto p"
    )
    Page<Producto> findAllWithCategoria(Pageable pageable);

    @Query("SELECT p FROM Producto p WHERE p.activo = true")
    List<Producto> findActivos();

    @Query("SELECT p FROM Producto p WHERE p.activo = true")
    Page<Producto> findActivos(Pageable pageable);
}