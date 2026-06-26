package com.studyflow.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "sessao_estudo",
    foreignKeys = @ForeignKey(
        entity = PlanoEstudo.class,
        parentColumns = "id",
        childColumns = "planoId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("planoId")}
)
public class SessaoEstudo {

    public static final String STATUS_PLANEJADA = "PLANEJADA";
    public static final String STATUS_ATIVA = "ATIVA";
    public static final String STATUS_CONCLUIDA = "CONCLUIDA";

    @PrimaryKey(autoGenerate = true)
    private long id;
    private long planoId;
    private long dataInicio;        // data/hora planejada (agendamento e notificações)
    private long dataInicioReal;    // data/hora real de início (0 até ser iniciada)
    private long dataFim;           // data/hora real de término (0 até ser concluída)
    private int tempoPrevistoMinutos;
    private int tempoEstudado;
    private int numeroDistracoes;
    private String status;

    public SessaoEstudo() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getPlanoId() { return planoId; }
    public void setPlanoId(long planoId) { this.planoId = planoId; }

    public long getDataInicio() { return dataInicio; }
    public void setDataInicio(long dataInicio) { this.dataInicio = dataInicio; }

    public long getDataInicioReal() { return dataInicioReal; }
    public void setDataInicioReal(long dataInicioReal) { this.dataInicioReal = dataInicioReal; }

    public long getDataFim() { return dataFim; }
    public void setDataFim(long dataFim) { this.dataFim = dataFim; }

    public int getTempoPrevistoMinutos() { return tempoPrevistoMinutos; }
    public void setTempoPrevistoMinutos(int tempoPrevistoMinutos) { this.tempoPrevistoMinutos = tempoPrevistoMinutos; }

    public int getTempoEstudado() { return tempoEstudado; }
    public void setTempoEstudado(int tempoEstudado) { this.tempoEstudado = tempoEstudado; }

    public int getNumeroDistracoes() { return numeroDistracoes; }
    public void setNumeroDistracoes(int numeroDistracoes) { this.numeroDistracoes = numeroDistracoes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
