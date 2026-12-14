# Lección 0: qué necesitamos y para qué sirve

## Nuestro objetivo

Antes de escribir una aplicación de gastos, vamos a conseguir algo pequeño: que la computadora ejecute una instrucción y muestre un mensaje.

Un **programa** es un conjunto de instrucciones escritas para que una computadora las ejecute.

## Las piezas

| Palabra | Explicación sencilla | En nuestro proyecto |
| --- | --- | --- |
| Lenguaje | Reglas para escribir instrucciones que una herramienta pueda interpretar o traducir. | Java. |
| Código fuente | El texto que escribimos usando esas reglas. | `src/Main.java`. |
| JDK | Paquete de herramientas para desarrollar y ejecutar programas Java. | Incluye los comandos `javac` y `java`. |
| Compilador | Revisa el código y lo traduce a otro formato. Si encuentra ciertos errores, se detiene y los informa. | `javac` transforma `.java` en bytecode `.class`. |
| JVM | La máquina virtual que ejecuta el bytecode de Java. | Se utiliza cuando iniciamos el programa con `java`. |
| Framework | Una estructura de trabajo con herramientas y convenciones que facilita construir cierta clase de aplicaciones. | Spring Boot llegará en una etapa posterior. |
| Editor o IDE | Programa donde escribimos y revisamos código. Un IDE añade herramientas integradas, como depuración. | Al inicio cualquier editor de texto basta. |
| Terminal | Ventana donde escribimos órdenes para herramientas y para el sistema operativo. | Usaremos PowerShell en Windows. |
| Git | Herramienta para registrar versiones de nuestros archivos. | Conserva los cambios de cada lección. |
| GitHub | Servicio donde alojamos y compartimos repositorios de Git. | Guarda una copia del proyecto en Internet. |

Java y Spring Boot tienen papeles distintos: Java es el lenguaje; Spring Boot usa el ecosistema de Spring para facilitar aplicaciones Java. Antes de usar esas facilidades aprenderemos las instrucciones básicas del lenguaje.

## Qué significa versión

Una versión identifica una edición concreta de una herramienta. Dos versiones pueden tener funciones o requisitos diferentes.

Usaremos **Java 21** como base del curso. El equipo revisado tiene el JDK **21.0.9**. El `21` identifica la línea principal y `.0.9` distingue esa actualización dentro de la línea. No necesitas memorizar hoy el esquema completo de versiones.

## Tu primera comprobación

1. En Windows, abre Inicio.
2. Escribe `PowerShell` y abre la aplicación.
3. Escribe esta orden y presiona Enter:

```powershell
java --version
```

4. Escribe esta otra y presiona Enter:

```powershell
javac --version
```

Las dos deberían indicar una versión compatible. En el entorno revisado ambas mostraron `21.0.9`.

Si aparece un mensaje como "no se reconoce", comparte el texto antes de instalar o cambiar nada. Si aparecen versiones distintas, las revisaremos; cambiar una versión global podría afectar otros proyectos.

## Cómo obtener el proyecto

Si trabajas en el equipo donde preparamos la lección, la carpeta ya existe. Puedes abrir la ubicación indicada en la lección 1, sin descargar ni clonar otra copia.

En otra ubicación o computadora, primero abre PowerShell en la carpeta donde quieres guardar tus proyectos y ejecuta:

```powershell
git clone https://github.com/crcardoza/budget-tracker-java.git
Set-Location budget-tracker-java
```

- `git clone` descarga una copia del repositorio y su historial a una carpeta nueva llamada `budget-tracker-java`.
- La dirección indica de qué repositorio debe copiar los archivos.
- `Set-Location` entra en la carpeta recién creada.

Estas órdenes requieren Git instalado. Si `git` no se reconoce, revisaremos ese paso antes de continuar. En el equipo inicial ya comprobamos su instalación.

## Antes de la siguiente lección

Responde con tus palabras, aunque todavía dudes:

1. ¿Cuál es el lenguaje que vamos a usar?
2. ¿Qué herramienta sirve para compilar?
3. ¿Java y GitHub hacen el mismo trabajo?

Fuente para ampliar, después de practicar: [primeros pasos en Java](https://dev.java/learn/first-steps/first-java-code/).
