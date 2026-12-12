# 🍕 PizzeriaApp

Aplicación Android desarrollada con **Kotlin, Jetpack Compose y Material 3** para gestionar clientes, pedidos, disponibilidad de productos y seguimiento de entregas de una pizzería.

Proyecto académico de **Desarrollo App Móviles I (PMY2201) — Duoc UC**, correspondiente a la actividad sumativa de la **semana 8: «Aplicando Android UI»**.

La aplicación conserva la arquitectura modular MVVM y el patrón Repository de las semanas anteriores, e incorpora los componentes fundamentales de Android: Activities, Service, Content Provider y Broadcast Receiver.

## 1. Funcionalidades

| Pantalla | Funcionalidad |
|---|---|
| Inicio | Logotipo de la pizzería con Shirito, resumen dinámico y botones de navegación. |
| Clientes | Registro, validación y listado de clientes. |
| Productos | Consulta del catálogo, precio y disponibilidad según el inventario. |
| Pedidos | Formulario con validaciones en tiempo real, historial dinámico, actualización de estados y exportación de pedidos. |
| Repartidores | Consulta de los pedidos y sus estados de entrega. |

### Mejoras de la semana 8

- Separación de la gestión de pedidos y el seguimiento de entregas en Activities independientes.
- Repositorio compartido durante la vida del proceso mediante `PizzeriaApplication`.
- Seguimiento automático de pedidos mediante un Foreground Service y notificaciones locales.
- Content Provider de solo lectura para compartir archivos CSV con aplicaciones externas.
- Broadcast Receiver registrado dinámicamente para detectar conexiones Wi-Fi.
- Intents explícitos, implícitos y filtro para un enlace externo.
- Logotipo vectorial personalizado, botones de navegación y adaptación al tema del dispositivo.
- Historial de pedidos mediante `LazyColumn` y claves únicas por identificador.
- Validaciones en tiempo real y actualización manual de estados.

Se mantienen las animaciones Fade In y Fade Out, el menú desplegable, los indicadores de carga, la gestión de formularios y las confirmaciones mediante `Snackbar` desarrollados anteriormente.

## 2. Tecnologías utilizadas

| Tecnología | Aplicación |
|---|---|
| Kotlin | Lenguaje de programación. |
| Jetpack Compose y Material 3 | Interfaz declarativa, componentes visuales y temas claro y oscuro. |
| Compose Animation | Animaciones y transiciones. |
| ViewModel y LiveData | Gestión del estado de presentación y observación de datos. |
| Kotlin Coroutines | Coordinación asíncrona de las transiciones. |
| Android SDK | Activities, Service, Content Provider, Broadcast Receiver, Intents y notificaciones. |
| Vector Drawable (XML) | Logotipo escalable de la pizzería. |
| CSV | Intercambio de información de pedidos. |
| JUnit 4 | Pruebas unitarias del repositorio y reglas de negocio. |
| Gradle | Compilación y gestión de dependencias. |
| Android Studio y ADB | Desarrollo, ejecución, diagnóstico e instalación del APK. |
| Git y GitHub | Control de versiones y publicación. |

## 3. Arquitectura del proyecto

PizzeriaApp utiliza una arquitectura modular basada en **MVVM (Model-View-ViewModel)** y el patrón Repository.

```text
PizzeriaApp/
├── app/           # Configuración y componentes nativos de Android
├── data/          # Entidades, reglas de negocio y repositorios
├── ui/            # Pantallas Compose, ViewModels y recursos gráficos
├── utils/         # Validaciones reutilizables
├── gradle/        # Gradle Wrapper y catálogo de versiones
├── evidencias/    # Evidencias de las actividades académicas
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
└── README.md
```

### Responsabilidades de los módulos

| Módulo | Responsabilidad |
|---|---|
| `app` | Activities, Application, Service, Content Provider, Broadcast Receiver, Manifest y tema visual. |
| `data` | Entidades, catálogo, inventario, registro de clientes y pedidos, transiciones de estado y repositorios. |
| `ui` | Pantallas, navegación, ViewModels, estados de formularios, validaciones de presentación y logotipo. |
| `utils` | Funciones de validación reutilizables. |

Dependencias principales:

```text
app  → ui
app  → data
ui   → data
ui   → utils
data → utils
```

### 3.1. Model

