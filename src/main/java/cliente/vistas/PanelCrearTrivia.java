package cliente.vistas;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/*  Formulario para crear una trivia. Impide escribir más de lo permitido. */
public class PanelCrearTrivia extends JPanel {
    private static final int MAX_TITULO = 100;
    private static final int MAX_TEMA = 50;
    private static final int MAX_DESCRIPCION = 500;
    private static final int MAX_PREGUNTAS = 10;
    private static final int MAX_PREGUNTA = 300;
    private static final int MAX_OPCION = 255;
    private static final int NUM_OPCIONES = 4;

    private final VentanaPrincipal ventana;

    private final JTextField txtTitulo = new JTextField();
    private final JTextField txtTema = new JTextField();
    private final JTextArea txtDescripcion = new JTextArea(2, 20);

    private final JPanel contenedorPreguntas = new JPanel();
    private final List<TarjetaPregunta> tarjetas = new ArrayList<>();

    private final JButton btnAgregar = new JButton("+ Añadir otra pregunta");
    private final JButton btnGuardar = new JButton("Guardar trivia");
    private final JLabel lblMensaje = new JLabel(" ");

    public PanelCrearTrivia(VentanaPrincipal ventana) {
        super(new BorderLayout(5, 5));
        this.ventana = ventana;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        contenedorPreguntas.setLayout(new BoxLayout(contenedorPreguntas, BoxLayout.Y_AXIS));
        agregarTarjeta(); // Un formulario empieza con su primera pregunta

        // El envoltorio evita que las tarjetas se estiren a lo alto cuando hay pocas
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.add(contenedorPreguntas, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(envoltorio);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel centro = new JPanel(new BorderLayout(5, 5));
        centro.add(crearPanelDatos(), BorderLayout.NORTH);
        centro.add(scroll, BorderLayout.CENTER);
        centro.add(btnAgregar, BorderLayout.SOUTH);

        JButton btnVolver = new JButton("Volver al menú");
        JPanel botones = new JPanel(new GridLayout(1, 2, 5, 5));
        botones.add(btnGuardar);
        botones.add(btnVolver);

        JPanel inferior = new JPanel(new GridLayout(0, 1, 5, 5));
        inferior.add(lblMensaje);
        inferior.add(botones);

        add(centro, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregarTarjeta().mostrar());
        btnGuardar.addActionListener(e -> guardar());
        btnVolver.addActionListener(e -> {
            lblMensaje.setText(" ");
            ventana.mostrar(VentanaPrincipal.MENU);
        });
    }

    private JPanel crearPanelDatos() {
        limitar(txtTitulo, MAX_TITULO);
        limitar(txtTema, MAX_TEMA);
        limitar(txtDescripcion, MAX_DESCRIPCION);
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Datos de la trivia"));
        panel.add(new JLabel("Título"));
        panel.add(txtTitulo);
        panel.add(new JLabel("Tema"));
        panel.add(txtTema);
        panel.add(new JLabel("Descripción (opcional)"));
        panel.add(new JScrollPane(txtDescripcion));
        return panel;
    }

    private TarjetaPregunta agregarTarjeta() {
        TarjetaPregunta tarjeta = new TarjetaPregunta(this::eliminarTarjeta);
        tarjetas.add(tarjeta);
        contenedorPreguntas.add(tarjeta);
        actualizarTarjetas();
        return tarjeta;
    }

    private void eliminarTarjeta(TarjetaPregunta tarjeta) {
        tarjetas.remove(tarjeta);
        contenedorPreguntas.remove(tarjeta);
        actualizarTarjetas();
    }

    // Renumera las tarjetas y ajusta los botones que dependen de cuántas hay
    private void actualizarTarjetas() {
        for (int i = 0; i < tarjetas.size(); i++) {
            tarjetas.get(i).setNumero(i + 1);
            tarjetas.get(i).setEliminable(tarjetas.size() > 1); // Siempre queda al menos una
        }
        btnAgregar.setEnabled(tarjetas.size() < MAX_PREGUNTAS);
        contenedorPreguntas.revalidate();
        contenedorPreguntas.repaint();
    }

    private void guardar() {
        String titulo = txtTitulo.getText().trim();
        String tema = txtTema.getText().trim();
        if (titulo.isEmpty() || tema.isEmpty()) {
            lblMensaje.setText("El título y el tema son obligatorios");
            return;
        }

        JsonArray preguntas = new JsonArray();
        for (int i = 0; i < tarjetas.size(); i++) {
            TarjetaPregunta tarjeta = tarjetas.get(i);

            String problema = tarjeta.validar();
            if (problema != null) {
                lblMensaje.setText("Pregunta " + (i + 1) + ": " + problema);
                tarjeta.mostrar(); // Lleva al usuario a la pregunta que falta completar
                return;
            }
            preguntas.add(tarjeta.aJson());
        }

        JsonObject peticion = new JsonObject();
        peticion.addProperty("accion", "CREAR_TRIVIA");
        peticion.addProperty("titulo", titulo);
        peticion.addProperty("tema", tema);
        peticion.addProperty("descripcion", txtDescripcion.getText().trim());
        peticion.add("preguntas", preguntas);

        btnGuardar.setEnabled(false); // Evita guardarla dos veces mientras responde el servidor
        lblMensaje.setText("Guardando...");
        ventana.enviar(peticion.toString());
    }

    // Respuesta del servidor al CREAR_TRIVIA
    public void recibir(JsonObject respuesta) {
        if (PanelLogin.esOk(respuesta)) {
            limpiarFormulario();
            JOptionPane.showMessageDialog(this, "Trivia creada correctamente");
            ventana.mostrar(VentanaPrincipal.MENU);
        } else {
            btnGuardar.setEnabled(true); // Conserva lo escrito para poder corregirlo
            lblMensaje.setText(PanelLogin.traducirError(respuesta.get("codigo").getAsString()));
        }
    }

    private void limpiarFormulario() {
        txtTitulo.setText("");
        txtTema.setText("");
        txtDescripcion.setText("");
        tarjetas.clear();
        contenedorPreguntas.removeAll();
        agregarTarjeta();
        btnGuardar.setEnabled(true);
        lblMensaje.setText(" ");
    }

    // Impide escribir (o pegar) más caracteres de los permitidos
    private static void limitar(JTextComponent campo, int maximo) {
        ((AbstractDocument) campo.getDocument()).setDocumentFilter(new LimiteTexto(maximo));
    }

    // Una pregunta del formulario con sus opciones, tiempo y puntos
    private static class TarjetaPregunta extends JPanel {
        private final JTextField txtPregunta = new JTextField();
        private final JTextField[] txtOpciones = new JTextField[NUM_OPCIONES];
        private final JRadioButton[] rbCorrecta = new JRadioButton[NUM_OPCIONES];
        private final JSpinner spTiempo = new JSpinner(new SpinnerNumberModel(20, 5, 120, 5));
        private final JSpinner spPuntos = new JSpinner(new SpinnerNumberModel(100, 1, 1000, 50));
        private final JButton btnEliminar = new JButton("Eliminar");

        TarjetaPregunta(Consumer<TarjetaPregunta> alEliminar) {
            super(new BorderLayout(5, 5));
            limitar(txtPregunta, MAX_PREGUNTA);
            ButtonGroup grupo = new ButtonGroup(); // Solo una opción puede ser la correcta

            JPanel campos = new JPanel(new GridLayout(0, 2, 5, 5));
            campos.add(new JLabel("Pregunta"));
            campos.add(txtPregunta);
            for (int i = 0; i < NUM_OPCIONES; i++) {
                txtOpciones[i] = new JTextField();
                limitar(txtOpciones[i], MAX_OPCION);
                rbCorrecta[i] = new JRadioButton("Opción " + (i + 1));
                grupo.add(rbCorrecta[i]);
                campos.add(rbCorrecta[i]);
                campos.add(txtOpciones[i]);
            }
            rbCorrecta[0].setSelected(true);

            JPanel ajustes = new JPanel(new GridLayout(1, 0, 5, 5));
            ajustes.add(new JLabel("Tiempo (s)"));
            ajustes.add(spTiempo);
            ajustes.add(new JLabel("Puntos"));
            ajustes.add(spPuntos);
            ajustes.add(btnEliminar);

            add(campos, BorderLayout.CENTER);
            add(ajustes, BorderLayout.SOUTH);
            btnEliminar.addActionListener(e -> alEliminar.accept(this));
        }

        void setNumero(int numero) {
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(0, 0, 8, 0), // Separación entre tarjetas
                    BorderFactory.createTitledBorder("Pregunta " + numero + " (marca la opción correcta)")));
        }

