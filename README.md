# 🍕 Pizzería Shiro

Aplicación móvil nativa para Android desarrollada con Kotlin, Jetpack Compose y Firebase, orientada a la digitalización de las operaciones de una pizzería.

## Información académica

| Información | Detalle |
|---|---|
| Institución | Duoc UC |
| Carrera | Analista Programador |
| Asignatura | Desarrollo App Móviles I (PMY2201) |
| Evaluación | Evaluación Final Transversal (EFT) |
| Estudiante | Francisco Villarzú Miraglia |
| Año | 2026 |

## 1. Descripción del proyecto

Pizzería Shiro permite gestionar clientes, pedidos, inventario y entregas mediante una aplicación móvil con persistencia de datos en Cloud Firestore.

El sistema incorpora autenticación, autorización basada en roles, seguimiento de pedidos en tiempo real, registro de actividades, promociones dinámicas y notificaciones automáticas.

Su objetivo es optimizar la operación de una pizzería, mejorar la coordinación de entregas y proporcionar información actualizada a los clientes.

## 2. Funcionalidades principales

### Administrador

- Inicio de sesión y recuperación de contraseña.
- Consulta del resumen general de la pizzería.
- Registro, consulta, edición y eliminación de clientes.
- Registro, consulta, edición y eliminación de pedidos.
- Búsqueda, filtrado y ordenamiento de información.
- Consulta del inventario y disponibilidad de productos.
- Asignación de pedidos a repartidores.
- Actualización del estado de los pedidos.
- Seguimiento de entregas en tiempo real.
- Consulta del historial de actividades.
- Filtrado de actividades por acción, entidad, fecha y búsqueda.
- Exportación de pedidos mediante archivos CSV.

### Repartidor

- Autenticación mediante credenciales autorizadas.
- Consulta exclusiva de pedidos asignados.
- Visualización de entregas pendientes y realizadas.
- Actualización del estado de las entregas.
- Registro automático de actividades asociadas a los cambios de estado.
- Seguimiento de pedidos mediante Firestore.

### Cliente

- Autenticación mediante credenciales autorizadas.
- Consulta exclusiva de sus propios pedidos.
- Seguimiento del estado de los pedidos en tiempo real.
- Consulta del historial de compras.
- Visualización de promociones activas.
- Notificaciones automáticas sobre nuevos pedidos y cambios de estado.
- Notificaciones de nuevas promociones.
- Recordatorios automáticos de entrega.

## 3. Tecnologías utilizadas

| Tecnología | Aplicación |
|---|---|
| Kotlin | Lenguaje principal de programación. |
| Jetpack Compose | Construcción declarativa de interfaces. |
| Material 3 | Componentes visuales y diseño de la aplicación. |
| Firebase Authentication | Autenticación y recuperación de contraseñas. |
| Cloud Firestore | Persistencia y sincronización de datos. |
| Firestore Security Rules | Autorización y protección de datos. |
| Kotlin Coroutines | Operaciones asíncronas y temporización. |
| Flow y callbackFlow | Observación reactiva de datos. |
| ViewModel | Gestión del estado de presentación. |
| Android Notifications | Notificaciones y recordatorios locales. |
| Compose Animation | Animaciones y transiciones visuales. |
| JUnit 4 | Pruebas unitarias. |
| Android Lint | Análisis estático del código. |
| Gradle | Compilación y gestión de dependencias. |
| Android Studio | Entorno de desarrollo. |
| Git y GitHub | Control de versiones. |

## 4. Arquitectura del proyecto

La aplicación utiliza una arquitectura modular basada en MVVM
(Model-View-ViewModel), complementada con el patrón Repository.

```text
PizzeriaApp/
├── app/
├── data/
├── ui/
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

| Módulo | Responsabilidad |
|---|---|
| app | Configuración, Activities, Application y componentes nativos de Android. |
| data | Modelos, reglas de negocio, repositorios y acceso a Firebase. |
| ui | Pantallas Compose, ViewModels, navegación y notificaciones. |
| utils | Funciones de validación reutilizables. |

### Flujo de información

```text
Usuario
   │
   ▼
