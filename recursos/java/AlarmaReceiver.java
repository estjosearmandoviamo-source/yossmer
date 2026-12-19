package com.chaski.agenda;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;

/**
 * Recibe la alarma a la hora exacta y muestra una pantalla completa
 * que se abre sola, aunque el telefono este bloqueado.
 */
public class AlarmaReceiver extends BroadcastReceiver {

    public static final String CANAL_ALARMA = "chaski_alarma_v2";
    public static final String CANAL_AVISO = "chaski_aviso_v2";

    /** Crea los dos canales: uno para la alarma fuerte y otro para los avisos previos. */
    public static void crearCanales(Context ctx) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        Uri sonido = Uri.parse("android.resource://" + ctx.getPackageName() + "/raw/alarma");
        AudioAttributes comoAlarma = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        NotificationChannel alarma = new NotificationChannel(
                CANAL_ALARMA, "Alarmas de Chaski", NotificationManager.IMPORTANCE_HIGH);
        alarma.setDescription("Suena fuerte a la hora exacta de cada tarea");
        alarma.setSound(sonido, comoAlarma);
        alarma.enableVibration(true);
        alarma.setVibrationPattern(new long[]{0, 700, 300, 700, 300, 1000});
        alarma.enableLights(true);
        alarma.setLightColor(0xFF7C5CFF);
        alarma.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        try { alarma.setBypassDnd(true); } catch (Exception e) { /* sin permiso de No molestar */ }
        nm.createNotificationChannel(alarma);

        NotificationChannel aviso = new NotificationChannel(
                CANAL_AVISO, "Avisos con anticipacion", NotificationManager.IMPORTANCE_HIGH);
        aviso.setDescription("Te avisa un dia antes o minutos antes");
        aviso.setSound(sonido, comoAlarma);
        aviso.enableVibration(true);
        aviso.setVibrationPattern(new long[]{0, 300, 200, 300});
        aviso.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(aviso);
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        int id = intent.getIntExtra("id", 1);
        String titulo = intent.getStringExtra("titulo");
        String cuerpo = intent.getStringExtra("cuerpo");
        boolean esAviso = intent.getBooleanExtra("aviso", false);
        if (titulo == null) titulo = "Chaski";
        if (cuerpo == null) cuerpo = "";

        crearCanales(ctx);

        // Al abrirse muestra la pantalla de alarma de la app
        Intent abrir = new Intent(ctx, MainActivity.class);
        abrir.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        abrir.putExtra("alarma_id", id);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi = PendingIntent.getActivity(ctx, id, abrir, flags);

        NotificationCompat.Builder b = new NotificationCompat.Builder(
                ctx, esAviso ? CANAL_AVISO : CANAL_ALARMA)
                .setSmallIcon(R.drawable.ic_stat_chaski)
                .setColor(0xFF7C5CFF)
                .setContentTitle(titulo)
                .setContentText(cuerpo)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(cuerpo))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(esAviso ? NotificationCompat.CATEGORY_REMINDER : NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setDefaults(NotificationCompat.DEFAULT_ALL);

        if (!esAviso) {
            // Esto es lo que abre la pantalla completa aunque el telefono este bloqueado
            b.setFullScreenIntent(pi, true);
            b.setOngoing(true);
        }

        NotificationManager nm = (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(id, b.build());
    }
}
