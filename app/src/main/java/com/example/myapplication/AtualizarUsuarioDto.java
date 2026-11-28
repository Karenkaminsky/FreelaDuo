package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class AtualizarUsuarioDto {
    @SerializedName("id_usuario") private int id_usuario;
    @SerializedName("nome") private String nome;
    @SerializedName("telefone") private String telefone;
    @SerializedName("cidade") private String cidade;
    @SerializedName("estado") private String estado;

    public AtualizarUsuarioDto(int id_usuario, String nome, String telefone, String cidade, String estado) {
        this.id_usuario = id_usuario;
        this.nome = nome;
        this.telefone = telefone;
        this.cidade = cidade;
        this.estado = estado;
    }
}