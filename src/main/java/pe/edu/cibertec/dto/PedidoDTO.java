package pe.edu.cibertec.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PedidoDTO {

    private Integer idpedido;
    private String idcliente;
    private LocalDate fechapedido;
    private String estadopedido;
    private BigDecimal total;
    private String metodopedido;
    private String tipocomprobante;
}