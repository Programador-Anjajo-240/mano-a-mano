package com.manoamano.mano_a_mano.usuarios.service;

import com.manoamano.mano_a_mano.usuarios.exception.ReglaNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import java.net.MalformedURLException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
public class AlmacenamientoService {

    private static final Set<String> EXTENSIONES = Set.of("pdf", "jpg", "jpeg", "png");

    private final Path raiz;

    public AlmacenamientoService(@Value("${app.upload-dir}") String carpeta) {
        this.raiz = Paths.get(carpeta).toAbsolutePath().normalize();
    }
    
public Resource cargar(String rutaRelativa) {
    try {
        Path archivo = raiz.resolve(rutaRelativa).normalize();
        if (!archivo.startsWith(raiz)) {
            throw new ReglaNegocioException("Ruta no permitida");
        }
        Resource recurso = new UrlResource(archivo.toUri());
        if (!recurso.exists()) {
            throw new ReglaNegocioException("Archivo no encontrado");
        }
        return recurso;
    } catch (MalformedURLException e) {
        throw new ReglaNegocioException("Archivo no válido");
    }
}    

    public String guardar(MultipartFile archivo, String subcarpeta) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("Falta un documento obligatorio");
        }
        String original = archivo.getOriginalFilename() == null ? "" : archivo.getOriginalFilename();
        int punto = original.lastIndexOf('.');
        String ext = punto >= 0 ? original.substring(punto + 1).toLowerCase() : "";
        if (!EXTENSIONES.contains(ext)) {
            throw new ReglaNegocioException("Solo se permiten archivos PDF, JPG o PNG");
        }
        try {
            Path destinoDir = raiz.resolve(subcarpeta).normalize();
            Files.createDirectories(destinoDir);
            String nombre = UUID.randomUUID() + "." + ext;
            Files.copy(archivo.getInputStream(), destinoDir.resolve(nombre),
                       StandardCopyOption.REPLACE_EXISTING);
            return subcarpeta + "/" + nombre;
        } catch (IOException e) {
            throw new ReglaNegocioException("No se pudo guardar el archivo");
        }
    }

    public String guardarImagen(MultipartFile archivo, String subcarpeta) {
        if (archivo == null || archivo.isEmpty()) {
        throw new ReglaNegocioException("Selecciona una imagen");
    }
    if (archivo.getSize() > 2 * 1024 * 1024) {
        throw new ReglaNegocioException("La imagen no puede superar 2 MB");
    }
    String original = archivo.getOriginalFilename() == null ? "" : archivo.getOriginalFilename();
    int punto = original.lastIndexOf('.');
    String ext = punto >= 0 ? original.substring(punto + 1).toLowerCase() : "";
    if (!Set.of("jpg", "jpeg", "png").contains(ext)) {
        throw new ReglaNegocioException("La foto debe ser JPG o PNG");
    }
    return guardar(archivo, subcarpeta);
    }
}