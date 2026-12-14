package com.manoamano.mano_a_mano.pagos.controller;

import com.manoamano.mano_a_mano.pagos.service.HistorialPdfService;
import com.manoamano.mano_a_mano.pagos.service.HistorialService;
import com.manoamano.mano_a_mano.usuarios.security.UsuarioDetalle;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HistorialController {

    private final HistorialService historial;
    private final HistorialPdfService pdf;

    public HistorialController(HistorialService historial, HistorialPdfService pdf) {
        this.historial = historial;
        this.pdf = pdf;
    }

    @GetMapping("/historial")
    public String ver(@AuthenticationPrincipal UsuarioDetalle detalle, Model model) {
        model.addAttribute("movimientos", historial.listar(detalle.getUsuario()));
        boolean esTecnico = detalle.getUsuario().getRol().getNombre().equals("TECNICO");
        model.addAttribute("volver", esTecnico ? "/tecnico/inicio" : "/cliente/inicio");
        return "historial";
    }

    @GetMapping("/historial/pdf")
    public ResponseEntity<byte[]> descargar(@AuthenticationPrincipal UsuarioDetalle detalle) {
        byte[] archivo = pdf.generar(detalle.getUsuario().getNombre(),
                historial.listar(detalle.getUsuario()));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=historial.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(archivo);
    }
}
