package pe.edu.cibertec.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class VentaCabDTO {
    private Integer idVenta;
    private String serie;
    private String numero;
    private LocalDate fechaVenta;
    private String clienteNombre;
    private Integer estado;
    private Integer usrReg;
    private LocalDateTime fecReg;

    private List<VentaDetDTO> detalle = new ArrayList<>();

    private BigDecimal total;

    public String getEstadoTexto() {
        return estado == 1 ? "Activo" : "Anulado";
    }
}