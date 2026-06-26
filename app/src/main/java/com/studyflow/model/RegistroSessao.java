package com.studyflow.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "registro_sessao",
    foreignKeys = @ForeignKey(
        entity = SessaoEstudo.class,
        parentColumns = "id",
        childColumns = "sessaoId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("sessaoId")}
)
public class RegistroSessao {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private long sessaoId;
    private String observacoes;
    private String fotoUri;
    private String resumoIA;

    public RegistroSessao() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSessaoId() { return sessaoId; }
    public void setSessaoId(long sessaoId) { this.sessaoId = sessaoId; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public String getFotoUri() { return fotoUri; }
    public void setFotoUri(String fotoUri) { this.fotoUri = fotoUri; }

    public String getResumoIA() { return resumoIA; }
    public void setResumoIA(String resumoIA) { this.resumoIA = resumoIA; }
}
