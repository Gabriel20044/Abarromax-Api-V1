package pe.edu.cibertec.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDTO {

    private Integer idproducto;

    @NotBlank(message = "El código del producto es obligatorio")
    @Size(max = 50, message = "El código no debe exceder los 50 caracteres")
    private String codProducto;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 100, message = "El nombre no debe exceder los 100 caracteres")
    private String nombre;

    @Size(max = 255, message = "La descripción es demasiado larga")
    private String descripcion;

    private Integer idcategoria;
    private String nombreCategoria;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stockActual;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a cero")
    private BigDecimal precioUnitario;

    private Boolean activo;

    public String getEstadoTexto() {
        return Boolean.TRUE.equals(activo) ? "Activo" : "Inactivo";
    }
}