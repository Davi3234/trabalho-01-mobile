package com.studyflow.worker;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.studyflow.data.database.StudyFlowDatabase;
import com.studyflow.model.SessaoEstudo;
import com.studyflow.util.Constants;
import com.studyflow.util.NotificationUtils;

import java.util.List;
import java.util.concurrent.Executors;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) return;

        Executors.newSingleThreadExecutor().execute(() -> {
            SharedPreferences prefs = context.getSharedPreferences(
                    Constants.PREFS_NAME, Context.MODE_PRIVATE);
            boolean habilitado = prefs.getBoolean(Constants.PREF_NOTIFICATIONS_ENABLED, true);
            if (!habilitado) return;

            int advance = prefs.getInt(
                    Constants.PREF_NOTIFICATION_ADVANCE_MINUTES,
                    Constants.DEFAULT_NOTIFICATION_ADVANCE_MINUTES);

            StudyFlowDatabase db = StudyFlowDatabase.getInstance(context);
            List<SessaoEstudo> planejadas = db.sessaoEstudoDao()
                    .findByStatusSync(SessaoEstudo.STATUS_PLANEJADA);

            for (SessaoEstudo sessao : planejadas) {
                NotificationUtils.scheduleNotification(context, sessao, advance);
            }
        });
    }
}
