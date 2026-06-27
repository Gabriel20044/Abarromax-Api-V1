package pe.edu.cibertec.service;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import pe.edu.cibertec.dto.ProductoDTO;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExcelService {

    private final ProductoService productoService;

    public byte[] exportarProductos() throws Exception {

        List<ProductoDTO> productos = productoService.listarTodos();

        try (XSSFWorkbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Productos");

            CellStyle estiloEncabezado = workbook.createCellStyle();
            Font fuenteEncabezado = workbook.createFont();
            fuenteEncabezado.setBold(true);
            estiloEncabezado.setFont(fuenteEncabezado);
            estiloEncabezado.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            estiloEncabezado.setFillPattern(FillPatternType.SOLID_FOREGROUND);

            Row encabezado = sheet.createRow(0);
            String[] columnas = {
                    "ID", "Código", "Nombre", "Descripción",
                    "Categoría", "Stock Actual",
                    "Precio Unitario", "Activo"
            };

            for (int i = 0; i < columnas.length; i++) {
                Cell cell = encabezado.createCell(i);
                cell.setCellValue(columnas[i]);
                cell.setCellStyle(estiloEncabezado);
            }

            int numeroFila = 1;
            for (ProductoDTO p : productos) {
                Row fila = sheet.createRow(numeroFila++);

                fila.createCell(0).setCellValue(p.getIdproducto() != null ? p.getIdproducto() : 0);
                fila.createCell(1).setCellValue(p.getCodProducto() != null ? p.getCodProducto() : "");
                fila.createCell(2).setCellValue(p.getNombre() != null ? p.getNombre() : "");
                fila.createCell(3).setCellValue(p.getDescripcion() != null ? p.getDescripcion() : "");
                fila.createCell(4).setCellValue(p.getNombreCategoria() != null ? p.getNombreCategoria() : "Sin categoría");
                fila.createCell(5).setCellValue(p.getStockActual() != null ? p.getStockActual() : 0);
                fila.createCell(6).setCellValue(p.getPrecioUnitario() != null ? p.getPrecioUnitario().doubleValue() : 0.0);
                fila.createCell(7).setCellValue(p.getActivo() != null && p.getActivo() ? "Sí" : "No");
            }

            for (int i = 0; i < columnas.length; i++) {
                sheet.autoSizeColumn(i);
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
        }
    }
}