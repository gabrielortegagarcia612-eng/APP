# Mi Bodega

Aplicación Android para administrar inventario por cuenta de usuario.

## Funciones implementadas

- Registro e inicio de sesión con Firebase Authentication (correo y contraseña).
- Perfil de usuario en Cloud Firestore.
- Inventario privado por usuario.
- Alta de productos con nombre, código y cantidad inicial.
- Consulta en tiempo real de productos.
- Búsqueda por código.
- Escaneo de códigos QR y de barras con CameraX y ML Kit.
- Vista de detalle, ajuste de existencias y eliminación con confirmación.
- Validación de campos y mensajes de error básicos.

## Requisitos de Firebase

El proyecto usa el Firebase configurado en `app/google-services.json`.

1. En Firebase Console, habilita **Authentication → Sign-in method → Email/Password**.
2. Crea o habilita **Cloud Firestore**.
3. Publica las reglas incluidas en `firestore.rules`.

Con Firebase CLI instalado y autenticado:

```bash
firebase login
firebase use mi-bodega-91bb3
firebase deploy --only firestore:rules
```

No publiques reglas abiertas como `allow read, write: if true`. Las reglas de este repositorio restringen los perfiles y productos al usuario autenticado propietario.

## Compilar

Abre el proyecto en Android Studio, espera la sincronización de Gradle y ejecuta la variante `app` / `debug`.

Desde una terminal:

```bash
./gradlew testDebugUnitTest assembleDebug
```

En Windows:

```bat
gradlew.bat testDebugUnitTest assembleDebug
```

La primera compilación requiere conexión a internet para descargar Gradle, Android SDK y dependencias.

## Permisos

La lectura de códigos solicita permiso de cámara al abrir la pantalla de escaneo. Si el usuario lo deniega, puede volver a habilitarlo desde los ajustes de Android.
