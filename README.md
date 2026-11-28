# 🍕 PizzeriaApp

Aplicación Android desarrollada con **Kotlin, Jetpack Compose y Material 3** para gestionar
clientes, pedidos y disponibilidad de productos de una pizzería.

Proyecto académico de **Desarrollo App Móviles I (PMY2201) — Duoc UC**, correspondiente a la
actividad sumativa de la semana 6, «Avanzando hacia Android Studio».

---

## 1. Funcionalidades

| Pantalla  | Funcionalidades                                                                                           |
|-----------|-----------------------------------------------------------------------------------------------------------|
| Inicio    | Resumen dinámico de clientes y pedidos, incluyendo el nombre del último cliente registrado.               |
| Clientes  | Registro con validaciones y listado dinámico de clientes.                                                 |
| Productos | Consulta del producto disponible, precio en pesos chilenos y unidades disponibles según el inventario.    |
| Pedidos   | Registro de pedidos asociados a clientes existentes e historial ordenado del más reciente al más antiguo. |

La aplicación actualiza automáticamente el resumen, los listados y la disponibilidad de productos
después de cada registro exitoso.

Los pedidos inválidos son rechazados sin modificar las existencias del inventario.

### Mejoras implementadas durante la semana 6

- Animaciones Fade In y Fade Out mediante `AnimatedVisibility`.
- Menú interactivo mediante `DropdownMenu`.
- Íconos representativos para las opciones de navegación.
- Indicadores de progreso mediante `CircularProgressIndicator`.
- Mensajes de carga personalizados según la pantalla seleccionada.
- Coordinación secuencial entre animaciones, carga de datos y presentación del contenido.
- Indicador de progreso centrado durante la carga.
- Catálogo dinámico de productos.
- Listado dinámico de clientes.
- Historial dinámico de pedidos.
- Conservación del estado de los formularios durante la navegación.
- Flecha de retroceso integrada en la barra superior.
- Gestión del retroceso nativo de Android mediante `BackHandler`.
- Confirmaciones temporales mediante `Snackbar`.
- Mensajes de error asociados a las validaciones de los formularios.

---

## 2. Tecnologías utilizadas

| Tecnología        | Aplicación                                            |
|-------------------|-------------------------------------------------------|
| Kotlin            | Lenguaje principal de programación.                   |
| Jetpack Compose   | Desarrollo declarativo de la interfaz gráfica.        |
| Material 3        | Componentes visuales y diseño de la interfaz.         |
| Compose Animation | Implementación de animaciones y transiciones.         |
| ViewModel         | Gestión del estado y separación de responsabilidades. |
| LiveData          | Observación reactiva de los datos.                    |
| Kotlin Coroutines | Gestión de operaciones asíncronas y temporizadores.   |
| Gradle            | Compilación, dependencias y modularización.           |
| Android Studio    | Entorno integrado de desarrollo.                      |
| Android SDK       | Herramientas de desarrollo para Android.              |
| ADB               | Instalación y comunicación con dispositivos físicos.  |
| Git y GitHub      | Control de versiones y alojamiento del repositorio.   |

---

## 3. Arquitectura del proyecto

El proyecto utiliza una arquitectura modular que permite separar las responsabilidades de
presentación, lógica de negocio y validación de datos.

### Estructura general

```text
PizzeriaApp/
├── app/
├── ui/
├── data/
├── utils/
├── gradle/
├── evidencias/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
└── README.md
```

### Responsabilidades de los módulos

| Módulo | Responsabilidad                                                                     |
|--------|-------------------------------------------------------------------------------------|
| app    | Punto de entrada, configuración y ejecución de la aplicación Android.               |
| ui     | Interfaz gráfica, navegación, animaciones y gestión del estado de presentación.     |
| data   | Modelos del dominio, reglas de negocio, registro de clientes, pedidos e inventario. |
| utils  | Funciones reutilizables de validación de datos.                                     |

### Dependencias principales

```text
app
 │
 ▼
ui
 │
 ▼
data
 │
 ▼
utils
```

El módulo `app` también conserva una dependencia directa hacia `data` para las demostraciones
desarrolladas durante etapas anteriores del proyecto.

### Componentes principales de la interfaz

