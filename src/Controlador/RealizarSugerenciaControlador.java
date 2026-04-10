package Controlador;

import modelo.Sugerencia;
import modelo.Session;
import modelo.dao.SugerenciaDAO;
import Vistas.MenuPrincipalAlumno;
import Vistas.RealizarSugerenciaFrame;

import javax.swing.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class RealizarSugerenciaControlador {

    private final RealizarSugerenciaFrame view;
    private final SugerenciaDAO dao;
    private final JFrame parentFrame;

    public RealizarSugerenciaControlador(RealizarSugerenciaFrame view, JFrame parentFrame) {
        this.view = view;
        this.dao = new SugerenciaDAO();
        this.parentFrame = parentFrame;
        initController();
    }

    private void initController() {
        // Listeners para botones principales
        view.getBtnEnviar().addActionListener(e -> enviar());
        view.getBtnRegresar().addActionListener(e -> regresar());
        
        // Listeners para botones de navegación
        view.getBtnSiguiente().addActionListener(e -> siguientePestana());
        view.getBtnAnterior().addActionListener(e -> anteriorPestana());
        
        // Agregar listeners de validación para todos los campos
        addValidationListeners();
    }

    public void mostrar() { 
        view.setVisible(true); 
    }

    private void regresar() {
        // Confirmar si hay datos ingresados
        if (hayDatosIngresados()) {
            int option = JOptionPane.showConfirmDialog(
                view,
                "¿Estás seguro de que quieres salir? Se perderán todos los datos ingresados.",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );
            if (option != JOptionPane.YES_OPTION) {
                return;
            }
        }
        
        view.dispose();
        if (parentFrame != null) {
            parentFrame.setVisible(true);
        }
    }

    private void siguientePestana() {
        // Validar datos de la pestaña actual antes de continuar
        int currentTab = getCurrentTabIndex();
        
        if (currentTab == 0 && !validarPrimerasPestana()) {
            mostrarMensajeValidacion("Por favor completa todos los campos de información básica antes de continuar.");
            return;
        }
        
        if (currentTab == 1 && !validarSegundaPestana()) {
            mostrarMensajeValidacion("Por favor completa los campos obligatorios de información de contacto.");
            return;
        }
        
        // Navegar a la siguiente pestaña
        view.setSelectedTab(currentTab + 1);
    }

    private void anteriorPestana() {
        int currentTab = getCurrentTabIndex();
        if (currentTab > 0) {
            view.setSelectedTab(currentTab - 1);
        }
    }

    private int getCurrentTabIndex() {
        // Asumiendo que agregarás este método al RealizarSugerenciaFrame
        return view.getSelectedTabIndex();
    }

    private boolean validarPrimerasPestana() {
        return !view.getTxtNombreEmpresa().getText().trim().isEmpty() &&
               !view.getTxtCalle().getText().trim().isEmpty() &&
               !view.getTxtNumero().getText().trim().isEmpty() &&
               !view.getTxtColonia().getText().trim().isEmpty() &&
               !view.getTxtCP().getText().trim().isEmpty() &&
               !view.getTxtCiudad().getText().trim().isEmpty();
    }

    private boolean validarSegundaPestana() {
        return !view.getTxtTelefono1().getText().trim().isEmpty() &&
               !view.getTxtCorreoElectronico().getText().trim().isEmpty() &&
               !view.getTxtRepresentante().getText().trim().isEmpty();
    }

    private boolean validarTerceraPestana() {
        String carrera = view.getComboCarrerasAplicables().getSelectedItem() != null ? 
                        view.getComboCarrerasAplicables().getSelectedItem().toString() : "";
        
        return view.getComboTipoEmpresa().getSelectedIndex() > 0 &&
               view.getComboAreaInteres().getSelectedIndex() > 0 &&
               view.getComboUbicacion().getSelectedIndex() > 0 &&
               !carrera.equals("Todos") &&
               !carrera.equals("Seleccionar Carrera...") &&
               !view.getTxtRecomendadaPor().getText().trim().isEmpty() &&
               view.getComboCarreraSugerida().getSelectedIndex() > 0;
    }

    private boolean hayDatosIngresados() {
        return !view.getTxtNombreEmpresa().getText().trim().isEmpty() ||
               !view.getTxtCalle().getText().trim().isEmpty() ||
               !view.getTxtNumero().getText().trim().isEmpty() ||
               !view.getTxtColonia().getText().trim().isEmpty() ||
               !view.getTxtCP().getText().trim().isEmpty() ||
               !view.getTxtCiudad().getText().trim().isEmpty() ||
               !view.getTxtTelefono1().getText().trim().isEmpty() ||
               !view.getTxtTelefono2().getText().trim().isEmpty() ||
               !view.getTxtCorreoElectronico().getText().trim().isEmpty() ||
               !view.getTxtRepresentante().getText().trim().isEmpty() ||
               !view.getTxtRecomendadaPor().getText().trim().isEmpty() ||
               view.getComboTipoEmpresa().getSelectedIndex() > 0 ||
               view.getComboAreaInteres().getSelectedIndex() > 0 ||
               view.getComboUbicacion().getSelectedIndex() > 0 ||
               view.getComboCarrerasAplicables().getSelectedIndex() > 0 ||
               view.getComboCarreraSugerida().getSelectedIndex() > 0;
    }

    private void mostrarMensajeValidacion(String mensaje) {
        JOptionPane.showMessageDialog(
            view,
            mensaje,
            "Validación de datos",
            JOptionPane.WARNING_MESSAGE
        );
    }

    private void addValidationListeners() {
        // Listeners para campos de texto de la primera pestaña
        KeyAdapter basicInfoListener = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                view.updateNavigationButtons();
            }
        };
        
        view.getTxtNombreEmpresa().addKeyListener(basicInfoListener);
        view.getTxtCalle().addKeyListener(basicInfoListener);
        view.getTxtNumero().addKeyListener(basicInfoListener);
        view.getTxtColonia().addKeyListener(basicInfoListener);
        view.getTxtCP().addKeyListener(basicInfoListener);
        view.getTxtCiudad().addKeyListener(basicInfoListener);
        
        // Listeners para campos de la segunda pestaña
        KeyAdapter contactListener = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                view.updateNavigationButtons();
            }
        };
        
        view.getTxtTelefono1().addKeyListener(contactListener);
        view.getTxtTelefono2().addKeyListener(contactListener);
        view.getTxtCorreoElectronico().addKeyListener(contactListener);
        view.getTxtRepresentante().addKeyListener(contactListener);
        
        // Listeners para campos de la tercera pestaña
        KeyAdapter classificationListener = new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                view.updateNavigationButtons();
            }
        };
        
        view.getTxtRecomendadaPor().addKeyListener(classificationListener);
        
        // Listeners para comboboxes
        view.getComboTipoEmpresa().addActionListener(e -> view.updateNavigationButtons());
        view.getComboAreaInteres().addActionListener(e -> view.updateNavigationButtons());
        view.getComboUbicacion().addActionListener(e -> view.updateNavigationButtons());
        view.getComboCarrerasAplicables().addActionListener(e -> view.updateNavigationButtons());
        view.getComboCarreraSugerida().addActionListener(e -> view.updateNavigationButtons());
    }

    private void enviar() {
        // Validar todos los datos antes de enviar
        if (!validarTodosLosDatos()) {
            return;
        }

        String nombre   = view.getTxtNombreEmpresa().getText().trim();
        String calle    = view.getTxtCalle().getText().trim();
        String numero   = view.getTxtNumero().getText().trim();
        String colonia  = view.getTxtColonia().getText().trim();
        String cp       = view.getTxtCP().getText().trim();
        String ciudad   = view.getTxtCiudad().getText().trim();
        String tel1     = view.getTxtTelefono1().getText().trim();
        String tel2     = view.getTxtTelefono2().getText().trim();
        String correo   = view.getTxtCorreoElectronico().getText().trim();
        String repr     = view.getTxtRepresentante().getText().trim();
        
        // Nuevos campos
        String sugeridaPor = view.getTxtRecomendadaPor().getText().trim();
        String carreraSugerida = view.getComboCarreraSugerida().getSelectedItem() != null ? 
                                view.getComboCarreraSugerida().getSelectedItem().toString() : "";

        String tipo     = view.getComboTipoEmpresa().getSelectedItem() != null ? view.getComboTipoEmpresa().getSelectedItem().toString() : "";
        String area     = view.getComboAreaInteres().getSelectedItem() != null ? view.getComboAreaInteres().getSelectedItem().toString() : "";
        String ubic     = view.getComboUbicacion().getSelectedItem() != null ? view.getComboUbicacion().getSelectedItem().toString() : "";
        String carrera  = view.getComboCarrerasAplicables().getSelectedItem() != null ? view.getComboCarrerasAplicables().getSelectedItem().toString() : "";

        String direccion = calle + " " + numero + ", " + colonia + ", " + ciudad + ", C.P. " + cp;
        String telefonos = tel1 + (tel2.isEmpty() ? "" : " / " + tel2);

        // Convertimos la carrera elegida a su ID real
        int carreraId = dao.obtenerIdCarreraPorNombre(carrera);
        if (carreraId <= 0) {
            JOptionPane.showMessageDialog(view,
                "No se encontró la carrera seleccionada en el catálogo.",
                "Carrera inválida",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<Integer> carrerasIds = new ArrayList<>();
        carrerasIds.add(carreraId);

        // Tomamos el usuario_id de la sesión (id=1 para alumnos)
        int usuarioId = Session.getUsuarioIdActual();

        Sugerencia sug = new Sugerencia(
            0,
            usuarioId,
            nombre,
            direccion,
            telefonos,
            correo,
            repr,
            tipo,
            ubic,
            area,
            LocalDateTime.now(),
            carrerasIds,
            sugeridaPor,      // Nuevo campo
            carreraSugerida   // Nuevo campo
        );

        try {
            dao.insertar(sug);
            
            // Mostrar mensaje de éxito más detallado
            String mensaje = String.format(
                "¡Sugerencia enviada con éxito!\n\n" +
                "📋 Detalles de la sugerencia:\n" +
                "• Empresa: %s\n" +
                "• Ubicación: %s\n" +
                "• Carrera aplicable: %s\n" +
                "• Sugerida por: %s\n\n" +
                "Gracias por tu contribución. La sugerencia será revisada por el equipo administrativo.",
                nombre, ciudad, carrera, sugeridaPor
            );
            
            JOptionPane.showMessageDialog(view,
                mensaje,
                "✅ Operación Exitosa",
                JOptionPane.INFORMATION_MESSAGE);
            
            // Limpiar campos después del envío exitoso
            limpiarCampos();
            
            // Regresar a la primera pestaña
            view.setSelectedTab(0);
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view,
                "❌ Error al enviar la sugerencia:\n" + ex.getMessage() +
                "\n\nPor favor, verifica tu conexión e inténtalo nuevamente.",
                "Error de envío",
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    private boolean validarTodosLosDatos() {
        // Validar primera pestaña
        if (!validarPrimerasPestana()) {
            view.setSelectedTab(0);
            mostrarMensajeValidacion("Por favor completa todos los campos de información básica.");
            return false;
        }
        
        // Validar segunda pestaña
        if (!validarSegundaPestana()) {
            view.setSelectedTab(1);
            mostrarMensajeValidacion("Por favor completa todos los campos obligatorios de información de contacto.");
            return false;
        }
        
        // Validar tercera pestaña
        if (!validarTerceraPestana()) {
            view.setSelectedTab(2);
            mostrarMensajeValidacion("Por favor completa todos los campos de clasificación empresarial.");
            return false;
        }
        
        // Validar formato de email
        String email = view.getTxtCorreoElectronico().getText().trim();
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            view.setSelectedTab(1);
            mostrarMensajeValidacion("Por favor ingresa un correo electrónico válido.");
            return false;
        }
        
        // Validar formato de código postal
        String cp = view.getTxtCP().getText().trim();
        if (!cp.matches("\\d{5}")) {
            view.setSelectedTab(0);
            mostrarMensajeValidacion("El código postal debe tener exactamente 5 dígitos.");
            return false;
        }
        
        return true;
    }
    
    private void limpiarCampos() {
        view.getTxtNombreEmpresa().setText("");
        view.getTxtCalle().setText("");
        view.getTxtNumero().setText("");
        view.getTxtColonia().setText("");
        view.getTxtCP().setText("");
        view.getTxtCiudad().setText("");
        view.getTxtTelefono1().setText("");
        view.getTxtTelefono2().setText("");
        view.getTxtCorreoElectronico().setText("");
        view.getTxtRepresentante().setText("");
        view.getTxtRecomendadaPor().setText("");        // Limpiar nuevo campo
        view.getComboTipoEmpresa().setSelectedIndex(0);
        view.getComboAreaInteres().setSelectedIndex(0);
        view.getComboUbicacion().setSelectedIndex(0);
        view.getComboCarrerasAplicables().setSelectedIndex(0);
        view.getComboCarreraSugerida().setSelectedIndex(0); // Limpiar nuevo combo
        
        // Actualizar estado de botones después de limpiar
        view.updateNavigationButtons();
    }

    // Métodos públicos para que la vista pueda acceder a las validaciones
    public boolean isFirstTabValid() {
        return validarPrimerasPestana();
    }
    
    public boolean isSecondTabValid() {
        return validarSegundaPestana();
    }
    
    public boolean isThirdTabValid() {
        return validarTerceraPestana();
    }
}