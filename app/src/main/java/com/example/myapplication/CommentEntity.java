package com.example.myapplication;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "comments")
public class CommentEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int postId;
    public int autorId;
    public String autorNome;
    public String texto;
    public long timestamp;

    public boolean sincronizado = true;
}