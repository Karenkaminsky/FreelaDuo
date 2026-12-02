package com.example.myapplication;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update; // <-- ADICIONE ESSA LINHA

import java.util.List;

@Dao
public interface PostDao {
    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    List<PostEntity> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void inserirTodos(List<PostEntity> posts);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void inserir(PostEntity post);

    @Query("SELECT * FROM posts WHERE deletado = 0 ORDER BY id DESC")
    List<PostEntity> getAllVisiveis();

    @Query("SELECT * FROM posts WHERE id = :id LIMIT 1")
    PostEntity buscarPorId(int id);

    @Update
    void atualizar(PostEntity post);

    @Query("DELETE FROM posts WHERE id = :id")
    void deletarFisicamente(int id);

    @Query("SELECT * FROM posts WHERE sincronizado = 0")
    List<PostEntity> pendentesDeSincronizar();
}