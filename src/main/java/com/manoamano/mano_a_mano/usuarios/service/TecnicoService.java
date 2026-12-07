package com.manoamano.mano_a_mano.usuarios.service;

import com.manoamano.mano_a_mano.usuarios.dto.RegistroTecnicoForm;
import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import com.manoamano.mano_a_mano.usuarios.model.*;
import com.manoamano.mano_a_mano.usuarios.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TecnicoService {

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PerfilTecnicoRepository perfiles;
    private final CategoriaServicioRepository categorias;
    private final CategoriaTecnicoRepository categoriasTecnico;
    private final TokenConfirmacionRepository tokens;
    private final AlmacenamientoService almacenamiento;
    private final CorreoService correoService;
    private final PasswordEncoder passwordEncoder;

    public TecnicoService(UsuarioRepository usuarios,
                          RolRepository roles,
                          PerfilTecnicoRepository perfiles,
                          CategoriaServicioRepository categorias,
                          CategoriaTecnicoRepository categoriasTecnico,
                          TokenConfirmacionRepository tokens,
                          AlmacenamientoService almacenamiento,
                          CorreoService correoService,
                          PasswordEncoder passwordEncoder) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.perfiles = perfiles;
        this.categorias = categorias;
        this.categoriasTecnico = categoriasTecnico;
        this.tokens = tokens;
        this.almacenamiento = almacenamiento;
        this.correoService = correoService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public PerfilTecnico registrarTecnico(RegistroTecnicoForm form) {
        if (!form.getContrasena().equals(form.getConfirmarContrasena())) {
            throw new ReglaNegocioException("Las contraseñas no coinciden");
        }

        String correo = form.getCorreo().trim().toLowerCase();
        if (usuarios.existsByCorreo(correo)) {
            throw new ReglaNegocioException("Ese correo ya está registrado");
        }

        // Guardamos archivos primero: si falta alguno, se lanza el error antes de crear nada
        String subcarpeta = "tecnicos/" + UUID.randomUUID();
        String docIdentidad = almacenamiento.guardar(form.getDocumentoIdentidad(), subcarpeta);
        String docAntecedentes = almacenamiento.guardar(form.getAntecedentes(), subcarpeta);

        Rol rolTecnico = roles.findByNombre("TECNICO")
                .orElseThrow(() -> new ReglaNegocioException("No existe el rol TECNICO"));

        Usuario u = new Usuario();
        u.setNombre(form.getNombre().trim());
        u.setCorreo(correo);
        u.setTelefono(form.getTelefono());
        u.setContrasena(passwordEncoder.encode(form.getContrasena()));
        u.setRol(rolTecnico);
        u.setActivo(false);
        u = usuarios.save(u);

        PerfilTecnico p = new PerfilTecnico();
        p.setUsuario(u);
        p.setEstado(EstadoTecnico.PENDIENTE);
        p.setAniosExperiencia(form.getAniosExperiencia());
        p.setDescripcion(form.getDescripcion());
        p.setLatitud(form.getLatitud());
        p.setLongitud(form.getLongitud());
        p.setDocumentosUrl(docIdentidad + ";" + docAntecedentes);
        p = perfiles.save(p);

        for (Long categoriaId : form.getCategoriaIds()) {
            CategoriaServicio cat = categorias.findById(categoriaId)
                    .orElseThrow(() -> new ReglaNegocioException("Especialidad no válida"));
            CategoriaTecnico ct = new CategoriaTecnico();
            ct.setPerfil(p);
            ct.setCategoria(cat);
            categoriasTecnico.save(ct);
        }

        TokenConfirmacion t = new TokenConfirmacion();
        t.setToken(UUID.randomUUID().toString());
        t.setUsuario(u);
        t.setExpiraEn(LocalDateTime.now().plusHours(24));
        tokens.save(t);

        correoService.enviarConfirmacion(u.getCorreo(), u.getNombre(), t.getToken());
        return p;
    }
}