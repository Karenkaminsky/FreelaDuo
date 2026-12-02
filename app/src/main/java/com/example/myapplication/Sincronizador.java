package com.example.myapplication;

import android.content.Context;
import android.util.Log;
import java.util.List;
import retrofit2.Response;

public class Sincronizador {

    public static void sincronizar(Context ctx) {
        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(ctx);

            // 1. Sincronizar Posts
            List<PostEntity> postsPendentes = db.postDao().pendentesDeSincronizar();
            for (PostEntity p : postsPendentes) {
                try {
                    if (p.deletado) {
                        ApiClient.getApiService().deletarPost(p.id).execute();
                        db.postDao().deletarFisicamente(p.id);
                    } else {
                        // Envia o post para a API (precisa da sua DTO de request)
                        PostRequestDto req = new PostRequestDto(p.id, p.conteudo); // Adapte ao seu construtor
                        Response<okhttp3.ResponseBody> r = ApiClient.getApiService().criarPost(req).execute();
                        if (r.isSuccessful()) {
                            p.sincronizado = true;
                            db.postDao().atualizar(p);
                        }
                    }
                } catch (Exception e) { Log.e("SYNC", "Falha post"); }
            }

            // 2. Sincronizar Comentários
            List<CommentEntity> coments = db.commentDao().pendentesDeSincronizar();
            for (CommentEntity c : coments) {
                try {
                    ComentarioDto dto = new ComentarioDto(c.postId, c.autorId, c.texto);
                    Response<okhttp3.ResponseBody> r = ApiClient.getApiService().enviarComentario(dto).execute();
                    if (r.isSuccessful()) {
                        c.sincronizado = true;
                        db.commentDao().atualizar(c);
                    }
                } catch (Exception e) { Log.e("SYNC", "Falha comentário"); }
            }

            // 3. Sincronizar Mensagens
            List<MessageEntity> msgs = db.messageDao().pendentesDeSincronizar();
            for (MessageEntity m : msgs) {
                try {
                    MensagemPrivadaDto dto = new MensagemPrivadaDto();
                    dto.setId_remetente(m.remetenteId);
                    dto.setTexto(m.texto);
                    // dto.setId_destinatario(...); // Coloque o ID do destinatário se necessário

                    Response<okhttp3.ResponseBody> r = ApiClient.getApiService().enviarMensagemPrivada(dto).execute();
                    if (r.isSuccessful()) {
                        m.sincronizado = true;
                        db.messageDao().atualizar(m);
                    }
                } catch (Exception e) { Log.e("SYNC", "Falha msg"); }
            }

        }).start();
    }
}