        void setEliminable(boolean eliminable) {
            btnEliminar.setEnabled(eliminable);
        }

        // Lleva la vista hasta esta tarjeta y deja el cursor en su pregunta
        void mostrar() {
            SwingUtilities.invokeLater(() -> {
                scrollRectToVisible(new Rectangle(0, 0, getWidth(), getHeight()));
                txtPregunta.requestFocusInWindow();
            });
        }

        // null si la pregunta está completa; si no, el motivo
        String validar() {
            if (txtPregunta.getText().trim().isEmpty()) {
                return "escribe la pregunta";
            }

            int conTexto = 0;
            for (int i = 0; i < NUM_OPCIONES; i++) {
                boolean vacia = txtOpciones[i].getText().trim().isEmpty();
                if (vacia && rbCorrecta[i].isSelected()) {
                    return "la opción marcada como correcta está vacía";
                }
                if (!vacia) {
                    conTexto++;
                }
            }
            return conTexto < 2 ? "escribe al menos 2 opciones" : null;
        }

        // Solo se llama con una pregunta ya validada; las opciones vacías no se envían
        JsonObject aJson() {
            JsonArray opciones = new JsonArray();
            for (int i = 0; i < NUM_OPCIONES; i++) {
                String texto = txtOpciones[i].getText().trim();
                if (!texto.isEmpty()) {
                    JsonObject opcion = new JsonObject();
                    opcion.addProperty("opcion", texto);
                    opcion.addProperty("esCorrecta", rbCorrecta[i].isSelected());
                    opciones.add(opcion);
                }
            }

            JsonObject pregunta = new JsonObject();
            pregunta.addProperty("pregunta", txtPregunta.getText().trim());
            pregunta.addProperty("tiempoLimite", (Integer) spTiempo.getValue());
            pregunta.addProperty("puntos", (Integer) spPuntos.getValue());
            pregunta.add("opciones", opciones);
            return pregunta;
        }
    }

    private static class LimiteTexto extends DocumentFilter {
        private final int maximo;

        LimiteTexto(int maximo) {
            this.maximo = maximo;
        }

        @Override
        public void insertString(FilterBypass fb, int posicion, String texto, AttributeSet atributos)
                throws BadLocationException {
            replace(fb, posicion, 0, texto, atributos);
        }

        @Override
        public void replace(FilterBypass fb, int posicion, int longitud, String texto, AttributeSet atributos)
                throws BadLocationException {
            String nuevo = (texto == null) ? "" : texto;
            int disponible = maximo - (fb.getDocument().getLength() - longitud);

            if (nuevo.length() > disponible) {
                nuevo = nuevo.substring(0, Math.max(disponible, 0));
            }
            super.replace(fb, posicion, longitud, nuevo, atributos);
        }
    }
}
