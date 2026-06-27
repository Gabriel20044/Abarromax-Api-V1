package pe.edu.cibertec.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "compras_det")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CompraDet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_compra_det")
    private Integer idCompraDet;

    @Column(name = "id_compra")
    private Integer idCompra;

    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(name = "cantidad", precision = 20, scale = 6)
    private BigDecimal cantidad;

    @Column(name = "precio", precision = 20, scale = 6)
    private BigDecimal precio;
}