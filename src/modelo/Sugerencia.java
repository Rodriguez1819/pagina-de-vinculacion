package modelo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class Sugerencia {
    private int idSugerencia;
    private int idUsuario;
    private String nombreEmpresa;
    private String direccion;
    private String telefonos;
    private String correoElectronico;
    private String representante;
    private String tipoEmpresa;
    private String ubicacion;
    private String areaInteres;
    private LocalDateTime fechaRegistro;
    private String aprobada;             // "Aprobada", "Desaprobada", o null
    private List<Integer> carrerasIds;   // IDs de carreras asociadas
    private String sugeridaPor;          // Nuevo campo
    private String carreraSugerida;      // Nuevo campo

    /**
     * Constructor de conveniencia para usar lista de nombres de carreras.
     */
    public Sugerencia(
        int idSugerencia,
        int idUsuario,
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
        String tipoEmpresa,
        String ubicacion,
        List<String> carrerasNombres,
        String sugeridaPor,              // Nuevo parámetro
        String carreraSugerida           // Nuevo parámetro
    ) {
        this(
            idSugerencia,
            idUsuario,
            nombreEmpresa,
            calle + " #" + numero + ", " + colonia + ", C.P. " + cp + ", " + ciudad,
            telefono1 + (telefono2 == null || telefono2.isEmpty() ? "" : "; " + telefono2),
            correoElectronico,
            representante,
            tipoEmpresa,
            ubicacion,
            "",  // areaInteres no usa por ahora
            LocalDateTime.now(),
            carrerasNombres.stream().map(name -> 0).collect(Collectors.toList()),
            sugeridaPor,                 // Nuevo parámetro
            carreraSugerida              // Nuevo parámetro
        );
    }

    /**
     * Constructor completo.
     */
    public Sugerencia(
        int idSugerencia,
        int idUsuario,
        String nombreEmpresa,
        String direccion,
        String telefonos,
        String correoElectronico,
        String representante,
        String tipoEmpresa,
        String ubicacion,
        String areaInteres,
        LocalDateTime fechaRegistro,
        List<Integer> carrerasIds,
        String sugeridaPor,              // Nuevo parámetro
        String carreraSugerida           // Nuevo parámetro
    ) {
        this.idSugerencia     = idSugerencia;
        this.idUsuario        = idUsuario;
        this.nombreEmpresa    = nombreEmpresa;
        this.direccion        = direccion;
        this.telefonos        = telefonos;
        this.correoElectronico= correoElectronico;
        this.representante    = representante;
        this.tipoEmpresa      = tipoEmpresa;
        this.ubicacion        = ubicacion;
        this.areaInteres      = areaInteres;
        this.fechaRegistro    = fechaRegistro;
        this.carrerasIds      = carrerasIds;
        this.aprobada         = null;
        this.sugeridaPor      = sugeridaPor;        // Inicializar nuevo campo
        this.carreraSugerida  = carreraSugerida;    // Inicializar nuevo campo
    }

    // Getters
    public int getIdSugerencia()            { return idSugerencia;     }
    public int getIdUsuario()               { return idUsuario;        }
    public String getNombreEmpresa()        { return nombreEmpresa;    }
    public String getDireccion()            { return direccion;        }
    public String getTelefonos()            { return telefonos;        }
    public String getCorreoElectronico()    { return correoElectronico;}
    public String getRepresentante()        { return representante;    }
    public String getTipoEmpresa()          { return tipoEmpresa;      }
    public String getUbicacion()            { return ubicacion;        }
    public String getAreaInteres()          { return areaInteres;      }
    public LocalDateTime getFechaRegistro() { return fechaRegistro;    }
    public String getAprobada()             { return aprobada;         }
    public List<Integer> getCarrerasIds()   { return carrerasIds;      }
    public String getSugeridaPor()          { return sugeridaPor;      } // Nuevo getter
    public String getCarreraSugerida()      { return carreraSugerida;  } // Nuevo getter

    // Setters
    public void setAprobada(String estado)  { this.aprobada = estado;  }
    public void setSugeridaPor(String sugeridaPor) { this.sugeridaPor = sugeridaPor; } // Nuevo setter
    public void setCarreraSugerida(String carreraSugerida) { this.carreraSugerida = carreraSugerida; } // Nuevo setter
    
    public void setIdSugerencia(int idSugerencia) {
        this.idSugerencia = idSugerencia;
    }
}