| Archivo              | Responsabilidad                                             |
|----------------------|-------------------------------------------------------------|
| MainActivity.kt      | Punto de entrada de la aplicación.                          |
| PantallaPrincipal.kt | Coordinación de pantallas, navegación, carga y animaciones. |
| Pantalla.kt          | Enumeración de las pantallas disponibles.                   |
| BarraNavegacion.kt   | Barra superior, menú desplegable y botón de retroceso.      |
| PantallaInicio.kt    | Presentación del resumen dinámico.                          |
| PantallaClientes.kt  | Registro y consulta de clientes.                            |
| PantallaProductos.kt | Consulta de productos y disponibilidad.                     |
| PantallaPedidos.kt   | Registro e historial de pedidos.                            |
| IndicadorCarga.kt    | Componente reutilizable de progreso.                        |
| PizzeriaViewModel.kt | Gestión y actualización de los estados observables.         |

### Flujo de información

```text
Interacción del usuario
          │
          ▼
Interfaz Jetpack Compose
          │
          ▼
PizzeriaViewModel
          │
          ▼
RegistroPizzeria
          │
          ▼
Reglas de negocio y validaciones
          │
          ▼
Actualización de LiveData
          │
          ▼
Recomposición de la interfaz
```

---

## 4. Animaciones y navegación

### Animaciones Fade In y Fade Out

La aplicación utiliza `AnimatedVisibility` de Jetpack Compose para controlar la aparición y
desaparición del contenido de las pantallas.

| Animación | Duración |
|-----------|---------:|
| Fade In   |   300 ms |
| Fade Out  |   250 ms |

Las animaciones se integran con la navegación y los estados de carga para proporcionar transiciones
visuales consistentes.

### Menú interactivo

La barra superior incorpora un menú desplegable mediante `DropdownMenu`, permitiendo acceder a las
siguientes secciones:

- Inicio.
- Clientes.
- Productos.
- Pedidos.

Cada opción dispone de un ícono representativo que facilita su identificación.

### Navegación de retroceso

La aplicación permite regresar a la pantalla de inicio mediante:

- La opción Inicio del menú desplegable.
- La flecha de retroceso ubicada en la barra superior.
- La acción de retroceso nativa del sistema operativo Android.

Estos mecanismos reutilizan la misma lógica de navegación, manteniendo la consistencia de las
animaciones y los estados de carga.

---

## 5. Indicadores de progreso

Se implementó un componente reutilizable denominado `IndicadorCarga`, basado en
`CircularProgressIndicator` de Jetpack Compose.

Este componente presenta mensajes contextuales según la sección seleccionada.

| Pantalla  | Mensaje de carga      |
|-----------|-----------------------|
| Inicio    | Generando resumen...  |
| Clientes  | Cargando clientes...  |
| Productos | Cargando productos... |
| Pedidos   | Cargando pedidos...   |

### Coordinación entre animaciones y carga

La navegación, las animaciones y la carga de datos se coordinan mediante una corrutina ejecutada
desde `LaunchedEffect`.

La secuencia de navegación se desarrolla de la siguiente manera:

```text
Selección de una pantalla
          │
          ▼
Fade Out de la pantalla anterior
          │
          ▼
Finalización de la animación
          │
          ▼
Actualización de la pantalla seleccionada
          │
          ▼
Indicador de progreso centrado
          │
          ▼
Recuperación de datos
          │
          ▼
Actualización de LiveData
          │
          ▼
Desaparición del indicador
          │
          ▼
Fade In del nuevo contenido
```

Durante la carga, el contenido de la pantalla permanece oculto, evitando mostrar simultáneamente la
información y el indicador de progreso.

La barra superior permanece disponible, permitiendo navegar hacia otra sección incluso durante una
operación de carga.

Cuando se selecciona un nuevo destino, la operación anterior puede cancelarse para iniciar la carga
correspondiente a la nueva pantalla.

### Gestión de operaciones asíncronas

Las operaciones utilizan Kotlin Coroutines para evitar bloquear el hilo principal de la aplicación.

Se incorpora una suspensión de un segundo mediante `delay()` con fines demostrativos, permitiendo
visualizar claramente los indicadores de progreso.

Una vez finalizada la suspensión, se consulta la información real almacenada en el módulo `data` y
se actualizan los estados observables del ViewModel.

La aplicación no utiliza actualmente una base de datos ni servicios remotos. La latencia incorporada
tiene un propósito exclusivamente académico y demostrativo.

---

## 6. Gestión del estado

La aplicación utiliza `ViewModel`, `LiveData` y los mecanismos de estado de Jetpack Compose para
mantener sincronizada la información presentada al usuario.

Los principales estados observables corresponden a:

- Resumen de la pizzería.
- Clientes registrados.
- Productos disponibles.
- Historial de pedidos.

Los formularios utilizan `rememberSaveable` y `SaveableStateProvider` para conservar los datos
ingresados durante los cambios de pantalla.

Esto permite abandonar temporalmente un formulario y regresar posteriormente sin perder la
información introducida durante la navegación.

