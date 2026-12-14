package com.manoamano.mano_a_mano.pagos.controller;

import com.manoamano.mano_a_mano.pagos.service.BilleteraService;
import com.manoamano.mano_a_mano.usuarios.security.UsuarioDetalle;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BilleteraController {

    private final BilleteraService billetera;

    public BilleteraController(BilleteraService billetera) {
        this.billetera = billetera;
    }

    @GetMapping("/tecnico/billetera")
    public String ver(@AuthenticationPrincipal UsuarioDetalle detalle, Model model) {
        model.addAttribute("billetera", billetera.consultar(detalle.getUsuario().getId()));
        return "billetera";
    }
}
