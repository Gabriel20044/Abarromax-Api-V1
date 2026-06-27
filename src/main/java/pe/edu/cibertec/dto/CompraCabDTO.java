package pe.edu.cibertec.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompraCabDTO {

    private Integer idCompra;
    private String serie;
    private String numero;
    private LocalDate fechaCompra;
    private Integer idProveedor;
    private String nombreProveedor;
    private Integer estado;
    private Integer usrReg;
    private LocalDateTime fecReg;

    private List<CompraDetDTO> detalle = new ArrayList<>();

    public String getEstadoTexto() {
        return estado == 1 ? "Activo" : "Anulado";
    }
}