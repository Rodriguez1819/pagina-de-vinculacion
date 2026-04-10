package modelo;

import java.util.List;

public class Empresa {
    private int id;
    private String nombreEmpresa;
    private String calle;
    private String numero;
    private String colonia;
    private String cp;
    private String ciudad;
    private String telefono1;
    private String telefono2;
    private String correoElectronico;
    private String representante;
    private String estatus;
    private String tipoEmpresa;
    private String areaInteres;
    private String ubicacion;
    private List<String> carrerasAplicables;

    public Empresa() {
        // Constructor por defecto
    }

    public Empresa(int id,
                   String nombreEmpresa,
                   String calle,
                   String numero,
                   String colonia,
                   String cp,
                   String ciudad,
                   String telefono1,
                   String telefono2,
                   String correoElectronico,
                   String representante,
                   String estatus,
                   String tipoEmpresa,
                   String areaInteres,
                   String ubicacion) {

        this.id = id;
        this.nombreEmpresa = nombreEmpresa;
        this.calle = calle;
        this.numero = numero;
        this.colonia = colonia;
        this.cp = cp;
        this.ciudad = ciudad;
        this.telefono1 = telefono1;
        this.telefono2 = telefono2;
        this.correoElectronico = correoElectronico;
        this.representante = representante;
        this.estatus = estatus;
        this.tipoEmpresa = tipoEmpresa;
        this.areaInteres = areaInteres;
        this.ubicacion = ubicacion;
    }

    // Getters
    public int getId() { return id; }
    public String getNombreEmpresa() { return nombreEmpresa; }
    public String getCalle() { return calle; }
    public String getNumero() { return numero; }
    public String getColonia() { return colonia; }
    public String getCp() { return cp; }
    public String getCiudad() { return ciudad; }
    public String getTelefono1() { return telefono1; }
    public String getTelefono2() { return telefono2; }
    public String getCorreoElectronico() { return correoElectronico; }
    public String getRepresentante() { return representante; }
    public String getEstatus() { return estatus; }
    public String getTipoEmpresa() { return tipoEmpresa; }
    public String getAreaInteres() { return areaInteres; }
    public String getUbicacion() { return ubicacion; }
    public List<String> getCarrerasAplicables() { return carrerasAplicables; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setNombreEmpresa(String nombreEmpresa) { this.nombreEmpresa = nombreEmpresa; }
    public void setCalle(String calle) { this.calle = calle; }
    public void setNumero(String numero) { this.numero = numero; }
    public void setColonia(String colonia) { this.colonia = colonia; }
    public void setCp(String cp) { this.cp = cp; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }
    public void setTelefono1(String telefono1) { this.telefono1 = telefono1; }
    public void setTelefono2(String telefono2) { this.telefono2 = telefono2; }
    public void setCorreoElectronico(String correoElectronico) { this.correoElectronico = correoElectronico; }
    public void setRepresentante(String representante) { this.representante = representante; }
    public void setEstatus(String estatus) { this.estatus = estatus; }
    public void setTipoEmpresa(String tipoEmpresa) { this.tipoEmpresa = tipoEmpresa; }
    public void setAreaInteres(String areaInteres) { this.areaInteres = areaInteres; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public void setCarrerasAplicables(List<String> carrerasAplicables) {
        this.carrerasAplicables = carrerasAplicables;
    }

    public String getTelefonos() {
        if (telefono2 == null || telefono2.isBlank()) return telefono1;
        return telefono1 + " / " + telefono2;
    }
}
