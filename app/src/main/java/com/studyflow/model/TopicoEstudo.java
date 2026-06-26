package com.studyflow.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
    tableName = "topico_estudo",
    foreignKeys = @ForeignKey(
        entity = PlanoEstudo.class,
        parentColumns = "id",
        childColumns = "planoId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("planoId")}
)
public class TopicoEstudo {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private long planoId;
    private String nome;
    private int semana;
    private String dia;
    private boolean concluido;

    public TopicoEstudo() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getPlanoId() { return planoId; }
    public void setPlanoId(long planoId) { this.planoId = planoId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getSemana() { return semana; }
    public void setSemana(int semana) { this.semana = semana; }

    public String getDia() { return dia; }
    public void setDia(String dia) { this.dia = dia; }

    public boolean isConcluido() { return concluido; }
    public void setConcluido(boolean concluido) { this.concluido = concluido; }
}
