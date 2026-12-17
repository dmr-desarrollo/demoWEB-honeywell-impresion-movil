# DMR Puente: diagnóstico Bluetooth

Prototipo aislado para EDA51 Android 8.1 (API 27). Pantalla HTML local dentro de WebView y puente Android que enumera dispositivos previamente vinculados, abre ajustes y guarda la selección. No busca dispositivos nuevos, no distingue impresoras, no conecta, no imprime y no usa Honeywell SDK ni DMR Print. No carga la web Netlify; la integración web queda pendiente. No se ha compilado ni probado en hardware.

## Compilación para laboratorio
Abrir `puente-demo` en Android Studio con JDK 17, Android SDK 35 y Gradle Android Plugin 8.5.2. Sin wrapper en este prototipo: Android Studio debe resolver Gradle y dependencias. Ejecutar `assembleDebug`. Requiere conexión para descargar herramientas y dependencias. Instalación solo en equipo de prueba autorizado.

El `targetSdk 28` se limita a validar Android 8.1 en laboratorio y no es adecuado para publicación; requiere modernización, gestión explícita de permisos Android 12+ y pruebas de seguridad antes de cualquier despliegue.

## Próximos pasos
1. Identificar versión de Android, emparejar RP4d y comprobar lista y almacenamiento local en EDA51.
2. Obtener autodiagnóstico y lenguaje de impresión activo; validar transporte Bluetooth y formato continuo de 3/4 pulgadas.
3. Implementar conexión y etiqueta de prueba con un protocolo documentado; verificar salida y legibilidad física.
4. Integrar el puente con la web solo tras diseñar control de origen y restringir navegación, interfaces JavaScript y comandos.
5. Validar compilación, permisos, reconexión, errores, seguridad y distribución. No exponer un puente a páginas remotas sin protección.
