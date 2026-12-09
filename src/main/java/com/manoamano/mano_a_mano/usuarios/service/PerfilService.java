package com.manoamano.mano_a_mano.usuarios.service;

import com.manoamano.mano_a_mano.usuarios.dto.PerfilForm;
import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerfilService {

    private final UsuarioRepository usuarios;
    private final AlmacenamientoService almacenamiento;

    public PerfilService(UsuarioRepository usuarios, AlmacenamientoService almacenamiento) {
        this.usuarios = usuarios;
        this.almacenamiento = almacenamiento;
    }

    public Usuario buscarPorCorreo(String correo) {
        return usuarios.findByCorreo(correo)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado"));
    }

    public PerfilForm cargarForm(Usuario u) {
        PerfilForm f = new PerfilForm();
        f.setNombre(u.getNombre());
        f.setCorreo(u.getCorreo());
        f.setTelefono(u.getTelefono());
        return f;
    }

    @Transactional
    public Usuario actualizar(Long usuarioId, PerfilForm form) {
        Usuario u = usuarios.findById(usuarioId)
                .orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado"));

        String correo = form.getCorreo().trim().toLowerCase();
        if (usuarios.existsByCorreoAndIdNot(correo, usuarioId)) {
            throw new ReglaNegocioException("Ese correo ya está registrado");
        }

        if (form.getFoto() != null && !form.getFoto().isEmpty()) {
            u.setFotoUrl(almacenamiento.guardarImagen(form.getFoto(), "fotos"));
        }

        u.setNombre(form.getNombre().trim());
        u.setCorreo(correo);
        u.setTelefono(form.getTelefono());
        return usuarios.save(u);
    }
}