package com.example.myapplication;

import java.util.List;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.DELETE;
import retrofit2.http.Query;

public interface ApiService {

    // Endpoint para autenticação/login
    @POST("login.php")
    Call<LoginResponse> realizarLogin(@Body LoginRequestDto loginData);

    // Endpoint para cadastro de novo usuário
    @POST("cadastro.php")
    Call<ResponseBody> cadastrarUsuario(@Body RegisterRequestDto registerRequest);

    // Endpoint para exclusão de conta de usuário
    @POST("deletar_usuario.php")
    Call<Void> deletarUsuario(@Body DeletarUsuarioDto deletarData);

    @POST("publicar.php")
    Call<okhttp3.ResponseBody> criarPost(@Body PostRequestDto postData);

    // Listar todos os projetos
    @GET("projetos.php")
    Call<List<Projeto>> listarProjetos();

    // Criar um novo projeto
    @POST("projetos.php")
    Call<ResponseBody> criarProjeto(@Body Projeto projeto);

    @POST("atualizar_usuario.php")
    Call<okhttp3.ResponseBody> atualizarUsuario(@Body AtualizarUsuarioDto data);

    @GET("listar_posts.php")
    Call<List<PostResponseDto>> listarPosts(@Query("id_usuario") int idUsuario);

    @DELETE("deletar_post.php")
    Call<Void> deletarPost(@Query("id_post") int idPost);

    @GET("listar_conversas.php")
    Call<List<MensagemPrivadaDto>> listarConversas(@Query("id_usuario") int idUsuario);

    @POST("enviar_mensagem_privada.php")
    Call<ResponseBody> enviarMensagemPrivada(@Body MensagemPrivadaDto mensagem);

    @GET("listar_mensagens_chat.php")
    Call<List<MensagemPrivadaDto>> listarMensagensChat(@Query("id_remetente") int idRemetente, @Query("id_destinatario") int idDestinatario);

    @GET("listar_contatos.php")
    Call<List<ContatoDto>> listarContatos(@Query("id_usuario") int idUsuario);

    @POST("curtir_post.php")
    Call<okhttp3.ResponseBody> curtirPost(@Body CurtidaDto data);
    @GET("listar_comentarios.php")
    Call<List<ComentarioDto>> listarComentarios(@Query("id_post") int idPost);

    @POST("enviar_comentario.php")
    Call<okhttp3.ResponseBody> enviarComentario(@Body ComentarioDto data);

    @DELETE("deletar_comentario.php")
    Call<Void> deletarComentario(@Query("id_comentario") int idComentario);

    @POST("deletar_conversa.php")
    Call<okhttp3.ResponseBody> deletarConversa(@Body MensagemPrivadaDto data);
}