package com.example.myapplication;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(
        entities = {UsuarioLocal.class, PostEntity.class, CommentEntity.class, MessageEntity.class},
        version = 5,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    private static AppDatabase instancia;

    public abstract UsuarioDao usuarioDao();
    public abstract PostDao postDao();
    public abstract CommentDao commentDao();
    public abstract MessageDao messageDao();

    public static synchronized AppDatabase getInstance(Context context) {
        if (instancia == null) {
            instancia = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "freeladuo_db")
                    .fallbackToDestructiveMigration() // Apaga a versão antiga e recria com as tabelas novas
                    .build();
        }
        return instancia;
    }
}