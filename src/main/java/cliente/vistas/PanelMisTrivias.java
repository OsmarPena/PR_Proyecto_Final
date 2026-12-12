package cliente.vistas;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

// Muestra las trivias creadas por el usuario; permite borrarlas o crear una partida con ellas.
public class PanelMisTrivias extends JPanel {
    private final VentanaPrincipal ventana;

    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Título", "Tema", "Creada"}, 0) {

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    private final JTable tabla = new JTable(modelo);

    // El ID de cada trivia corresponde a la fila con el mismo índice.
    private final List<Integer> ids = new ArrayList<>();

    private final JLabel lblMensaje = new JLabel(" ");

    public PanelMisTrivias(VentanaPrincipal ventana) {
        super(new BorderLayout(5, 5));
        this.ventana = ventana;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setReorderingAllowed(false);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createTitledBorder("Mis trivias"));

        JButton btnCrearPartida = new JButton("Crear partida con la seleccionada");
        JButton btnBorrar = new JButton("Borrar seleccionada");
        JButton btnVolver = new JButton("Volver al menú");
        JPanel inferior = new JPanel(new GridLayout(0, 1, 5, 5));
        inferior.add(lblMensaje);
        inferior.add(btnCrearPartida);
        inferior.add(btnBorrar);
        inferior.add(btnVolver);
        add(scroll, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);

        btnCrearPartida.addActionListener(e -> crearPartida());
        btnBorrar.addActionListener(e -> borrarSeleccionada());
        btnVolver.addActionListener(e -> ventana.mostrar(VentanaPrincipal.MENU));
    }

    // Solicita al servidor la lista; VentanaPrincipal lo llama al mostrar esta pantalla.
    public void cargar() {
        lblMensaje.setText("Cargando...");
        ventana.enviar("{\"accion\":\"LISTAR_TRIVIAS\"}");
    }

    // Manda CREAR_PARTIDA con el id de la fila elegida; la respuesta llega a recibir()
    private void crearPartida() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            lblMensaje.setText("Selecciona una trivia");
            return;
        }

        JsonObject peticion = new JsonObject();
        peticion.addProperty("accion", "CREAR_PARTIDA");
        peticion.addProperty("idTrivia", ids.get(fila));
        lblMensaje.setText("Creando partida...");
        ventana.enviar(peticion.toString());
    }

    // Pide confirmación y manda BORRAR_TRIVIA con el id de la fila elegida
    private void borrarSeleccionada() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            lblMensaje.setText("Selecciona una trivia");
            return;
        }

        String titulo = (String) modelo.getValueAt(fila, 0);
        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Borrar la trivia \"" + titulo + "\"? No se puede deshacer.",
                "Confirmar borrado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        JsonObject peticion = new JsonObject();
        peticion.addProperty("accion", "BORRAR_TRIVIA");
        peticion.addProperty("idTrivia", ids.get(fila));
        lblMensaje.setText("Borrando...");
        ventana.enviar(peticion.toString());
    }

    /*  Único punto de entrada; llegan estos tipos de respuesta:
        - error (de la lista, del borrado o de crear la partida): se muestra y la tabla se queda igual
          con "trivias": es la lista
        - Con "codigoPartida": Se creó la partida, se pasa al lobby como anfitrión
        - OK sin nada más: se borró, así que se vuelve a pedir la lista    */
    public void recibir(JsonObject respuesta) {
        if (!PanelLogin.esOk(respuesta)) {
            String codigo = respuesta.has("codigo") ? respuesta.get("codigo").getAsString() : "ERROR_INTERNO";
            lblMensaje.setText(traducirError(codigo));
        } else if (respuesta.has("trivias")) {
            mostrarLista(respuesta.getAsJsonArray("trivias"));
        } else if (respuesta.has("codigoPartida")) {
            ventana.entrarLobby(respuesta.get("codigoPartida").getAsString(),
                    respuesta.get("grupo").getAsString(), true);
        } else {
            cargar();
        }
    }

    private void mostrarLista(JsonArray trivias) {
        modelo.setRowCount(0);
        ids.clear();

        for (JsonElement elemento : trivias) {
            JsonObject trivia = elemento.getAsJsonObject();
            ids.add(trivia.get("idTrivia").getAsInt());
            modelo.addRow(new Object[]{
                    trivia.get("titulo").getAsString(),
                    trivia.get("tema").getAsString(),
                    trivia.get("fecha").getAsString()
            });
        }

        lblMensaje.setText(trivias.isEmpty() ? "Aún no has creado trivias" : " ");
    }

    // Los errores propios de esta pantalla; el resto los traduce PanelLogin
    private static String traducirError(String codigo) {
        return switch (codigo) {
            case "TRIVIA_EN_USO" -> "No se puede borrar: la trivia ya tiene partidas";
            case "TRIVIA_NO_ENCONTRADA" -> "La trivia ya no existe";
            default -> PanelLogin.traducirError(codigo);
        };
    }
}