| Componente | Responsabilidad |
|---|---|
| `Cliente` | Representación de los clientes. |
| `Pedido` | Representación de los pedidos y sus estados. |
| `Producto` | Representación de los productos. |
| `RegistroPizzeria` | Registro, consulta y actualización de clientes y pedidos. |
| `CatalogoPizzeria` | Definición del catálogo de productos. |
| `InventarioPizzeria` | Administración de existencias y disponibilidad. |
| `Inventario.kt` | Verificación y actualización del inventario. |

### 3.2. View

| Componente | Responsabilidad |
|---|---|
| `PantallaPrincipal` | Coordinación de pantallas, navegación, animaciones y estados. |
| `PantallaInicio` | Logotipo, resumen general y botones de navegación. |
| `PantallaClientes` | Formulario y listado de clientes. |
| `PantallaProductos` | Catálogo y disponibilidad. |
| `PantallaPedidos` | Formulario validado, historial con `LazyColumn`, actualización y exportación. |
| `PantallaRepartidores` | Seguimiento del estado de los pedidos. |
| `BarraNavegacion` | Barra superior y mecanismos de navegación. |
| `IndicadorCarga` | Componente reutilizable de progreso. |

### 3.3. ViewModel

| ViewModel | Responsabilidad | Dependencia |
|---|---|---|
| `MainViewModel` | Gestión del resumen general. | `ResumenRepository` |
| `RegistroViewModel` | Gestión de formularios, clientes y pedidos. | `RegistroRepository` |
| `ConsultaViewModel` | Gestión del catálogo y disponibilidad. | `ProductosRepository` |

Los estados mutables de los ViewModels se mantienen privados y se exponen mediante `LiveData`. Los formularios utilizan las clases de estado `FormularioCliente` y `FormularioPedido`.

## 4. Patrón Repository e inyección de dependencias

`PizzeriaRepositoryEnMemoria` implementa las interfaces `ResumenRepository`, `RegistroRepository` y `ProductosRepository`, delegando las operaciones de negocio en `RegistroPizzeria`.

`PizzeriaApplication` conserva una instancia del repositorio y de `PizzeriaViewModelFactory`. La factoría proporciona las dependencias a los ViewModels mediante sus constructores, sin utilizar frameworks externos de inyección de dependencias.

```text
Activities / vistas Compose
            │
            ▼
        ViewModels
            │
            ▼
 Interfaces de repositorio
            │
            ▼
 PizzeriaRepositoryEnMemoria ◄── PedidoService
            │
            ▼
      RegistroPizzeria
            │
            ▼
   Datos y reglas de negocio
```

El repositorio compartido permite que las Activities consulten los mismos clientes, pedidos, inventario y resumen. Los cambios de estado de entrega incrementan `revisionEntregas`, lo que permite solicitar la actualización de los datos observados por las pantallas.

### Principios SOLID y KISS

| Principio | Aplicación |
|---|---|
| SRP | Separación de entidades, reglas de negocio, presentación y componentes Android. |
| OCP | Posibilidad de incorporar repositorios alternativos a través de sus interfaces. |
| LSP | Las implementaciones de repositorio deben respetar sus contratos. |
| ISP | Interfaces específicas para resumen, registros y productos. |
| DIP | Los ViewModels dependen de abstracciones mediante sus constructores. |
| KISS | Conservación de los cuatro módulos y reutilización de los componentes existentes. |

## 5. Componentes fundamentales de Android

### 5.1. Activities e Intents explícitos

| Activity | Responsabilidad |
|---|---|
| `MainActivity` | Punto de entrada y navegación hacia Inicio, Clientes, Productos y las Activities independientes. |
| `PedidosActivity` | Registro, historial, actualización y exportación de pedidos. |
| `RepartidoresActivity` | Visualización del seguimiento de entregas. |

La navegación hacia `PedidosActivity` y `RepartidoresActivity` utiliza Intents explícitos. Las Activities secundarias finalizan al regresar a la pantalla principal. Ambas se declaran con `android:exported="false"`.

### 5.2. Service y notificaciones

`PedidoService` implementa el seguimiento demostrativo de los pedidos registrados mediante un **Foreground Service** de tipo `shortService`.

```text
Pedido registrado
        │
        ▼
  En preparación
        │  8 segundos
        ▼
    En camino ─────► Notificación local
        │  12 segundos adicionales
        ▼
    Entregado ─────► Notificación local
        │
        ▼
Finalización del seguimiento
```

