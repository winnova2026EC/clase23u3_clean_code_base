import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AnalizadorCalidad {
    private static final int LIMITE_LINEAS_BLOQUE = 20;
    private static final Pattern PATRON_CATCH_VACIO =
        Pattern.compile("catch\\s*\\([^)]*\\)\\s*\\{\\s*\\}", Pattern.MULTILINE);
    private static final Pattern PATRON_VARIABLE_UNA_LETRA =
        Pattern.compile("\\b(int|double|String)\\s+([a-zA-Z])\\s*([=;,])");

    public List<String> analizar(String[] lineas) {
        List<String> alertas = new ArrayList<>();
        if (lineas == null || lineas.length == 0) {
            return alertas;
        }

        detectarCatchVacio(lineas, alertas);
        detectarVariablesUnaLetra(lineas, alertas);
        detectarBloqueExtenso(lineas, alertas);

        return alertas;
    }

    private void detectarCatchVacio(String[] lineas, List<String> alertas) {
        String codigoCompleto = String.join("\n", lineas);
        Matcher matcher = PATRON_CATCH_VACIO.matcher(codigoCompleto);
        while (matcher.find()) {
            alertas.add("Bloque catch vacio detectado: no se deben silenciar excepciones.");
        }
    }

    private void detectarVariablesUnaLetra(String[] lineas, List<String> alertas) {
        for (int i = 0; i < lineas.length; i++) {
            String linea = lineas[i];
            if (linea == null) {
                continue;
            }
            Matcher matcher = PATRON_VARIABLE_UNA_LETRA.matcher(linea);
            while (matcher.find()) {
                String nombreVariable = matcher.group(2);
                alertas.add(
                    "Variable de una sola letra detectada en linea "
                        + (i + 1)
                        + ": '"
                        + nombreVariable
                        + "'. Use un nombre descriptivo."
                );
            }
        }
    }

    private void detectarBloqueExtenso(String[] lineas, List<String> alertas) {
        if (lineas.length > LIMITE_LINEAS_BLOQUE) {
            alertas.add(
                "Bloque extenso detectado: "
                    + lineas.length
                    + " lineas (limite recomendado: "
                    + LIMITE_LINEAS_BLOQUE
                    + ")."
            );
        }
    }
}
