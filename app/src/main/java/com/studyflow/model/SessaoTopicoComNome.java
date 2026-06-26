package com.studyflow.model;

public class SessaoTopicoComNome {

    private long id;
    private long sessaoId;
    private long topicoId;
    private boolean concluido;
    private String nomeTopico;

    public SessaoTopicoComNome() {}

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getSessaoId() { return sessaoId; }
    public void setSessaoId(long sessaoId) { this.sessaoId = sessaoId; }

    public long getTopicoId() { return topicoId; }
    public void setTopicoId(long topicoId) { this.topicoId = topicoId; }

    public boolean isConcluido() { return concluido; }
    public void setConcluido(boolean concluido) { this.concluido = concluido; }

    public String getNomeTopico() { return nomeTopico; }
    public void setNomeTopico(String nomeTopico) { this.nomeTopico = nomeTopico; }
}
