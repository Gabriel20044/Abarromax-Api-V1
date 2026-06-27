package pe.edu.cibertec.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pe.edu.cibertec.model.VentaDet;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.cibertec.model.VentaDet;
import java.util.List;

@Repository
public interface VentaDetRepository extends JpaRepository<VentaDet, Integer> {
    List<VentaDet> findByIdVenta(Integer idVenta);

    void deleteByIdVenta(Integer idVenta);
}