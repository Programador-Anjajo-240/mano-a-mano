# Wireframes - Módulo Usuarios

## 1. Registro de cliente (/registro)
```
+------------------------------------+
|        Mano a Mano                 |
|     Crear cuenta de cliente        |
|------------------------------------|
| Nombre        [__________________] |
| Correo        [__________________] |
| Teléfono      [__________________] |
| Contraseña    [__________________] |
| Confirmar     [__________________] |
| [ ] Acepto términos y política     |
|                                    |
|        [   Registrarme   ]         |
|  ¿Eres técnico? Regístrate aquí    |
+------------------------------------+
```

## 2. Registro de técnico (/registro-tecnico)
```
+------------------------------------+
|     Registro de técnico            |
|------------------------------------|
| Nombre / Correo / Teléfono         |
| Contraseña / Confirmar             |
| Años de experiencia  [____]        |
| Descripción   [__________________] |
| Especialidades:                    |
|   [ ] Electricidad  [ ] Plomería   |
|   [ ] Cerrajería    [ ] Pintura    |
| Documento identidad  [Subir archivo]|
| Antecedentes         [Subir archivo]|
| [ ] Acepto términos                |
|      [  Enviar solicitud  ]        |
+------------------------------------+
```

## 3. Login (/login)
```
+------------------------------------+
|         Iniciar sesión             |
|------------------------------------|
| Correo      [__________________]   |
| Contraseña  [__________________]   |
|                                    |
|          [     Entrar     ]        |
| ¿Olvidaste tu contraseña?          |
| Crear cuenta                       |
+------------------------------------+
```

## 4. Recuperar contraseña (/recuperar y /restablecer)
```
+------------------------------------+
|     Recuperar contraseña           |
| Correo  [__________________]       |
|        [  Enviar enlace  ]         |
|------------------------------------|
|  (enlace por correo, vale 1 hora)  |
| Contraseña nueva [______________]  |
| Confirmar        [______________]  |
|     [ Cambiar contraseña ]         |
+------------------------------------+
```

## 5. Mi perfil (/perfil)
```
+------------------------------------+
|            Mi perfil               |
|              (  foto  )            |
| Nombre    [__________________]     |
| Correo    [__________________]     |
| Teléfono  [__________________]     |
| Foto      [Subir JPG/PNG máx 2MB]  |
|        [  Guardar cambios  ]       |
+------------------------------------+
```

## 6. Panel admin: técnicos pendientes (/admin/tecnicos)
```
+--------------------------------------------------+
|     Técnicos pendientes de validación            |
|--------------------------------------------------|
| Nombre      | Correo        | Experiencia |       |
| Luis C.     | luis@mail.com | 1 año       |[Revisar]|
| Ana P.      | ana@mail.com  | 3 años      |[Revisar]|
+--------------------------------------------------+
```

## 7. Panel admin: detalle del técnico (/admin/tecnicos/{id})
```
+------------------------------------+
|        Revisar técnico             |
| Datos, especialidades, estado      |
| Documentos: [Identidad] [Antecedentes]
|------------------------------------|
| [ ] Revisé antecedentes y documento|
|        [ Aprobar técnico ]         |
|------------------------------------|
| Motivo del rechazo                 |
| [______________________________]   |
|        [ Rechazar técnico ]        |
+------------------------------------+
```