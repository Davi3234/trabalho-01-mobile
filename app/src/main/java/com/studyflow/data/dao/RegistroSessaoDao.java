package com.studyflow.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.studyflow.model.RegistroSessao;

@Dao
public interface RegistroSessaoDao {

    @Insert
    long insert(RegistroSessao registro);

    @Update
    void update(RegistroSessao registro);

    @Query("SELECT * FROM registro_sessao WHERE sessaoId = :sessaoId")
    RegistroSessao findBySessao(long sessaoId);
}