- Se inicia después de registrar correctamente un pedido.
- Utiliza un `Handler` para programar las transiciones sin bloquear el hilo principal.
- Puede continuar el seguimiento cuando la aplicación se encuentra en segundo plano, mientras el sistema mantiene el servicio activo.
- Permite seguir varios pedidos durante la ejecución del servicio y finaliza cuando no quedan seguimientos activos.
- Actualiza el repositorio compartido y solicita el refresco de la interfaz.
- Las notificaciones se organizan en canales de seguimiento y estados de entrega.
- Solicita autorización de notificaciones en Android 13 o posterior.

Los tiempos de 8 y 20 segundos son demostrativos. Las notificaciones son locales al dispositivo; no corresponden a un sistema de reparto remoto ni a mensajes enviados a otros teléfonos.

### 5.3. Content Provider e Intent implícito

`PedidosContentProvider` permite compartir uno o varios pedidos mediante archivos CSV temporales ubicados en la caché privada de la aplicación.

La exportación contiene exclusivamente las columnas `ID`, `Cantidad` y `Estado`. No incluye nombres, teléfonos, direcciones ni correos electrónicos de los clientes.

| Operación | Comportamiento |
|---|---|
| `query()` | Proporciona metadatos del archivo exportado. |
| `getType()` | Declara el tipo MIME `text/csv`. |
| `openFile()` | Permite abrir el archivo en modo de solo lectura. |
| `insert()`, `update()` y `delete()` | Operaciones no permitidas. |

El proveedor utiliza la autoridad `com.example.pizzeriaapp.pedidos`, se declara con `android:exported="false"` y permite conceder permisos temporales sobre las URI seleccionadas.

La acción `Intent.ACTION_SEND`, junto con `EXTRA_STREAM`, `ClipData` y `FLAG_GRANT_READ_URI_PERMISSION`, permite compartir el CSV mediante el selector de aplicaciones de Android. El archivo puede recibirse en un cliente de correo u otra aplicación compatible con CSV.

### 5.4. Broadcast Receiver

`ConectividadReceiver` escucha `WifiManager.NETWORK_STATE_CHANGED_ACTION` mediante un `IntentFilter` registrado dinámicamente en `PizzeriaApplication`.

Al detectar una transición de Wi-Fi desconectado a conectado, registra el evento en Logcat y genera una notificación de conectividad. Se utiliza `RECEIVER_NOT_EXPORTED` para el registro del receptor.

Se eligió este mecanismo para demostrar el uso de Broadcast Receiver solicitado en la actividad. La implementación utiliza información de red de una API deprecada y permanece registrada durante la vida del proceso. No realiza sincronización con servidores externos.

### 5.5. Intent Filter externo

`MainActivity` incorpora un filtro para `ACTION_VIEW` con las categorías `DEFAULT` y `BROWSABLE`. Reconoce el enlace personalizado:

```text
pizzeriaapp://pedido/confirmacion
```

Al recibir un enlace válido, abre `PedidosActivity` mediante un Intent explícito. El enlace no registra ni confirma automáticamente una transacción. Se utiliza `singleTop` y `onNewIntent()` para procesar el enlace cuando la instancia de `MainActivity` ya está en la parte superior de la pila.

### 5.6. Permisos y configuración

| Declaración | Propósito |
|---|---|
| `FOREGROUND_SERVICE` | Permitir el servicio en primer plano. |
| `POST_NOTIFICATIONS` | Autorizar notificaciones en Android 13 o posterior. |
| `ACCESS_NETWORK_STATE` | Acceso al estado de conectividad. |
| `foregroundServiceType="shortService"` | Identificar el servicio de corta duración en Android 14 o posterior. |
| `grantUriPermissions="true"` | Habilitar permisos temporales sobre archivos compartidos. |

## 6. Interfaz gráfica y gestión de estados

La interfaz utiliza Jetpack Compose y Material 3, con componentes declarativos, navegación, formularios y tarjetas. El logotipo de Shirito se incorpora como recurso vectorial XML y se muestra mediante `Image` y `painterResource`, equivalentes declarativos a la visualización de imágenes de Android. Los textos se representan mediante `Text`.

El formulario de pedidos utiliza `OutlinedTextField`, mensajes de error y un botón de registro que permanece deshabilitado mientras los campos no sean válidos. Las validaciones reutilizan las funciones del módulo `utils` y comprueban la existencia del cliente.

El historial utiliza `LazyColumn` con claves basadas en el identificador de cada pedido, mostrando los registros más recientes primero. Cada tarjeta presenta el nombre del cliente, identificador, cantidad, estado y botones de actualización y uso compartido. La pantalla de pedidos tiene su propio desplazamiento vertical para evitar contenedores desplazables anidados sin límites de altura.

