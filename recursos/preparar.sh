#!/usr/bin/env bash
# Deja el proyecto Android listo: permisos, alarma a pantalla completa, atajo de voz, icono y sonido
set -e
M=android/app/src/main

# 1) Iconos, sonido de alarma, pantallas de carga y atajos
cp -r recursos/res/* $M/res/

# 2) Codigo propio: plugin de alarmas, receptor y pantalla principal
mkdir -p $M/java/com/chaski/agenda
cp recursos/java/*.java $M/java/com/chaski/agenda/

# 3) AndroidManifest: permisos, receptor, atajos y el alias de voz
python3 - "$M/AndroidManifest.xml" <<'PY'
import sys
ruta = sys.argv[1]
x = open(ruta, encoding='utf-8').read()

# --- Permisos ---
permisos = """    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.USE_FULL_SCREEN_INTENT" />
    <uses-permission android:name="android.permission.USE_EXACT_ALARM" />
    <uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
    <uses-permission android:name="android.permission.WAKE_LOCK" />
    <uses-permission android:name="android.permission.VIBRATE" />
    <uses-permission android:name="android.permission.DISABLE_KEYGUARD" />
    <uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-feature android:name="android.hardware.location.gps" android:required="false" />
</manifest>"""
assert x.count('</manifest>') == 1
x = x.replace('</manifest>', permisos)

# --- La pantalla principal debe poder verse sobre el bloqueo ---
viejo_act = '            android:launchMode="singleTask"\n            android:exported="true">'
nuevo_act = ('            android:launchMode="singleTask"\n'
             '            android:showWhenLocked="true"\n'
             '            android:turnScreenOn="true"\n'
             '            android:excludeFromRecents="false"\n'
             '            android:exported="true">')
assert x.count(viejo_act) == 1, 'no encontre la activity'
x = x.replace(viejo_act, nuevo_act)

# --- Accesos rapidos al mantener presionado el icono ---
atajos = """            </intent-filter>

            <meta-data android:name="android.app.shortcuts" android:resource="@xml/atajos" />

        </activity>

        <receiver
            android:name=".AlarmaReceiver"
            android:exported="false"
            android:enabled="true" />"""
assert x.count('            </intent-filter>\n\n        </activity>') == 1
x = x.replace('            </intent-filter>\n\n        </activity>', atajos)

# --- Alias "Ver Agenda" para abrir con el Asistente de Google ---
alias = """        <activity-alias
            android:name=".VerAgenda"
            android:targetActivity=".MainActivity"
            android:label="@string/alias_ver_agenda"
            android:icon="@mipmap/ic_launcher"
            android:roundIcon="@mipmap/ic_launcher_round"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity-alias>

    </application>"""
assert x.count('    </application>') == 1
x = x.replace('    </application>', alias)

open(ruta, 'w', encoding='utf-8').write(x)
print('Manifest listo')
PY

echo "Permisos: $(grep -c 'uses-permission' $M/AndroidManifest.xml)"
echo "Clases propias: $(ls $M/java/com/chaski/agenda/ | tr '\n' ' ')"
