package com.studyflow.util;

public final class Constants {

    private Constants() {}

    public static final String PREFS_NAME = "studyflow_prefs";
    public static final String PREF_NOTIFICATIONS_ENABLED = "notificationsEnabled";
    public static final String PREF_NOTIFICATION_ADVANCE_MINUTES = "notificationAdvanceMinutes";
    public static final String PREF_OLLAMA_BASE_URL = "ollamaBaseUrl";

    public static final String DEFAULT_OLLAMA_BASE_URL = "http://10.0.2.2:11434";
    public static final String OLLAMA_MODEL = "phi3:mini";
    public static final int DEFAULT_NOTIFICATION_ADVANCE_MINUTES = 15;

    public static final String NOTIFICATION_CHANNEL_ID = "studyflow_channel";
    public static final String NOTIFICATION_CHANNEL_NAME = "StudyFlow Lembretes";
    public static final int NOTIFICATION_ID_BASE = 1000;

    public static final String WORK_TAG_REMINDER = "study_reminder";
    public static final String WORK_KEY_SESSAO_ID = "sessaoId";
    public static final String WORK_KEY_MATERIA = "materia";
    public static final String WORK_KEY_ADVANCE_MINUTES = "advanceMinutes";

    public static final String ARG_PLANO_ID = "planoId";
    public static final String ARG_SESSAO_ID = "sessaoId";

    public static final int DEFAULT_SESSION_DURATION_MINUTES = 60;
}
