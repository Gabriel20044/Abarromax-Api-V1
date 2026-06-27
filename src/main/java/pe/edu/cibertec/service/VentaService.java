package pe.edu.cibertec.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.dto.VentaCabDTO;
import pe.edu.cibertec.dto.VentaDetDTO;
import pe.edu.cibertec.model.VentaCab;
import pe.edu.cibertec.model.VentaDet;
import pe.edu.cibertec.model.Producto;
import pe.edu.cibertec.repository.VentaCabRepository;
import pe.edu.cibertec.repository.VentaDetRepository;
import pe.edu.cibertec.repository.ProductoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaCabRepository ventaCabRepository;
    private final VentaDetRepository ventaDetRepository;
    private final ProductoRepository productoRepository;

    public List<VentaCabDTO> listarTodas() {
        return ventaCabRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<VentaCabDTO> listarPorEstado(Integer estado) {
        return ventaCabRepository.findByEstado(estado).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public VentaCabDTO obtenerPorId(Integer id) {
        VentaCab venta = ventaCabRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + id));
        return convertirADTOConDetalles(venta);
    }

    @Transactional
    public VentaCabDTO guardarVentaConDetalle(VentaCabDTO dto) {

        if (dto.getDetalle() == null || dto.getDetalle().isEmpty()) {
            throw new RuntimeException("La venta debe tener al menos un producto");
        }

        VentaCab cabecera = new VentaCab();
        cabecera.setSerie(dto.getSerie());
        cabecera.setNumero(dto.getNumero());
        cabecera.setFechaVenta(dto.getFechaVenta());
        cabecera.setClienteNombre(dto.getClienteNombre() != null ? dto.getClienteNombre() : "Anónimo");
        cabecera.setEstado(dto.getEstado() != null ? dto.getEstado() : 1);
        cabecera.setUsrReg(dto.getUsrReg() != null ? dto.getUsrReg() : 1);
        cabecera.setFecReg(dto.getFecReg() != null ? dto.getFecReg() : java.time.LocalDateTime.now());

        VentaCab cabeceraGuardada = ventaCabRepository.save(cabecera);

        BigDecimal total = BigDecimal.ZERO;

        for (VentaDetDTO item : dto.getDetalle()) {

            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getIdProducto()));

            if (producto.getActivo() == null || !producto.getActivo()) {
                throw new RuntimeException("El producto '" + producto.getNombre() + "' está inactivo y no puede venderse");
            }

            if (item.getCantidad() == null || item.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Cantidad inválida para el producto: " + producto.getNombre());
            }

            int cantidadEntera = item.getCantidad().intValue();

            if (producto.getStockActual() < cantidadEntera) {
                throw new RuntimeException("Stock insuficiente para: " + producto.getNombre()
                        + ". Disponible: " + producto.getStockActual()
                        + ", solicitado: " + cantidadEntera);
            }

            int stockResultante = producto.getStockActual() - cantidadEntera;
            if (stockResultante < producto.getStockMin()) {
                throw new RuntimeException("La venta dejaría el stock de '" + producto.getNombre()
                        + "' por debajo del mínimo permitido ("
                        + producto.getStockMin() + " unidades)");
            }

            VentaDet detalle = new VentaDet();
            detalle.setIdVenta(cabeceraGuardada.getIdVenta());
            detalle.setIdProducto(item.getIdProducto());
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecio(item.getPrecio());
            ventaDetRepository.save(detalle);

            producto.setStockActual(stockResultante);
            productoRepository.save(producto);

            BigDecimal subtotal = item.getPrecio().multiply(item.getCantidad());
            total = total.add(subtotal);
        }

        return convertirADTOConDetalles(cabeceraGuardada);
    }

    @Transactional
    public void eliminarVenta(Integer id) {
        VentaCab cabecera = ventaCabRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + id));

        List<VentaDet> detalle = ventaDetRepository.findByIdVenta(id);
        for (VentaDet item : detalle) {
            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getIdProducto()));

            int cantidadAnterior = item.getCantidad().intValue();
            producto.setStockActual(producto.getStockActual() + cantidadAnterior);
            productoRepository.save(producto);
        }

        ventaDetRepository.deleteByIdVenta(id);
        ventaCabRepository.delete(cabecera);
    }

    @Transactional
    public VentaCabDTO actualizarVentaConDetalle(VentaCabDTO dto) {
        if (dto.getIdVenta() == null) {
            throw new RuntimeException("El ID de venta es obligatorio para actualizar");
        }

        VentaCab cabecera = ventaCabRepository.findById(dto.getIdVenta())
                .orElseThrow(() -> new RuntimeException("Venta no encontrada con ID: " + dto.getIdVenta()));

        List<VentaDet> detalleAnterior = ventaDetRepository.findByIdVenta(cabecera.getIdVenta());
        for (VentaDet item : detalleAnterior) {
            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getIdProducto()));

            int cantidadAnterior = item.getCantidad().intValue();
            producto.setStockActual(producto.getStockActual() + cantidadAnterior);
            productoRepository.save(producto);
        }

        ventaDetRepository.deleteByIdVenta(cabecera.getIdVenta());

        cabecera.setSerie(dto.getSerie());
        cabecera.setNumero(dto.getNumero());
        cabecera.setFechaVenta(dto.getFechaVenta());
        cabecera.setClienteNombre(dto.getClienteNombre());
        ventaCabRepository.save(cabecera);

        if (dto.getDetalle() != null && !dto.getDetalle().isEmpty()) {
            for (VentaDetDTO item : dto.getDetalle()) {

                Producto producto = productoRepository.findById(item.getIdProducto())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getIdProducto()));

                if (producto.getActivo() == null || !producto.getActivo()) {
                    throw new RuntimeException("El producto '" + producto.getNombre() + "' está inactivo y no puede venderse");
                }

                if (item.getCantidad() == null || item.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new RuntimeException("Cantidad inválida para el producto: " + producto.getNombre());
                }

                int cantidadNueva = item.getCantidad().intValue();

                if (producto.getStockActual() < cantidadNueva) {
                    throw new RuntimeException("Stock insuficiente para: " + producto.getNombre()
                            + ". Disponible: " + producto.getStockActual()
                            + ", solicitado: " + cantidadNueva);
                }

                int stockResultante = producto.getStockActual() - cantidadNueva;
                if (stockResultante < producto.getStockMin()) {
                    throw new RuntimeException("La venta dejaría el stock de '" + producto.getNombre()
                            + "' por debajo del mínimo permitido ("
                            + producto.getStockMin() + " unidades)");
                }

                VentaDet detalle = new VentaDet();
                detalle.setIdVenta(cabecera.getIdVenta());
                detalle.setIdProducto(item.getIdProducto());
                detalle.setCantidad(item.getCantidad());
                detalle.setPrecio(item.getPrecio());
                ventaDetRepository.save(detalle);

                producto.setStockActual(stockResultante);
                productoRepository.save(producto);
            }
        }

        return convertirADTOConDetalles(cabecera);
    }

    private VentaCabDTO convertirADTO(VentaCab v) {
        VentaCabDTO dto = new VentaCabDTO();
        dto.setIdVenta(v.getIdVenta());
        dto.setSerie(v.getSerie());
        dto.setNumero(v.getNumero());
        dto.setFechaVenta(v.getFechaVenta());
        dto.setClienteNombre(v.getClienteNombre());
        dto.setEstado(v.getEstado());
        dto.setUsrReg(v.getUsrReg());
        dto.setFecReg(v.getFecReg());
        return dto;
    }

    private VentaCabDTO convertirADTOConDetalles(VentaCab v) {
        VentaCabDTO dto = convertirADTO(v);

        List<VentaDetDTO> detalles = ventaDetRepository.findByIdVenta(v.getIdVenta()).stream()
                .map(det -> {
                    VentaDetDTO detDto = new VentaDetDTO();
                    detDto.setIdVentaDet(det.getIdVentaDet());
                    detDto.setIdProducto(det.getIdProducto());
                    detDto.setCantidad(det.getCantidad());
                    detDto.setPrecio(det.getPrecio());

                    productoRepository.findById(det.getIdProducto()).ifPresent(p -> {
                        detDto.setNombreProducto(p.getNombre());
                        detDto.setSubtotal(det.getPrecio().multiply(det.getCantidad()));
                    });

                    return detDto;
                })
                .collect(Collectors.toList());

        BigDecimal total = detalles.stream()
                .map(VentaDetDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        dto.setDetalle(detalles);
        dto.setTotal(total);
        return dto;
    }
}