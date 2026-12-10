# Plan para Cursor: DogApp v2.0 con Firebase (Miniproyecto 2, Sprint 1)

Fuente de requisitos: `HU_miniproyectoDogApp_Pro2.pdf` (HU 0.1 a HU 5.0 + rúbrica).
Respeta siempre `.cursor/rules/estilo-clase.mdc` (Data Binding, nombres en español, `controladores()` / `observadorViewModel()`, prefijos `tv`, `et`, `btn`, `iv`, `fb`).

> **Importante:** este trabajo NO se hace todo de una vez ni se commitea desde aquí. Se entrega por paquetes, igual que en el Sprint del Miniproyecto 1, para que cada integrante haga su propio commit. Lee primero la sección 7 (manejo de commits del equipo) y sigue ese flujo para cada paquete.

---

## 0. Lo que YA está hecho (no repetir)

**Consola de Firebase**
- Proyecto: `DogApp` — ID `dogapp-ca265` — plan Spark (gratis), sin Analytics ni Gemini.
- App Android registrada: package `com.dogapp`.
- Authentication: proveedor **Correo electrónico/contraseña** habilitado.
- Firestore: base `(default)`, edición Standard, región `nam5`, modo producción.
- Reglas de Firestore publicadas:
  - Colección `citas`: leer y borrar solo si `request.auth != null`.
  - Crear y actualizar solo autenticado y con los campos `nombreMascota`, `raza`, `nombrePropietario`, `telefono`, `sintoma`, `imagen` (strings; nombreMascota ≤ 15, nombrePropietario ≤ 30, telefono ≤ 10). Se permiten campos extra (por ejemplo `turno`).
  - Cualquier otra colección está **cerrada**. Si necesitas otra colección, avisa para abrir la regla; no la crees sin eso porque fallará con `PERMISSION_DENIED`.

**Proyecto**
- `app/google-services.json` agregado.
- `gradle/libs.versions.toml`: `firebaseBom = "35.2.0"`, `googleServices = "4.6.0"`, librerías `firebase-bom`, `firebase-auth`, `firebase-firestore`, plugin `google-services`.
- `build.gradle.kts` (raíz): `alias(libs.plugins.google.services) apply false`.
- `app/build.gradle.kts`: plugin `google-services` + `platform(libs.firebase.bom)`, `libs.firebase.auth`, `libs.firebase.firestore`.
- **Primer paso tuyo:** hacer Gradle Sync y compilar (`./gradlew assembleDebug`). Si el plugin `google-services` 4.6.0 da problemas con AGP 9.4.1, súbelo a la última versión estable; no cambies la AGP.
- Estos cambios están **sin commit** en `develop` en la máquina de Camilo y forman parte del **Paquete 1** (sección 7). No los descartes con `git checkout`/`git restore`/`git clean`.

---

## 1. Dependencias que faltan (rúbrica RA-1)

Agregar al catálogo `libs.versions.toml` (usa las últimas versiones estables compatibles con AGP 9 y KSP `2.2.10-2.0.2`):
- **Hilt** (Dagger Hilt): plugin `com.google.dagger.hilt.android`, `hilt-android`, `hilt-compiler` con `ksp(...)`, `androidx.hilt:hilt-navigation-fragment` (o usar `by viewModels()` normal con `@AndroidEntryPoint`).
- **Pruebas**: `mockito-core`, `mockito-kotlin`, `kotlinx-coroutines-test`, `androidx.arch.core:core-testing` (para `InstantTaskExecutorRule`).
- **Quitar** cuando ya no se usen (criterio general “eliminar código sin funcionamiento”): `room-*` + `ksp(room-compiler)`, `androidx-biometric`. Lottie se puede mantener solo si se usa en el splash (HU 0.1).

Configurar Hilt:
- Crear `DogApp : Application()` con `@HiltAndroidApp` y registrarlo en `AndroidManifest.xml` (`android:name=".DogApp"`).
- `MainActivity` y todos los Fragments con `@AndroidEntryPoint`.
- Quitar del manifest `USE_BIOMETRIC`, `USE_FINGERPRINT` y `uses-feature fingerprint`. Mantener `INTERNET`.

