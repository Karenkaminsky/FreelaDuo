package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "messages")
public class MessageEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String chatId; // ID do chat (ex: "rh_empresa_1")
    public int remetenteId;
    public String texto;
    public long timestamp;

    // NOVOS CAMPOS:
    public boolean isRH = false; // true se for a resposta automática
    public boolean sincronizado = true; // false se ainda não foi pro PHP
}