Interfaz Jetpack Compose
   │
   ▼
ViewModel
   │
   ▼
Repository
   │
   ├── Firebase Authentication
   │
   └── Cloud Firestore
```

Los ViewModels administran el estado de presentación y delegan
las operaciones de acceso a datos en los repositorios.

Se utiliza inyección de dependencias mediante constructores y
factorías de ViewModel.

## 5. Persistencia de datos

Cloud Firestore constituye la fuente principal de datos de las
funcionalidades implementadas para la EFT.

### Colecciones

| Colección | Finalidad |
|---|---|
| usuarios | Perfiles, roles y autorización de acceso. |
| clientes | Información comercial de los clientes. |
| correosClientes | Control de correos electrónicos duplicados. |
| pedidos | Información, asignación y estado de los pedidos. |
| actividades | Registro de operaciones y trazabilidad. |
| inventario | Existencias y disponibilidad de productos. |
| promociones | Promociones disponibles para los clientes. |

Se emplean transacciones de Firestore en las operaciones que
requieren mantener la consistencia entre documentos relacionados.

Los repositorios utilizan consultas y listeners para obtener
información actualizada y observar cambios en tiempo real.

## 6. Autenticación y seguridad

La autenticación se realiza mediante Firebase Authentication,
utilizando correo electrónico y contraseña.

El sistema incorpora:

- Inicio y cierre de sesión.
- Restauración de sesiones.
- Recuperación de contraseña por correo electrónico.
- Validación de usuarios activos.
- Autorización basada en roles (RBAC).
- Restricción de acceso a documentos de Firestore.
- Validación de pertenencia de pedidos.
- Protección contra modificaciones no autorizadas de roles.
- Principio de mínimo privilegio.
- Protección del historial de actividades.

### Roles

| Operación | Administrador | Repartidor | Cliente |
|---|---|---|---|
| Gestionar clientes | Sí | No | No |
| Gestionar pedidos | Sí | Limitado | No |
| Consultar pedidos asignados | Sí | Sí | No |
| Consultar pedidos propios | Sí | No | Sí |
| Actualizar estados de entrega | Sí | Pedidos asignados | No |
| Consultar historial administrativo | Sí | No | No |
| Consultar inventario | Sí | No | No |
| Consultar promociones activas | Sí* | No | Sí |

\* Permiso de lectura establecido en las reglas de Firestore.

Las cuentas se aprovisionan administrativamente mediante
Firebase Console.

Los perfiles con rol CLIENTE se vinculan con su registro
comercial mediante el atributo clienteId.

## 7. Gestión de pedidos

Los pedidos contienen información relacionada con:

- Cliente.
- Tipo de pizza.
- Ingredientes.
- Tamaño.
- Cantidad.
- Dirección de entrega.
- Preferencias de entrega.
- Repartidor asignado.
- Estado.
- Fecha de creación.

### Estados permitidos

```text
En preparación
      │
      ▼
En camino
      │
      ▼
