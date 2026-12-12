package servidor.controladores;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import servidor.modelos.Opcion;
import servidor.modelos.Pregunta;
import servidor.modelos.Trivia;
import servidor.protocolos.tls.Sesion;
import servidor.servicios.TriviaService;
import servidor.servicios.TriviaService.PreguntaConOpciones;

import java.lang.reflect.Type;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static servidor.protocolos.tls.Respuestas.error;
import static servidor.protocolos.tls.Respuestas.texto;

// Acciones sobre las trivias del usuario con sesión iniciada
public class TriviaControlador {
    private static final Gson GSON = new Gson();
    private static final Type TIPO_OPCIONES = new TypeToken<List<Opcion>>() { }.getType();

    private final Sesion sesion;
    private final TriviaService triviaService = new TriviaService();

    public TriviaControlador(Sesion sesion) {
        this.sesion = sesion;
    }

    // Crea una trivia completa para el usuario con sesión iniciada
    public String crear(JsonObject peticion) {
        if (!sesion.iniciada()) {
            return error("NO_AUTENTICADO");
        }

        Trivia trivia;
        List<PreguntaConOpciones> preguntas;
        try {
            trivia = leerTrivia(peticion);
            preguntas = leerPreguntas(peticion);
        } catch (JsonParseException e) { // Para campos con el tipo equivocado
            return error("FORMATO_INVALIDO");
        }

        try {
            // El dueño es siempre el usuario de la sesión
            int idTrivia = triviaService.crearTriviaCompleta(sesion.getUsuario().getIdUsuario(), trivia, preguntas);

            JsonObject respuesta = new JsonObject();
            respuesta.addProperty("estado", "OK");
            respuesta.addProperty("idTrivia", idTrivia);
            return respuesta.toString();

        } catch (IllegalArgumentException e) {
            return error("FORMATO_INVALIDO");
        } catch (SQLException e) {
            System.err.println("Error de BD al crear la trivia (transacción revertida): " + e.getMessage());
            return error("ERROR_INTERNO");
        }
    }

    // Trivia se leerá como JsonObject y no Gson porque tiene un LocalDateTime
    private static Trivia leerTrivia(JsonObject json) {
        Trivia trivia = new Trivia();
        trivia.setTitulo(texto(json, "titulo"));
        trivia.setTema(texto(json, "tema"));
        trivia.setDescripcion(texto(json, "descripcion"));
        return trivia;
    }

    // Cada elemento: {"pregunta":..., "tiempoLimite":..., "puntos":..., "opciones":[{"opcion":..., "esCorrecta":...}]}
    private static List<PreguntaConOpciones> leerPreguntas(JsonObject json) {
        List<PreguntaConOpciones> preguntas = new ArrayList<>();
        JsonElement lista = json.get("preguntas");

        if (lista == null || !lista.isJsonArray()) {
            return preguntas; // TriviaService la rechaza por no tener preguntas
        }

        for (JsonElement elemento : lista.getAsJsonArray()) {
            Pregunta pregunta = GSON.fromJson(elemento, Pregunta.class);
            List<Opcion> opciones = elemento.isJsonObject()
                    ? GSON.fromJson(elemento.getAsJsonObject().get("opciones"), TIPO_OPCIONES) : null;
            preguntas.add(new PreguntaConOpciones(pregunta, opciones));
        }
        return preguntas;
    }
}
