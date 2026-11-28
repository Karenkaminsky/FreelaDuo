package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class PostRequestDto {
    @SerializedName("id_usuario")
    private int id_usuario;

    @SerializedName("conteudo")
    private String conteudo;

    @SerializedName("imagem_post")
    private String imagem_post;

    // Construtor que aceita imagem (para o Feed/Publish)
    public PostRequestDto(int id_usuario, String conteudo, String imagem_post) {
        this.id_usuario = id_usuario;
        this.conteudo = conteudo;
        this.imagem_post = imagem_post;
    }

    public PostRequestDto(int id_usuario, String conteudo) {
        this.id_usuario = id_usuario;
        this.conteudo = conteudo;
    }
}