Entregado
```

Las transiciones del repartidor se validan mediante reglas de
seguridad y se registran junto con la actividad correspondiente.

## 8. Historial de actividades

El sistema registra operaciones relacionadas con la gestión de
clientes, pedidos y entregas.

Cada actividad contiene información como:

- Acción realizada.
- Entidad afectada.
- Identificador de la entidad.
- Descripción.
- Responsable.
- Fecha.
- Estados anterior y nuevo, cuando corresponde.
- Campos modificados, cuando corresponde.

El historial admite búsqueda, filtros y ordenamiento cronológico.

Los registros son inmutables desde la aplicación para preservar
la trazabilidad de las operaciones.

## 9. Notificaciones automáticas

Las notificaciones nativas de Android se generan a partir de
cambios observados en Cloud Firestore.

| Evento | Notificación |
|---|---|
| Nuevo pedido | Confirmación de recepción. |
| Cambio de estado | Información actualizada del pedido. |
| Pedido en camino | Alerta de entrega. |
| Pedido entregado | Confirmación de entrega. |
| Nueva promoción | Aviso comercial. |
| Pedido que permanece en camino | Recordatorio automático. |

Las promociones se administran mediante Firebase Console.

El intervalo demostrativo de los recordatorios es de 60 segundos.

El sistema contempla mecanismos para evitar notificaciones
históricas y recordatorios repetidos durante una misma observación.

Los recordatorios se cancelan cuando el pedido deja de estar
en camino o cuando finaliza la observación correspondiente.

### Alcance

Las notificaciones de pedidos y promociones dependen de que
el portal mantenga activa la observación de Firestore.

No se implementa un servicio push independiente mediante
Firebase Cloud Messaging.

Los recordatorios no persisten después del cierre completo
de la aplicación.

## 10. Interfaz y experiencia de usuario

La interfaz utiliza Jetpack Compose y Material 3.

Se incorporan:

- Logotipo vectorial personalizado.
- Formularios con validaciones.
- Botones y menús de navegación.
- Tarjetas informativas.
- Listados dinámicos mediante LazyColumn.
- Indicadores de carga.
- Mensajes de error y confirmación.
- Categorías de pedidos y promociones.
- Animaciones Fade In y Fade Out.
- Transiciones Crossfade.
- Adaptación al tema del dispositivo.

## 11. Manejo de errores y optimización

La aplicación contempla:

- Validación de datos de entrada.
- Control de excepciones.
- Gestión de errores de autenticación.
- Gestión de errores de conexión.
- Manejo de errores de autorización.
- Validación de existencias disponibles.
- Prevención de operaciones duplicadas.
- Cancelación de corrutinas.
- Liberación de listeners de Firestore.
- Temporización sin bloquear el hilo principal.
- Uso de identificadores únicos en listas dinámicas.

Se distinguen los datos provenientes de la caché de aquellos
confirmados por el servidor en los repositorios reactivos.

## 12. Requisitos de ejecución

- Android Studio.
- Android SDK correspondiente a la configuración del proyecto.
- Android 7.0 o superior (API 24).
- JDK compatible con la configuración de Gradle.
- Conexión a Internet.
- Proyecto Firebase configurado.
- Proveedor de autenticación por correo y contraseña habilitado.
- Cloud Firestore configurado.
- Reglas de seguridad correspondientes al proyecto.

## 13. Instalación y ejecución

1. Obtener el código fuente del proyecto.

2. Abrir la carpeta PizzeriaApp mediante Android Studio.

3. Configurar Firebase para la aplicación Android con el
   identificador:

   `com.example.pizzeriaapp`

4. Incorporar el archivo de configuración:

   `app/google-services.json`

5. Configurar las colecciones, reglas y cuentas autorizadas
   en Firebase.

6. Sincronizar el proyecto con Gradle.

7. Seleccionar un emulador o dispositivo Android compatible.

8. Ejecutar la aplicación.

El archivo google-services.json se mantiene excluido del
repositorio público mediante .gitignore.

No se incluyen contraseñas de usuarios en la documentación
ni en el código fuente.

## 14. Compilación

Desde PowerShell, ubicado en la raíz del proyecto:

```powershell
.\gradlew.bat :app:assembleDebug
```

El APK generado se encuentra en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 15. Pruebas unitarias

Ejecutar:

```powershell
.\gradlew.bat testDebugUnitTest
```

### Resultados de la verificación

| Módulo | Pruebas | Superadas | Fallidas |
|---|---:|---:|---:|
| app | 1 | 1 | 0 |
| data | 10 | 10 | 0 |
| ui | 1 | 1 | 0 |
| utils | 1 | 1 | 0 |
| Total | 13 | 13 | 0 |

Las pruebas incluyen nueve casos relacionados con las reglas
de negocio del repositorio en memoria y cuatro pruebas de
ejemplo de los módulos.

Entre los casos evaluados se encuentran:

- Registro válido de clientes.
- Rechazo de correos duplicados.
- Rechazo de correos inválidos.
- Rechazo de pedidos de clientes inexistentes.
- Validación de cantidades.
- Registro de pedidos con stock suficiente.
- Rechazo de pedidos con stock insuficiente.
- Consulta del inventario.
- Consistencia del resumen y las existencias.

Estas pruebas no constituyen pruebas automatizadas de
integración con Firebase.

## 16. Análisis estático

Ejecutar:

```powershell
.\gradlew.bat lintDebug
```

La tarea finalizó correctamente durante la verificación de
la EFT.

Se identificaron 31 observaciones relacionadas principalmente
con versiones disponibles de dependencias, recursos sin uso
y recomendaciones de configuración.

Dos comprobaciones específicas de Lifecycle fueron omitidas
por incompatibilidad de sus componentes de análisis.

No se encontraron referencias directas a las API asociadas
a dichas comprobaciones en el código fuente examinado.

## 17. Resultados técnicos

Verificaciones ejecutadas el 14 de diciembre de 2026:

| Verificación | Resultado |
|---|---|
| Pruebas unitarias | BUILD SUCCESSFUL |
| Android Lint | BUILD SUCCESSFUL |
| Compilación del APK | BUILD SUCCESSFUL |

## 18. Evolución del proyecto

PizzeriaApp conserva componentes desarrollados durante las
actividades anteriores de la asignatura, entre ellos:

- Repositorio en memoria.
- Foreground Service demostrativo.
- Content Provider.
- Broadcast Receiver.
- Intents explícitos e implícitos.
- Enlaces externos.
- Exportación CSV.

Para la EFT, la gestión principal del aplicativo fue ampliada
mediante Firebase Authentication y Cloud Firestore,
incorporando persistencia, seguridad y acceso diferenciado
para administradores, repartidores y clientes.

## 19. Repositorio

https://github.com/PanshoOw/pizzeria-app-android

## 20. Autor

**Francisco Villarzú Miraglia**

Analista Programador — Duoc UC.

Proyecto académico desarrollado para la Evaluación Final
Transversal de Desarrollo App Móviles I.

## 21. Confirmación de recepción

El cliente puede confirmar si recibió correctamente su pedido
una vez que la administración o el repartidor registra su entrega.

### Respuestas disponibles

| Respuesta | Descripción |
|---|---|
| Pendiente | El cliente todavía no registra una respuesta. |
| Confirmada | El cliente confirma la recepción del pedido. |
| No recibida | El cliente informa que no recibió el pedido. |

La confirmación de recepción es independiente del estado
logístico del pedido.

### Seguridad e integridad

- Solo el cliente propietario puede registrar su respuesta.
- El pedido debe encontrarse en estado Entregado.
- La respuesta solamente puede registrarse una vez.
- El cliente no puede modificar el estado logístico.
- La fecha de confirmación utiliza la hora del servidor.
- La confirmación y su actividad se registran mediante una
  transacción atómica de Firestore.
- Las reglas de seguridad validan ambas operaciones.

### Gestión administrativa

El administrador puede visualizar las confirmaciones desde
la gestión de pedidos y la gestión de entregas.

Las respuestas se identifican visualmente mediante colores:

- Verde: recepción confirmada.
- Rojo: pedido no recibido.
- Neutro: confirmación pendiente.

El historial de actividades incorpora la acción
CONFIRMAR_RECEPCION para mantener la trazabilidad.

### Campos adicionales de Firestore

| Campo | Tipo |
|---|---|
| confirmacionRecepcion | string |
| fechaConfirmacionRecepcion | timestamp |

Los pedidos anteriores son compatibles con esta funcionalidad.

## 22. Identidad visual

La aplicación adopta el nombre comercial Pizzería Shiro.

Su identidad visual utiliza una paleta personalizada de
Material 3 inspirada en la gastronomía italiana.

| Color | Código hexadecimal |
|---|---|
| Rojo italiano | #B3262E |
| Verde albahaca | #287044 |
| Blanco cálido | #FFFCF8 |
| Crema | #F6F1EB |
| Gris carbón | #252925 |

La aplicación conserva la compatibilidad con los modos claro
y oscuro.

Los colores dinámicos de Android se encuentran desactivados
por defecto para preservar la identidad visual del producto.

El nombre comercial no modifica el identificador técnico
de la aplicación: com.example.pizzeriaapp.