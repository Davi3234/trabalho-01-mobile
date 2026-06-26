package com.studyflow.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.studyflow.model.SessaoTopico;
import com.studyflow.model.SessaoTopicoComNome;

import java.util.List;

@Dao
public interface SessaoTopicoDao {

    @Insert
    long insert(SessaoTopico sessaoTopico);

    @Insert
    void insertAll(List<SessaoTopico> lista);

    @Update
    void update(SessaoTopico sessaoTopico);

    @Query("SELECT st.id, st.sessaoId, st.topicoId, st.concluido, te.nome as nomeTopico " +
           "FROM sessao_topico st " +
           "INNER JOIN topico_estudo te ON st.topicoId = te.id " +
           "WHERE st.sessaoId = :sessaoId " +
           "ORDER BY te.semana, te.dia")
    List<SessaoTopicoComNome> findBySessao(long sessaoId);

    @Query("SELECT * FROM sessao_topico WHERE sessaoId = :sessaoId AND concluido = 1")
    List<SessaoTopico> findConcluidosBySessao(long sessaoId);

    @Query("DELETE FROM sessao_topico WHERE id = :id")
    void deleteById(long id);
}