---

## 2. Capa de datos (MVVM + Repository + Hilt)

### 2.1 Módulo Hilt `di/AppModule.kt`
Proveer como `@Singleton`:
- `FirebaseAuth.getInstance()`
- `FirebaseFirestore.getInstance()`
- `ApiService` (Retrofit, reutilizar `RetrofitClient` / `Constants`)

### 2.2 `model/Cita.kt`
Quitar anotaciones de Room. Modelo compatible con Firestore (constructor vacío = valores por defecto):
```kotlin
data class Cita(
    var id: String = "",          // id del documento Firestore
    val turno: Long = 0,          // número de turno visible (#1, #2…)
    val nombreMascota: String = "",
    val raza: String = "",
    val nombrePropietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    val imagen: String = ""
) : Serializable
```
Guardar en Firestore solo los campos de negocio + `turno` (no hace falta guardar `id` dentro del documento; se toma de `document.id`).

**Turno (HU 2.0 criterio 3):** antes era el ID autoincremental de Room. En Firestore: al crear, consultar `citas` ordenado por `turno` descendente con `limit(1)` y usar `max + 1` (1 si está vacío). No crear colección de contador (las reglas la bloquean).

### 2.3 `repository/AuthRepository.kt` (interfaz + implementación inyectada)
- `suspend fun login(email: String, password: String): Boolean` → `signInWithEmailAndPassword(...).await()`; `true` si éxito, `false` ante cualquier excepción.
- `suspend fun registrar(email: String, password: String): Boolean` → `createUserWithEmailAndPassword(...).await()`; `false` si ya existe (`FirebaseAuthUserCollisionException`) u otro error.
- `fun usuarioActual(): FirebaseUser?` y `fun logout()` (opcional).
- Usar `kotlinx-coroutines-play-services` para `.await()` (o `suspendCancellableCoroutine`).

### 2.4 `repository/CitaRepository.kt` (interfaz + implementación inyectada)
Reemplazar Room por Firestore, colección `"citas"` (constante en `utils/Constants`):
- `getListCita()` → `orderBy("turno", ASCENDING).get().await()` → mapear con `toObject(Cita::class.java)` y asignar `id = doc.id`.
- `saveCita(cita)` → calcular turno y `add(map)`.
- `updateCita(cita)` → `document(cita.id).set(map)` (o `update`), conservar `turno`.
- `deleteCita(cita)` → `document(cita.id).delete()`.
- `getRazas()` y `getImagenRaza(ruta)` → se mantienen con Retrofit (ya funcionan).
- Todo con `withContext(Dispatchers.IO)` como en clase.

Borrar `data/CitaDao.kt`, `data/CitaDB.kt` y `NAME_BD` de `Constants`.

---

## 3. ViewModels (Hilt)

Usar `@HiltViewModel class X @Inject constructor(repo: ...) : ViewModel()`. Si se necesitan strings, inyectar `@ApplicationContext` o exponer un evento/enum y que el Fragment resuelva el texto (mejor para tests). Actualizar la regla de Cursor `.cursor/rules/estilo-clase.mdc` para reflejar que ahora los ViewModel usan Hilt.

### `LoginViewModel`
- LiveData: `loginExitoso`, `registroExitoso`, `mensajeError` (evento de una sola vez), `progressState`.
- `login(email, password)` y `registrar(email, password)`.
- `camposValidos(email, password): Boolean` (ambos no vacíos) → habilita botones (fácil de testear).

### `CitaViewModel`
- Mantener la API actual (`getListCitas`, `getRazas`, `guardarCitaNueva`, `actualizarCita`, `eliminarCita`, `listCitas`, `listRazas`, `citaGuardada`, `citaActualizada`, `citaEliminada`, `mensaje`, `progressState`) pero contra el repositorio Firestore inyectado.

---

## 4. Vistas por Historia de Usuario

### HU 0.1 Splash (nuevo)
- `SplashFragment` como `startDestination` del `nav_graph`.
- Fondo azul oscuro, sin toolbar, ícono animado centrado (Lottie de un perro o animación XML) y texto blanco “DogApp” debajo.
- 5 s (corrutina con `delay(5000)` en `lifecycleScope`) → navegar a `loginFragment` con `popUpTo splashFragment inclusive=true` (atrás en Login sale de la app).

