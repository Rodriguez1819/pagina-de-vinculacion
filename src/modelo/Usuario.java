package modelo;

import java.time.LocalDateTime;

public class Usuario {
    private int id;
    private String nombre;
    private String apellido;
    private String correo;
    private String passwordHash;
    private String rol;  // 'Alumno', 'Encargada', 'Admin'
    private String estatus;  // 'Activo', 'Inactivo'
    private LocalDateTime fechaCreacion;

    // Constructor completo
    public Usuario(int id, String nombre, String apellido, String correo, 
                  String passwordHash, String rol, String estatus, LocalDateTime fechaCreacion) {
        this.id = id;
        this.nombre = nombre;
        this.apellido = apellido;
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.estatus = estatus;
        this.fechaCreacion = fechaCreacion;
    }

    // Constructor para login
    public Usuario(String correo, String passwordHash, String rol) {
        this.correo = correo;
        this.passwordHash = passwordHash;
        this.rol = rol;
        this.estatus = "Activo";
        this.fechaCreacion = LocalDateTime.now();
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public String getNombreCompleto() {
        return nombre + (apellido != null ? " " + apellido : "");
    }
}