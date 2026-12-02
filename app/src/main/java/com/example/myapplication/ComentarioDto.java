package com.example.myapplication;

public class ComentarioDto {
    private int id_comentario;
    private int id_post;
    private int id_usuario;
    private String nome;
    private String texto;

    public ComentarioDto() {} // Construtor vazio para o Gson

    public ComentarioDto(int id_post, int id_usuario, String texto) {
        this.id_post = id_post;
        this.id_usuario = id_usuario;
        this.texto = texto;
    }

    // Getters
    public int getId_comentario() { return id_comentario; }
    public int getId_post() { return id_post; }
    public int getId_usuario() { return id_usuario; }
    public String getNome() { return nome; }
    public String getTexto() { return texto; }

    // Setters
    public void setId_comentario(int id_comentario) { this.id_comentario = id_comentario; }
    public void setId_post(int id_post) { this.id_post = id_post; }
    public void setId_usuario(int id_usuario) { this.id_usuario = id_usuario; }
    public void setNome(String nome) { this.nome = nome; }
    public void setTexto(String texto) { this.texto = texto; }
}