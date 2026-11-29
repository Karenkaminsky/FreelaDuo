package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class ComentarioDto {
    @SerializedName("id_comentario") private int id_comentario;
    @SerializedName("id_post") private int id_post;
    @SerializedName("id_usuario") private int id_usuario;
    @SerializedName("texto") private String texto;
    @SerializedName("nome") private String nome;
    @SerializedName("foto_perfil") private String foto_perfil;

    public ComentarioDto(int id_post, int id_usuario, String texto) {
        this.id_post = id_post;
        this.id_usuario = id_usuario;
        this.texto = texto;
    }

    public int getId_comentario() { return id_comentario; }
    public int getId_usuario() { return id_usuario; }
    public String getTexto() { return texto; }
    public String getNome() { return nome; }
    public String getFoto_perfil() { return foto_perfil; }
}