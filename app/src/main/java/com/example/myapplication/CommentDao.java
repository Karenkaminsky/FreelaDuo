package com.example.myapplication;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CommentDao {
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY timestamp ASC")
    List<CommentEntity> listarPorPost(int postId);

    @Insert
    long inserir(CommentEntity comment);

    @Update
    void atualizar(CommentEntity comment);

    @Query("SELECT * FROM comments WHERE sincronizado = 0")
    List<CommentEntity> pendentesDeSincronizar();

    @Query("DELETE FROM comments WHERE id = :id")
    void deletarPorId(int id);
}