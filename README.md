# CodeCraftHub

Una API REST ligera y pensada para principiantes, construida con **Java 21** y **Spring Boot 4.2.0**, que permite a los desarrolladores llevar un seguimiento de los cursos que desean aprender. En lugar de requerir una base de datos compleja, CodeCraftHub almacena toda la información directamente en un archivo local llamado `courses.json`.

---

## Características

* **Operaciones CRUD completas:** Crea, consulta, actualiza y elimina cursos mediante endpoints REST estándar.
* **Sin base de datos:** Crea y gestiona automáticamente un archivo local `courses.json` utilizando Jackson para el procesamiento JSON.
* **Metadatos autogenerados:** Asigna automáticamente IDs secuenciales (empezando desde `1`) y registra la fecha y hora de creación (`created_at`).
* **Validación integrada:** Verifica que los campos obligatorios estén presentes, que las fechas cumplan el formato `YYYY-MM-DD` y que el estado sea estrictamente `"Not Started"`, `"In Progress"` o `"Completed"`.
* **Manejo limpio de errores:** Devuelve respuestas JSON claras ante campos faltantes, JSON mal formado o IDs inexistentes.

---

## Requisitos previos e instalación

### 1. Requisitos previos
Asegúrate de tener instalado en tu equipo:
* **Java Development Kit (JDK) 21** (`java -version`)
* **Apache Maven 3.6+** (`mvn -version`) *(opcional si utilizas un IDE como IntelliJ IDEA, Eclipse o VS Code con Maven integrado)*

### 2. Configuración del proyecto
1. Clona o descarga el proyecto en una carpeta llamada `CodeCraftHub`.
2. Verifica que la estructura de directorios coincida con la siguiente:
   ```text
   CodeCraftHub/
   ├── src/main/java/com/example/codecrafthub/
   │   ├── CodeCraftHubApplication.java
   │   ├── controller/CourseController.java
   │   ├── model/Course.java
   │   └── service/CourseService.java
   └── pom.xml
   ```
3. Abre una terminal en la carpeta raíz `CodeCraftHub/` y descarga las dependencias configuradas en el `pom.xml` (`spring-boot-starter-webmvc` y `spring-boot-starter-validation`):
   ```bash
   mvn clean install
   ```

---

## Cómo ejecutar la aplicación

### Opción 1: Desde la terminal (Maven)
Ejecuta el siguiente comando en la carpeta raíz del proyecto:
```bash
mvn spring-boot:run
```

### Opción 2: Desde un IDE
Abre el archivo `pom.xml` como un proyecto Maven en **IntelliJ IDEA**, **Eclipse** o **VS Code**, dirígete a `CodeCraftHubApplication.java` y haz clic en **Run**.

Una vez iniciada, la aplicación estará disponible en `http://localhost:8080` y creará automáticamente un archivo vacío `courses.json` en la raíz del proyecto.

---

## Documentación de Endpoints de la API

**URL Base:** `http://localhost:8080/api/courses`

| Método | Endpoint | Descripción | Código de éxito |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/courses` | Agregar un nuevo curso | `201 Created` |
| `GET` | `/api/courses` | Obtener todos los cursos | `200 OK` |
| `GET` | `/api/courses/{id}` | Obtener un curso específico por ID | `200 OK` |
| `PUT` | `/api/courses/{id}` | Actualizar un curso existente | `200 OK` |
| `DELETE` | `/api/courses/{id}` | Eliminar un curso por ID | `200 OK` |

### Reglas de los campos del curso
* `name` *(String, obligatorio)*: Nombre del curso.
* `description` *(String, obligatorio)*: Breve descripción de lo que vas a aprender.
* `target_date` *(String, obligatorio)*: Fecha objetivo de finalización en formato `YYYY-MM-DD`.
* `status` *(String, obligatorio)*: Debe coincidir exactamente con `"Not Started"`, `"In Progress"` o `"Completed"`.

---

### 1. Crear un curso (`POST /api/courses`)

**Ejemplo de petición:**
```bash
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Spring Boot 4 REST APIs",
    "description": "Aprender controladores, servicios y persistencia en archivos JSON.",
    "target_date": "2026-12-31",
    "status": "In Progress"
  }'
