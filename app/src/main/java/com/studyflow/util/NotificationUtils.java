package com.studyflow.util;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;

import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.studyflow.model.SessaoEstudo;
import com.studyflow.worker.StudyReminderWorker;

import java.util.concurrent.TimeUnit;

public final class NotificationUtils {

    private NotificationUtils() {}

    public static void createNotificationChannel(Context context) {
        NotificationChannel channel = new NotificationChannel(
                Constants.NOTIFICATION_CHANNEL_ID,
                Constants.NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription("Lembretes de sessões de estudo");
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager != null) manager.createNotificationChannel(channel);
    }

    public static void scheduleNotification(Context context, SessaoEstudo sessao, int advanceMinutes) {
        long agora = System.currentTimeMillis();
        long disparo = sessao.getDataInicio() - TimeUnit.MINUTES.toMillis(advanceMinutes);
        long delay = disparo - agora;

        if (delay <= 0) return;

        Data data = new Data.Builder()
                .putLong(Constants.WORK_KEY_SESSAO_ID, sessao.getId())
                .putInt(Constants.WORK_KEY_ADVANCE_MINUTES, advanceMinutes)
                .build();

        OneTimeWorkRequest work = new OneTimeWorkRequest.Builder(StudyReminderWorker.class)
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(data)
                .addTag(Constants.WORK_TAG_REMINDER + "_" + sessao.getId())
                .build();

        WorkManager.getInstance(context).enqueue(work);
    }

    public static void cancelNotification(Context context, long sessaoId) {
        WorkManager.getInstance(context)
                .cancelAllWorkByTag(Constants.WORK_TAG_REMINDER + "_" + sessaoId);
    }
}
