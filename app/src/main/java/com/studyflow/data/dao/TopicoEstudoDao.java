package com.studyflow.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.studyflow.model.TopicoEstudo;

import java.util.List;

@Dao
public interface TopicoEstudoDao {

    @Insert
    long insert(TopicoEstudo topico);

    @Insert
    void insertAll(List<TopicoEstudo> topicos);

    @Update
    void update(TopicoEstudo topico);

    @Query("SELECT * FROM topico_estudo WHERE planoId = :planoId ORDER BY semana, dia")
    List<TopicoEstudo> findByPlano(long planoId);

    @Query("SELECT * FROM topico_estudo WHERE id = :id")
    TopicoEstudo findById(long id);
}
