package pe.edu.cibertec.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.cibertec.model.CompraCab;

import java.util.List;

@Repository
public interface CompraCabRepository extends JpaRepository<CompraCab, Integer> {

    List<CompraCab> findByEstado(Integer estado);
}