---

## 7. Reglas de negocio y validaciones

### Registro de clientes

| Campo              | Validación                                                            |
|--------------------|-----------------------------------------------------------------------|
| Nombre             | Debe contener al menos dos palabras y caracteres válidos.             |
| Contacto           | Debe corresponder a un formato admitido de teléfono móvil chileno.    |
| Dirección          | Campo obligatorio.                                                    |
| Correo electrónico | Debe presentar un formato válido.                                     |
| Duplicidad         | No se permite registrar clientes con correos electrónicos duplicados. |

La validación de nombres admite caracteres propios del idioma español, incluyendo tildes y la letra
ñ.

### Registro de pedidos

| Regla             | Descripción                                                    |
|-------------------|----------------------------------------------------------------|
| Cliente existente | El correo ingresado debe corresponder a un cliente registrado. |
| Cantidad válida   | Debe ser un número entero mayor que cero.                      |
| Cantidad máxima   | Se permiten hasta diez pizzas por pedido.                      |
| Disponibilidad    | Debe existir inventario suficiente para completar el pedido.   |
| Integridad        | Los pedidos rechazados no modifican el inventario.             |

### Producto disponible

| Producto                      | Precio unitario |
|-------------------------------|----------------:|
| Pepperoni con bordes de queso |     $10.000 CLP |

### Inventario inicial

| Ingrediente     | Unidades disponibles |
|-----------------|---------------------:|
| Masa            |                   10 |
| Salsa de tomate |                   10 |
| Queso           |                   20 |
| Pepperoni       |                   10 |

Cada pizza requiere:

- Una unidad de masa.
- Una unidad de salsa de tomate.
- Dos unidades de queso.
- Una unidad de pepperoni.

El inventario inicial permite preparar un máximo de diez pizzas.

La disponibilidad se actualiza automáticamente después de cada pedido registrado correctamente.

---

## 8. Requisitos de ejecución

Para ejecutar el proyecto se requiere:

- Android Studio.
- Android SDK correctamente configurado.
- Android 6.0 (API 23) o posterior.
- Un dispositivo virtual Android o un dispositivo físico compatible.
- Conexión a Internet para la descarga inicial de dependencias.

### Clonar el repositorio

```bash
git clone https://github.com/PanshoOw/pizzeria-app-android.git
```

También es posible descargar el repositorio como archivo ZIP y extraer su contenido.

### Ejecutar desde Android Studio

1. Abrir Android Studio.
2. Seleccionar la opción Open.
3. Abrir la carpeta raíz del proyecto.
4. Esperar la sincronización de Gradle.
5. Seleccionar la configuración de ejecución `app`.
6. Seleccionar un emulador o dispositivo Android compatible.
7. Presionar Run.

### Compilar desde PowerShell

Desde la raíz del proyecto:

```powershell
.\gradlew.bat :app:assembleDebug
```

El resultado esperado de una compilación exitosa es:

```text
BUILD SUCCESSFUL
```

El archivo APK se genera en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Instalar en un dispositivo físico mediante ADB

Con el dispositivo conectado y autorizado para la depuración USB:

```powershell
adb devices -l
```

Posteriormente:

```powershell
adb -s <identificador-del-dispositivo> install -r .\app\build\outputs\apk\debug\app-debug.apk
```

El identificador debe reemplazarse por el correspondiente al dispositivo físico.

Para ejecutar estos comandos, ADB debe encontrarse disponible en el PATH del sistema o invocarse
mediante su ruta completa.

Algunos fabricantes requieren habilitar adicionalmente la instalación de aplicaciones mediante USB.

Una vez instalada la aplicación, es posible desactivar los permisos de desarrollo y desconectar el
dispositivo sin afectar su funcionamiento.

---

## 9. Guía de uso

### Registrar un cliente

1. Abrir el menú desplegable.
2. Seleccionar Clientes.
3. Introducir el nombre completo.
4. Introducir el número de contacto.
5. Introducir la dirección.
6. Introducir el correo electrónico.
7. Presionar Registrar cliente.

Si los datos son válidos, se mostrará una confirmación y el cliente aparecerá automáticamente en el
listado.

### Registrar un pedido

1. Abrir el menú desplegable.
2. Seleccionar Pedidos.
3. Introducir el correo electrónico de un cliente registrado.
4. Introducir la cantidad de pizzas.
5. Presionar Registrar pedido.

Si existe disponibilidad suficiente, el pedido será registrado y aparecerá en el historial.

### Consultar productos

1. Abrir el menú desplegable.
2. Seleccionar Productos.
3. Consultar el nombre, precio y disponibilidad del producto.

