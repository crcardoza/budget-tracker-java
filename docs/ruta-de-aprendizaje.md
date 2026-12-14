# Nuestra ruta de aprendizaje

El objetivo es que Carlos pueda construir, modificar y explicar sus proyectos. Los repositorios recogerán ese proceso y sus resultados reales.

Trabajaremos en un proyecto activo a la vez. Cada proyecto tendrá una primera versión pequeña y un alcance explícito.

## Proyectos seleccionados

| Orden | Proyecto | Qué aprenderemos desde los cimientos |
| --- | --- | --- |
| 1 | Control de gastos por consola, en este repositorio | Java, variables, tipos, operaciones, condiciones, ciclos, métodos, clases, colecciones, archivos y Git. |
| 2 | Recetario web | HTML, CSS y JavaScript; estructura de una página, formularios, DOM y almacenamiento en el navegador. |
| 3 | Acortador de enlaces | HTTP, JSON, API REST, Spring Boot, SQL, validación, pruebas y redirecciones. |
| 4 | Control de gastos Full Stack | TypeScript, Angular, comunicación con una API, base de datos, autenticación y pruebas. Evolucionará a partir de los conceptos del proyecto 1. |
| 5 | Servicio de archivos/reportes y despliegue | Almacenamiento, procesamiento asíncrono, Docker, CI/CD y fundamentos de servicios de nube. Empezaremos con un alcance local antes del despliegue. |

Los nombres y la separación en repositorios de los proyectos futuros se decidirán cuando su alcance esté definido. No están creados ni implementados todavía.

## Cómo encajan las listas de ideas

- **Web:** control de gastos, recetario y acortador son buenos primeros pasos. Una galería puede servir como práctica adicional de JavaScript.
- **Ingeniería de software:** pruebas, diseño, refactorización y documentación se practican en todos los proyectos. PWA y colaboración en tiempo real pueden ser ampliaciones posteriores.
- **Cloud:** el despliegue del proyecto 5 introduce los fundamentos. Kubernetes y múltiples nubes requieren experiencia previa con aplicaciones, contenedores y redes.
- **Móvil:** una app del clima con Kotlin es una opción posterior para aprender consumo de APIs. Primero distinguiremos lenguaje, SDK de Android y ciclo de vida de una app.
- **Datos e IA/ML:** empezaremos por Python y análisis de datos antes de modelos. Una clasificación pequeña con datos y evaluación explicados sería una primera opción. Un diagnóstico médico no es un proyecto inicial.
- **Ciberseguridad:** primero comprenderemos HTTP, autenticación, permisos, redes y registros; después podremos practicar en laboratorios propios de alcance definido.
- **Blockchain:** puede estudiarse como especialización después de dominar programación, estructuras de datos y redes. No es un requisito para esta ruta Full Stack.

Las etiquetas de dificultad de una imagen son orientativas. Un proyecto depende de su alcance: una demostración de carrito de compras y un comercio que maneja pagos reales exigen conocimientos distintos.

## Qué veremos antes de usar cada herramienta

1. Qué problema resuelve.
2. Qué es y qué no hace por nosotros.
3. Su lenguaje y sus requisitos previos.
4. Qué versión elegimos y por qué.
5. Cómo comprobar su instalación.
6. Cómo funciona un ejemplo mínimo.
7. Cómo modificarlo y detectar un error.

## Ciclo de una lección

**Explicación → predicción → ejecución → cambio propio → explicación del resultado → revisión → commit.**

Un commit es un registro de un conjunto de cambios en Git. Lo practicaremos después de que hayas hecho tu primera modificación; no tienes que memorizar hoy todos los comandos.

El primer commit contiene el material inicial preparado con ayuda de un asistente. Eso no cuenta como una lección terminada por Carlos.

## Cuándo avanzamos

Pasamos al siguiente bloque cuando puedas mostrar el resultado, explicar lo ocurrido con tus palabras y realizar una pequeña variación. Si algo falla, usaremos el error para aprender y repetiremos ese paso.

## Versiones

- Para la primera etapa elegimos **Java 21**, una versión LTS que ya está instalada en el equipo.
- LTS significa que una distribución ofrece una línea de soporte prolongada; los periodos y condiciones dependen del proveedor.
- La comprobación del 14 de diciembre de 2026 encontró `java 21.0.9` y `javac 21.0.9`. Es el entorno observado, no una afirmación de que ese parche sea el más reciente.
- Spring Boot, Angular y los demás componentes se elegirán al llegar a su etapa, consultando sus requisitos y soporte oficiales.
- La revisión inicial encontró Node.js 20.20.0 y Maven 3.9.11. No los necesitamos en la primera lección. Antes de Angular habrá que revisar Node: las versiones actuales de Angular tienen requisitos distintos según la versión.

Referencias oficiales consultadas:

- [Aprender Java](https://dev.java/learn/)
- [Líneas LTS de Java](https://www.oracle.com/java/technologies/java-se-support-roadmap.html)
- [Requisitos de Spring Boot](https://docs.spring.io/spring-boot/system-requirements.html)
- [Compatibilidad de Angular](https://angular.dev/reference/versions)
- [Soporte y versiones de Angular](https://angular.dev/reference/releases)
