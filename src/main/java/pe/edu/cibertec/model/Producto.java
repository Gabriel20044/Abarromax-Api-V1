package pe.edu.cibertec.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "producto")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idproducto;

    @Column(name = "codproducto", unique = true, nullable = false, length = 50)
    private String codProducto;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idcategoria", nullable = false)
    private Categoria categoria;

    @Column(name = "stock_actual")
    private Integer stockActual = 0;

    @Column(name = "stock_min")
    private Integer stockMin = 0;

    @Column(name = "precio_unitario", precision = 10, scale = 2)
    private BigDecimal precioUnitario = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean activo = true;

    public Integer getIdCategoria() {
        return categoria != null ? categoria.getIdcategoria() : null;
    }
}