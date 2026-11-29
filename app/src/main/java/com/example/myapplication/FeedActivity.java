package com.example.myapplication;

import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FeedActivity extends AppCompatActivity {

    private RecyclerView recyclerViewDinamico;
    private PostAdapter adapter;
    private final List<PostResponseDto> listaPosts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_feed);

        BottomNavigationHelper.configurar(this, R.id.nav_home);

        TextView txtLogoDuo = findViewById(R.id.txtLogoDuo);
        if (txtLogoDuo != null) txtLogoDuo.setTextColor(Color.parseColor("#6A5ACD"));

        recyclerViewDinamico = findViewById(R.id.recyclerViewFeedDinamico);
        recyclerViewDinamico.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PostAdapter(listaPosts);
        recyclerViewDinamico.setAdapter(adapter);

        carregarPostsDoServidor();
    }

    private void carregarPostsDoServidor() {
        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        int meuId = pref.getInt("user_id", -1);

        ApiClient.getApiService().listarPosts(meuId).enqueue(new Callback<List<PostResponseDto>>() {
            @Override
            public void onResponse(@NonNull Call<List<PostResponseDto>> call, @NonNull Response<List<PostResponseDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaPosts.clear();
                    listaPosts.addAll(response.body());
                    adapter.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(@NonNull Call<List<PostResponseDto>> call, @NonNull Throwable t) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationHelper.atualizarAbaSelecionada(this, R.id.nav_home);
        carregarPostsDoServidor();
    }

    private void confirmarExclusao(PostResponseDto post, int position) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir post")
                .setMessage("Tem certeza que deseja excluir este post?\nEssa ação é permanente e não será possível recuperá-lo.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> {
                    ApiClient.getApiService().deletarPost(post.getId_post()).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                            if (response.isSuccessful()) {
                                listaPosts.remove(position);
                                adapter.notifyItemRemoved(position);
                                Toast.makeText(FeedActivity.this, "Post excluído!", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(FeedActivity.this, "Erro ao excluir no servidor.", Toast.LENGTH_SHORT).show();
                            }
                        }
                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                            Toast.makeText(FeedActivity.this, "Falha de conexão.", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .show();
    }

    private class PostAdapter extends RecyclerView.Adapter<PostAdapter.VH> {
        private final List<PostResponseDto> posts;
        PostAdapter(List<PostResponseDto> posts) { this.posts = posts; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_post_dinamico, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            PostResponseDto p = posts.get(position);

            h.tvAutorNome.setText(p.getNome() != null ? p.getNome() : "Usuário");
            h.tvAutorTipo.setText(p.getTipo_conta() != null ? p.getTipo_conta() : "");
            h.tvPostConteudo.setText(p.getConteudo() != null ? p.getConteudo() : "");
            h.tvPostData.setText(formatarData(p.getData_postagem()));

            // Carrega foto do autor
            if (p.getFoto_perfil() != null && !p.getFoto_perfil().isEmpty() && !p.getFoto_perfil().equals("vazio")) {
                h.imgAutorPost.setImageBitmap(decodificarBase64(p.getFoto_perfil()));
            } else {
                h.imgAutorPost.setImageResource(R.drawable.outline_account_circle_24);
            }

            // Carrega imagem do post (se tiver)
            if (p.getImagem_post() != null && !p.getImagem_post().isEmpty() && !p.getImagem_post().equals("vazio")) {
                h.imgPost.setVisibility(View.VISIBLE);
                h.imgPost.setImageBitmap(decodificarBase64(p.getImagem_post()));
            } else {
                h.imgPost.setVisibility(View.GONE);
            }

            // Lógica do Curtir
            if (p.getEu_curti() == 1) {
                h.btnCurtirPost.getCompoundDrawablesRelative()[0].setColorFilter(Color.parseColor("#FF4B4B"), android.graphics.PorterDuff.Mode.SRC_IN);
                h.btnCurtirPost.setTextColor(Color.parseColor("#FF4B4B"));
            } else {
                h.btnCurtirPost.getCompoundDrawablesRelative()[0].setColorFilter(Color.parseColor("#A0B0C0"), android.graphics.PorterDuff.Mode.SRC_IN);
                h.btnCurtirPost.setTextColor(Color.parseColor("#A0B0C0"));
            }

            h.btnCurtirPost.setOnClickListener(v -> {
                SharedPreferences pref = v.getContext().getSharedPreferences("FreelaDuoPrefs", Context.MODE_PRIVATE);
                int meuId = pref.getInt("user_id", -1);

                CurtidaDto dto = new CurtidaDto(p.getId_post(), meuId);
                ApiClient.getApiService().curtirPost(dto).enqueue(new Callback<okhttp3.ResponseBody>() {
                    @Override
                    public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                        if (response.isSuccessful()) {
                            carregarPostsDoServidor();
                        }
                    }
                    @Override
                    public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                        Toast.makeText(v.getContext(), "Erro de conexão.", Toast.LENGTH_SHORT).show();
                    }
                });
            });

            h.btnComentarPost.setOnClickListener(v -> {
                abrirDialogComentarios(p.getId_post());
            });

            // Clique de Compartilhar
            h.btnCompartilharPost.setOnClickListener(v -> {
                android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                String textoParaCompartilhar = p.getNome() + " publicou no FreelaDuo:\n\n" + p.getConteudo();
                shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, textoParaCompartilhar);
                v.getContext().startActivity(android.content.Intent.createChooser(shareIntent, "Compartilhar post via"));
            });

            // Clique nos três pontinhos
            h.btnMenuPost.setOnClickListener(v -> confirmarExclusao(p, position));
        }

        @Override
        public int getItemCount() { return posts.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvAutorNome, tvAutorTipo, tvPostData, tvPostConteudo;
            ImageButton btnMenuPost;
            com.google.android.material.imageview.ShapeableImageView imgAutorPost;
            ImageView imgPost;
            Button btnCurtirPost, btnComentarPost, btnCompartilharPost;

            VH(@NonNull View itemView) {
                super(itemView);
                tvAutorNome    = itemView.findViewById(R.id.tvAutorNome);
                tvAutorTipo    = itemView.findViewById(R.id.tvAutorTipo);
                tvPostData     = itemView.findViewById(R.id.tvPostData);
                tvPostConteudo = itemView.findViewById(R.id.tvPostConteudo);
                btnMenuPost    = itemView.findViewById(R.id.btnMenuPost);
                imgAutorPost   = itemView.findViewById(R.id.imgAutorPost);
                imgPost        = itemView.findViewById(R.id.imgPost);
                btnCurtirPost  = itemView.findViewById(R.id.btnCurtirPost);
                btnComentarPost= itemView.findViewById(R.id.btnComentarPost);
                btnCompartilharPost = itemView.findViewById(R.id.btnCompartilharPost);
            }
        }
    }

    private Bitmap decodificarBase64(String base64) {
        try {
            byte[] decodedString = Base64.decode(base64, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        } catch (Exception e) {
            return null;
        }
    }

    private String formatarData(String dataRaw) {
        if (dataRaw == null || dataRaw.isEmpty()) return "Agora • 🌐";
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            Date dataPost = sdf.parse(dataRaw);
            if (dataPost == null) return dataRaw + " • 🌐";

            long diffMs = System.currentTimeMillis() - dataPost.getTime();
            long diffMin = diffMs / (1000 * 60);
            long diffHoras = diffMs / (1000 * 60 * 60);
            long diffDias = diffMs / (1000 * 60 * 60 * 24);

            if (diffMin < 60) {
                if (diffMin < 1) return "Agora • 🌐";
                SimpleDateFormat sdfHora = new SimpleDateFormat("dd.MM.yyyy - HH'h'mm", Locale.getDefault());
                String dataFormatada = sdfHora.format(dataPost);
                return dataFormatada + " • 🌐 (" + diffMin + " min)";
            }
            if (diffHoras < 24) return "Há " + diffHoras + " h • 🌐";
            if (diffDias == 1) return "1 dia • 🌐";
            return diffDias + " dias • 🌐";
        } catch (Exception e) {
            return dataRaw + " • 🌐";
        }
    }

    private void abrirDialogComentarios(int idPost) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_comentarios);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        RecyclerView recycler = dialog.findViewById(R.id.recyclerComentarios);
        EditText edtNovo = dialog.findViewById(R.id.edtNovoComentario);
        Button btnEnviar = dialog.findViewById(R.id.btnEnviarComentario);

        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        int meuId = pref.getInt("user_id", -1);

        List<ComentarioDto> listaComentarios = new ArrayList<>();
        ComentarioAdapter adapterComentarios = new ComentarioAdapter(listaComentarios, meuId);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adapterComentarios);

        // Carrega os comentários
        ApiClient.getApiService().listarComentarios(idPost).enqueue(new Callback<List<ComentarioDto>>() {
            @Override
            public void onResponse(Call<List<ComentarioDto>> call, Response<List<ComentarioDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaComentarios.clear();
                    listaComentarios.addAll(response.body());
                    adapterComentarios.notifyDataSetChanged();
                }
            }
            @Override
            public void onFailure(Call<List<ComentarioDto>> call, Throwable t) {}
        });

        // Envia comentário
        btnEnviar.setOnClickListener(v -> {
            String texto = edtNovo.getText().toString().trim();
            if (texto.isEmpty()) {
                Toast.makeText(this, "Digite um comentário primeiro!", Toast.LENGTH_SHORT).show();
                return;
            }

            ComentarioDto novo = new ComentarioDto(idPost, meuId, texto);
            ApiClient.getApiService().enviarComentario(novo).enqueue(new Callback<okhttp3.ResponseBody>() {
                @Override
                public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                    if (response.isSuccessful()) {
                        edtNovo.setText("");
                        Toast.makeText(FeedActivity.this, "Comentário enviado!", Toast.LENGTH_SHORT).show();

                        // Recarrega a lista
                        ApiClient.getApiService().listarComentarios(idPost).enqueue(new Callback<List<ComentarioDto>>() {
                            @Override
                            public void onResponse(Call<List<ComentarioDto>> call, Response<List<ComentarioDto>> resp) {
                                if (resp.isSuccessful() && resp.body() != null) {
                                    listaComentarios.clear();
                                    listaComentarios.addAll(resp.body());
                                    adapterComentarios.notifyDataSetChanged();
                                }
                            }
                            @Override
                            public void onFailure(Call<List<ComentarioDto>> call, Throwable t) {}
                        });
                    } else {
                        try {
                            String erro = response.errorBody().string();
                            Toast.makeText(FeedActivity.this, "Erro do Servidor: " + erro, Toast.LENGTH_LONG).show();
                        } catch (Exception e) {
                            Toast.makeText(FeedActivity.this, "Erro " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }
                }
                @Override
                public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                    Toast.makeText(FeedActivity.this, "Falha de rede: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });

        dialog.show();
    }

    private class ComentarioAdapter extends RecyclerView.Adapter<ComentarioAdapter.VH> {
        private final List<ComentarioDto> comentarios;
        private final int meuId;

        ComentarioAdapter(List<ComentarioDto> comentarios, int meuId) {
            this.comentarios = comentarios;
            this.meuId = meuId;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            ComentarioDto c = comentarios.get(position);
            h.txt1.setText(c.getNome());
            h.txt2.setText(c.getTexto());

            if (c.getId_usuario() == meuId) {
                h.itemView.setOnLongClickListener(v -> {
                    new AlertDialog.Builder(v.getContext())
                            .setMessage("Apagar comentário?")
                            .setPositiveButton("Sim", (d, w) -> {
                                ApiClient.getApiService().deletarComentario(c.getId_comentario()).enqueue(new Callback<Void>() {
                                    @Override
                                    public void onResponse(Call<Void> call, Response<Void> response) {
                                        comentarios.remove(position);
                                        notifyDataSetChanged();
                                    }
                                    @Override
                                    public void onFailure(Call<Void> call, Throwable t) {}
                                });
                            }).setNegativeButton("Não", null).show();
                    return true;
                });
            }
        }

        @Override
        public int getItemCount() { return comentarios.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView txt1, txt2;
            VH(@NonNull View itemView) {
                super(itemView);
                txt1 = itemView.findViewById(android.R.id.text1);
                txt2 = itemView.findViewById(android.R.id.text2);
            }
        }
    }
}