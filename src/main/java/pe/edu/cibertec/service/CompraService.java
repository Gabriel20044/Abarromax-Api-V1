package pe.edu.cibertec.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.cibertec.dto.CompraCabDTO;
import pe.edu.cibertec.dto.CompraDetDTO;
import pe.edu.cibertec.dto.VentaCabDTO;
import pe.edu.cibertec.model.*;
import pe.edu.cibertec.repository.CompraCabRepository;
import pe.edu.cibertec.repository.CompraDetRepository;
import pe.edu.cibertec.repository.ProductoRepository;
import pe.edu.cibertec.repository.ProveedorRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompraService {

    private final CompraCabRepository compraCabRepository;
    private final CompraDetRepository compraDetRepository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoRepository productoRepository;

    public List<CompraCabDTO> listarTodas() {
        return compraCabRepository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public List<CompraCabDTO> listarPorEstado(Integer estado) {
        return compraCabRepository.findByEstado(estado).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public CompraCabDTO obtenerPorId(Integer id) {
        CompraCab compra = compraCabRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compra no encontrada con ID: " + id));
        return convertirADTOConDetalles(compra);
    }

    @Transactional
    public CompraCabDTO guardarCompraConDetalle(CompraCabDTO dto) {
        if (dto.getIdProveedor() == null) {
            throw new RuntimeException("El proveedor es obligatorio");
        }

        Proveedor proveedor = proveedorRepository.findById(dto.getIdProveedor())
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado con ID: " + dto.getIdProveedor()));

        CompraCab cabecera = new CompraCab();
        cabecera.setSerie(dto.getSerie());
        cabecera.setNumero(dto.getNumero());
        cabecera.setFechaCompra(dto.getFechaCompra());
        cabecera.setIdProveedor(dto.getIdProveedor());
        cabecera.setEstado(dto.getEstado() != null ? dto.getEstado() : 1);
        cabecera.setUsrReg(dto.getUsrReg() != null ? dto.getUsrReg() : 1);
        cabecera.setFecReg(dto.getFecReg() != null ? dto.getFecReg() : java.time.LocalDateTime.now());

        CompraCab cabeceraGuardada = compraCabRepository.save(cabecera);

        if (dto.getDetalle() != null && !dto.getDetalle().isEmpty()) {
            for (pe.edu.cibertec.dto.CompraDetDTO item : dto.getDetalle()) {

                Producto producto = productoRepository.findById(item.getIdProducto())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getIdProducto()));

                if (item.getCantidad() == null || item.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new RuntimeException("Cantidad inválida para el producto: " + producto.getNombre());
                }

                CompraDet detalle = new CompraDet();
                detalle.setIdCompra(cabeceraGuardada.getIdCompra());
                detalle.setIdProducto(item.getIdProducto());
                detalle.setCantidad(item.getCantidad());
                detalle.setPrecio(item.getPrecio());
                compraDetRepository.save(detalle);

                int cantidadEntera = item.getCantidad().intValue();
                int nuevoStock = producto.getStockActual() + cantidadEntera;

                if (nuevoStock < 0) {
                    throw new RuntimeException("Stock insuficiente para el producto: " + producto.getNombre());
                }

                producto.setStockActual(nuevoStock);
                productoRepository.save(producto);
            }
        }

        return convertirADTOConDetalles(cabeceraGuardada);
    }

    private CompraCabDTO convertirADTO(CompraCab c) {
        CompraCabDTO dto = new CompraCabDTO();
        dto.setIdCompra(c.getIdCompra());
        dto.setSerie(c.getSerie());
        dto.setNumero(c.getNumero());
        dto.setFechaCompra(c.getFechaCompra());
        dto.setIdProveedor(c.getIdProveedor());
        dto.setEstado(c.getEstado());
        dto.setUsrReg(c.getUsrReg());
        dto.setFecReg(c.getFecReg());

        if (c.getIdProveedor() != null) {
            Proveedor p = proveedorRepository.findById(c.getIdProveedor()).orElse(null);
            if (p != null) {
                dto.setNombreProveedor(p.getRazonSocial());
            }
        }
        return dto;
    }

    private CompraCabDTO convertirADTOConDetalles(CompraCab c) {
        CompraCabDTO dto = convertirADTO(c);

        List<pe.edu.cibertec.dto.CompraDetDTO> detalles = compraDetRepository.findByIdCompra(c.getIdCompra()).stream()
                .map(det -> {
                    pe.edu.cibertec.dto.CompraDetDTO detDto = new pe.edu.cibertec.dto.CompraDetDTO();
                    detDto.setIdCompraDet(det.getIdCompraDet());
                    detDto.setIdProducto(det.getIdProducto());
                    detDto.setCantidad(det.getCantidad());
                    detDto.setPrecio(det.getPrecio());

                    productoRepository.findById(det.getIdProducto()).ifPresent(p -> {
                        detDto.setNombreProducto(p.getNombre());
                    });

                    return detDto;
                })
                .collect(Collectors.toList());

        dto.setDetalle(detalles);
        return dto;
    }

    @Transactional
    public CompraCabDTO actualizarCompraConDetalle(CompraCabDTO dto) {
        if (dto.getIdCompra() == null) {
            throw new RuntimeException("El ID de compra es obligatorio para actualizar");
        }

        CompraCab cabecera = compraCabRepository.findById(dto.getIdCompra())
                .orElseThrow(() -> new RuntimeException("Compra no encontrada con ID: " + dto.getIdCompra()));

        if (dto.getIdProveedor() == null) {
            throw new RuntimeException("El proveedor es obligatorio");
        }

        proveedorRepository.findById(dto.getIdProveedor())
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado con ID: " + dto.getIdProveedor()));

        // Revertir stock del detalle anterior
        List<CompraDet> detalleAnterior = compraDetRepository.findByIdCompra(cabecera.getIdCompra());
        for (CompraDet item : detalleAnterior) {
            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getIdProducto()));

            int cantidadAnterior = item.getCantidad().intValue();
            producto.setStockActual(producto.getStockActual() - cantidadAnterior);
            productoRepository.save(producto);
        }

        compraDetRepository.deleteByIdCompra(cabecera.getIdCompra());

        cabecera.setSerie(dto.getSerie());
        cabecera.setNumero(dto.getNumero());
        cabecera.setFechaCompra(dto.getFechaCompra());
        cabecera.setIdProveedor(dto.getIdProveedor());
        compraCabRepository.save(cabecera);

        if (dto.getDetalle() != null && !dto.getDetalle().isEmpty()) {
            for (CompraDetDTO item : dto.getDetalle()) {
                CompraDet detalle = new CompraDet();
                detalle.setIdCompra(cabecera.getIdCompra());
                detalle.setIdProducto(item.getIdProducto());
                detalle.setCantidad(item.getCantidad());
                detalle.setPrecio(item.getPrecio());
                compraDetRepository.save(detalle);

                Producto producto = productoRepository.findById(item.getIdProducto())
                        .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getIdProducto()));

                if (item.getCantidad() == null || item.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
                    throw new RuntimeException("Cantidad inválida para el producto: " + producto.getNombre());
                }

                int cantidadNueva = item.getCantidad().intValue();
                int nuevoStock = producto.getStockActual() + cantidadNueva;

                producto.setStockActual(nuevoStock);
                productoRepository.save(producto);
            }
        }

        return convertirADTOConDetalles(cabecera);
    }

    @Transactional
    public void eliminarCompra(Integer id) {
        CompraCab cabecera = compraCabRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compra no encontrada con ID: " + id));

        List<CompraDet> detalle = compraDetRepository.findByIdCompra(id);
        for (CompraDet item : detalle) {
            Producto producto = productoRepository.findById(item.getIdProducto())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + item.getIdProducto()));

            int cantidadAnterior = item.getCantidad().intValue();
            producto.setStockActual(producto.getStockActual() - cantidadAnterior);
            productoRepository.save(producto);
        }

        compraDetRepository.deleteByIdCompra(id);
        compraCabRepository.delete(cabecera);
    }
}