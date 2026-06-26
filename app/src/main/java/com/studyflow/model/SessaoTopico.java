package com.studyflow.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "sessao_topico",
    foreignKeys = {
        @ForeignKey(
            entity = SessaoEstudo.class,
            parentColumns = "id",
            childColumns = "sessaoId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = TopicoEstudo.class,
            parentColumns = "id",
            childColumns = "topicoId",
            onDelete = ForeignKey.CASCADE
        )
    },
    indices = {@Index("sessaoId"), @Index("topicoId")}
)
public class SessaoTopico {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private long sessaoId;
    private long topicoId;
    private boolean concluido;

    public SessaoTopico() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSessaoId() { return sessaoId; }
    public void setSessaoId(long sessaoId) { this.sessaoId = sessaoId; }

    public long getTopicoId() { return topicoId; }
    public void setTopicoId(long topicoId) { this.topicoId = topicoId; }

    public boolean isConcluido() { return concluido; }
    public void setConcluido(boolean concluido) { this.concluido = concluido; }
}
