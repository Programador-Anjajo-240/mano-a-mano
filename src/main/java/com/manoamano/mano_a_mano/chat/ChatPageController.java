package com.manoamano.mano_a_mano.chat;

import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;
import java.util.List;

@Controller
public class ChatPageController {

    private final ChatService chatService;
    private final UsuarioRepository usuarios;

    public ChatPageController(ChatService chatService, UsuarioRepository usuarios) {
        this.chatService = chatService;
        this.usuarios = usuarios;
    }

    @GetMapping("/chat/{servicioId}")
    public String pagina(@PathVariable Long servicioId, Principal principal, Model model) {
        Usuario usuario = usuarios.findByCorreo(principal.getName()).orElseThrow();
        model.addAttribute("servicioId", servicioId);
        model.addAttribute("usuarioId", usuario.getId());
        return "chat";
    }

    @GetMapping("/chat/{servicioId}/mensajes")
    @ResponseBody
    public List<MensajeSalida> historial(@PathVariable Long servicioId) {
        return chatService.historial(servicioId);
    }
}