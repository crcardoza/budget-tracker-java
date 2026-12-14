# Lección 1: el primer programa

## Una sola meta

Comprender y ejecutar un programa que muestra un mensaje. El control de ingresos y gastos se construirá en lecciones posteriores.

Primero completa las comprobaciones de la [lección 0](00-entorno.md).

## Abre la carpeta del proyecto

En PowerShell, entra a la carpeta donde guardaste este repositorio. En el equipo donde se preparó la lección, la orden es:

```powershell
Set-Location -LiteralPath 'C:\Users\carlo\OneDrive\Documentos\ChatGPT\Ing. CarlosR Cardoza\projects\budget-tracker-java'
```

`Set-Location` cambia la carpeta de trabajo. La ruta de ese ejemplo es local: otra persona que clone el repositorio deberá usar la suya.

Puedes comprobar en qué carpeta estás con:

```powershell
Get-Location
```

La **carpeta de trabajo** es el punto desde el que se interpretan las rutas de los siguientes comandos. `src/Main.java` significa: dentro de esa carpeta, abre `src` y luego el archivo `Main.java`.

## Mira el programa

Abre `src/Main.java` con tu editor. También puedes usar el Bloc de notas desde PowerShell:

```powershell
notepad .\src\Main.java
```

El archivo contiene:

```java
public class Main {
    public static void main(String[] args) {
        System.out.println("Budget Tracker - Leccion 1");
    }
}
```

## Léelo por partes

| Parte | Qué hace aquí |
| --- | --- |
| `public class Main` | Declara una clase accesible llamada `Main`. Por ahora piensa en la clase como el lugar donde organizamos este pequeño programa. |
| `Main.java` | El archivo tiene el mismo nombre, incluidas las mayúsculas, que su clase pública `Main`. |
| `{` y `}` | Marcan dónde comienza y termina un bloque. Un bloque puede contener otros bloques. |
| `main` | Es el nombre del punto de entrada que usamos para iniciar este programa. |
| `public` en `main` | Indica que el método es accesible desde fuera de la clase. |
| `static` | Permite ejecutar este método sin crear primero un objeto de `Main`. Estudiaremos los objetos más adelante. |
| `void` | Indica que este método no devuelve un valor. |
| `String[] args` | Un parámetro que puede recibir una lista de textos desde la terminal. Hoy no lo utilizamos. |
| `System.out.println(...)` | Envía un mensaje a la salida estándar, que aquí vemos en la terminal, y termina la línea. |
| `"Budget Tracker - Leccion 1"` | El texto que queremos mostrar. Las comillas delimitan ese texto; no se imprimen. |
| `;` | Termina esta instrucción. |

No tienes que dominar objetos, métodos y parámetros en una sola sesión. Hoy necesitas distinguir la estructura que inicia el programa y la instrucción que muestra el mensaje. Volveremos a cada concepto con ejercicios.

## Predice antes de ejecutar

Escribe qué mensaje crees que aparecerá. ¿Se verán las comillas? ¿Se verá `System.out.println`?

## Compila

Guarda el archivo y ejecuta:

```powershell
javac --release 21 -encoding UTF-8 -d out src/Main.java
```

- `javac` llama al compilador.
- `--release 21` le indica que produzca código para Java 21.
- `-encoding UTF-8` indica cómo leer los caracteres del archivo.
- `-d out` guarda el resultado en una carpeta llamada `out`.
- `src/Main.java` es el archivo que debe compilar.

Si todo va bien, normalmente no se imprime un mensaje de éxito. Se crea `out/Main.class`.

Si aparece un error, lee el nombre del archivo y el número de línea que señala. Comparte el mensaje antes de seguir con el siguiente comando.

## Ejecuta

```powershell
java -cp out Main
```

- `java` inicia el programa usando la JVM.
- `-cp out` indica dónde buscar sus clases compiladas.
- `Main` es la clase que tiene el punto de entrada. Aquí no escribimos `.java` ni `.class`.

Resultado esperado:

```text
Budget Tracker - Leccion 1
```

El recorrido fue: `Main.java` → compilador `javac` → `Main.class` → JVM iniciada por `java` → mensaje.

## Tu cambio independiente

1. Cambia el mensaje por `Mi control de gastos`.
2. Añade debajo otra instrucción que muestre tu nombre. Usa la primera como referencia.
3. Guarda el archivo.
4. Predice cuántas líneas se mostrarán.
5. Vuelve a compilar y ejecutar con los mismos comandos.

No incluimos la solución del cambio aquí: queremos que lo construyas y podamos revisar tu razonamiento.

## Comprobación para continuar

Comparte:

1. Tu código modificado.
2. El texto que apareció en la terminal, o el error si no pudo ejecutarse.
3. Tu respuesta: ¿qué diferencia hay entre `javac` y `java`?
4. Tu predicción: si cambias y guardas el archivo `.java`, pero ejecutas sin volver a compilar, ¿aparecerá el mensaje nuevo o el anterior? ¿Por qué?

Después revisaremos juntos tu resultado. El siguiente bloque será variables y tipos de datos; todavía no está implementado.

## Si algo falla

| Mensaje o situación | Qué revisar |
| --- | --- |
| `file not found: src/Main.java` | Comprueba la carpeta actual con `Get-Location`. |
| La clase pública debería estar en `Main.java` | Comprueba que no renombraste la clase o el archivo por separado. |
| `';' expected` | Revisa el final de la instrucción señalada y también la línea anterior. |
| `Could not find or load main class Main` | Revisa que la compilación terminara bien y usa `java -cp out Main` desde la raíz del proyecto. |
| Sigue apareciendo el texto anterior | Guarda el archivo y vuelve a ejecutar `javac` antes de `java`. |
