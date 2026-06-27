package pe.edu.cibertec.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.cibertec.model.VentaCab;
import java.util.List;

public interface VentaCabRepository extends JpaRepository<VentaCab, Integer> {
    List<VentaCab> findByEstado(Integer estado);
}