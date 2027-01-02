# Kata 3 — Ingeniería de Software 2

## Objetivo de la entrega

Implementar una solución en Java centrada en la separación estricta de responsabilidades entre el consumo de un servicio web JSON mediante `java.net.http.HttpClient`, el modelado de los DTOs de entrada y salida (`BookDto` y `BooksSummary`), la transformación pura en memoria (`BookSummaryTransformer`) y la serialización con **Gson** hacia un fichero UTF-8 (`JsonSummaryWriter`), aplicando repetición deliberada con pequeñas variaciones y un flujo reproducible con Maven y Git/GitHub.

## Dependencias, versión de JDK y notas de entorno

- **Lenguaje y JDK:** Java 21 (`--release 21` configurado en `pom.xml`).
- **Herramienta de construcción:** Apache Maven (`pom.xml`), con `exec-maven-plugin` (`3.5.0`) apuntando a `software.ulpgc.kata3.Main`.
- **Dependencia externa:** `com.google.code.gson:gson:2.11.0` para deserializar la respuesta JSON del servicio web y serializar el resultado transformado.
- **Nota de entorno / compilación:** El proyecto utiliza `--release 21` en `pom.xml` para compilar de forma limpia incluso cuando el JDK instalado en el equipo es superior (por ejemplo, JDK 25), evitando avisos de *system modules*. Si al ejecutar `mvn` en una terminal el comando no es reconocido, es necesario tener configurada la variable `JAVA_HOME` y el directorio `bin` de Maven en el `PATH` del sistema (o ejecutar directamente desde IntelliJ IDEA recargando Maven). Para garantizar la reproducibilidad en cualquier equipo, el repositorio evita rutas absolutas personales, ficheros generados o credenciales.

## Cómo compilar y ejecutar

Desde la raíz del repositorio:

```powershell
mvn clean compile exec:java
```

Modos de ejecución soportados por `Main`:

- **Sin argumentos:** levanta el servidor HTTP local integrado (`LocalBookServer`), realiza una petición `GET /books`, filtra los libros por año mínimo (`>= 2015`), genera el resumen y lo serializa con Gson en `output/books-summary.json` (mostrando el resultado también por consola).
- **Con ruta del servidor local o URL (`-Dexec.args=...`):** permite probar endpoints alternativos del servidor integrado o una URL externa. En PowerShell conviene entrecomillar el argumento `-Dexec.args`:

```powershell
mvn exec:java "-Dexec.args=/books-error"
mvn exec:java "-Dexec.args=/books-invalid-json"
mvn exec:java "-Dexec.args=/books-slow"
mvn exec:java "-Dexec.args=http://localhost:59999/books"
```

### Comparación entre entrada y JSON esperado

**Entrada (`GET /books`):**

```json
[
  {"id": 1, "title": "The Island", "year": 2020},
  {"id": 2, "title": "Clean Code", "year": 2008},
  {"id": 3, "title": "Effective Java", "year": 2018}
]
```

**Salida esperada (`output/books-summary.json`, con filtro `year >= 2015`):**

```json
{
  "titles": [
    "The Island",
    "Effective Java"
  ],
  "total": 2,
  "latestYear": 2020
}
```

## Estructura de la entrega y clases principales

