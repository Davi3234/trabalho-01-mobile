package com.studyflow.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "plano_estudo")
public class PlanoEstudo {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private String nome;
    private String materia;
    private String objetivo;
    private int diasDisponiveis;
    private int sessoesPorSemana;
    private long dataCriacao;

    public PlanoEstudo() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getMateria() { return materia; }
    public void setMateria(String materia) { this.materia = materia; }

    public String getObjetivo() { return objetivo; }
    public void setObjetivo(String objetivo) { this.objetivo = objetivo; }

    public int getDiasDisponiveis() { return diasDisponiveis; }
    public void setDiasDisponiveis(int diasDisponiveis) { this.diasDisponiveis = diasDisponiveis; }

    public int getSessoesPorSemana() { return sessoesPorSemana; }
    public void setSessoesPorSemana(int sessoesPorSemana) { this.sessoesPorSemana = sessoesPorSemana; }

    public long getDataCriacao() { return dataCriacao; }
    public void setDataCriacao(long dataCriacao) { this.dataCriacao = dataCriacao; }
}
