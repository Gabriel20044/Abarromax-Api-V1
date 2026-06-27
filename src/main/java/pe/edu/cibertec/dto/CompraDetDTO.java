package pe.edu.cibertec.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompraDetDTO {

    private Integer idCompraDet;
    private Integer idProducto;
    private String nombreProducto;
    private BigDecimal cantidad;
    private BigDecimal precio;

    public BigDecimal getSubtotal() {
        if (cantidad != null && precio != null) {
            return cantidad.multiply(precio).setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }
}