package pe.edu.cibertec.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "compras_cab")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompraCab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idCompra;

    @Column(name = "serie", nullable = false, length = 5)
    private String serie;

    @Column(name = "numero", nullable = false, length = 15)
    private String numero;

    @Column(name = "fecha_compra", nullable = false)
    private LocalDate fechaCompra;

    @Column(name = "id_proveedor", nullable = false)
    private Integer idProveedor;

    @Column(name = "estado", nullable = false)
    private Integer estado;

    @Column(name = "usr_reg", nullable = false)
    private Integer usrReg;

    @Column(name = "fec_reg", nullable = false)
    private LocalDateTime fecReg;
}