### HU 1.0 Login y Registro (reemplaza el biométrico)
- `fragment_login.xml`: quitar `lottieHuella`. Fondo gris oscuro, sin toolbar, imagen `img_dog_head` arriba a la derecha, título “DogApp” blanco bold con fuente `baloo2`.
- `TextInputLayout` outlined para Email (hint blanco “Email”, borde blanco con focus, `maxLength=40`, `inputType=textEmailAddress`).
- `TextInputLayout` outlined para Password (hint blanco “Password”, borde blanco, `inputType=numberPassword`, `maxLength=6`). Firebase exige mínimo 6 caracteres: con 6 dígitos funciona; si el usuario pone menos de 6, el registro falla y debe mostrar “Error en el registro”.
- Botón naranja redondeado “Login”: deshabilitado hasta llenar ambos campos; habilitado → texto blanco bold (usar `ColorStateList` como `texto_btn_guardar.xml`).
- Texto-botón blanco “Regístrate” abajo: misma regla de habilitado.
- Login OK → `homeFragment`; fallo → `Toast` “Login incorrecto”.
- Registro OK → `homeFragment`; fallo → `Toast` “Error en el registro”.
- La acción a Home ya tiene `popUpTo loginFragment inclusive` → atrás en Home sale de la app (HU 2.0 criterio 1). Verificarlo.
- Borrar strings `biometric_*` y `raw/fingerprint.json` si ya no se usan.

### HU 2.0 Home
- Lista desde Firestore (`CitaViewModel.getListCitas()`), turno mostrado `#${cita.turno}`.
- Item: imagen circular, nombre, síntoma, turno arriba a la derecha (ya existe `item_cita.xml`, revisar).
- FAB rosado `#F05861` → Nueva Cita; clic en item → Detalle (pasar la `Cita` con `id` de Firestore).

### HU 3.0 Nueva Cita
- Ya implementada con Room: cambiar solo el guardado a Firestore. Verificar: nombre ≤ 15, propietario ≤ 30, teléfono solo números ≤ 10, `AutoCompleteTextView` de razas con Retrofit (umbral 2 letras), spinner de síntomas quemados con “Síntomas” por defecto, “Selecciona un síntoma” si no elige, botón “Guardar Cita” habilitado solo con los 4 campos, imagen por raza desde `dog.ceo`.
- Al guardar → volver a Home y ver la cita.

### HU 4.0 Detalle
- Mostrar `#${turno}`. FAB eliminar (rosado, inferior izquierda) borra en Firestore y navega a Home. El diálogo de confirmación actual es opcional según la HU; se puede mantener.
- FAB editar (azul oscuro, inferior derecha) → Editar Cita pasando la `Cita` con `id`.
- Flecha atrás → Home.

### HU 5.0 Editar Cita
- Precargar datos, mismas validaciones que HU 3.0, botón “Editar Cita”.
- `actualizarCita` en Firestore con nueva imagen según la raza → navegar a Home (`popUpTo homeFragment`).
- Flecha atrás → Detalle.

---

## 5. Pruebas unitarias (≥ 50 % de los métodos de cada ViewModel)

En `app/src/test/java/com/dogapp/`:
- `LoginViewModelTest`: mock de `AuthRepository` con Mockito; probar `login` éxito/fallo, `registrar` éxito/fallo, `camposValidos`.
- `CitaViewModelTest`: mock de `CitaRepository`; probar `getListCitas`, `guardarCitaNueva` (éxito y error de imagen), `actualizarCita`, `eliminarCita`, `getRazas`.
- Usar `InstantTaskExecutorRule` y `Dispatchers.setMain(StandardTestDispatcher())` / `runTest`.
- Por esto los repositorios deben ser **interfaces inyectadas**, no creadas dentro del ViewModel.

---

## 6. Limpieza: el proyecto final NO debe tener código antiguo (criterio general)

