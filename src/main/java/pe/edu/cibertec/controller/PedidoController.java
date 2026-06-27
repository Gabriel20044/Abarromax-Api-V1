package pe.edu.cibertec.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pe.edu.cibertec.dto.PedidoDTO;
import pe.edu.cibertec.service.PedidoService;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PedidoController {

    private final PedidoService pedidoService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> listarTodos() {
        Map<String, Object> response = new HashMap<>();

        try {
            List<PedidoDTO> pedidos = pedidoService.listarTodos();

            response.put("success", true);
            response.put("data", pedidos);
            response.put("totalItems", pedidos.size());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al listar pedidos: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> obtenerPorId(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();

        try {
            PedidoDTO pedido = pedidoService.obtenerPorId(id);

            response.put("success", true);
            response.put("data", pedido);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> crear(@Valid @RequestBody PedidoDTO dto) {
        Map<String, Object> response = new HashMap<>();

        try {
            PedidoDTO nuevo = pedidoService.crear(dto);

            response.put("success", true);
            response.put("message", "Pedido creado exitosamente");
            response.put("data", nuevo);

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody PedidoDTO dto) {

        Map<String, Object> response = new HashMap<>();

        try {
            PedidoDTO actualizado = pedidoService.actualizar(id, dto);

            response.put("success", true);
            response.put("message", "Pedido actualizado exitosamente");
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
            pedidoService.eliminar(id);

            response.put("success", true);
            response.put("message", "Pedido eliminado exitosamente");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}