#!/usr/bin/env bash
# Agrega permisos, atajo de voz, ícono y sonido al proyecto Android generado por Capacitor
set -e
M=android/app/src/main

# 1) Copiar íconos, sonido de alarma, pantallas de carga y atajos
cp -r recursos/res/* $M/res/

# 2) Editar el AndroidManifest: permisos, atajos y el alias "Ver Agenda"
python3 - "$M/AndroidManifest.xml" <<'PY'
import sys
ruta = sys.argv[1]
x = open(ruta, encoding='utf-8').read()

# --- Permisos que Yossmer necesita ---
permisos = """    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.USE_EXACT_ALARM" />
    <uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
    <uses-permission android:name="android.permission.WAKE_LOCK" />
    <uses-permission android:name="android.permission.VIBRATE" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-feature android:name="android.hardware.location.gps" android:required="false" />
</manifest>"""
assert x.count('</manifest>') == 1
x = x.replace('</manifest>', permisos)

# --- Accesos rápidos al mantener presionado el ícono ---
atajos = """            </intent-filter>

            <meta-data android:name="android.app.shortcuts" android:resource="@xml/atajos" />

        </activity>"""
assert x.count('            </intent-filter>\n\n        </activity>') == 1
x = x.replace('            </intent-filter>\n\n        </activity>', atajos)

# --- Alias "Ver Agenda": deja abrir la app diciéndole al Asistente de Google ---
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

echo "Permisos:"; grep -c "uses-permission" $M/AndroidManifest.xml
echo "Alias de voz:"; grep -c "activity-alias" $M/AndroidManifest.xml