Al terminar, el proyecto no debe tener **nada** de SQLite/Room, ni de autenticación biométrica/huella, ni código o recursos que no se usen. Esto se revisó sobre el código actual de `D:\DogApp`; abajo está la lista exacta y en qué paquete (sección 7) se quita cada cosa. Cada archivo que se borre debe aparecer en las instrucciones de “borrar a mano” del zip de ese paquete.

### 6.1 SQLite / Room (Paquete 2)
- `app/build.gradle.kts`: quitar `implementation(libs.androidx.room.runtime)`, `implementation(libs.androidx.room.ktx)` y `ksp(libs.androidx.room.compiler)`.
- `gradle/libs.versions.toml`: quitar la versión `room` y las librerías `androidx-room-runtime`, `androidx-room-ktx`, `androidx-room-compiler`.
- **Mantener** el plugin `ksp`: lo usa Hilt (`hilt-compiler`). Si al final nada usa KSP, quitarlo también del catálogo y de los dos `build.gradle.kts`.
- Borrar `app/src/main/java/com/dogapp/data/CitaDao.kt`, `data/CitaDB.kt` y la carpeta `data/`.
- `model/Cita.kt`: quitar `@Entity`, `@PrimaryKey` y los imports `androidx.room.*`.
- `utils/Constants.kt`: quitar `NAME_BD = "dogapp.db"` y poner la constante de la colección `citas`.
- `repository/CitaRepository.kt`: quitar `citaDao`, `CitaDB.getDatabase(...)` y los imports de `data`.
- Donde se muestre el turno como `#${cita.id}` (detalle y `CitaViewHolder`), cambiarlo a `#${cita.turno}`: el `id` ahora es el `String` de Firestore.

### 6.2 Biometría / huella (Paquete 1)
- `app/build.gradle.kts`: quitar `implementation(libs.androidx.biometric)`.
- `gradle/libs.versions.toml`: quitar la versión `biometric` y la librería `androidx-biometric`.
- `AndroidManifest.xml`: quitar `USE_BIOMETRIC`, `USE_FINGERPRINT` (con su `maxSdkVersion`) y `<uses-feature android:hardware.fingerprint>`. Dejar `INTERNET`.
- `LoginFragment.kt`: quitar `autenticar()`, `mensajeBiometria()`, el `BiometricPrompt` y los imports `androidx.biometric.*` y `ContextCompat`.
- `fragment_login.xml`: quitar el `LottieAnimationView` con id `lottieHuella`.
- Borrar `app/src/main/res/raw/fingerprint.json` (y la carpeta `raw/` si queda vacía).
- `values/strings.xml`: quitar `fingerprint_content_description`, `biometric_title`, `biometric_subtitle`, `biometric_negative`, `biometric_none_enrolled`, `biometric_no_hardware`, `biometric_hw_unavailable` y `biometric_unavailable`.
- `values/dimens.xml` **y** `values-sw600dp/dimens.xml`: quitar `fingerprint_size` y `fingerprint_margin_bottom`.
- `LoginViewModel.kt`: quitar `autenticado` y `loginCorrecto()`; se reemplazan por el login con Firebase.
- **Lottie:** hoy solo se usa para la huella. Si el Splash (HU 0.1) usa una animación Lottie nueva, se deja la dependencia. Si no, quitar `lottie` del catálogo y de `app/build.gradle.kts`.

### 6.3 Código y recursos que ya no se usan (encontrados en el proyecto actual)
- `viewmodel/CitaViewModel.kt` (Paquete 2): `saveCita()`, `deleteCita()` y `updateCita()` no los llama ninguna vista. Las pantallas usan `guardarCitaNueva()`, `eliminarCita()` y `actualizarCita()`. Borrar los tres duplicados (no cuentan para el 50 % de tests si no existen).
- Carpetas vacías `app/src/main/java/com/dogapp/ui/home` y `ui/login` (Paquete 1): borrarlas. El estilo de la clase usa `view/`.
- `res/drawable/ic_launcher_background.xml` (Paquete 1): ningún recurso lo referencia (el ícono usa `@color/launcher_background`). Borrarlo.
- Plantillas de Android Studio `test/java/com/dogapp/ExampleUnitTest.kt` y `androidTest/java/com/dogapp/ExampleInstrumentedTest.kt` (Paquete 1): borrarlas cuando existan los tests reales.
- `DetailCitaFragment.kt` (Paquete 4): los imports `AlertDialog` y `ContextCompat` sí se usan mientras exista el diálogo de confirmación; si se quita el diálogo, quitar también esos imports y los strings `eliminar_cita`, `confirmar_eliminar`, `eliminar` y `cancelar` si quedan sin uso.
- Cualquier string, color, dimen, drawable o import que quede sin uso después de cada paquete.

