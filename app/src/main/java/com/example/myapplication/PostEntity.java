package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "posts")
public class PostEntity {
    @PrimaryKey
    public int id;
    public String autorNome;
    public String conteudo;
    public long timestamp;
    public int curtidas;
    public int comentariosCount;
    public String fotoBase64;

    public boolean sincronizado = true; // false = falta enviar pro servidor
    public boolean deletado = false;    // true = sumiu da tela, falta avisar o servidor
    public int eu_curti = 0; // 0 = Não curtiu, 1 = Curtiu
}