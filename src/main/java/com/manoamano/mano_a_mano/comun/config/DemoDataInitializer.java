package com.manoamano.mano_a_mano.comun.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.manoamano.mano_a_mano.usuarios.model.CategoriaServicio;
import com.manoamano.mano_a_mano.usuarios.model.CategoriaTecnico;
import com.manoamano.mano_a_mano.usuarios.model.EstadoTecnico;
import com.manoamano.mano_a_mano.usuarios.model.PerfilTecnico;
import com.manoamano.mano_a_mano.usuarios.model.Rol;
import com.manoamano.mano_a_mano.usuarios.model.Usuario;
import com.manoamano.mano_a_mano.usuarios.repository.CategoriaServicioRepository;
import com.manoamano.mano_a_mano.usuarios.repository.CategoriaTecnicoRepository;
import com.manoamano.mano_a_mano.usuarios.repository.PerfilTecnicoRepository;
import com.manoamano.mano_a_mano.usuarios.repository.RolRepository;
import com.manoamano.mano_a_mano.usuarios.repository.UsuarioRepository;

@Component
@Profile("demo")
public class DemoDataInitializer implements CommandLineRunner {

    private static final String CLAVE = "Demo12345!";

    private final RolRepository roles;
    private final UsuarioRepository usuarios;
    private final PerfilTecnicoRepository perfiles;
    private final CategoriaServicioRepository categorias;
    private final CategoriaTecnicoRepository categoriasTecnico;
    private final PasswordEncoder encoder;

    public DemoDataInitializer(RolRepository roles, UsuarioRepository usuarios,
                               PerfilTecnicoRepository perfiles,
                               CategoriaServicioRepository categorias,
                               CategoriaTecnicoRepository categoriasTecnico,
                               PasswordEncoder encoder) {
        this.roles = roles;
        this.usuarios = usuarios;
        this.perfiles = perfiles;
        this.categorias = categorias;
        this.categoriasTecnico = categoriasTecnico;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        Rol rolCliente = rol("CLIENTE");
        Rol rolTecnico = rol("TECNICO");
        CategoriaServicio plomeria = categoria("Plomeria");

        usuario("Cliente Demo", "cliente@demo.com", rolCliente);
        tecnico("Técnico Uno", "tecnico1@demo.com", rolTecnico, plomeria);
        tecnico("Técnico Dos", "tecnico2@demo.com", rolTecnico, plomeria);
    }

    private Rol rol(String nombre) {
        return roles.findByNombre(nombre).orElseGet(() -> roles.save(new Rol(null, nombre)));
    }

    private CategoriaServicio categoria(String nombre) {
        return categorias.findAll().stream()
                .filter(c -> c.getNombre().equals(nombre))
                .findFirst()
                .orElseGet(() -> {
                    CategoriaServicio c = new CategoriaServicio();
                    c.setNombre(nombre);
                    return categorias.save(c);
                });
    }

    private Usuario usuario(String nombre, String correo, Rol rol) {
        return usuarios.findByCorreo(correo).orElseGet(() -> {
            Usuario u = new Usuario();
            u.setNombre(nombre);
            u.setCorreo(correo);
            u.setContrasena(encoder.encode(CLAVE));
            u.setRol(rol);
            u.setActivo(true);
            return usuarios.save(u);
        });
    }

    private void tecnico(String nombre, String correo, Rol rol, CategoriaServicio categoria) {
        Usuario u = usuario(nombre, correo, rol);
        if (perfiles.findByUsuarioId(u.getId()).isPresent()) {
            return;
        }
        PerfilTecnico p = new PerfilTecnico();
        p.setUsuario(u);
        p.setEstado(EstadoTecnico.APROBADO);
        p.setAniosExperiencia(5);
        p.setDescripcion("Técnico de demostración");
        p = perfiles.save(p);

        CategoriaTecnico ct = new CategoriaTecnico();
        ct.setPerfil(p);
        ct.setCategoria(categoria);
        categoriasTecnico.save(ct);
    }
}