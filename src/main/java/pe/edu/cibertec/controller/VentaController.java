package pe.edu.cibertec.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.cibertec.dto.VentaCabDTO;
import pe.edu.cibertec.service.VentaService;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class VentaController {

    private final VentaService ventaService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> listarTodas() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<VentaCabDTO> ventas = ventaService.listarTodas();
            response.put("success", true);
            response.put("data", ventas);
            response.put("totalItems", ventas.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al listar ventas: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            VentaCabDTO venta = ventaService.obtenerPorId(id);
            response.put("success", true);
            response.put("data", venta);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody VentaCabDTO dto) {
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

            VentaCabDTO nueva = ventaService.guardarVentaConDetalle(dto);
            response.put("success", true);
            response.put("message", "Venta registrada exitosamente");
            response.put("data", nueva);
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
            List<VentaCabDTO> ventas = ventaService.listarPorEstado(estado);
            response.put("success", true);
            response.put("data", ventas);
            response.put("totalItems", ventas.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al listar ventas: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> eliminar(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();
        try {
            ventaService.eliminarVenta(id);
            response.put("success", true);
            response.put("message", "Venta eliminada exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(@PathVariable Integer id, @Valid @RequestBody VentaCabDTO dto) {
        Map<String, Object> response = new HashMap<>();

        try {
            dto.setIdVenta(id);

            VentaCabDTO actualizado = ventaService.actualizarVentaConDetalle(dto);

            response.put("success", true);
            response.put("message", "Venta actualizada exitosamente");
            response.put("data", actualizado);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}