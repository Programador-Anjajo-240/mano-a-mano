# DER - Mano a Mano

```mermaid
erDiagram
    ROLES ||--o{ USUARIOS : tiene
    USUARIOS ||--o| PERFILES_TECNICO : "es"
    USUARIOS ||--o{ CONTACTOS_EMERGENCIA : registra
    USUARIOS ||--o{ TOKENS_CONFIRMACION : genera
    USUARIOS ||--o{ NOTIFICACIONES : recibe
    PERFILES_TECNICO ||--o{ CATEGORIAS_TECNICO : ofrece
    CATEGORIAS_SERVICIO ||--o{ CATEGORIAS_TECNICO : agrupa
    PERFILES_TECNICO ||--o{ DISPONIBILIDAD_TECNICO : define
    USUARIOS ||--o{ SERVICIOS_SOLICITADOS : "solicita (cliente)"
    PERFILES_TECNICO ||--o{ SERVICIOS_SOLICITADOS : "atiende"
    CATEGORIAS_SERVICIO ||--o{ SERVICIOS_SOLICITADOS : clasifica
    SERVICIOS_SOLICITADOS ||--o{ EVIDENCIAS : adjunta
    SERVICIOS_SOLICITADOS ||--o| COTIZACIONES : tiene
    SERVICIOS_SOLICITADOS ||--o| TRANSACCIONES_PAGOS : genera
    SERVICIOS_SOLICITADOS ||--o{ MENSAJES_CHAT : contiene
    SERVICIOS_SOLICITADOS ||--o| CALIFICACIONES : recibe
    SERVICIOS_SOLICITADOS ||--o{ TICKETS_SOPORTE : reporta

    ROLES { bigint id PK
            string nombre UK }
    USUARIOS { bigint id PK
               string nombre
               string correo UK
               string contrasena
               string telefono
               string foto_url
               boolean activo
               int intentos_fallidos
               datetime bloqueado_hasta
               datetime creado_en
               bigint rol_id FK }
    PERFILES_TECNICO { bigint id PK
                       bigint usuario_id FK
                       string estado
                       int anios_experiencia
                       string descripcion
                       double latitud
                       double longitud
                       double promedio_calificacion
                       string documentos_url
                       string motivo_rechazo }
    CATEGORIAS_SERVICIO { bigint id PK
                          string nombre UK }
    CATEGORIAS_TECNICO { bigint id PK
                         bigint perfil_id FK
                         bigint categoria_id FK }
    CONTACTOS_EMERGENCIA { bigint id PK
                           bigint usuario_id FK
                           string nombre
                           string telefono }
    TOKENS_CONFIRMACION { bigint id PK
                          string token UK
                          bigint usuario_id FK
                          datetime expira_en }
    NOTIFICACIONES { bigint id PK
                     bigint usuario_id FK
                     string tipo
                     string mensaje
                     boolean leida
                     datetime creada_en }
    DISPONIBILIDAD_TECNICO { bigint id PK
                             bigint perfil_id FK
                             string dia_semana
                             time hora_inicio
                             time hora_fin }
    SERVICIOS_SOLICITADOS { bigint id_servicio PK
                            bigint cliente_id FK
                            bigint perfil_id FK
                            bigint categoria_id FK
                            string descripcion
                            string estado
                            datetime fecha_programada
                            datetime creado_en }
    EVIDENCIAS { bigint id PK
                 bigint id_servicio FK
                 string archivo_url }
    COTIZACIONES { bigint id PK
                   bigint id_servicio FK
                   decimal mano_obra
                   decimal materiales
                   decimal comision
                   decimal total }
    TRANSACCIONES_PAGOS { bigint id PK
                          bigint id_servicio FK
                          decimal monto
                          decimal comision
                          string estado
                          string referencia
                          datetime fecha }
    MENSAJES_CHAT { bigint id PK
                    bigint id_servicio FK
                    bigint emisor_id FK
                    string contenido
                    datetime enviado_en }
    CALIFICACIONES { bigint id PK
                     bigint id_servicio FK
                     int estrellas
                     string resena }
    TICKETS_SOPORTE { bigint id PK
                      bigint id_servicio FK
                      bigint creado_por FK
                      string motivo
                      string estado
                      datetime creado_en }
```

# MER - Mano a Mano

```mermaid
flowchart LR
    Usuario((Usuario)) -- tiene --> Rol[Rol]
    Usuario -- es --> Tecnico[Perfil técnico]
    Tecnico -- ofrece --> Categoria[Categoría de servicio]
    Tecnico -- define --> Disponibilidad[Disponibilidad]
    Usuario -- solicita --> Servicio{{Servicio solicitado}}
    Tecnico -- atiende --> Servicio
    Servicio -- incluye --> Cotizacion[Cotización]
    Servicio -- adjunta --> Evidencia[Evidencia]
    Servicio -- genera --> Pago[Transacción de pago]
    Servicio -- contiene --> Chat[Mensajes de chat]
    Servicio -- recibe --> Calificacion[Calificación]
    Servicio -- reporta --> Ticket[Ticket de soporte]
    Usuario -- recibe --> Notificacion[Notificación]
    Usuario -- registra --> Contacto[Contacto de emergencia]
```

# Diagrama de despliegue - Mano a Mano

```mermaid
flowchart LR
    subgraph Cliente["Dispositivo del usuario"]
        Nav["Navegador web<br/>(responsive: móvil / PC)"]
    end

    subgraph Servidor["Servidor de aplicación (JVM 21)"]
        direction TB
        App["Spring Boot (JAR)<br/>Tomcat embebido :8080"]
        Web["Spring MVC + Thymeleaf"]
        Sec["Spring Security (BCrypt)"]
        WS["WebSocket / STOMP (chat)"]
        JPA["Spring Data JPA / JDBC<br/>(Hibernate)"]
        Arch[("Carpeta uploads/<br/>documentos y fotos")]
        App --- Web
        App --- Sec
        App --- WS
        App --- JPA
        App --- Arch
    end

    subgraph Datos["Servidor de base de datos"]
        DB[("MySQL<br/>mano_a_mano")]
    end

    subgraph Externos["Servicios externos"]
        SMTP["Gmail SMTP<br/>(correos)"]
        Pasarela["Pasarela de pagos<br/>(sandbox)"]
        SMS["Proveedor SMS<br/>(sandbox)"]
    end

    Nav -- "HTTPS / WSS" --> App
    JPA -- "JDBC :3306" --> DB
    App -- "SMTP 587 (STARTTLS)" --> SMTP
    App -- "API REST" --> Pasarela
    App -- "API REST" --> SMS
```