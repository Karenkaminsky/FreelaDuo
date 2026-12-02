package com.example.myapplication;

import com.google.gson.annotations.SerializedName;

public class MensagemPrivadaDto {
    @SerializedName("id_mensagem") private int id_mensagem;
    @SerializedName("id_remetente") private int id_remetente;
    @SerializedName("id_destinatario") private int id_destinatario;
    @SerializedName("texto") private String texto;
    @SerializedName("data_envio") private String data_envio;

    // Dados do contato (vindos do JOIN)
    @SerializedName("nome_contato") private String nome_contato;
    @SerializedName("foto_perfil") private String foto_perfil;

    // Getters
    public int getId_mensagem() { return id_mensagem; }
    public int getId_remetente() { return id_remetente; }
    public int getId_destinatario() { return id_destinatario; }
    public String getTexto() { return texto; }
    public String getData_envio() { return data_envio; }
    public String getNome_contato() { return nome_contato; }
    public String getFoto_perfil() { return foto_perfil; }

    // Setters
    public void setId_mensagem(int id_mensagem) { this.id_mensagem = id_mensagem; }
    public void setId_remetente(int id_remetente) { this.id_remetente = id_remetente; }
    public void setId_destinatario(int id_destinatario) { this.id_destinatario = id_destinatario; }
    public void setTexto(String texto) { this.texto = texto; }
    public void setNome_contato(String nome_contato) { this.nome_contato = nome_contato; } // O QUE FALTAVA
    public void setFoto_perfil(String foto_perfil) { this.foto_perfil = foto_perfil; }       // O QUE FALTAVA
}