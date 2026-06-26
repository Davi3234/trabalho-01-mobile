package com.studyflow.worker;

import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.studyflow.MainActivity;
import com.studyflow.R;
import com.studyflow.data.database.StudyFlowDatabase;
import com.studyflow.model.PlanoEstudo;
import com.studyflow.model.SessaoEstudo;
import com.studyflow.util.Constants;

public class StudyReminderWorker extends Worker {

    public StudyReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        long sessaoId = getInputData().getLong(Constants.WORK_KEY_SESSAO_ID, -1);
        if (sessaoId < 0) return Result.failure();

        Context context = getApplicationContext();
        StudyFlowDatabase db = StudyFlowDatabase.getInstance(context);

        SessaoEstudo sessao = db.sessaoEstudoDao().findById(sessaoId);
        if (sessao == null || !SessaoEstudo.STATUS_PLANEJADA.equals(sessao.getStatus())) {
            return Result.success();
        }

        PlanoEstudo plano = db.planoEstudoDao().findById(sessao.getPlanoId());
        String materia = plano != null ? plano.getMateria() : "Estudo";

        int advanceMinutes = getInputData().getInt(Constants.WORK_KEY_ADVANCE_MINUTES, 15);
        String titulo = advanceMinutes > 0
                ? "Sua sessão começa em " + advanceMinutes + " minutos"
                : "Hora de estudar!";
        String corpo = "Hora de estudar " + materia + ".";

        exibirNotificacao(context, sessaoId, titulo, corpo);
        return Result.success();
    }

    private void exibirNotificacao(Context context, long sessaoId, String titulo, String corpo) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, (int) sessaoId, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(
                context, Constants.NOTIFICATION_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(titulo)
                .setContentText(corpo)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify((int) (Constants.NOTIFICATION_ID_BASE + sessaoId), builder.build());
        }
    }
}
