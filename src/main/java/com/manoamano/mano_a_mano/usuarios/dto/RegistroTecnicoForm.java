package com.manoamano.mano_a_mano.usuarios.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter @Setter
public class RegistroTecnicoForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre es demasiado largo")
    private String nombre;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    private String correo;

    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener mínimo 8 caracteres")
    private String contrasena;

    @NotBlank(message = "Confirma tu contraseña")
    private String confirmarContrasena;

    private Integer aniosExperiencia;

    @Size(max = 1000, message = "La descripción es demasiado larga")
    private String descripcion;

    private Double latitud;
    private Double longitud;

    @NotEmpty(message = "Selecciona al menos una especialidad")
    private List<Long> categoriaIds;

    private MultipartFile documentoIdentidad;
    private MultipartFile antecedentes;

    @AssertTrue(message = "Debes aceptar los términos y la política de datos")
    private boolean aceptaTerminos;
}