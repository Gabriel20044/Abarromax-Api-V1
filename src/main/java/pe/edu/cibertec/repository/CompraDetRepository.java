package pe.edu.cibertec.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.cibertec.model.CompraDet;

import java.util.List;

@Repository
public interface CompraDetRepository extends JpaRepository<CompraDet, Integer> {

    List<CompraDet> findByIdCompra(Integer idCompra);

    void deleteByIdCompra(Integer idCompra);
}