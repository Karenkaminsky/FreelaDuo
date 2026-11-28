package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class PostResponseDto {
    @SerializedName("id_post") private int id_post;
    @SerializedName("conteudo") private String conteudo;
    @SerializedName("data_postagem") private String data_postagem;
    @SerializedName("nome") private String nome;
    @SerializedName("tipo_conta") private String tipo_conta;

    public String getConteudo() { return conteudo; }
    public String getData_postagem() { return data_postagem; }
    public String getNome() { return nome; }
    public String getTipo_conta() { return tipo_conta; }
}