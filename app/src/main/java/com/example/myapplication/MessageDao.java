package com.example.myapplication;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MessageDao {
    @Query("SELECT * FROM messages WHERE chatId = :salaId ORDER BY timestamp ASC")
    List<MessageEntity> getConversa(String salaId);

    @Insert
    long inserir(MessageEntity msg);

    @Update
    void atualizar(MessageEntity msg);

    @Query("SELECT * FROM messages WHERE sincronizado = 0 AND isRH = 0")
    List<MessageEntity> pendentesDeSincronizar();
}