# VITAIROS-M

Aplicación móvil en Android desarrollada con Kotlin y Jetpack Compose para el registro del estado emocional, agendamiento de horas con profesionales, edición de perfil y acceso a material de apoyo. Se conecta a un backend propio en Spring Boot con persistencia relacional en SQLite y consume una API pública para mostrar consejos diarios.

## Integrantes
- Benjamin Cofre
- Javier Guzmán

## Qué hace la app
- **Onboarding, sesión y alertas de crisis:** Registro inicial con validaciones desacopladas en el `ViewModel`, selección de rol (`USUARIO` y `PROFESIONAL`), botón rápido de ayuda urgente (`*4141` y contacto de confianza) y detección automática de palabras clave de riesgo en la bitácora y el chat.
- **Pantalla de inicio:** Muestra el último registro emocional, la siguiente cita activa, una sugerencia de próximo paso y un consejo aleatorio obtenido desde una API externa.
- **Perfil y recursos nativos:** Edición de datos personales (alias, correo y teléfono de confianza) con persistencia local y sincronización al backend, más carga de foto de perfil mediante **Cámara** y **Galería** con gestión de permisos en tiempo de ejecución y feedback animado (`AnimatedVisibility`).
- **Bitácora emocional:** Permite crear, listar, editar y eliminar check-ins diarios guardados en el servidor y asociados al usuario.
- **Agenda de citas:** Solicitud de horas con profesionales, opción para compartir una síntesis del historial previo con el especialista, cambio de estado, reprogramación y eliminación.
- **Recursos y chat:** Chat guiado de orientación, biblioteca de recursos de apoyo almacenados localmente con Room (con opción de favoritos) y una vista dedicada para el rol profesional.

## Stack utilizado
- **Android:** Kotlin, Jetpack Compose (Material 3), arquitectura MVVM (`ViewModel` + `StateFlow`), Room (persistencia local de usuario y recursos), Retrofit 2, Gson y OkHttp (`HttpLoggingInterceptor`). Compatible con AGP `9.3.2`, `compileSdk 37`, `targetSdk 36` y `minSdk 26`.
- **Backend:** Java con Spring Boot (puerto `8080`), Spring Data JPA / Hibernate y base de datos relacional **SQLite** persistente en archivo (`./data/vitairos.db`).
- **Modelo relacional (1:N):** La tabla `usuarios` se relaciona con `checkins_recordatorios` y `citas` mediante llave foránea (`usuario_id`).
- **Testing:** JUnit 5, Kotest, MockK y `kotlinx-coroutines-test`.

## Endpoints

### Backend propio
- **Desde PC / Navegador:** `http://127.0.0.1:8080/api/v1/`
- **Desde Emulador Android:** `http://10.0.2.2:8080/api/v1/`

**Usuarios**
- `GET /usuarios` — Lista los usuarios registrados.
- `POST /usuarios` — Crea o actualiza un usuario por correo.
- `PUT /usuarios/{id}` — Actualiza los datos de un usuario.
- `DELETE /usuarios/{id}` — Elimina un usuario por su ID.

**Check-ins**
- `GET /checkins` — Trae todos los check-ins guardados junto a su usuario asociado.
- `POST /checkins` — Guarda un check-in nuevo (acepta `?usuarioId=` opcional o lo vincula al usuario activo).
- `PUT /checkins/{id}` — Edita un check-in existente.
- `DELETE /checkins/{id}` — Borra un check-in por su ID.

**Citas**
- `GET /citas` — Lista las citas agendadas junto a su usuario asociado.
- `POST /citas` — Crea una reserva de hora (acepta `?usuarioId=` opcional o la vincula al usuario activo).
- `PUT /citas/{id}` — Modifica el horario o el estado de una cita.
- `DELETE /citas/{id}` — Elimina una cita por su ID.

### API externa (`https://api.adviceslip.com/`)
- `GET /advice` — Devuelve un consejo aleatorio para la pantalla principal.

## Cómo levantar el proyecto

El proyecto está configurado para ejecutarse en cualquier equipo sin comandos de red manuales (`adb reverse`) ni reglas de firewall.

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/fenix-2005/VitariosM
   ```

2. **Ejecutar el backend (Spring Boot + SQLite):**
   - Abrir la carpeta `vitairos-backend` en IntelliJ IDEA.
   - Ejecutar la clase principal `VitairosBackendApplication` (botón **Run**).
   - Al iniciar en el puerto `8080`, Hibernate crea automáticamente el archivo `./data/vitairos.db` con las tablas `usuarios`, `checkins_recordatorios` y `citas`.
   - Verificación rápida en navegador: `http://127.0.0.1:8080/api/v1/checkins`.

3. **Ejecutar la app móvil (Android Studio):**
   - Abrir la carpeta `VitariosM` en Android Studio y esperar a que finalice **Gradle Sync**.
   - Seleccionar un **Emulador Android** y presionar **Run**.
   - La app se conectará automáticamente al backend local mediante `http://10.0.2.2:8080/api/v1/`.

## Pruebas unitarias y cobertura

Para ejecutar toda la suite de pruebas desde la terminal de Android Studio:

```bash
./gradlew testDebugUnitTest
```

También se pueden ejecutar con reporte visual haciendo clic derecho en `app/src/test/java/cl.duoc.vitariosm` → **More Run/Debug → Run with Coverage**.


