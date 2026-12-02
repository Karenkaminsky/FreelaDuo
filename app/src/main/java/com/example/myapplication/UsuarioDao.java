package com.example.myapplication;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface UsuarioDao {
    @Insert
    void inserir(UsuarioLocal usuario);

    @Query("SELECT * FROM usuarios")
    List<UsuarioLocal> listarTodos();

    @Query("SELECT * FROM usuarios WHERE email = :email AND senha = :senha LIMIT 1")
    UsuarioLocal fazerLogin(String email, String senha);
}