La disponibilidad refleja los pedidos registrados durante la ejecución de la aplicación.

### Consultar el resumen

Seleccionar Inicio desde el menú o utilizar alguno de los mecanismos de retroceso disponibles.

El resumen muestra:

- Total de clientes registrados.
- Total de pedidos registrados.
- Nombre del último cliente registrado.

---

## 10. Pruebas funcionales

Durante el desarrollo se realizaron comprobaciones funcionales mediante un dispositivo virtual
Android y un dispositivo físico.

### Entornos utilizados

| Dispositivo       | Tipo                        |
|-------------------|-----------------------------|
| Pixel 4           | Emulador Android.           |
| Xiaomi 25098RA98G | Dispositivo físico Android. |

La aplicación fue compilada e instalada correctamente en el dispositivo físico mediante ADB.

La versión actualizada, que incorpora la presentación secuencial de los indicadores de progreso y
las animaciones, fue instalada y probada también en el dispositivo físico.

### Escenarios de validación

| Categoría   | Aspectos evaluados                                              |
|-------------|-----------------------------------------------------------------|
| Animaciones | Aparición inicial y transiciones Fade In/Out.                   |
| Navegación  | Menú desplegable, íconos y cambios de pantalla.                 |
| Progreso    | Aparición, contextualización y desaparición de los indicadores. |
| Integración | Coordinación entre navegación, animaciones y carga de datos.    |
| Clientes    | Registro, validaciones y listado dinámico.                      |
| Pedidos     | Registro, validaciones e historial dinámico.                    |
| Inventario  | Actualización de existencias y rechazo de pedidos inválidos.    |
| Estado      | Conservación de los formularios y consistencia de los datos.    |
| Retroceso   | Flecha de navegación y acción nativa de Android.                |
| Usabilidad  | Distribución visual, interacción táctil y fluidez general.      |

---

## 11. Evidencias académicas

Las evidencias del desarrollo se organizan dentro del directorio `evidencias`.

```text
evidencias/
├── semana-4/
├── semana-5/
└── semana-6/
```

La documentación de la semana 6 incluirá los resultados de las pruebas funcionales y las evidencias
del funcionamiento de las características implementadas.

El formato definitivo de las evidencias se ajustará a las instrucciones de la evaluación y a las
indicaciones del docente.

---

## 12. Limitaciones actuales

El proyecto corresponde a una aplicación académica de alcance definido.

Actualmente presenta las siguientes limitaciones:

- Los datos se almacenan en memoria.
- No existe persistencia permanente de clientes, pedidos o inventario.
- Los registros pueden perderse al finalizar el proceso de la aplicación.
- El catálogo contiene un producto predefinido.
- No se implementan operaciones de edición o eliminación de registros.
- No existe autenticación de usuarios.
- No se integra una plataforma de pagos.
- No existe seguimiento real de entregas.
- No se utilizan servicios externos ni bases de datos remotas.

Estas limitaciones corresponden al alcance actual del proyecto y permiten concentrar el desarrollo
en los resultados de aprendizaje establecidos.

---

## 13. Posibles mejoras futuras

- Persistencia local mediante Room.
- Incorporación de múltiples productos.
- Selección y personalización de pizzas.
- Edición y eliminación de clientes.
- Gestión avanzada del estado de los pedidos.
- Autenticación de usuarios.
- Integración con servicios externos.
- Implementación de pruebas automatizadas.
- Ampliación de las funcionalidades administrativas.

Estas mejoras no forman parte de los requisitos obligatorios de la evaluación de la semana 6.

---

## 14. Propósito académico

El proyecto permite aplicar e integrar conocimientos relacionados con:

- Programación orientada a objetos.
- Programación en Kotlin.
- Modularización de aplicaciones.
- Separación de responsabilidades.
- Validación de datos.
- Gestión del estado.
- Programación asíncrona.
- Desarrollo de interfaces declarativas.
- Animaciones y transiciones.
- Navegación interactiva.
- Experiencia de usuario.
- Pruebas funcionales.
- Control de versiones.

Durante la semana 6, el desarrollo se centra especialmente en la integración de animaciones, menús
interactivos y notificaciones de progreso para mejorar la experiencia de usuario mediante Jetpack
Compose.

---

## 15. Repositorio

**GitHub:** https://github.com/PanshoOw/pizzeria-app-android

**Asignatura:** Desarrollo App Móviles I (PMY2201).

**Institución:** Duoc UC.

**Actividad:** Semana 6 — Avanzando hacia Android Studio.

---

Proyecto desarrollado con fines educativos.