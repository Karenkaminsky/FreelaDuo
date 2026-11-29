package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class PostResponseDto {
    @SerializedName("id_post") private int id_post;
    @SerializedName("conteudo") private String conteudo;
    @SerializedName("data_postagem") private String data_postagem;
    @SerializedName("nome") private String nome;
    @SerializedName("tipo_conta") private String tipo_conta;

    // Fotos
    @SerializedName("foto_perfil") private String foto_perfil;
    @SerializedName("imagem_post") private String imagem_post;

    // Curtidas
    @SerializedName("total_curtidas") private int total_curtidas;
    @SerializedName("eu_curti") private int eu_curti;

    // Getters
    public int getId_post() { return id_post; }
    public String getConteudo() { return conteudo; }
    public String getData_postagem() { return data_postagem; }
    public String getNome() { return nome; }
    public String getTipo_conta() { return tipo_conta; }
    public String getFoto_perfil() { return foto_perfil; }
    public String getImagem_post() { return imagem_post; }
    public int getTotal_curtidas() { return total_curtidas; }
    public int getEu_curti() { return eu_curti; }
}