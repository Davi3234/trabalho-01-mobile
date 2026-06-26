package com.studyflow.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.studyflow.data.dao.PlanoEstudoDao;
import com.studyflow.data.dao.RegistroSessaoDao;
import com.studyflow.data.dao.SessaoEstudoDao;
import com.studyflow.data.dao.SessaoTopicoDao;
import com.studyflow.data.dao.TopicoEstudoDao;
import com.studyflow.model.PlanoEstudo;
import com.studyflow.model.RegistroSessao;
import com.studyflow.model.SessaoEstudo;
import com.studyflow.model.SessaoTopico;
import com.studyflow.model.TopicoEstudo;

@Database(
    entities = {
        PlanoEstudo.class,
        TopicoEstudo.class,
        SessaoEstudo.class,
        SessaoTopico.class,
        RegistroSessao.class
    },
    version = 1,
    exportSchema = false
)
public abstract class StudyFlowDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "studyflow.db";
    private static volatile StudyFlowDatabase instance;

    public abstract PlanoEstudoDao planoEstudoDao();
    public abstract TopicoEstudoDao topicoEstudoDao();
    public abstract SessaoEstudoDao sessaoEstudoDao();
    public abstract SessaoTopicoDao sessaoTopicoDao();
    public abstract RegistroSessaoDao registroSessaoDao();

    public static StudyFlowDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (StudyFlowDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            StudyFlowDatabase.class,
                            DATABASE_NAME
                    ).build();
                }
            }
        }
        return instance;
    }
}