```

**Ejemplo de respuesta (`201 Created`):**
```json
{
  "id": 1,
  "name": "Spring Boot 4 REST APIs",
  "description": "Aprender controladores, servicios y persistencia en archivos JSON.",
  "target_date": "2026-12-31",
  "status": "In Progress",
  "created_at": "2026-11-28T16:14:00"
}
```

---

### 2. Obtener todos los cursos (`GET /api/courses`)

**Ejemplo de petición:**
```bash
curl http://localhost:8080/api/courses
```

**Ejemplo de respuesta (`200 OK`):**
```json
[
  {
    "id": 1,
    "name": "Spring Boot 4 REST APIs",
    "description": "Aprender controladores, servicios y persistencia en archivos JSON.",
    "target_date": "2026-12-31",
    "status": "In Progress",
    "created_at": "2026-11-28T16:14:00"
  }
]
```

---

### 3. Obtener un curso específico (`GET /api/courses/{id}`)

**Ejemplo de petición:**
```bash
curl http://localhost:8080/api/courses/1
```

**Ejemplo de respuesta (`200 OK`):**
```json
{
  "id": 1,
  "name": "Spring Boot 4 REST APIs",
  "description": "Aprender controladores, servicios y persistencia en archivos JSON.",
  "target_date": "2026-12-31",
  "status": "In Progress",
  "created_at": "2026-11-28T16:14:00"
}
```

---

### 4. Actualizar un curso (`PUT /api/courses/{id}`)

**Ejemplo de petición:**
```bash
curl -X PUT http://localhost:8080/api/courses/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Spring Boot 4 REST APIs",
    "description": "Endpoints CRUD y validaciones completadas.",
    "target_date": "2026-12-31",
    "status": "Completed"
  }'
```

**Ejemplo de respuesta (`200 OK`):**
```json
{
  "id": 1,
  "name": "Spring Boot 4 REST APIs",
  "description": "Endpoints CRUD y validaciones completadas.",
  "target_date": "2026-12-31",
  "status": "Completed",
  "created_at": "2026-11-28T16:14:00"
}
```

---

### 5. Eliminar un curso (`DELETE /api/courses/{id}`)

**Ejemplo de petición:**
```bash
curl -X DELETE http://localhost:8080/api/courses/1
```

**Ejemplo de respuesta (`200 OK`):**
```json
{
  "message": "Course with ID 1 deleted successfully."
}
```

---

## Guía de solución de problemas (Troubleshooting)

| Problema / Error | Causa probable | Solución |
| :--- | :--- | :--- |
| **Error de versión de Java al compilar (`release version 21 not supported`)** | Tu terminal o IDE está usando una versión de JDK anterior a la 21. | Verifica que `JAVA_HOME` apunte a **JDK 21** y ejecuta `java -version` para confirmarlo. |
| **`Port 8080 was already in use`** | Otra aplicación o instancia previa de Spring Boot ya está usando el puerto 8080. | Detén el otro proceso o agrega `server.port=8081` en `src/main/resources/application.properties`. |
| **`400 Bad Request: Validation Failed`** | Falta un campo obligatorio o el valor de `status` no es válido. | Asegúrate de enviar `name`, `description`, `target_date` y `status`, respetando exactamente `"Not Started"`, `"In Progress"` o `"Completed"`. |
| **`400 Bad Request: Malformed JSON Request`** | Sintaxis JSON incorrecta o formato de fecha inválido. | Revisa comillas/comas y verifica que `target_date` use el formato `YYYY-MM-DD` (por ejemplo, `"2026-12-15"`). |
| **`404 Not Found: Course not found`** | El `{id}` solicitado no existe en `courses.json`. | Consulta `GET /api/courses` para ver los IDs válidos almacenados actualmente. |
| **`500 Internal Server Error` al leer/escribir el archivo** | Se editó manualmente `courses.json` dejando un JSON inválido, o faltan permisos de escritura. | Elimina `courses.json` y reinicia la aplicación para regenerarlo limpio, o verifica los permisos de la carpeta. |