Los estados permitidos son `En preparación → En camino → Entregado`. El botón de actualización permite avanzar al siguiente estado y se deshabilita cuando el pedido está entregado. El servicio automático y la actualización manual utilizan las mismas reglas de transición del repositorio.

Se conservan las transiciones Fade In de 300 ms y Fade Out de 250 ms entre las pantallas gestionadas por Compose, con un indicador de carga y una suspensión demostrativa de un segundo. La aplicación utiliza datos en memoria; el indicador no representa una consulta a un servidor.

## 7. Reglas de negocio

| Campo u operación | Validación |
|---|---|
| Nombre | Al menos dos palabras; admite letras, tildes y ñ. |
| Contacto | Formato de teléfono móvil chileno admitido. |
| Dirección | Obligatoria. |
| Correo electrónico | Formato válido y sin duplicados, sin distinguir mayúsculas de minúsculas. |
| Cliente del pedido | Debe estar registrado previamente. |
| Cantidad de pizzas | Número entero mayor que cero y máximo de diez por pedido. |
| Inventario | Existencias suficientes antes de aceptar el pedido. |
| Integridad | Los pedidos rechazados no descuentan existencias. |
| Estado del pedido | Solo se admiten las transiciones previstas hacia el siguiente estado. |

### Catálogo e inventario inicial

| Producto | Precio unitario |
|---|---:|
| Pepperoni con bordes de queso | $10.000 CLP |

| Ingrediente | Existencias iniciales | Consumo por pizza |
|---|---:|---:|
| Masa | 10 | 1 |
| Salsa de tomate | 10 | 1 |
| Queso | 20 | 2 |
| Pepperoni | 10 | 1 |

El inventario inicial permite preparar diez pizzas. Los pedidos aceptados descuentan los ingredientes correspondientes.

## 8. Requisitos y ejecución

- Android Studio y Android SDK configurados.
- SDK de compilación y objetivo: API 37. Versión mínima de la aplicación: API 23 (Android 6.0).
- Emulador o dispositivo físico compatible.
- Conexión a Internet para descargar las dependencias iniciales.

### Clonar el repositorio

```bash
git clone https://github.com/PanshoOw/pizzeria-app-android.git
cd pizzeria-app-android
```

También puede descargarse y extraerse el proyecto como ZIP.

### Ejecutar desde Android Studio

1. Abrir la carpeta raíz del proyecto mediante **Open**.
2. Esperar la sincronización de Gradle.
3. Seleccionar la configuración `app` y un dispositivo Android compatible.
4. Presionar **Run**.
5. Conceder el permiso de notificaciones cuando sea solicitado.

### Compilar desde PowerShell (Windows)

Desde la raíz del proyecto:

```powershell
.\gradlew.bat :app:assembleDebug
```

El APK se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Instalar en un dispositivo físico

Con la depuración USB habilitada, el dispositivo autorizado y `adb` disponible en el PATH:

```powershell
adb devices
adb -d install -r .\app\build\outputs\apk\debug\app-debug.apk
```

El parámetro `-d` selecciona el único dispositivo físico conectado. Si hay varios, utilizar `adb -s <identificador>` en su lugar. Si ADB no está en el PATH, ejecutar `adb.exe` desde el directorio `platform-tools` del SDK.

## 9. Guía de uso

1. Desde Inicio, seleccionar **Gestionar clientes** y registrar un cliente con sus datos de contacto.
2. Regresar al inicio y seleccionar **Gestionar pedidos**. Introducir el correo del cliente y la cantidad de pizzas.
3. Comprobar que las validaciones permitan el registro y presionar **Registrar pedido**.
4. Consultar el historial. El servicio actualizará automáticamente el estado de entrega; también es posible utilizar el botón de avance manual.
5. Utilizar **Compartir pedido** para exportar un registro individual o **Exportar pedidos** para compartir todo el historial en CSV.
6. Acceder a **Seguimiento de entregas** para consultar los estados registrados.
7. Acceder a **Consultar productos** para comprobar la disponibilidad actualizada.

Para probar las notificaciones de entrega en segundo plano, conceder el permiso correspondiente, registrar un pedido y minimizar la aplicación antes de que transcurran los primeros ocho segundos.

## 10. Pruebas automatizadas

Se conservan las pruebas JUnit 4 incorporadas durante la semana 7, localizadas en:

