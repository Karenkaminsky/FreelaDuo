package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class AtualizarUsuarioDto {
    @SerializedName("id_usuario") private int id_usuario;
    @SerializedName("nome") private String nome;
    @SerializedName("telefone") private String telefone;
    @SerializedName("cidade") private String cidade;
    @SerializedName("estado") private String estado;
    @SerializedName("foto_perfil") private String foto_perfil; // NOVO

    public AtualizarUsuarioDto(int id_usuario, String nome, String telefone, String cidade, String estado, String foto_perfil) {
        this.id_usuario = id_usuario;
        this.nome = nome;
        this.telefone = telefone;
        this.cidade = cidade;
        this.estado = estado;
        this.foto_perfil = foto_perfil;
    }
}