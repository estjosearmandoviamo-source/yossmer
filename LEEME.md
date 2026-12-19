# Yossmer: cómo obtener el APK (app de Android)

GitHub compila la app por ti, gratis. Solo subes esta carpeta.

## 1. Subir el proyecto (una sola vez, mejor desde la PC)
1. Entra a https://github.com y crea una cuenta (o inicia sesión).
2. Arriba a la derecha toca **+ › New repository**. Nombre: `yossmer`. Toca **Create repository**.
3. Toca **uploading an existing file**.
4. Descomprime `Yossmer-APK-proyecto.zip` y **arrastra todo su contenido** (incluida la carpeta `.github`).
5. Abajo toca **Commit changes**.

## 2. Esperar la compilación (5 a 10 minutos)
1. Entra a la pestaña **Actions** del repositorio.
2. Verás "Construir APK de Yossmer" girando 🟡. Si no arranca solo, tócalo y luego **Run workflow**.
3. Cuando salga ✅, entra a esa ejecución y baja hasta **Artifacts**.
4. Descarga **Yossmer-APK** (es un .zip). Adentro está **Yossmer.apk**.

## 3. Instalar en el teléfono
1. Pasa `Yossmer.apk` al teléfono (WhatsApp, Drive o cable) y ábrelo.
2. Si pregunta, permite **"Instalar apps desconocidas"**.
3. Si Play Protect avisa, toca **Más detalles › Instalar de todas formas** (pasa con toda app que no viene de Play Store).

## 4. Primera vez que abres Yossmer
- Te pregunta **tu nombre** y la agenda se adapta a ti.
- Después pedirá los permisos: pedirá notificaciones, micrófono y ubicación. Acepta todo.
- Para que las alarmas nunca fallen: **Ajustes del teléfono › Apps › Yossmer › Batería › Sin restricciones** y activa **Inicio automático** si existe.
- Prueba en ⚙️ › **"Probar con la app cerrada"**: cierra Yossmer y en 1 minuto debe sonar.

## Si la compilación sale ❌
Entra a la ejecución, toca el paso en rojo y copia el error. Pásaselo a Claude y lo corrige.

## Para cambiar la app después
Reemplaza `www/index.html` en GitHub. Se vuelve a compilar sola y sale un APK nuevo.

## Abrir la agenda con la voz
Di: **«Hey Google, abre Ver Agenda»**. La primera vez el Asistente pide confirmar cuál app es.
También aparece al mantener presionado el ícono de Yossmer.
