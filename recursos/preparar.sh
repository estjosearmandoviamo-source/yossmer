#!/usr/bin/env bash
# Agrega permisos, ícono, sonido y pantalla de carga al proyecto Android generado por Capacitor
set -e
M=android/app/src/main

# 1) Permisos que Yossmer pide al usuario
PERMISOS='    <uses-permission android:name="android.permission.RECORD_AUDIO" />\
    <uses-permission android:name="android.permission.MODIFY_AUDIO_SETTINGS" />\
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />\
    <uses-permission android:name="android.permission.USE_EXACT_ALARM" />\
    <uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />\
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />\
    <uses-permission android:name="android.permission.WAKE_LOCK" />\
    <uses-permission android:name="android.permission.VIBRATE" />\
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />\
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />\
    <uses-feature android:name="android.hardware.location.gps" android:required="false" />\
</manifest>'
sed -i "s#</manifest>#${PERMISOS}#" $M/AndroidManifest.xml

# 2) Íconos, sonido de alarma y pantalla de carga
cp -r recursos/res/* $M/res/

echo "Permisos agregados:"
grep -c "uses-permission" $M/AndroidManifest.xml
