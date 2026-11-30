# Compilar y continuar el proyecto

Proyecto Android estándar con Gradle (Kotlin DSL), Jetpack Compose y Material 3.

## Requisitos

- JDK 17
- Android SDK con la plataforma 35 (`compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`)
- Android Studio (recomendado) o Gradle 8.9 mediante el wrapper incluido

## Abrir en Android Studio

1. Abre la carpeta raíz del repositorio (la que contiene `settings.gradle.kts`).
2. Deja que Gradle sincronice: descargará AGP 8.7.3, Kotlin 2.0.21 y las dependencias de Compose.
3. Ejecuta el módulo `app` en un dispositivo o emulador.

Si Android Studio no encuentra el SDK, crea `local.properties` en la raíz (no se sube al repo):

```properties
sdk.dir=/ruta/a/tu/Android/Sdk
```

## Compilar por línea de comandos

```bash
./gradlew assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease   # app/build/outputs/apk/release/app-release-unsigned.apk
```

En Linux/macOS puede ser necesario `chmod +x gradlew`.

## Firmar la versión de publicación

El APK de `apk/` está firmado con la clave de depuración (se instala y actualiza sin problema en
el mismo dispositivo, pero no sirve para Play Store). Para una versión propia:

```bash
keytool -genkeypair -v -keystore enforma.jks -alias enforma -keyalg RSA -keysize 2048 -validity 10000
apksigner sign --ks enforma.jks --out enforma-release.apk app/build/outputs/apk/release/app-release-unsigned.apk
```

Guarda `enforma.jks` y sus contraseñas fuera del repositorio: sin esa clave no se pueden publicar
actualizaciones del mismo paquete `com.example.enforma`.

## Versión

La versión se define en `app/build.gradle.kts`:

```kotlin
versionCode = 16
versionName = "3.4"
```

Sube `versionCode` en cada actualización que instales encima de la anterior.

## Estructura

```
app/src/main/java/com/example/enforma/
  MainActivity.kt, EnFormaApp.kt, MainViewModel.kt   punto de entrada y estado
  data/       modelos, catálogo de ejercicios, rutinas, almacenamiento (DataStore/JSON)
  ui/         pantallas Compose (inicio, entrenar, calendario, estadísticas, perfil, ...)
  util/       temporizadores, audio, notificaciones, calculadoras
```

## Copia de datos del usuario

La app guarda todo en el dispositivo (DataStore + archivos locales). En Perfil hay exportación e
importación de una copia JSON.
