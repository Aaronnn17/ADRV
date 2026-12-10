# 📋 Changelog - ADRV

Todas las actualizaciones, características, mejoras y correcciones notables de la aplicación **ADRV** quedarán documentadas en este archivo.

---

## [0.5.0] - 2026-12-10

### 🚀 Nuevas Funcionalidades y Mejoras Principales

* **Actualización desde la Propia App:**
  * Nueva opción integrada en la aplicación para comprobar y descargar actualizaciones directamente sin tener que buscarlas manualmente.
* **Abono Digital Validado en Estadio:**
  * Confirmado el funcionamiento real del pase digital y su código de barras en los tornos del estadio tras probarlo en partido oficial (Rayo - Levante), manteniendo la detección de formato, nitidez sin difuminado y modo a pantalla completa con brillo alto.

---

## [0.4.0] - 2026-11-23

### 🚀 Nuevas Funcionalidades y Mejoras Principales

* **Nuevo Código de Barras con Formato Real (`AbonoData.kt`, `AbonoStorage.kt`, `AbonoAnalyzer.kt`, `BarcodeGenerator.kt` y `AbonoScreen.kt`):**
  * Detección y guardado del formato real del código de barras escaneado (ITF, Code 39, Code 128, EAN-13, Codabar, etc.) en lugar de forzar siempre Code 128.
  * Generación nítida sin difuminado (`FilterQuality.None`) con fondo blanco y margen (*quiet zone*) para facilitar la lectura en los tornos.
* **Widget del Tiempo para el Día de Partido (`WeatherData.kt`, `RayoRepository.kt`, `MatchWeatherWidget.kt`, `HoyScreen.kt` y `MatchStatsScreen.kt`):**
  * Integración del pronóstico meteorológico del partido desde `weather.json` mediante un widget compacto y desplegable con icono animado, evolución por franjas y probabilidad de lluvia.
* **Nuevas Animaciones y Microinteracciones (`MotionUtils.kt`, `MainScreen.kt`, `MatchStatsScreen.kt`, `NoticiasScreen.kt` y `SettingsBottomSheet.kt`):**
  * Efectos elásticos (`bounceClick`, `jellyClick`), barra inferior con píldora deslizante e iconos animados, números con efecto cuentakilómetros (`OdometerText`), campana animada (`AnimatedBellIcon`) y transiciones fluidas en filtros y paneles.

### 🛠️ Retoques de la App
* Ajustes visuales y de integración en el abono digital (efecto 3D al interactuar y eliminación de la marca "DIGI"), en los paneles desplegables y en la carga/actualización de datos en pantalla.
  
---

## [0.3.0] - 2026-11-16

### 🚀 Nuevas Funcionalidades y Mejoras Principales

* **Sistema de Notificaciones Push y Worker en Segundo Plano:**
  * Integración de `WorkManager` para comprobar de forma periódica y autónoma las actualizaciones de la API y nuevos artículos en segundo plano.
  * Avisos automáticos en el dispositivo al detectar nuevas noticias o confirmaciones oficiales de horarios de partidos.
  * Navegación inteligente (*Deep Linking* interno): al pulsar una notificación push de noticia, se abre directamente el visor web correspondiente; al pulsar la de un partido confirmado, la app dirige al usuario al calendario con el detalle del encuentro.
* **Gestión Inteligente de Novedades y Estado "Leído / No Leído":**
  * Historial persistente en la pantalla de inicio ("Últimas Novedades") con indicadores de elementos pendientes mediante el icono de un rayo (⚡).
  * Sistema interactivo de lectura: las notificaciones y noticias marcan su estado como leído automáticamente al consultarlas, incorporando además un botón superior de **"Marcar todas como leídas"**.
* **Personalización y Ajustes de la App (Modo Claro / Oscuro):**
  * Incorporación de un nuevo menú de **Ajustes** accesible mediante icono de engranaje en la cabecera institucional (`RayoHeader`).
  * Implementación de un conmutador (*Switch*) para alternar de forma fluida entre el modo claro y el modo oscuro adaptado a las preferencias del usuario.
* **Leyenda y Filtros Avanzados en el Calendario:**
  * Nueva barra de leyenda explicativa al pie del calendario para identificar claramente los iconos de partidos en casa (Local), fuera (Visitante) y encuentros con horario pendiente de confirmación.
  * Indicadores visuales específicos para distinguir los partidos con fecha y hora oficial confirmada frente a aquellos pendientes de designación.
