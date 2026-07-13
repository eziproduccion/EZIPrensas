# Documentación de Entrega Técnica: Aplicación EZI Prensas

Este documento contiene la información necesaria para compilar, entender y continuar el desarrollo de la aplicación móvil **EZI Prensas**.

## 1. Información General del Proyecto
*   **Descripción breve:** Aplicación nativa diseñada para el control y seguimiento de procesos en el departamento de prensas, incluyendo gestión de planes de trabajo, registro de paros, validación de calidad y visualización de dibujos técnicos.
*   **Estado actual:** En producción versión 2.1.0.
*   **Repositorio principal:** [EZIPrensas](https://github.com/eziProduccion/EZIPrensas.git) *(Confirmar URL con el equipo de IT)*.
*   **Rama principal de desarrollo:** `master`

## 2. Requisitos del Entorno de Desarrollo
Para levantar este proyecto sin errores de compatibilidad, asegúrate de tener la siguiente configuración:

*   **IDE:** Android Studio Flamingo o superior.
*   **Versión de Java (JDK):** JDK 11.
*   **Gradle Plugin Version:** 7.3.1
*   **Gradle Wrapper Version:** 7.4
*   **Min SDK:** 19 (Android 4.4 KitKat) | **Target SDK:** 33 (Android 13)

## 3. Configuración Inicial (How-to-Build)
Pasos para que el proyecto compile desde cero:

1.  **Clonar el repositorio:** `git clone https://github.com/eziProduccion/EZIPrensas.git`
2.  **Archivos Requeridos (Excluidos de Git por seguridad):**
    *   `keystore.properties`: Debe estar en la raíz del proyecto. Define los endpoints críticos (`ACCESS_TOKEN`, `ACCESS_PING`, `ACCESS_ISOMETRICO`, etc.) para redes locales (172.x.x.x) y externas.
    *   `google-services.json`: Descargar de la consola de Firebase y colocar en la carpeta `/app/`.
3.  **Sincronizar:** Realizar un *Sync Project with Gradle Files*.
4.  **Ejecución:** Se recomienda un dispositivo físico (tablet o smartphone) para validar el escaneo de códigos QR y la visualización de dibujos.

## 4. Stack Tecnológico y Arquitectura
*   **Lenguajes:** Java (Lenguaje principal).
*   **Arquitectura:** Basada en Actividades con controladores de apoyo.
*   **Conexión a Red / APIs:** **Volley** para peticiones REST y sincronización de datos JSON.
*   **Servicios en la Nube:** **Firebase** (Realtime Database para configuración, Cloud Messaging para notificaciones y Storage para descarga de APKs y recursos).
*   **Librerías de Terceros Clave:**
    *   **Escaneo:** ZXing (`me.dm7.barcodescanner:zxing`) para lectura de códigos en prensas.
    *   **Imágenes:** Picasso para la carga y visualización de isométricos/dibujos.
    *   **UI/UX:** Material Design Components, RecyclerView y ConstraintLayout.
*   **Persistencia de Datos:** SharedPreferences y manejo de archivos locales para configuraciones de servidor.

### Estructura de Paquetes Clave
`com.example.eziprensas/`
├── `activities/`   # Pantallas: Corte, ScannerQR, verDibujo, RegistrarParo, pantallaCalidad.
├── `controller/`   # Lógica de negocio y diálogos personalizados.
├── `service/`      # Servicios de Firebase Messaging y procesos en segundo plano.
├── `modelo/`       # Definición de objetos de datos.
├── `recycler/`     # Adaptadores para listas dinámicas (CustomAdapter).
└── `interfaces/`   # Contratos de comunicación.

## 5. Notas de Mantenimiento
*   **Ambientes de Servidor:** La aplicación soporta conexión dual (Local/Externo). Las IPs y rutas se configuran dinámicamente desde `keystore.properties` y son accesibles vía `BuildConfig`.
*   **Actualizaciones Automáticas:** Existe un módulo de `AutoUpdate` que verifica versiones contra Firebase Storage para facilitar el despliegue de nuevas versiones en planta sin intervención manual.
*   **Visualización de Dibujos:** Utiliza `Picasso` para renderizar archivos isométricos necesarios para el operador.

---
*Powered by EZI PRODUCTION SYSTEM*