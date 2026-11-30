# VITAIROS-M

App móvil en Android hecha con Kotlin y Jetpack Compose para llevar un registro del estado emocional, agendar horas con profesionales y revisar material de apoyo. Se conecta a un backend propio armado en Spring Boot y consume una API pública para mostrar consejos diarios.

## Integrantes
- Benjamin Cofre
- Javier Guzmán

## Qué hace la app
- **Registro y alertas:** Onboarding inicial, acceso rápido a líneas de ayuda y detección de palabras clave de riesgo en las notas o el chat.
- **Pantalla de inicio:** Muestra el último registro emocional, la siguiente cita programada, una sugerencia de actividad y un consejo aleatorio traído desde una API externa.
- **Bitácora emocional:** Permite crear, ver, editar y borrar check-ins diarios guardados en el servidor.
- **Agenda de citas:** Solicitud de horas con profesionales, cambio de estado, reprogramación y cancelación. Incluye una opción para compartir el historial previo con el especialista.
- **Recursos y chat:** Chat guiado de orientación, listado de artículos/recursos con opción de favoritos y una vista de prueba pensada para el profesional.

## Stack utilizado
- **Android:** Kotlin, Jetpack Compose (Material 3), arquitectura MVVM (`ViewModel` + `StateFlow`), Retrofit 2, Gson y OkHttp.
- **Backend:** Java con Spring Boot (corriendo en el puerto `8080`).
- **Testing:** JUnit 5, Kotest, MockK y `kotlinx-coroutines-test`.

## Endpoints

### Backend propio (`http://127.0.0.1:8080/api/v1/`)
- `GET /checkins` — Trae todos los check-ins guardados.
- `POST /checkins` — Guarda un check-in nuevo.
- `PUT /checkins/{id}` — Edita un check-in ya creado.
- `DELETE /checkins/{id}` — Borra un check-in por su ID.
- `GET /citas` — Lista las citas agendadas.
- `POST /citas` — Crea una reserva de hora.
- `PUT /citas/{id}` — Modifica la fecha o el estado de una cita.
- `DELETE /citas/{id}` — Elimina una cita.

### API externa (`https://api.adviceslip.com/`)
- `GET /advice` — Devuelve un consejo aleatorio para la pantalla principal.

## Cómo levantar el proyecto

1. Clonar el repo:
```bash
git clone [URL_DE_TU_REPOSITORIO]