```text
data/src/test/java/com/example/pizzeriaapp/data/PizzeriaRepositoryTest.kt
```

| Caso de prueba |
|---|
| Registro de cliente válido. |
| Rechazo de correo duplicado. |
| Rechazo de correo inválido. |
| Rechazo de pedido de cliente inexistente. |
| Rechazo de cantidad inválida. |
| Registro de pedido con stock suficiente. |
| Rechazo de pedido con stock insuficiente. |
| Consulta del inventario inicial. |
| Actualización del resumen e inventario. |

Cada caso utiliza una instancia independiente del repositorio. En la semana 8 se ejecutó nuevamente la batería de pruebas unitarias como comprobación de regresión. El resultado de ejecución se documenta en la evidencia 15.

### Ejecutar las pruebas

```powershell
.\gradlew.bat testDebugUnitTest
```

Para ejecutar únicamente las pruebas del módulo `data`:

```powershell
.\gradlew.bat :data:testDebugUnitTest
```

Informe HTML del módulo:

```text
data/build/reports/tests/testDebugUnitTest/index.html
```

Las pruebas automatizadas existentes se concentran en las reglas de negocio. Los componentes Android incorporados en la semana 8 se comprobaron mediante pruebas funcionales y de integración manuales.

## 11. Pruebas funcionales, integración y adaptabilidad

Las pruebas se realizaron en un emulador **Pixel 4 API 37** y en un dispositivo físico **Xiaomi** con el APK instalado mediante ADB. Las evidencias muestran la interfaz en tema claro y oscuro, así como el funcionamiento de los componentes en ambos entornos.

| Escenario comprobado | Resultado observado |
|---|---|
| Navegación mediante Intents explícitos | Acceso a la gestión de pedidos y al seguimiento de entregas. |
| Registro de pedidos | Historial actualizado. |
| Service en segundo plano | Seguimiento activo y notificaciones automáticas. |
| Transiciones de entrega | Estados «En camino» y «Entregado». |
| Content Provider | CSV compartido y recibido en una aplicación externa. |
| Intent implícito | Selector de aplicaciones disponible. |
| Broadcast Receiver | Notificación al restablecer la conexión Wi-Fi. |
| Intent Filter externo | Apertura de la pantalla de pedidos desde ADB. |
| Validaciones en tiempo real | Mensajes de error y bloqueo del registro inválido. |
| LazyColumn | Historial dinámico, ordenado y desplazable. |
| Actualización manual | Avance de estado y deshabilitación del botón al finalizar. |
| Adaptabilidad | Interfaz comprobada en emulador y teléfono físico. |

### Reproducir la prueba del enlace externo

Con la aplicación instalada y ADB disponible:

```powershell
adb shell am start -W -a android.intent.action.VIEW -c android.intent.category.BROWSABLE -d "pizzeriaapp://pedido/confirmacion" com.example.pizzeriaapp
```

El resultado esperado es `Status: ok` y la apertura de la gestión de pedidos. Si `MainActivity` ya se encuentra en la parte superior de la pila, el sistema puede entregar el Intent a la instancia existente.

### Reproducir la prueba de conectividad

1. Abrir la aplicación y comprobar que las notificaciones estén habilitadas.
2. Desactivar el Wi-Fi desde los ajustes rápidos de Android.
3. Reactivar el Wi-Fi y esperar a que el dispositivo se conecte a una red.
4. Revisar la notificación de PizzeriaApp en el panel de notificaciones.

Para revisar los eventos desde Android Studio, utilizar el filtro de Logcat `package:com.example.pizzeriaapp tag:ConectividadReceiver`.

## 12. Evidencias de la semana 8

Las siguientes veinte capturas se encuentran en el directorio [`evidencias/semana-8/`](evidencias/semana-8/).

### Componentes Android, interfaz y pruebas

