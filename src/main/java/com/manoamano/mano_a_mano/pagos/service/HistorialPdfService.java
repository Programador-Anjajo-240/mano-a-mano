package com.manoamano.mano_a_mano.pagos.service;

import com.lowagie.text.Document;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.manoamano.mano_a_mano.pagos.dto.MovimientoHistorial;
import java.io.ByteArrayOutputStream;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class HistorialPdfService {

    public byte[] generar(String nombreUsuario, List<MovimientoHistorial> movimientos) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        try {
            Document documento = new Document(PageSize.A4);
            PdfWriter.getInstance(documento, salida);
            documento.open();

            documento.add(new Paragraph("Mano a Mano - Historial de servicios",
                    FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16)));
            documento.add(new Paragraph("Usuario: " + nombreUsuario));
            documento.add(new Paragraph("Servicios listados: " + movimientos.size()));
            documento.add(new Paragraph(" "));

            PdfPTable tabla = new PdfPTable(new float[] {1f, 3f, 2.2f, 2.2f, 2f});
            tabla.setWidthPercentage(100);
            tabla.setHeaderRows(1);
            for (String titulo : new String[] {"ID", "Contraparte", "Fecha", "Costo", "Estado"}) {
                tabla.addCell(new Phrase(titulo, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11)));
            }
            for (MovimientoHistorial m : movimientos) {
                tabla.addCell(String.valueOf(m.servicioId()));
                tabla.addCell(m.contraparte());
                tabla.addCell(m.fechaTexto());
                tabla.addCell(m.costoTexto());
                tabla.addCell(String.valueOf(m.estado()));
            }
            documento.add(tabla);
            documento.close();
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el PDF", e);
        }
        return salida.toByteArray();
    }
}
