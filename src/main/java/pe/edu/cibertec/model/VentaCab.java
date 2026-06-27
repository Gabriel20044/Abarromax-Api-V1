package pe.edu.cibertec.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "venta_cab")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VentaCab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_venta")
    private Integer idVenta;

    @Column(name = "serie", length = 10)
    private String serie;

    @Column(name = "numero", length = 20)
    private String numero;

    @Column(name = "fecha_venta")
    private LocalDate fechaVenta;

    @Column(name = "cliente_nombre", length = 200)
    private String clienteNombre;

    @Column(name = "estado")
    private Integer estado;

    @Column(name = "usr_reg")
    private Integer usrReg;

    @Column(name = "fec_reg")
    private LocalDateTime fecReg;
}