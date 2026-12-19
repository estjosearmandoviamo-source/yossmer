package com.chaski.agenda;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;

import com.getcapacitor.JSArray;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import org.json.JSONObject;

import java.util.HashSet;
import java.util.Set;

/**
 * Programa alarmas de verdad en Android (las mismas que usa un despertador).
 * Suenan con el volumen de alarma y abren la app a pantalla completa.
 */
@CapacitorPlugin(name = "AlarmaChaski")
public class AlarmaPlugin extends Plugin {

    private static final String PREFS = "chaski_alarmas";
    private static final String CLAVE_IDS = "ids";

    private AlarmManager gestor() {
        return (AlarmManager) getContext().getSystemService(Context.ALARM_SERVICE);
    }

    private SharedPreferences prefs() {
        return getContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private PendingIntent sobre(int id, String titulo, String cuerpo, boolean aviso) {
        Intent i = new Intent(getContext(), AlarmaReceiver.class);
        i.setAction("com.chaski.agenda.ALARMA_" + id);
        i.putExtra("id", id);
        i.putExtra("titulo", titulo);
        i.putExtra("cuerpo", cuerpo);
        i.putExtra("aviso", aviso);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(getContext(), id, i, flags);
    }

    /** Borra todas las alarmas que habiamos puesto antes. */
    private void borrarTodas() {
        AlarmManager am = gestor();
        Set<String> ids = prefs().getStringSet(CLAVE_IDS, new HashSet<String>());
        for (String s : ids) {
            try {
                int id = Integer.parseInt(s);
                if (am != null) am.cancel(sobre(id, "", "", false));
            } catch (Exception e) { /* ya no existia */ }
        }
        prefs().edit().remove(CLAVE_IDS).apply();
    }

    @PluginMethod
    public void programar(PluginCall call) {
        try {
            borrarTodas();
            JSArray lista = call.getArray("alarmas");
            AlarmManager am = gestor();
            Set<String> guardados = new HashSet<>();
            int puestas = 0;

            if (lista != null && am != null) {
                for (int k = 0; k < lista.length(); k++) {
                    JSONObject a = lista.getJSONObject(k);
                    int id = a.getInt("id");
                    long cuando = a.getLong("cuando");
                    String titulo = a.optString("titulo", "Chaski");
                    String cuerpo = a.optString("cuerpo", "");
                    boolean aviso = a.optBoolean("aviso", false);
                    if (cuando <= System.currentTimeMillis()) continue;

                    PendingIntent pi = sobre(id, titulo, cuerpo, aviso);
                    if (aviso) {
                        // Aviso previo: exacto, pero sin pantalla completa
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cuando, pi);
                        } else {
                            am.setExact(AlarmManager.RTC_WAKEUP, cuando, pi);
                        }
                    } else {
                        // Alarma principal: la misma clase que usa el despertador del telefono
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            Intent ver = new Intent(getContext(), MainActivity.class);
                            ver.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            int f = PendingIntent.FLAG_UPDATE_CURRENT;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) f |= PendingIntent.FLAG_IMMUTABLE;
                            PendingIntent mostrar = PendingIntent.getActivity(getContext(), id, ver, f);
                            am.setAlarmClock(new AlarmManager.AlarmClockInfo(cuando, mostrar), pi);
                        } else {
                            am.setExact(AlarmManager.RTC_WAKEUP, cuando, pi);
                        }
                    }
                    guardados.add(String.valueOf(id));
                    puestas++;
                }
            }
            prefs().edit().putStringSet(CLAVE_IDS, guardados).apply();

            JSObject r = new JSObject();
            r.put("programadas", puestas);
            call.resolve(r);
        } catch (Exception e) {
            call.reject("No se pudo programar: " + e.getMessage());
        }
    }

    @PluginMethod
    public void cancelarTodas(PluginCall call) {
        borrarTodas();
        call.resolve();
    }

    /** ¿Puede poner alarmas a la hora exacta? (Android 12 en adelante lo pide aparte) */
    @PluginMethod
    public void puedeExactas(PluginCall call) {
        boolean puede = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager am = gestor();
            puede = am != null && am.canScheduleExactAlarms();
        }
        JSObject r = new JSObject();
        r.put("puede", puede);
        call.resolve(r);
    }

    @PluginMethod
    public void pedirExactas(PluginCall call) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                i.setData(Uri.parse("package:" + getContext().getPackageName()));
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                getContext().startActivity(i);
            }
            call.resolve();
        } catch (Exception e) {
            call.resolve();
        }
    }

    /** ¿El ahorro de bateria esta frenando a la app? */
    @PluginMethod
    public void bateriaLibre(PluginCall call) {
        boolean libre = true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PowerManager pm = (PowerManager) getContext().getSystemService(Context.POWER_SERVICE);
            libre = pm != null && pm.isIgnoringBatteryOptimizations(getContext().getPackageName());
        }
        JSObject r = new JSObject();
        r.put("libre", libre);
        call.resolve(r);
    }

    @PluginMethod
    public void pedirBateriaLibre(PluginCall call) {
        try {
            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
            i.setData(Uri.parse("package:" + getContext().getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
            call.resolve();
        } catch (Exception e) {
            try {
                Intent i2 = new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                i2.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                getContext().startActivity(i2);
            } catch (Exception e2) { /* algunos telefonos no tienen esa pantalla */ }
            call.resolve();
        }
    }

    /** Abre los ajustes de la app, para los permisos que Android no deja pedir solos. */
    @PluginMethod
    public void abrirAjustesApp(PluginCall call) {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            i.setData(Uri.parse("package:" + getContext().getPackageName()));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            getContext().startActivity(i);
        } catch (Exception e) { /* nada */ }
        call.resolve();
    }

    /** Quita la notificacion de una alarma que ya se atendio. */
    @PluginMethod
    public void limpiar(PluginCall call) {
        try {
            android.app.NotificationManager nm = (android.app.NotificationManager)
                    getContext().getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.cancelAll();
        } catch (Exception e) { /* nada */ }
        call.resolve();
    }
}
