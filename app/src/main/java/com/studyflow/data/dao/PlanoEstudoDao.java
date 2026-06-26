package com.studyflow.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.studyflow.model.PlanoEstudo;

import java.util.List;

@Dao
public interface PlanoEstudoDao {

    @Insert
    long insert(PlanoEstudo plano);

    @Update
    void update(PlanoEstudo plano);

    @Delete
    void delete(PlanoEstudo plano);

    @Query("SELECT * FROM plano_estudo ORDER BY dataCriacao DESC")
    LiveData<List<PlanoEstudo>> findAll();

    @Query("SELECT * FROM plano_estudo WHERE id = :id")
    PlanoEstudo findById(long id);

    @Query("SELECT * FROM plano_estudo ORDER BY dataCriacao DESC")
    List<PlanoEstudo> findAllSync();
}
