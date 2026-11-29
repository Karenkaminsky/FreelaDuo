package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class ContatoDto {
    @SerializedName("id_usuario") private int id_usuario;
    @SerializedName("nome") private String nome;
    @SerializedName("tipo_conta") private String tipo_conta;
    @SerializedName("foto_perfil") private String foto_perfil;

    public int getId_usuario() { return id_usuario; }
    public String getNome() { return nome; }
    public String getTipo_conta() { return tipo_conta; }
    public String getFoto_perfil() { return foto_perfil; }
}