### 6.4 Verificación de limpieza (cada paquete y al final)
1. En la raíz del proyecto, esto **no debe devolver nada** (fuera de `build/`):
   ```
   git grep -niE "room|sqlite|dogapp\.db|CitaDao|CitaDB|NAME_BD|biometric|fingerprint|huella|lottieHuella" -- app gradle build.gradle.kts
   ```
   (Si se mantiene Lottie para el Splash, `lottie` puede aparecer solo en el Splash y en Gradle.)
2. En Android Studio: **Code → Inspect Code** y **Refactor → Remove Unused Resources** (revisar la lista antes de aceptar), y quitar los imports sin uso (**Optimize Imports**).
3. `./gradlew lint` sin avisos de `UnusedResources` ni `UnusedIds` nuevos.
4. `./gradlew assembleDebug` y `./gradlew testDebugUnitTest` pasan.

### 6.5 Otros
- Actualizar `README.md`: HU 1.0 ahora es login con Firebase Auth (no biometría), la persistencia es Firestore (no Room/SQLite) y se usa Hilt.
- No hacer commits después de la fecha de entrega (16 dic 2026, 6:30 p.m.).

## 7. Manejo de commits del equipo (obligatorio)

La rúbrica (RA-3) pide que en GitHub se vea el trabajo de todos. Se sigue el mismo flujo del Miniproyecto 1: **Cursor desarrolla cada paquete en la máquina de Camilo, lo entrega en un `.zip` y otro integrante lo pega en su copia y hace el commit con su usuario.**

### 7.1 Equipo y rama
- Rama de trabajo: `develop` (Nel10 / Shannel Bejarano luego hace el PR `develop` → `master`).
- Integrantes (autores de git del Miniproyecto 1):
  - Camilo Hurtado — `KmilOP` (máquina donde corre Cursor)
  - Jorge Ramos — `Ramos-Jorge`
  - Sebastián Cardona — `SebastianJSAC`
  - Shannel Bejarano — `Nel10`

### 7.2 Paquetes (mismo reparto por historia que en el Miniproyecto 1; Camilo puede cambiarlo)
Se hacen **en orden**, uno a la vez, porque cada uno depende del anterior.

| Paquete | Contenido | Lo commitea | Mensaje sugerido |
|---|---|---|---|
| 1 | Configuración Firebase (ya hecha, sin commit) + Hilt base (`DogApp` Application, `AppModule`, `@AndroidEntryPoint`) + `AuthRepository` + **HU 0.1 Splash** + **HU 1.0 Login/Registro con Firebase** (quitar biométrico) + limpieza 6.2 y lo del Paquete 1 en 6.3 + `LoginViewModelTest` | Camilo (`KmilOP`), directamente en su máquina, sin zip | `HU-0.1 y HU-01: Splash y login con Firebase Auth` |
| 2 | `Cita` sin Room + `CitaRepository` con Firestore (los 4 métodos, para que el proyecto compile sin Room; el cálculo de turno queda para el Paquete 3) + limpieza 6.1 (quitar Room/SQLite) + métodos duplicados del `CitaViewModel` (6.3) + **HU 2.0 Home** desde Firestore mostrando el turno + tests de `getListCitas` | Jorge (`Ramos-Jorge`) | `HU-02: Listar citas desde Firestore` |
| 3 | **HU 3.0 Nueva Cita** guardando en Firestore (cálculo de turno) + tests de `guardarCitaNueva` y `getRazas` | Sebastián (`SebastianJSAC`) | `HU-03: Guardar cita en Firestore` |
| 4 | **HU 4.0 Detalle** y **HU 5.0 Editar** con Firestore (eliminar/actualizar por `id`) + tests de `eliminarCita` y `actualizarCita` + lo del Paquete 4 en 6.3 + verificación de limpieza 6.4 completa + README | Shannel (`Nel10`) | `HU-04 y HU-05: Detalle y edición con Firestore` |

