package pe.edu.cibertec.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "pedidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idpedido;

    @Column(name = "idcliente", nullable = false)
    private String idcliente;

    @Column(name = "fechapedido", nullable = false)
    private LocalDate fechapedido;

    @Column(name = "estadopedido", nullable = false)
    private String estadopedido;

    @Column(name = "total")
    private BigDecimal total;

    @Column(name = "metodopedido")
    private String metodopedido;

    @Column(name = "tipocomprobante", nullable = false)
    private String tipocomprobante;
}