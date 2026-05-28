package com.example.lab5_20216352;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class NotificationHelper {

    public static final String CHANNEL_ANNUAL = "channel_annual";
    public static final String CHANNEL_ONCE = "channel_once";

    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_TEXT = "extra_text";
    public static final String EXTRA_ID = "extra_id";
    public static final String EXTRA_ANNUAL = "extra_annual";

    /** Crea los dos canales (solo API >= 26). */
    public static void createChannels(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm = context.getSystemService(NotificationManager.class);

            NotificationChannel annual = new NotificationChannel(
                    CHANNEL_ANNUAL,
                    "Eventos anuales",
                    NotificationManager.IMPORTANCE_HIGH);
            annual.setDescription("Recordatorios de eventos con periodicidad anual");

            NotificationChannel once = new NotificationChannel(
                    CHANNEL_ONCE,
                    "Eventos unicos",
                    NotificationManager.IMPORTANCE_DEFAULT);
            once.setDescription("Recordatorios de eventos de una sola vez");

            nm.createNotificationChannel(annual);
            nm.createNotificationChannel(once);
        }
    }

    private static PendingIntent buildPendingIntent(Context context, Event event) {
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra(EXTRA_ID, event.id);
        intent.putExtra(EXTRA_TITLE, "Recordatorio: " + event.name);
        intent.putExtra(EXTRA_TEXT, "El evento ocurrira el " + event.getFormattedDate());
        intent.putExtra(EXTRA_ANNUAL, event.isAnnual());

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return PendingIntent.getBroadcast(context, (int) event.id, intent, flags);
    }

    /** Cancela la programacion previa y la vuelve a crear con los datos actuales. */
    public static void scheduleNotification(Context context, Event event) {
        cancelNotification(context, event);

        long now = System.currentTimeMillis();
        long eventTime = event.getNextOccurrence().getTimeInMillis();
        if (eventTime <= now) {
            return; // el evento ya ocurrio; no programamos
        }

        long triggerAt = event.getNotificationTimeMillis();
        if (triggerAt <= now) {
            // La hora de recordatorio ya paso pero el evento sigue pendiente:
            // notificamos enseguida para no perder el aviso.
            triggerAt = now + 5000;
        }

        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        PendingIntent pi = buildPendingIntent(context, event);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !am.canScheduleExactAlarms()) {
            am.set(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        } else {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi);
        }
    }

    public static void cancelNotification(Context context, Event event) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        am.cancel(buildPendingIntent(context, event));
    }
}
