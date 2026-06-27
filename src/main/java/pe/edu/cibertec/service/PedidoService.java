package pe.edu.cibertec.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import pe.edu.cibertec.dto.PedidoDTO;
import pe.edu.cibertec.model.Pedido;
import pe.edu.cibertec.repository.PedidoRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    public List<PedidoDTO> listarTodos() {
        return pedidoRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public PedidoDTO obtenerPorId(Integer id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con ID: " + id));
        return convertirADTO(pedido);
    }

    public PedidoDTO crear(PedidoDTO dto) {
        Pedido pedido = new Pedido();
        pedido.setIdcliente(dto.getIdcliente());
        pedido.setFechapedido(dto.getFechapedido());
        pedido.setEstadopedido(dto.getEstadopedido());
        pedido.setTotal(dto.getTotal());
        pedido.setMetodopedido(dto.getMetodopedido());
        pedido.setTipocomprobante(dto.getTipocomprobante());

        Pedido guardado = pedidoRepository.save(pedido);
        return convertirADTO(guardado);
    }

    public PedidoDTO actualizar(Integer id, PedidoDTO dto) {
        Pedido existente = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        existente.setIdcliente(dto.getIdcliente());
        existente.setFechapedido(dto.getFechapedido());
        existente.setEstadopedido(dto.getEstadopedido());
        existente.setTotal(dto.getTotal());
        existente.setMetodopedido(dto.getMetodopedido());
        existente.setTipocomprobante(dto.getTipocomprobante());

        Pedido actualizado = pedidoRepository.save(existente);
        return convertirADTO(actualizado);
    }

    public void eliminar(Integer id) {
        if (!pedidoRepository.existsById(id)) {
            throw new RuntimeException("Pedido no encontrado");
        }
        pedidoRepository.deleteById(id);
    }

    private PedidoDTO convertirADTO(Pedido p) {
        return new PedidoDTO(
            p.getIdpedido(),
            p.getIdcliente(),
            p.getFechapedido(),
            p.getEstadopedido(),
            p.getTotal(),
            p.getMetodopedido(),
            p.getTipocomprobante()
        );
    }
}