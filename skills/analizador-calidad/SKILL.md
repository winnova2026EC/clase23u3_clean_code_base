---
name: analizador-calidad
description: Analiza código fuente Java aplicando tres reglas de análisis estático básico (bloques catch vacíos, variables de una sola letra y bloques mayores a 20 líneas), generando alertas claras y evitando falsos positivos.
---

# Skill: Analizador de Calidad para Código Java

## Propósito

Esta Skill proporciona instrucciones operativas reutilizables para inspeccionar código fuente Java, ejecutar verificaciones de análisis estático básico, mejorar la legibilidad del código y validar resultados mediante compilación y ejecución con `javac` y `java`.

## Flujo de Trabajo Operativo

Cuando se solicite analizar o implementar un analizador de calidad para código Java:

1. **Inspeccionar archivos fuente Java**: Revisar las clases existentes en `src/` (o el directorio fuente del proyecto), respetando sus firmas públicas y contratos.
2. **Analizar el código recibido**: Procesar el contenido línea por línea y como bloque completo cuando una regla pueda abarcar múltiples líneas (por ejemplo, `catch` multilínea).
3. **Aplicar las tres reglas de calidad**:
   - Regla 1: Detectar bloques `catch` vacíos.
   - Regla 2: Detectar declaraciones de variables de una sola letra para `int`, `double` y `String`.
   - Regla 3: Detectar bloques que superen las 20 líneas.
4. **Generar alertas claras y comprensibles**: Emitir un mensaje descriptivo por cada hallazgo, sin duplicar alertas innecesariamente.
5. **Evitar falsos positivos**: Usar expresiones regulares precisas y límites de palabra (`\b`) para no confundir nombres descriptivos ni bloques con contenido real.
6. **Revisar y mejorar la legibilidad**: Mantener constantes, patrones compilados (`Pattern`) y métodos auxiliares cohesivos con una única responsabilidad.
7. **Validar mediante compilación y ejecución**: Compilar con `javac` y ejecutar casos de prueba que cubran código limpio, código con fallos, límite exacto de 20 líneas, bloque mayor a 20 líneas y `catch` multilínea.

---

## Reglas de Detección y Ejemplos

### Regla 1 — Detectar bloques `catch` vacíos

- **Criterio**: Un bloque `catch (...) { ... }` cuyo cuerpo esté vacío o contenga únicamente espacios en blanco, tabulaciones o saltos de línea.
- **Formato de alerta**: `"Bloque catch vacio detectado: no se deben silenciar excepciones."`
- **Cómo evitar falsos positivos**: Evaluar el bloque completo unido por `\n` usando la expresión regular:
  ```java
  Pattern.compile("catch\\s*\\([^)]*\\)\\s*\\{\\s*\\}", Pattern.MULTILINE)
  ```
  De este modo se detectan tanto `catch (Exception e) { }` en una línea como `catch` vacíos multilínea, sin marcar bloques que contengan instrucciones.

**Incorrecto:**
```java
try {
    guardar();
} catch (Exception e) {
}

try {
    guardar();
} catch (Exception e) { }
```

**Correcto:**
```java
try {
    guardar();
} catch (Exception e) {
    System.err.println("Error al guardar: " + e.getMessage());
}
```

### Regla 2 — Detectar variables de una sola letra

- **Criterio**: Declaraciones de variables de tipo `int`, `double` o `String` cuyo identificador sea exactamente una sola letra (`[a-zA-Z]`).
- **Formato de alerta**: `"Variable de una sola letra detectada en linea N: '<nombre>'. Use un nombre descriptivo."`
- **Cómo evitar falsos positivos**: Utilizar límites de palabra y exigir que el identificador de una letra vaya seguido de `=`, `;` o `,`:
  ```java
  Pattern.compile("\\b(int|double|String)\\s+([a-zA-Z])\\s*([=;,])")
  ```
  Así se evita marcar nombres descriptivos que comiencen con una letra seguida de otras letras (por ejemplo, `int cantidadProductos = 5;`).

**Incorrecto:**
```java
int x = 5;
double s = 10.5;
String n = "Ana";
```

**Correcto:**
```java
int cantidadProductos = 5;
double precioUnitario = 10.5;
String nombreCliente = "Ana";
```

### Regla 3 — Detectar bloques mayores a 20 líneas

- **Criterio**: Si el arreglo de líneas recibido tiene `lineas.length > 20`, generar una única alerta. Si tiene exactamente `20` líneas o menos, no generar alerta.
- **Formato de alerta**: `"Bloque extenso detectado: N lineas (limite recomendado: 20)."`
- **Cómo evitar falsos positivos**: Usar estrictamente `>` y no `>=`, emitiendo la alerta una sola vez por invocación.

**Incorrecto (más de 20 líneas):**
```java
// Método o bloque con 21 o más líneas
```

**Correcto (20 líneas o menos):**
```java
// Método o bloque con hasta 20 líneas inclusive
```

---

## Limitaciones del Análisis

- Es un análisis estático básico basado en texto y expresiones regulares, no un AST (árbol de sintaxis abstracta) completo de Java.
- No distingue si un patrón aparece dentro de comentarios o literales de cadena (`String`).
- La Regla 2 evalúa únicamente los tipos `int`, `double` y `String`.
- La Regla 1 considera vacíos los bloques `catch` con solo espacios/saltos de línea; no valida la calidad del manejo de errores dentro de un `catch` no vacío.
- La Regla 3 mide la cantidad total de elementos del arreglo `String[] lineas`, sin ignorar líneas en blanco.

## Validación Recomendada

Ejecutar siempre después de implementar o modificar reglas:

```bash
javac -d out src/*.java
java -cp out Main
```

Verificar adicionalmente:
1. Código limpio -> `0` alertas.
2. Variable de una sola letra + `catch` vacío en una línea -> `2` alertas.
3. `catch` vacío multilínea -> detectado correctamente.
4. Bloque con `20` líneas exactas -> `0` alertas por longitud.
5. Bloque con `21` o más líneas -> `1` alerta por longitud.
