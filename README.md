# TripApp

TripApp es una aplicación móvil diseñada para ayudarte a planificar y organizar tus viajes. Te permite gestionar tus itinerarios de viaje y potencialmente invitar a otros a unirse a tus aventuras.

---
> *Salta rápidamente a una sección:*
>
> - [🚀 Empezando](#-empezando)
> - [✨ Funcionalidades](#-funcionalidades)
> - [🛡️ Permisos](#-permisos)
> - [📚 Resumen de la Documentación](#-documentación)
>   - [🏛️ Arquitectura (MVVM)](#️-arquitectura-mvvm-model-view-viewmodel)
>   - [🧩 Clases Clave y Responsabilidades](#-clases-clave-y-responsabilidades)
>   - [💾 Estructuras de Datos y Flujo](#-estructuras-de-datos-y-flujo)

---

## ✨ Funcionalidades

*   **Planificación de Viajes:** Crea y gestiona fácilmente tus itinerarios de viaje.
*   **Invitaciones de Usuarios:** Comparte tus planes de viaje e invita a amigos a unirse mediante enlaces web o enlaces personalizados de la aplicación.
*   **Información Organizada:** Mantén todos los detalles de tu viaje en un solo lugar.
*(¡Más funcionalidades se detallarán a medida que la aplicación evolucione!)*

## 🛡️ Permisos

Esta aplicación solicita los siguientes permisos:

*   `android.permission.INTERNET`: Requerido para acceder a servicios en línea, potencialmente para obtener información de viajes, datos de mapas o comunicarse con un servidor backend para compartir y sincronizar viajes.
*   `android.permission.ACCESS_NETWORK_STATE`: Permite a la aplicación verificar el estado de la conectividad de red. Esto ayuda a proporcionar una mejor experiencia de usuario al manejar con gracia situaciones donde el acceso a internet no está disponible.

## 🚀 Empezando

Esta guía te ayudará a tener el proyecto TripApp funcionando en tu máquina local para fines de desarrollo y prueba.

### Prerrequisitos

Antes de comenzar, asegúrate de tener instalado lo siguiente:

*   **Android Studio:** Se recomienda la última versión estable. Descárgalo desde [developer.android.com/studio](https://developer.android.com/studio).
*   **Java Development Kit (JDK):** Se requiere JDK 17 o más reciente para las versiones recientes del Android Gradle Plugin. Android Studio usualmente viene con un JDK embebido, que te pedirá usar.
*   **Git:** Para clonar el repositorio. Descárgalo desde [git-scm.com](https://git-scm.com/).
*   **(Opcional) Cuenta de Firebase y Configuración:**
    *   Para usar funciones como la sincronización de bases de datos en tiempo real y la autenticación, necesitarás un proyecto de Firebase.
    *   Deberás reemplazar el archivo `app/google-services.json` de marcador de posición con tu propio archivo de configuración de tu proyecto de Firebase.
*   **(Opcional) Cuenta de Supabase y Configuración:**
    *   Para funciones de almacenamiento de archivos (como tarjetas de embarque), necesitarás un proyecto de Supabase.
    *   Los detalles de configuración para Supabase. Puede que necesites actualizar estos con las credenciales de tu proyecto de Supabase.

### Instrucciones de Configuración y Compilación

1.  **Clona el Repositorio:**
    Abre tu terminal o línea de comandos y clona el proyecto en tu máquina local:
    ```bash
    git clone https://github.com/ArielDoFi/TripApp.git TripApp
    cd TripApp
    ```

2.  **Abre en Android Studio:**
    *   Inicia Android Studio.
    *   Selecciona "Open" (o "Open an Existing Project").
    *   Navega al directorio `TripApp` clonado y selecciónalo.

3.  **Sincronización de Gradle:**
    *   Android Studio comenzará automáticamente a sincronizar el proyecto con Gradle. Este proceso puede tardar unos minutos mientras descarga las dependencias.
    *   Si se te solicita, acepta usar la versión recomendada del Gradle wrapper.
    *   Monitorea la ventana de salida "Build" por cualquier error.

4.  **Configuración de Firebase:**
    *   Si tienes tu propio proyecto de Firebase:
        *   Ve a la consola de tu proyecto de Firebase.
        *   Añade una aplicación Android a tu proyecto, usando `com.ariel.tripapp` como el nombre del paquete (o como esté definido en el `applicationId` de tu `app/build.gradle.kts`).
        *   Descarga el archivo `google-services.json`.
        *   Coloca este archivo en el directorio `app/` del proyecto, reemplazando el marcador de posición existente si lo hay.

5.  **Configuración de Supabase:**
    *   Localiza el código de inicialización del cliente de Supabase (probablemente en un archivo como `data/supabase/SupabaseClient.kt`).
    *   Actualiza la URL de Supabase y la clave API pública anónima con las credenciales de tu proyecto. Podría verse algo así:
        ```kotlin
        // En un archivo como data/supabase/SupabaseClient.kt
        // object SupabaseClient {
        //     private const val SUPABASE_URL = "YOUR_SUPABASE_URL"
        //     private const val SUPABASE_ANON_KEY = "YOUR_SUPABASE_ANON_KEY"
        //
        //     val client = createSupabaseClient(
        //         supabaseUrl = SUPABASE_URL,
        //         supabaseKey = SUPABASE_ANON_KEY
        //     ) {
        //         // ... other configurations
        //     }
        // }
        ```
    *   Asegúrate de que estén configurados correctamente para que el almacenamiento de Supabase funcione.

6.  **Compila el Proyecto:**
    *   Una vez que la sincronización de Gradle esté completa y las configuraciones estén establecidas, puedes compilar el proyecto:
        *   Desde el menú de Android Studio: `Build > Make Project`.
        *   O, usando el Gradle wrapper en la terminal (desde el directorio raíz del proyecto):
            ```bash
            ./gradlew build
            ```
            (En Windows, usa `gradlew.bat build`)

7.  **Ejecuta la Aplicación:**
    *   Selecciona un dispositivo de destino (emulador o dispositivo Android físico conectado vía USB con la depuración habilitada).
    *   Haz clic en el botón "Run 'app'" (el ícono de reproducción verde) en Android Studio.
    *   Alternativamente, usa `Build > Run 'app'`.

### Solución de Problemas (Problemas Comunes)
*   **Desajuste de Versión de JDK:** Asegúrate de que Android Studio esté configurado para usar una versión de JDK compatible (Project Structure > SDK Location > Gradle Settings).
*   **Dependencias Faltantes:** Si la sincronización de Gradle falla, revisa la ventana "Build" por mensajes sobre dependencias faltantes. Puede que necesites asegurarte de que tu máquina tenga acceso a internet o revisar problemas del repositorio.
*   **`google-services.json` no encontrado/parseado:** Si ves errores relacionados con este archivo, asegúrate de que esté colocado correctamente en el directorio `app/` y no esté corrupto.
*   **Problemas de Clave API (Firebase/Supabase):** Si las funciones relacionadas con estos servicios no funcionan, verifica dos veces que tus claves API y configuraciones de proyecto estén correctamente establecidas en la aplicación.

---

## 📚 Documentación

### 🏛️ Arquitectura: MVVM (Model-View-ViewModel)

Esta aplicación emplea el patrón arquitectónico **Model-View-ViewModel (MVVM)**, un estándar ampliamente adoptado en el desarrollo moderno de Android. MVVM promueve una clara separación de responsabilidades, lo que lleva a un código base más organizado, comprobable y mantenible.

Los componentes centrales de MVVM en este proyecto son:

#### **Vista (Capa de UI)**
*   **Implementación:** Construida enteramente con **Jetpack Compose**, un moderno kit de herramientas de UI declarativo para Android.
*   **Rol:** Responsable de renderizar la interfaz de usuario. Las funciones Composable observan los cambios de datos expuestos por los ViewModels y actualizan la UI reactivamente. También capturan la entrada del usuario y delegan el manejo a los ViewModels.
*   **Ejemplo (Estructura conceptual de una pantalla Composable):**
    ```kotlin
    // ui/home/ui/HomeScreen.kt (Conceptual)
    @Composable
    fun HomeScreen(vm: HomeViewModel = hiltViewModel(), navController: NavController) {
        val trips by vm.trips.observeAsState(emptyList())
        // ... UI para mostrar 'trips' y acciones ...
        Button(onClick = { vm.onAlgunaAccion() }) { Text("Acción Ejemplo") }
    }
    ```

#### **ViewModel**
*   **Rol:** Actúa como un puente entre la Vista (UI) y el Modelo (Capa de Datos). Prepara y gestiona datos relacionados con la UI, maneja interacciones del usuario y contiene la lógica de presentación. Los ViewModels no tienen referencias directas a las Vistas; en su lugar, exponen datos mediante flujos observables (LiveData o Kotlin Flows).
*   **Características Clave:**
    *   Consciente del ciclo de vida: Típicamente limitado al ciclo de vida de una pantalla o un gráfico de navegación.
    *   Usa `viewModelScope` para lanzar coroutines.
    *   Las dependencias (como Repositories) se inyectan usando **Hilt**.
*   **Ejemplo (`HomeViewModel.kt` - simplificado):**
    ```kotlin
    // com.ariel.tripapp.ui.home.ui.HomeViewModel.kt
    @HiltViewModel
    class HomeViewModel @Inject constructor(
        private val tripRepository: TripRepository,
        private val sessionManager: SessionManager
        // ... otros repositorios o dependencias omitidas ...
    ) : ViewModel() {
        val trips: LiveData<List<Trip>> = sessionManager.userIdFlow.filterNotNull()
            .flatMapLatest { uid -> tripRepository.getTripsByUserFlow(uid) }.asLiveData()

        fun deleteTrip(trip: Trip) {
            viewModelScope.launch {
                tripRepository.deleteTripCascade(trip)
                // ... manejo de errores/UI feedback omitido ...
            }
        }
        // ... (otras funciones omitidas por brevedad) ...
    }
    ```

#### **Modelo (Capa de Datos)**
El Modelo es responsable de todas las operaciones relacionadas con los datos, incluyendo la obtención, almacenamiento y gestión de la lógica de negocio en torno a los datos. Se compone de varios subcomponentes:

*   **Repositories (p. ej., `TripRepository.kt`, `UserRepository.kt`)**
    *   **Rol:** Actúan como una única fuente de verdad para los datos de la aplicación. Abstraen las fuentes de datos (base de datos local, APIs remotas) de los ViewModels, proporcionando una API limpia para el acceso a los datos.
    *   **Funcionalidad:** Manejan la lógica de obtención de datos, estrategias de caché y deciden si recuperar datos de fuentes locales o backends remotos. A menudo exponen datos usando Kotlin Flows o LiveData.
    *   **Ejemplo (`TripRepository.kt` - método simplificado):**
        ```kotlin
        // com.ariel.tripapp.data.repository.TripRepository.kt
        @Singleton
        class TripRepository @Inject constructor(
            private val tripDao: TripDao,
            private val tripFirebase: TripFirebaseService
            // ... otras dependencias (DAOs, Firebase services) ...
        ) {
            fun getTripsByUserFlow(userId: Int): Flow<List<Trip>> = tripDao.getTripsForUserFlow(userId)

            suspend fun insertTrip(trip: Trip): Long {
                // ... lógica para guardar en tripFirebase y luego en tripDao ...
                return tripDao.insertTrip(trip) // Ejemplo simplificado
            }
            // ... (otras operaciones de datos omitidas) ...
        }
        ```

*   **Fuentes de Datos:**
    *   **Base de Datos Room (`AppDatabase.kt`):**
        -   **Propósito:** Proporciona persistencia local para datos estructurados, permitiendo el acceso sin conexión y un mejor rendimiento.
        -   **Componentes:**
            -   **Entities (p. ej., `Trip.kt`):** Data classes de Kotlin anotadas con `@Entity` que definen el esquema de las tablas de la base de datos. (Ver sección `Estructuras de Datos y Flujo` para un ejemplo).
            -   **DAOs (Data Access Objects) (p. ej., `TripDao.kt`):** Interfaces o clases abstractas anotadas con `@Dao`. Definen métodos (usando anotaciones como `@Query`, `@Insert`, `@Update`, `@Delete`) para interactuar con las tablas de la base de datos.
        -   **Ejemplo (`TripDao.kt` - consulta simplificada):**
            ```kotlin
            // com.ariel.tripapp.data.dao.TripDao.kt
            @Dao
            interface TripDao {
                @Insert(onConflict = OnConflictStrategy.REPLACE)
                suspend fun insertTrip(trip: Trip): Long

                @Query("SELECT * FROM trips WHERE tripId = :tripId")
                suspend fun getTripById(tripId: Int): Trip?

                @Query("SELECT * FROM trips INNER JOIN user_trip_cross_ref ON trips.tripId = user_trip_cross_ref.tripId WHERE user_trip_cross_ref.userId = :userId")
                fun getTripsForUserFlow(userId: Int): Flow<List<Trip>>
                // ... (otras consultas omitidas por brevedad) ...
            }
            ```
        -   **Definición de la Base de Datos (`AppDatabase.kt`):**
            ```kotlin
            // com.ariel.tripapp.data.database.AppDatabase.kt
            @Database(entities = [User::class, Trip::class /*, ... otras entidades ...*/], version = 1, exportSchema = false)
            @TypeConverters(Converters::class)
            abstract class AppDatabase : RoomDatabase() {
                abstract fun tripDao(): TripDao
                abstract fun userDao(): UserDao // Ejemplo
                // ... (otros DAOs omitidos) ...
                // El Companion object para el singleton es estándar y se omite aquí por brevedad.
            }
            ```

    *   **Firebase:**
        -   **Rol:** Sirve como el backend principal en la nube.
        -   **Servicios Usados:**
            -   **Firestore:** Para almacenar y sincronizar datos en tiempo real entre dispositivos.
        -   **Interacción:** Típicamente a través de clases de servicio dedicadas (p. ej., `TripFirebaseService`) que encapsulan las llamadas al SDK de Firebase.

    *   **Supabase:**
        -   **Rol:** Utilizado para necesidades específicas de backend, principalmente **almacenamiento de archivos** (p. ej., imágenes subidas por el usuario para viajes, tarjetas de embarque, documentos de itinerario).
        -   **Interacción:** Mediante un `StorageService` que maneja las subidas y descargas.

*   **Servicios/Repositorios de Sincronización (p. ej., `TripSyncRepository`, `UserSyncRepository`):**
    *   **Rol:** Estos son componentes críticos responsables de orquestar el flujo de datos bidireccional y la sincronización entre la base de datos local Room y las fuentes de datos en la nube (Firebase).
    *   **Funcionalidad:**
        -   Escuchan los cambios en la base de datos local (p. ej., mediante flujos reactivos de Room o disparadores específicos) y envían estos cambios a Firebase.
        -   Se suscriben a los cambios en Firebase y actualizan la base de datos local Room correspondientemente.
        -   Pueden manejar estrategias de resolución de conflictos si los datos se modifican concurrentemente.
    *   **Implementación:** A menudo se inyectan en componentes conscientes del ciclo de vida como `MainActivity` o ViewModels específicos para iniciar procesos de sincronización.
    *   **Ejemplo (Conceptual - cómo los usa `MainActivity`):**
        ```kotlin
        // MainActivity.kt (Conceptual para Sincronización)
        // @Inject lateinit var tripSync: TripSyncRepository
        // @Inject lateinit var userSync: UserSyncRepository
        // ...
        lifecycleScope.launch {
            try {
                // userSync.pullFromCloud() // Sincronización inicial de datos del usuario
                // val userId = sessionManager.userIdFlow.filterNotNull().first()
                // tripSync.syncTripsAndRelatedDataForUser(userId) // Sincronizar viajes
                // ... (sincronizar otros datos y configurar listeners omitido) ...
                println("Sincronización inicial completada (lógica detallada omitida).")
            } catch (e: Exception) { /* ... manejo de errores ... */ }
        }
        ```

#### **Inyección de Dependencias con Hilt**
*   **Rol:** Hilt (construido sobre Dagger) se utiliza para gestionar dependencias en toda la aplicación, simplificando la DI y reduciendo el código repetitivo.
*   **Uso:**
    *   `@HiltAndroidApp` en la clase Application (p. ej., `TripApp.kt`).
    *   `@AndroidEntryPoint` en Activities (p. ej., `MainActivity`) y Fragments.
    *   `@HiltViewModel` en ViewModels.
    *   `@Inject constructor` para proveer dependencias.
    *   `@Module` y `@Provides` para definir enlaces para interfaces o clases que Hilt no puede construir automáticamente (p. ej., instancias de bases de datos, servicios de Firebase).
*   **Ejemplo (Hilt en `MainActivity.kt`):**
    ```kotlin
    // com.ariel.tripapp.MainActivity.kt (Ejemplo de Hilt)
    @AndroidEntryPoint
    class MainActivity : ComponentActivity() {
        @Inject lateinit var tripSync: TripSyncRepository // Inyección de dependencia
        @Inject lateinit var sessionManager: SessionManager // Otra inyección
        // ... (onCreate y el resto de la clase omitidos por brevedad) ...
    }
    ```

Este desglose detallado con ejemplos de código ilustrativos (aunque a veces simplificados) debería proporcionar una comprensión mucho más clara de la arquitectura MVVM implementada en TripApp.

### 🧩 Clases Clave y Responsabilidades

A continuación, se presenta un desglose de las clases y componentes principales que constituyen la aplicación TripApp, junto con sus responsabilidades principales y fragmentos de código ilustrativos.

<br>

#### `MainActivity.kt`
> **Punto de Entrada y Configuración Principal**
> `MainActivity` sirve como el punto de entrada principal de la aplicación después de la pantalla de bienvenida. Es responsable de configurar el contenido principal de la UI usando Jetpack Compose, inicializar servicios esenciales como la sincronización de datos y manejar los enlaces profundos entrantes.

```kotlin
// com.ariel.tripapp.MainActivity.kt
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var sessionManager: SessionManager
    // ... (otras inyecciones importantes omitidas por brevedad) ...

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ... (lógica de deep link y sincronización inicial omitida, referirse a sección Arquitectura) ...
        setContent {
            TripAppTheme { AppNavigation(/* ... */) }
        }
    }
    // ... (otros métodos como onNewIntent omitidos) ...
}
```
**Responsabilidades Clave:**
*   Configura la UI principal usando `AppNavigation`.
*   Inicia y gestiona el proceso de sincronización de datos inicial con Firebase mediante `SyncRepositories`.
*   Maneja enlaces profundos para navegar a los usuarios a contenido específico (p. ej., un viaje compartido).
*   Usa Hilt (`@AndroidEntryPoint`, `@Inject`) para la gestión de dependencias.

---
#### `AppNavigation.kt`
> **Centro de Navegación**
> Esta función Composable define todo el gráfico de navegación de la aplicación usando Jetpack Navigation Compose. Mapea rutas (cadenas) a diferentes pantallas Composable y gestiona la pila de navegación.

```kotlin
// com.ariel.tripapp.navigation.AppNavigation.kt
@Composable
fun AppNavigation(tripIdFromLink: Int?, initMutex: Mutex) {
    val navController = rememberNavController()
    // ... (lógica de manejo de deep link omitida por brevedad) ...
    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") { SplashScreen(navController, hiltViewModel()) }
        composable("home") { HomeScreen(hiltViewModel(), navController) }
        composable("trip/{tripId}") { TripScreen(navController, it.arguments?.getInt("tripId")?:0, hiltViewModel()) }
        // ... (otras rutas omitidas) ...
    }
}
```
**Responsabilidades Clave:**
*   Define todas las rutas de navegación y sus correspondientes pantallas Composable.
*   Gestiona el `NavController` para navegar entre pantallas.
*   Maneja el paso de argumentos entre pantallas (p. ej., `tripId` para `TripScreen`).
*   Se integra con Hilt para inyectar ViewModels en las pantallas (`hiltViewModel()`).
*   Coordina la navegación por enlace profundo una vez que el usuario está autenticado y los datos iniciales están listos.

---
#### `SessionManager.kt`
> **Gestión de Sesión de Usuario**
> `SessionManager` es responsable de gestionar el estado de sesión del usuario actual, típicamente usando Jetpack DataStore para la persistencia. Proporciona flujos reactivos (Flows) para el ID de usuario y otros datos de sesión.

```kotlin
// com.ariel.tripapp.ui.login.data.session.SessionManager.kt
@Singleton
class SessionManager @Inject constructor(@ApplicationContext context: Context) {
    companion object { private val KEY_USER_ID = intPreferencesKey("user_id") /* ... */ }

    val userIdFlow: Flow<Int?> = context.dataStore.data.map { it[KEY_USER_ID] }
    // ... (userNameFlow y otros flujos omitidos) ...

    suspend fun saveSession(userId: Int, userName: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_ID] = userId
            // ... (guardar userName omitido) ...
        }
    }
    // ... (clearSession y otros métodos omitidos) ...
}
```
**Responsabilidades Clave:**
*   Persiste y recupera información de la sesión del usuario (ID de usuario, nombre, etc.) usando DataStore.
*   Proporciona `Flow`s para observar cambios en el estado de la sesión de forma reactiva en toda la aplicación.
*   Ofrece métodos para guardar y borrar datos de la sesión.

---
#### **ViewModels (p. ej., `HomeViewModel.kt`, `TripViewModel.kt`)**
> **Lógica de UI y Preparación de Datos**
> Los ViewModels sirven como conexión entre la UI (pantallas Composable) y la capa de datos (Repositories). Obtienen datos, gestionan el estado de la UI y manejan las interacciones del usuario para sus respectivas pantallas.
> (Consulta el ejemplo de ViewModel en la sección de **Arquitectura** para un fragmento de código detallado.)

**Responsabilidades Clave:**
*   Obtener datos de los Repositories requeridos por la UI.
*   Exponer el estado de la UI (datos, estado de carga, errores) como flujos observables (`LiveData`, `StateFlow`).
*   Manejar acciones del usuario delegadas desde la UI y actualizar el estado de la UI correspondientemente.
*   Limitados al ciclo de vida de los componentes de la UI, gestionados por Hilt (`@HiltViewModel`).

---
#### **Repositories (p. ej., `TripRepository.kt`, `UserRepository.kt`)**
> **Capa de Abstracción de Datos**
> Los Repositories abstraen las fuentes de datos (base de datos local Room, servicios remotos Firebase/Supabase) del resto de la aplicación, particularmente de los ViewModels. Proporcionan una API limpia para el acceso a datos y pueden gestionar operaciones de datos complejas.
> (Consulta el ejemplo de Repository en la sección de **Arquitectura** para un fragmento de código detallado.)

**Responsabilidades Clave:**
*   Proporcionar métodos para obtener y guardar datos (p. ej., `getTripsByUserFlow()`, `insertTrip()`).
*   Decidir si obtener datos de la caché local o de fuentes remotas.
*   Pueden encapsular lógica compleja como transformaciones de datos o fusión de datos de múltiples fuentes.
*   Interactuar con DAOs para datos locales y servicios Firebase/Supabase para datos remotos.

---
#### **Sync Repositories (p. ej., `TripSyncRepository.kt`)**
> **Orquestadores de Sincronización de Datos**
> Estos repositorios especializados son responsables de la lógica detallada de sincronización de datos entre la base de datos local Room y el backend de Firebase. Manejan tanto las extracciones iniciales de datos como las actualizaciones bidireccionales continuas.

(Ver la sección de Arquitectura para un ejemplo conceptual de cómo se usan los Sync Repositories. Su implementación detallada es compleja e implica escuchar cambios locales y remotos para mantener los datos sincronizados.)

**Responsabilidades Clave:**
*   Gestiona el complejo proceso de mantener consistentes los datos locales (Room) y remotos (Firebase).
*   Realiza la obtención inicial de datos ("pull") desde la nube cuando un usuario inicia sesión o la aplicación comienza.
*   Observa los cambios en la base de datos local para "empujar" (push) actualizaciones a la nube.
*   Escucha actualizaciones en tiempo real desde la nube para aplicar cambios localmente.
*   Maneja la fusión de datos y la posible resolución de conflictos (aunque la resolución de conflictos compleja podría simplificarse en algunos casos).

---
#### **DAOs (Data Access Objects - p. ej., `TripDao.kt`)**
> **Interfaz de Interacción con la Base de Datos**
> Los DAOs proporcionan una capa de abstracción para interactuar con la base de datos Room. Definen métodos, anotados con operaciones SQL, para realizar operaciones CRUD (Crear, Leer, Actualizar, Borrar) en entidades específicas.
> (Consulta el ejemplo de DAO en la sección de **Arquitectura** para un fragmento de código detallado.)

**Responsabilidades Clave:**
*   Definir métodos para operaciones de base de datos (p. ej., insertar un viaje, consultar viajes por ID de usuario).
*   Traducir llamadas a métodos Kotlin/Java en consultas SQL ejecutadas por Room.
*   Pueden devolver datos como objetos simples, listas o flujos reactivos (`Flow`, `LiveData`).

---
#### **Entities (p. ej., `Trip.kt`, `UserTripCrossRef.kt`)**
> **Planos de Tablas de Base de Datos**
> Las Entities son data classes de Kotlin que definen el esquema (estructura) de las tablas en la base de datos Room. Cada instancia de una entidad corresponde a una fila en la tabla.

*   **`Trip.kt` (Entidad Principal):**
    ```kotlin
    // com.ariel.tripapp.data.entities.Trip.kt
    @Entity(tableName = "trips")
    data class Trip(
        @PrimaryKey(autoGenerate = true) val tripId: Int = 0,
        @ColumnInfo(name = "creator_id") val creadorId: Int = 0,
        val destinationId: Int = 0,
        @ColumnInfo(name = "start_date") val startDate: Date = Date(),
        @ColumnInfo(name = "end_date") val endDate: Date = Date(),
        val description: String = "",
        @ColumnInfo(name = "boarding_pass_urls") val boardingPassUrl: List<String>? = null
    )
    ```
*   **`UserTripCrossRef.kt` (Entidad de Tabla de Unión para Muchos-a-Muchos):**
    ```kotlin
    // com.ariel.tripapp.data.entities.UserTripCrossRef.kt
    @Entity(tableName = "user_trip_cross_ref", primaryKeys = ["userId", "tripId"] /* ... FKs e índices omitidos ... */)
    data class UserTripCrossRef(
        val userId: Int,
        val tripId: Int
    )
    ```
**Responsabilidades Clave:**
*   Definir la estructura de las tablas de la base de datos, incluyendo nombres de columnas, tipos, claves primarias y claves foráneas.
*   Representar objetos de datos que se almacenan y recuperan de la base de datos.

---
#### **`AppDatabase.kt`**
> **Definición de la Base de Datos Room**
> Esta clase abstracta, anotada con `@Database`, define la base de datos Room misma. Enumera todas las entidades que pertenecen a la base de datos y proporciona métodos abstractos para acceder a los DAOs.
> (Consulta el ejemplo de `AppDatabase.kt` en la sección de **Arquitectura** para el fragmento de código.)

**Responsabilidades Clave:**
*   Punto de configuración central para la base de datos Room.
*   Enumera todas las entidades y DAOs.
*   Gestiona el versionado de la base de datos y las migraciones (aunque las migraciones no se detallan en el fragmento).
*   Proporciona una instancia singleton de la base de datos al resto de la aplicación (a menudo mediante Hilt).

---
#### **Servicios de Firebase (p. ej., `TripFirebaseService.kt`)**
> **Interacción con el Backend de Firebase**
> Estos servicios encapsulan la lógica para comunicarse con los servicios de backend de Firebase como Firestore (para almacenamiento y sincronización de datos) y Firebase Authentication. Manejan los detalles específicos de las llamadas al SDK de Firebase.
> (No hay un fragmento directo aquí, pero su rol es envolver llamadas como `FirebaseFirestore.instance.collection("trips").document(tripId).set(trip)` o `FirebaseAuth.instance.signInWithEmailAndPassword()`).

**Responsabilidades Clave:**
*   Realizar operaciones CRUD sobre los datos de Firebase.
*   Manejar la autenticación de usuarios con Firebase.
*   Configurar escuchas en tiempo real para cambios de datos en Firebase (usados por Sync Repositories).

---
#### **Servicios de Supabase (p. ej., `StorageService.kt`)**
> **Interacción con el Almacenamiento de Supabase**
> Estos servicios están dedicados a interactuar con Supabase, principalmente para operaciones de almacenamiento de archivos como subir y descargar imágenes o documentos relacionados con viajes y usuarios.
> (No hay un fragmento directo aquí, pero envolverían llamadas al SDK de Supabase para los buckets de almacenamiento, p. ej., `Supabase.storage.from("trip-documents").upload(path, file)`).

**Responsabilidades Clave:**
*   Subir archivos (imágenes, documentos) al almacenamiento de Supabase.
*   Descargar/recuperar URLs de archivos del almacenamiento de Supabase.
*   Borrar archivos del almacenamiento de Supabase.

---

Este desglose detallado debería proporcionar una comprensión clara del rol de cada componente y cómo contribuyen a la funcionalidad de la aplicación.

### 💾 Estructuras de Datos y Flujo

Entender cómo se estructuran los datos y cómo se mueven a través de la aplicación es clave para comprender su arquitectura.

#### Entidades de Datos Principales

La aplicación gira en torno a varias entidades de datos principales, definidas principalmente como data classes de Kotlin y persistidas usando Room. Las estructuras de las entidades principales como `Trip.kt` y `UserTripCrossRef.kt` se muestran en la sección 'Clases y Responsabilidades Clave'.

*   **`User.kt`**: Representa un usuario de la aplicación.
    *   (Los detalles típicamente incluyen `userId`, `name`, `email`, etc. - fragmento omitido por brevedad pero sigue la estructura estándar de data class.)
*   **`Destination.kt`**: Representa un destino específico dentro de un viaje o una ubicación guardada de forma independiente.
    *   (Los detalles incluyen `destinationId`, `name`, `latitude`, `longitude`, `photoUrl`, etc.)
*   **`ItineraryEvent.kt`**: Representa un evento o actividad programada dentro de un viaje (p. ej., vuelo, reserva de hotel, visita turística).
    *   (Los detalles incluyen `eventId`, `tripId` (clave foránea), `title`, `startTime`, `endTime`, `eventType`, `notes`, `documents` (List<String> para URLs)).

#### Estructuras Relacionales
La entidad `UserTripCrossRef.kt` es crucial para vincular usuarios a viajes, permitiendo que múltiples usuarios participen en múltiples viajes. Su estructura se muestra en la sección 'Clases y Responsabilidades Clave'.

#### Manejo de Datos en Room
*   **Data Classes de Kotlin:** Usadas para todas las entidades debido a su concisión y características de utilidad.
*   **Type Converters (`Converters.kt`):** Room puede almacenar tipos básicos de forma nativa. Para tipos complejos como `Date` o `List<String>` (usados para `boardingPassUrl` en `Trip` o listas de documentos en `ItineraryEvent`), se implementan `TypeConverters` de Room. Estos convierten los tipos complejos a un tipo que Room puede persistir (p. ej., `Date` a `Long` (timestamp), `List<String>` a un único `String` (JSON o delimitado)).

#### Flujo General de Datos

La aplicación presenta un flujo de datos reactivo, asegurando que la UI se mantenga actualizada con los cambios en los datos subyacentes.

1.  **Interacción del Usuario (Vista -> ViewModel):**
    *   Un usuario interactúa con una pantalla Composable (Vista).
    *   El Composable llama a una función en su ViewModel correspondiente.
    *   _Ejemplo: El usuario toca un botón "Eliminar Viaje"._

2.  **Lógica de Negocio (ViewModel -> Repository):**
    *   El ViewModel procesa la acción, potencialmente realizando validación o preparando datos.
    *   Luego llama a un método en un Repository.
    *   _Ejemplo: `HomeViewModel.deleteTrip(trip)` llama a `TripRepository.deleteTripCascade(trip)`._

3.  **Operación de Datos (Repository -> DAO / Servicio Firebase):**
    *   El Repository orquesta la operación de datos.
    *   Para datos locales: Llama a un método DAO (p. ej., `TripDao.deleteTrip(trip)`).
    *   Para datos remotos: Llama a un método del Servicio Firebase (p. ej., `TripFirebaseService.delete(trip.tripId)`).
    *   Para almacenamiento de archivos: Llama a un método del Servicio Supabase (p. ej., `StorageService.deleteDocument(...)`).
    *   _Ejemplo: `TripRepository` llama a métodos en `TripDao`, `TripFirebaseService` y `StorageService` para asegurar que el viaje se elimine en todas partes._

4.  **Actualización de la Base de Datos Local (DAO -> Room):**
    *   El DAO ejecuta el comando SQL, y Room actualiza la base de datos SQLite local.

5.  **Sincronización (Room <-> Firebase mediante Sync Repositories):**
    *   **Empujar a la Nube:** Si un `SyncRepository` (p. ej., `TripSyncRepository`) está observando cambios en la base de datos local (mediante `TripDao.getAllTripsFlow()`), detecta la eliminación (o cualquier otro cambio) y empuja este cambio a Firebase.
    *   **Extraer de la Nube (Actualizaciones en Tiempo Real):** Por el contrario, los `SyncRepositories` también escuchan actualizaciones en tiempo real desde Firebase. Si un viaje se modifica o elimina en otro dispositivo o directamente en Firebase, el escucha en el `SyncRepository` recibe esta actualización.
    *   El `SyncRepository` luego actualiza la base de datos local Room mediante el DAO apropiado.

6.  **Actualización de la UI (Room -> Repository -> ViewModel -> Vista):**
    *   Los Repositories a menudo exponen datos de los DAOs como Kotlin Flows (p. ej., `TripRepository.getTripsByUserFlow()` devuelve `tripDao.getTripsForUserFlow()`).
    *   Los ViewModels recolectan estos Flows (o los convierten a `LiveData`).
    *   Dado que las pantallas de Jetpack Compose observan estos objetos `LiveData` o `StateFlow`, cualquier cambio en la base de datos Room (ya sea iniciado localmente o sincronizado desde Firebase) desencadena automáticamente una recomposición de las partes relevantes de la UI.
    *   _Ejemplo: La lista de viajes en `HomeScreen` se actualiza automáticamente cuando un viaje se elimina o modifica._

**Diagrama de Flujo Simplificado (Textual):**

```
+-------------------+     +-----------------+     +----------------------+     +-------------------+     +-----------------+
|   Vista (Compose) |<--->|    ViewModel    |<--->|      Repository      |<--->|  DAO (Room DB)    |<--->| Base de Datos SQLite |
+-------------------+     +-----------------+     +----------------------+     +-------------------+     +-----------------+
                                                         ^      ^
                                                         |      | (Sinc)
                                                         |      v
                                          +---------------------+ | +-----------------------+
                                          | Sync Repository     |<-->| Firebase/Supabase     |
                                          +---------------------+   +-----------------------+
```

Este bucle reactivo asegura la consistencia de los datos en toda la aplicación y con el backend, proporcionando una experiencia de usuario fluida.

---