- `pom.xml`: configuración de compilación (Java 21), dependencia de Gson (`2.11.0`) y `exec-maven-plugin`.
- `.gitignore`: exclusión de carpetas/artefactos de compilación (`target/`, `out/`, `build/`, `bin/`, `output/`, `.idea/`, `*.class`, `*.jar`, `*.war`, `*.zip`, `*.exe`, `*.log`, etc.) y ficheros temporales del entorno.
- `src/main/java/software/ulpgc/kata3/model/BookDto.java`: DTO de entrada que modela cada libro recibido en el JSON externo (`id`, `title`, `year`).
- `src/main/java/software/ulpgc/kata3/model/BooksSummary.java`: DTO de salida propio (`titles`, `total`, `latestYear`).
- `src/main/java/software/ulpgc/kata3/client/BookApiClient.java`: único componente con `HttpClient`, `HttpRequest` y `HttpResponse`; configura el *timeout* (`1000 ms`), valida el código de estado HTTP antes de deserializar y convierte el cuerpo con `Gson`.
- `src/main/java/software/ulpgc/kata3/client/HttpClientException.java`: excepción específica que diferencia `HTTP_STATUS`, `CONNECTION_OR_TIMEOUT` e `INVALID_JSON`.
- `src/main/java/software/ulpgc/kata3/transform/BookSummaryTransformer.java`: lógica de transformación pura en memoria (filtrado por año mínimo, extracción de títulos, conteo total y cálculo del año más reciente) sin conocer URLs ni ficheros de salida.
- `src/main/java/software/ulpgc/kata3/io/JsonSummaryWriter.java`: serializa el objeto `BooksSummary` con `Gson` a un fichero en codificación `UTF-8`.
- `src/main/java/software/ulpgc/kata3/server/LocalBookServer.java`: servidor HTTP local integrado (`com.sun.net.httpserver.HttpServer`) con rutas controladas (`/books`, `/books-error`, `/books-invalid-json`, `/books-slow`) para garantizar reproducibilidad sin depender de servicios externos.
- `src/main/java/software/ulpgc/kata3/Main.java`: punto de entrada encargado de orquestar el servidor/URL, `BookApiClient`, `BookSummaryTransformer` y `JsonSummaryWriter`, comunicando de forma clara los errores previsibles.

## Repeticiones y variaciones realizadas

- **Repetición 1:** implementación base del flujo completo (`BookDto`, `BooksSummary`, `BookApiClient`, `HttpClientException`, `BookSummaryTransformer`, `JsonSummaryWriter`, `LocalBookServer` y `Main`) extrayendo `titles` y `total` desde `/books`, depuración con *breakpoints* y renombrado asistido con el IDE (`Shift + F6`).
- **Repetición 2:** variación pequeña en el filtro de `BookSummaryTransformer` incorporando el año mínimo de publicación (`>= 2015`) manteniendo intactos el servicio, el cliente HTTP y el escritor JSON, seguida de depuración y renombrado con `Shift + F6`.
- **Repetición 3:** variación pequeña en los campos seleccionados de salida añadiendo `latestYear` en `BooksSummary`, verificación completa de los escenarios de fallo (error HTTP, JSON inválido, *timeout* y conexión rechazada), depuración y refactorización asistida por el IDE.

## Flujo Git y GitHub

El trabajo se ha desarrollado en `develop` mediante commits incrementales por repetición (creación/implementación y refactorización tras depuración) y se ha integrado en `master` mediante `merge` y `push` a `origin` (`https://github.com/EliasMarin-11/kata3.git`), dejando en `master` la versión final evaluable.

## Verificación en clonado limpio

Para comprobar que el repositorio compila y ejecuta desde cero fuera de la carpeta de trabajo original:

```powershell
cd $env:USERPROFILE\Desktop
git clone https://github.com/EliasMarin-11/kata3.git kata3-clean
cd kata3-clean
mvn clean compile exec:java
```

## Evidencias de verificación y vídeo explicativo

- **Pruebas realizadas:**
  - Compilación limpia y caso normal (`/books`): `mvn clean compile exec:java` genera `output\books-summary.json` con `titles` (`["The Island", "Effective Java"]`), `total: 2` y `latestYear: 2020`.
  - Error HTTP (`/books-error`): comunica `[HTTP_STATUS] Unexpected HTTP status code: 500`.
  - JSON inválido (`/books-invalid-json`): comunica `[INVALID_JSON]` al fallar la deserialización con Gson.
  - Tiempo de espera agotado (`/books-slow`): comunica `[CONNECTION_OR_TIMEOUT] Request timed out after 1000 ms`.
  - Fallo de conexión (`http://localhost:59999/books`): comunica `[CONNECTION_OR_TIMEOUT] Connection error while calling http://localhost:59999/books: null`.
- **Auditoría del repositorio:** revisión del historial de commits (`git log`) y ficheros rastreados (`git ls-files`), comprobación de ausencia de artefactos compilados (`target/`, `output/`, `.idea/`, `*.class`, `*.jar`), rutas personales absolutas o credenciales, y prueba de compilación/ejecución en clonado limpio.
- **Vídeo explicativo:** [Pendiente de enlace (en preparación — duración máxima: 7 minutos)](https://drive.google.com/file/d/1KW4gSI60GtlXx1YR9C1IbGFKpVxzPL7Z/view?usp=drive_link).