* **Traducciones y Enriquecimiento de la Plantilla:**
  * Adaptación completa de las nacionalidades de los jugadores de la plantilla al castellano mediante los códigos ISO oficiales de países.
  * Optimización de los modales flotantes inferiores (*ModalBottomSheet*) para consultar perfiles de futbolistas y detalles de partidos con animaciones fluidas y diseño minimalista.
* **Scrapers y Automatización (GitHub Actions Avanzado):**
  * Optimización de los flujos en Python con mayor frecuencia de ejecución los fines de semana de jornada para refrescar marcadores, clasificaciones y noticias en tiempo real.
  * Robustecimiento del motor RSS para evitar bloqueos de Cloudflare y extraer con éxito las imágenes de portada de todas las fuentes de la grada y medios oficiales.

---

## [0.2.0] - 2026-11-13

### 🚀 Nuevas Funcionalidades y Mejoras Principales

* **Sistema Inteligente de Novedades y Alertas en Directo:**
  * Implementación de un historial persistente de alertas en la pantalla principal ("Últimas Novedades") que rastrea de forma autónoma cambios de horarios en los próximos partidos y publicaciones de nuevas noticias.
  * Sincronización inteligente de la campana de notificaciones superior con contador dinámico de elementos no leídos y un panel desplegable de avisos.
  * Capacidad de hacer clic en cualquier tarjeta del historial de novedades para abrir directamente el detalle del partido o el visor web de la noticia correspondiente.
* **Integración y Gestión de Múltiples Fuentes de Noticias:**
  * Ampliación del motor de RSS para soportar la web oficial del **Rayo Vallecano**, colectivos de la grada como **Bukaneros** y medios locales independientes.
  * Sistema de filtros por etiquetas/píldoras (Chips) en la pantalla de noticias para ordenar cómodamente la lectura según la fuente preferida.
  * Corrección y optimización en la carga de imágenes (soporte universal de formatos y conversión automática mediante CDN proxy para evitar fallos de renderizado en dispositivos Android antiguos).
* **Calendario, Horarios y Ficha de Partidos Mejorados:**
  * Indicadores visuales específicos en el calendario para distinguir los encuentros con horario oficial confirmado frente a aquellos pendientes de designación.
  * Tarjeta del próximo partido (*NextMatchCard*) optimizada con carga de escudos oficiales en alta resolución, fechas adaptadas al huso horario de Madrid (`Europe/Madrid`), nombre del estadio y competición.
  * Soporte para modales y diálogos flotantes al interactuar con las fechas del calendario.
* **Abono Digital Estilo Wallet & Escaneo Inteligente:**
  * Rediseño estético completo del pase digital para replicar con alta fidelidad la textura y distribución del carnet físico de abonado del Rayo Vallecano.
  * Integración de reconocimiento óptico de caracteres (OCR) y escáner de códigos de barras (Code 128) para la lectura automática de datos a partir de una foto del carnet.
  * Efectos visuales de escaneo en directo y mejoras de rendimiento en la persistencia local de imágenes.
* **Sección "El Equipo" (Clasificación y Plantilla):**
  * Tabla de clasificación de La Liga adaptada en formato compacto con diferenciación por colores de zonas europeas y de descenso.
  * Listado de plantilla completo organizado por demarcaciones (Porteros, Defensas, Centrocampistas y Delanteros) enriquecido con detalles individuales y representación de nacionalidades mediante emojis de banderas.

### 🛠️ Correcciones y Optimización Técnica
* **Arquitectura de Datos Desacoplada (GitHub as a Server):**
  * Automatización mediante **GitHub Actions** y scripts de Python optimizados para consultar periódicamente las APIs de fútbol y feeds RSS, actualizando los archivos JSON estáticos en el repositorio y evitando agotar los límites de cuota gratuitos.
* **Interfaz Moderna con Jetpack Compose y Material 3:**
  * Rediseño de la cabecera institucional (*RayoHeader*) con el escudo oficial centrado, la firma corporativa (`by @Aaronnn17`) y controles de notificaciones limpios.
  * Eliminación de componentes obsoletos de Material 2 y adopción de una navegación fluida, limpia y unificada con la paleta de colores del club (Franja roja y acentos dorados).

---

## [0.1.0] - 2026-11-10

### 🚀 Lanzamiento Inicial
* Estructura base de la aplicación nativa en **Android** desarrollada en **Kotlin** y **Jetpack Compose**.
* Configuración inicial del proyecto, gestión de dependencias y despliegue del repositorio open source.