| N.º | Evidencia | Descripción |
|---:|---|---|
| 01 | [Registro de pedido](evidencias/semana-8/01_Activity_Registro_Pedido.png) | Activity de pedidos en funcionamiento. |
| 02 | [Service en segundo plano](evidencias/semana-8/02_Service_Segundo_Plano.png) | Seguimiento activo con la aplicación minimizada. |
| 03 | [Notificación en camino](evidencias/semana-8/03_Notificacion_Pedido_En_Camino.png) | Aviso automático de cambio de estado. |
| 04 | [Notificación de entrega](evidencias/semana-8/04_Notificacion_Pedido_Entregado.png) | Aviso automático de finalización. |
| 05 | [Seguimiento de entregas](evidencias/semana-8/05_Activity_Seguimiento_Entregas.png) | Activity de repartidores y estados. |
| 06 | [Intent implícito](evidencias/semana-8/06_Intent_Implicito_Compartir_Pedido.png) | Selector de aplicaciones externas. |
| 07 | [Content Provider](evidencias/semana-8/07_ContentProvider_Exportacion_CSV.png) | Exportación CSV compartida. |
| 08 | [Broadcast Receiver](evidencias/semana-8/08_BroadcastReceiver_Conexion_WiFi.png) | Notificación de conexión Wi-Fi. |
| 09 | [Intent Filter y Deep Link](evidencias/semana-8/09_IntentFilter_DeepLink.png) | Apertura externa mediante ADB. |
| 10 | [Pantalla principal](evidencias/semana-8/10_UI_Pantalla_Principal.png) | Logotipo de Shirito, resumen y navegación. |
| 11 | [Validaciones en tiempo real](evidencias/semana-8/11_UI_Validaciones_Tiempo_Real.png) | Mensajes de validación del formulario. |
| 12 | [Historial con LazyColumn](evidencias/semana-8/12_UI_LazyColumn_Historial_Pedidos.png) | Listado dinámico de pedidos. |
| 13 | [Actualización manual](evidencias/semana-8/13_UI_Actualizacion_Manual_Pedido.png) | Cambio manual de estado. |
| 14 | [CSV recibido](evidencias/semana-8/14_Pedido_csv_recibido.png) | Recepción efectiva del archivo en otra aplicación. |
| 15 | [Pruebas unitarias](evidencias/semana-8/15_Pruebas_Unitarias.png) | Evidencia de ejecución de las pruebas. |

### Validación en dispositivo físico

| N.º | Evidencia | Descripción |
|---:|---|---|
| 16 | [Clientes en dispositivo físico](evidencias/semana-8/16_UI_Clientes_Dispositivo_Fisico.jpeg) | Formulario y listado en tema oscuro. |
| 17 | [Notificación en camino](evidencias/semana-8/17_Notificacion_En_Camino_Dispositivo_Fisico.jpeg) | Estado y notificación en el teléfono físico. |
| 18 | [Notificación de entrega](evidencias/semana-8/18_Notificacion_Entregado_Dispositivo_Fisico.jpeg) | Pedido finalizado en el teléfono físico. |
| 19 | [Broadcast Receiver en dispositivo físico](evidencias/semana-8/19_BroadcastReceiver_Dispositivo_Fisico.jpeg) | Aviso al restablecer la conexión Wi-Fi. |
| 20 | [Intent implícito en dispositivo físico](evidencias/semana-8/20_Intent_Implicito_Dispositivo_Fisico.jpeg) | Selector de aplicaciones para compartir el CSV. |

Las evidencias de las etapas anteriores se conservan en [`semana-4`](evidencias/semana-4/), [`semana-5`](evidencias/semana-5/), [`semana-6`](evidencias/semana-6/) y [`semana-7`](evidencias/semana-7/).

## 13. Limitaciones y mejoras futuras

- Los clientes, pedidos e inventario se almacenan en memoria. Al finalizar el proceso se reinician los datos; no existe una base de datos persistente.
- El seguimiento de entregas es una simulación local de corta duración, no un seguimiento GPS ni una integración con repartidores reales.
- Las notificaciones se muestran únicamente en el dispositivo y dependen de los permisos y la configuración del sistema.
- El Broadcast Receiver funciona durante la vida del proceso de la aplicación; no sincroniza datos con un servidor.
- Los archivos CSV son exportaciones temporales de solo lectura, no una base de datos compartida.
- El catálogo contiene actualmente un producto y no contempla pagos ni autenticación.

Como mejoras futuras se consideran persistencia local con Room, ampliación del catálogo, reposición de inventario, monitorización de conectividad mediante APIs modernas, integración remota y nuevas pruebas automatizadas específicas de las transiciones de estado y de los componentes Android.

## 14. Contexto académico

**Institución:** Duoc UC.  
**Asignatura:** Desarrollo App Móviles I (PMY2201).  
**Semana:** 8.  
**Actividad:** Aplicando Android UI.  
**Arquitectura:** MVVM y Repository.  
**Repositorio:** https://github.com/PanshoOw/pizzeria-app-android

Proyecto desarrollado con fines educativos.
