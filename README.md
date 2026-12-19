# AulaCursos — catálogo de cursos (Android)

> App Android de catálogo de cursos: catálogo compartido entre usuarios, detalle de curso,
> inscripciones y generación de informes en PDF.

**Stack:** Kotlin · Jetpack Compose · Material 3 · Navigation 3 · Room · Retrofit · Firebase · Coil

## Qué hace

- **Catálogo**: lista de cursos con imágenes (Coil) y detalle por curso.
- **Catálogo compartido**: el catálogo se sincroniza con Firebase Firestore, así que lo que se
  publica en la nube lo ven todos los usuarios.
- **Inscripciones y cancelaciones**: compras y cancelaciones del alumno con su historial.
- **Offline primero**: Room guarda el catálogo localmente; la app funciona sin red y sincroniza
  al recuperar conexión.
- **Informes PDF**: exportación de la información del alumno/curso.
- **Inicio de sesión**: Firebase Auth.

## Stack en detalle

| Área | Librería |
|---|---|
| UI | Compose BOM 2025.12, Material 3, `material-icons-extended` |
| Navegación | `androidx.navigation3:navigation3-ui` |
| Estado | ViewModel de Compose (`lifecycle-viewmodel-compose`) |
| Persistencia | Room 2.7 con KSP |
| Red | Retrofit 2.11 + Gson |
| Imágenes | Coil Compose |
| Nube | Firebase Auth + Firestore (BoM 34) |
| Pruebas | JUnit 4 + Robolectric + Compose UI Test |

## Estructura

```
AulaCursos/
  app/src/main/java/pe/aulacursos/
    MainActivity.kt            punto de entrada
    AulaViewModel.kt           estado de la pantalla
    AulaDao.java               acceso a datos (Room)
    pantallas/                 Catalogo.kt · Detalle.kt · Formularios.kt
    local/Consultas.kt         consultas locales
    firebase/CatalogoFirebase.kt  sincronización del catálogo
    retrofit/ServicioAula.kt   cliente HTTP
    navegar/Navegacion.kt      rutas
    Curso.kt · VistaCurso.kt · Usuario.kt · Compra.kt · Cancelacion.kt · Registro.kt
AulaCursos.apk                 build de demostración
```

## Cómo correrlo

1. Android Studio (Ladybug o superior) y **JDK 17+**.
2. Abre la carpeta `AulaCursos/` como proyecto Gradle.
3. Coloca tu `google-services.json` en `AulaCursos/app/` (Firebase → configuración del proyecto).
4. Sincroniza Gradle y ejecuta en un emulador con API 26+.

> Sin `google-services.json` la app compila pero las pantallas que usan Firebase fallan.

## Pruebas

```bash
cd AulaCursos
./gradlew test          # Robolectric + unitarias
./gradlew connectedCheck # Compose UI Test en emulador
```

## Aprendizajes

- **Room + Firestore sin duplicar lógica**: el catálogo se lee siempre de Room; Firestore solo
  escribe y Room reacciona. Evita dos fuentes de verdad en la UI.
- **KSP en lugar de KAPT**: el build deja de compilar anotaciones en Java y baja el tiempo.
- **Informes PDF desde el dispositivo**: no hace falta backend para entregar un comprobante al alumno.

---

**Autor:** Carlos Ismael Campos Espinoza · [GitHub](https://github.com/iamisma326-cpu) · [Portafolio](https://ismadev-six.vercel.app)