Entre todos los paquetes deben quedar cubiertos con test al menos el 50 % de los métodos de cada ViewModel (sección 5).

### 7.3 Flujo para cada paquete
1. **Partir de `develop` actualizado:** `git pull` en `develop` (Camilo avisa cuando el compañero anterior ya subió su commit). Revisar que el commit anterior quedó bien y que el proyecto compila.
2. **Desarrollar solo lo del paquete** y compilar (`./gradlew assembleDebug` y `testDebugUnitTest`). Probar en el emulador.
3. **Paquete 1:** no hay zip. Dejar los cambios listos sin commit y decirle a Camilo que haga el commit y push con el mensaje sugerido. No commitear tú.
4. **Paquetes 2 a 4:** crear `C:\Users\Cookie\Downloads\DogApp-<HU>.zip` (por ejemplo `DogApp-HU2.zip`) con **solo** las carpetas/archivos que cambiaron, con su ruta desde la raíz del proyecto: `app/`, y además `gradle/`, `build.gradle.kts` o `gradle.properties` solo si cambiaron.
   - Nunca incluir: `.cursor/`, `PLAN_CURSOR_FIREBASE.md`, `build/`, `app/build/`, `.gradle/`, `.idea/`, `.kotlin/`, `local.properties`.
5. **Archivos borrados:** sobrescribir con el zip **no borra** archivos. Si el paquete elimina archivos (por ejemplo `data/CitaDao.kt`, `data/CitaDB.kt`, `raw/fingerprint.json`), listar en las instrucciones las rutas exactas que el compañero debe borrar a mano antes de commitear.
6. **Dejar la copia de Camilo limpia:** después de crear el zip, devolver la copia local al último commit de `develop` (descartar solo los cambios de ese paquete) para que no quede nada pendiente de commit en la máquina de Camilo. Nunca descartar `.cursor/` ni este plan.
7. **Darle a Camilo las instrucciones para el compañero**, en este orden:
   1. Hacer pull de `develop`.
   2. Descomprimir el zip **sobre la raíz del proyecto** (donde están `app`, `gradle` y `build.gradle.kts`) y aceptar sobrescribir. Si Windows crea una carpeta `DogApp-HU…`, copiar lo de adentro a la raíz, no dejarlo en una subcarpeta. No soltar `.kt` sueltos en la raíz.
   3. Borrar a mano los archivos listados en el paso 5, si los hay.
   4. Sincronizar Gradle en Android Studio y compilar.
   5. Hacer commit con el mensaje sugerido y push a `develop`. No commitear `.cursor/`.
   - Incluir un resumen corto de cómo queda la pantalla para que el compañero pueda explicarla en la sustentación.
8. **Esperar** a que Camilo diga que el compañero ya subió el commit (“haz pull y revisa”) antes de empezar el siguiente paquete.

### 7.4 Reglas generales
- No hacer `git commit` ni `git push` desde Cursor salvo que Camilo lo pida explícitamente.
- `app/google-services.json` **sí** va en el repositorio (en el Paquete 1) para que todos los integrantes puedan compilar.
- Nadie commitea después del 16 de diciembre de 2026 a las 6:30 p.m.

---

## 8. Verificación final
1. `./gradlew assembleDebug` y `./gradlew testDebugUnitTest` sin errores.
2. En emulador: registrar `prueba@dogapp.com` / `123456` → debe llegar a Home y aparecer en Firebase Console > Authentication > Usuarios.
3. Repetir registro con el mismo correo → Toast “Error en el registro”.
4. Login con contraseña errónea → “Login incorrecto”.
5. Crear, ver, editar y eliminar una cita, y comprobar cada cambio en Firestore > Datos > `citas`.
6. Botón atrás en Login y en Home sale al escritorio.
