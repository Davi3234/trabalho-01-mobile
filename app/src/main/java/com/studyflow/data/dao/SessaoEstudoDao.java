package com.studyflow.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.studyflow.model.SessaoComPlano;
import com.studyflow.model.SessaoEstudo;

import java.util.List;

@Dao
public interface SessaoEstudoDao {

    @Insert
    long insert(SessaoEstudo sessao);

    @Update
    void update(SessaoEstudo sessao);

    @Query("SELECT * FROM sessao_estudo ORDER BY dataInicio ASC")
    LiveData<List<SessaoEstudo>> findAll();

    @Query("SELECT * FROM sessao_estudo WHERE planoId = :planoId ORDER BY dataInicio ASC")
    List<SessaoEstudo> findByPlano(long planoId);

    @Query("SELECT * FROM sessao_estudo WHERE status = :status ORDER BY dataInicio ASC")
    LiveData<List<SessaoEstudo>> findByStatus(String status);

    @Query("SELECT * FROM sessao_estudo WHERE status = :status ORDER BY dataInicio ASC")
    List<SessaoEstudo> findByStatusSync(String status);

    @Query("SELECT * FROM sessao_estudo WHERE status = 'PLANEJADA' ORDER BY dataInicio ASC LIMIT 1")
    LiveData<SessaoEstudo> findProxima();

    @Query("SELECT * FROM sessao_estudo WHERE status = 'PLANEJADA' ORDER BY dataInicio ASC LIMIT 1")
    SessaoEstudo findProximaSync();

    @Query("SELECT * FROM sessao_estudo WHERE status = 'ATIVA' LIMIT 1")
    SessaoEstudo findAtiva();

    @Query("SELECT * FROM sessao_estudo WHERE status = 'ATIVA' LIMIT 1")
    LiveData<SessaoEstudo> findAtivaLive();

    @Query("SELECT * FROM sessao_estudo WHERE id = :id")
    SessaoEstudo findById(long id);

    @Query("SELECT se.id, se.planoId, se.dataInicio, se.dataInicioReal, se.dataFim, " +
           "se.tempoPrevistoMinutos, se.tempoEstudado, se.numeroDistracoes, se.status, " +
           "pe.materia, pe.nome as nomePlano " +
           "FROM sessao_estudo se " +
           "INNER JOIN plano_estudo pe ON se.planoId = pe.id " +
           "WHERE se.id = :sessaoId")
    SessaoComPlano findByIdComPlano(long sessaoId);

    @Query("SELECT se.id, se.planoId, se.dataInicio, se.dataInicioReal, se.dataFim, " +
           "se.tempoPrevistoMinutos, se.tempoEstudado, se.numeroDistracoes, se.status, " +
           "pe.materia, pe.nome as nomePlano " +
           "FROM sessao_estudo se " +
           "INNER JOIN plano_estudo pe ON se.planoId = pe.id " +
           "WHERE se.status = 'CONCLUIDA' " +
           "ORDER BY se.dataFim DESC")
    LiveData<List<SessaoComPlano>> findConcluidasComPlano();

    @Query("SELECT se.id, se.planoId, se.dataInicio, se.dataInicioReal, se.dataFim, " +
           "se.tempoPrevistoMinutos, se.tempoEstudado, se.numeroDistracoes, se.status, " +
           "pe.materia, pe.nome as nomePlano " +
           "FROM sessao_estudo se " +
           "INNER JOIN plano_estudo pe ON se.planoId = pe.id " +
           "WHERE se.status = 'CONCLUIDA' AND se.planoId = :planoId " +
           "ORDER BY se.dataFim DESC")
    LiveData<List<SessaoComPlano>> findByPlanoComPlano(long planoId);

    @Query("SELECT se.id, se.planoId, se.dataInicio, se.dataInicioReal, se.dataFim, " +
           "se.tempoPrevistoMinutos, se.tempoEstudado, se.numeroDistracoes, se.status, " +
           "pe.materia, pe.nome as nomePlano " +
           "FROM sessao_estudo se " +
           "INNER JOIN plano_estudo pe ON se.planoId = pe.id " +
           "WHERE se.status = 'CONCLUIDA' AND pe.materia LIKE '%' || :materia || '%' " +
           "ORDER BY se.dataFim DESC")
    LiveData<List<SessaoComPlano>> findByMateriaComPlano(String materia);

    @Query("SELECT se.id, se.planoId, se.dataInicio, se.dataInicioReal, se.dataFim, " +
           "se.tempoPrevistoMinutos, se.tempoEstudado, se.numeroDistracoes, se.status, " +
           "pe.materia, pe.nome as nomePlano " +
           "FROM sessao_estudo se " +
           "INNER JOIN plano_estudo pe ON se.planoId = pe.id " +
           "WHERE se.status = 'CONCLUIDA' AND se.dataFim BETWEEN :inicio AND :fim " +
           "ORDER BY se.dataFim DESC")
    LiveData<List<SessaoComPlano>> findByPeriodo(long inicio, long fim);

    @Query("SELECT COUNT(*) FROM sessao_estudo WHERE status = 'CONCLUIDA'")
    LiveData<Integer> countConcluidas();

    @Query("SELECT SUM(tempoEstudado) FROM sessao_estudo WHERE status = 'CONCLUIDA'")
    LiveData<Integer> sumTempoEstudado();

    @Query("SELECT SUM(numeroDistracoes) FROM sessao_estudo WHERE status = 'CONCLUIDA'")
    LiveData<Integer> sumDistracoes();

    @Query("SELECT dataFim FROM sessao_estudo WHERE status = 'CONCLUIDA' ORDER BY dataFim DESC")
    List<Long> findDatasFimConcluidas();
}
