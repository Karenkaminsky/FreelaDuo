package com.example.myapplication;
import com.google.gson.annotations.SerializedName;

public class CurtidaDto {
    @SerializedName("id_post") private int id_post;
    @SerializedName("id_usuario") private int id_usuario;

    public CurtidaDto(int id_post, int id_usuario) {
        this.id_post = id_post;
        this.id_usuario = id_usuario;
    }
}