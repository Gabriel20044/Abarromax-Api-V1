package pe.edu.cibertec.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class VentaDetDTO {
    private Integer idVentaDet;
    private Integer idProducto;
    private String nombreProducto;
    private BigDecimal cantidad;
    private BigDecimal precio;
    private BigDecimal subtotal;
}