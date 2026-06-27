package pe.edu.cibertec.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.cibertec.dto.CompraCabDTO;
import pe.edu.cibertec.service.CompraService;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/compras")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CompraController {

    private final CompraService compraService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> listarTodos() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<CompraCabDTO> compras = compraService.listarTodas();

            response.put("success", true);
            response.put("data", compras);
            response.put("totalItems", compras.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al listar compras: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();

        try {
            CompraCabDTO compra = compraService.obtenerPorId(id);

            response.put("success", true);
            response.put("data", compra);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody CompraCabDTO dto) {
        Map<String, Object> response = new HashMap<>();

        try {
            if (dto.getFecReg() == null) {
                dto.setFecReg(LocalDateTime.now());
            }
            if (dto.getEstado() == null) {
                dto.setEstado(1);
            }
            if (dto.getUsrReg() == null) {
                dto.setUsrReg(1);
            }

            CompraCabDTO nuevo = compraService.guardarCompraConDetalle(dto);

            response.put("success", true);
            response.put("message", "Compra registrada exitosamente");
            response.put("data", nuevo);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @GetMapping("/estado/{estado}")
    public ResponseEntity<Map<String, Object>> listarPorEstado(@PathVariable Integer estado) {
        Map<String, Object> response = new HashMap<>();

        try {
            List<CompraCabDTO> compras = compraService.listarPorEstado(estado);

            response.put("success", true);
            response.put("data", compras);
            response.put("totalItems", compras.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al listar compras: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Integer id, @Valid @RequestBody CompraCabDTO dto) {
        Map<String, Object> response = new HashMap<>();

        try {
            dto.setIdCompra(id);

            CompraCabDTO actualizado = compraService.actualizarCompraConDetalle(dto);

            response.put("success", true);
            response.put("message", "Compra actualizada exitosamente");
            response.put("data", actualizado);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();

        try {
            compraService.eliminarCompra(id);

            response.put("success", true);
            response.put("message", "Compra eliminada exitosamente");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }
}