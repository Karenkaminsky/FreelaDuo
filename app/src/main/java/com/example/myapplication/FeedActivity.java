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

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(FeedActivity.this);
            List<PostEntity> postsLocais = db.postDao().getAllVisiveis();

            runOnUiThread(() -> {
                if (!postsLocais.isEmpty()) {
                    listaPosts.clear();
                    for (PostEntity p : postsLocais) {
                        PostResponseDto dto = new PostResponseDto();
                        dto.setId_post(p.id);
                        dto.setNome(p.autorNome);
                        dto.setConteudo(p.conteudo);
                        dto.setTotal_curtidas(p.curtidas);
                        dto.setEu_curti(p.eu_curti); // Mapeia o coração!
                        listaPosts.add(dto);
                    }
                    adapter.notifyDataSetChanged();
                }

                // Tenta atualizar pela internet
                ApiClient.getApiService().listarPosts(meuId).enqueue(new Callback<List<PostResponseDto>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<PostResponseDto>> call, @NonNull Response<List<PostResponseDto>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            listaPosts.clear();
                            listaPosts.addAll(response.body());
                            adapter.notifyDataSetChanged();

                            new Thread(() -> {
                                List<PostEntity> paraSalvar = new ArrayList<>();
                                for (PostResponseDto dto : response.body()) {
                                    PostEntity e = new PostEntity();
                                    e.id = dto.getId_post();
                                    e.autorNome = dto.getNome();
                                    e.conteudo = dto.getConteudo();
                                    e.timestamp = System.currentTimeMillis();
                                    e.curtidas = dto.getTotal_curtidas();
                                    e.eu_curti = dto.getEu_curti(); // Salva o coração no Room
                                    e.sincronizado = true;
                                    e.deletado = false;
                                    paraSalvar.add(e);
                                }
                                db.postDao().inserirTodos(paraSalvar);
                            }).start();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<List<PostResponseDto>> call, @NonNull Throwable t) {
                        // Offline
                    }
                });
            });
        }).start();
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
                .setMessage("Tem certeza que deseja excluir este post?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (dialog, which) -> {
                    new Thread(() -> {
                        AppDatabase db = AppDatabase.getInstance(this);
                        PostEntity p = db.postDao().buscarPorId(post.getId_post());
                        if (p != null) {
                            p.deletado = true;
                            p.sincronizado = false;
                            db.postDao().atualizar(p);
                        }

                        runOnUiThread(() -> {
                            listaPosts.remove(position);
                            adapter.notifyItemRemoved(position);
                            Toast.makeText(FeedActivity.this, "Post excluído localmente!", Toast.LENGTH_SHORT).show();
                        });

                        try {
                            Response<Void> r = ApiClient.getApiService().deletarPost(post.getId_post()).execute();
                            if (r.isSuccessful() && p != null) {
                                p.sincronizado = true;
                                db.postDao().atualizar(p);
                            }
                        } catch (Exception e) {}
                    }).start();
                })
                .show();
    }

    // Curtir e Descurtir
    private void curtirPost(PostResponseDto postDto) {
        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        int meuId = pref.getInt("user_id", -1);

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);
            PostEntity p = db.postDao().buscarPorId(postDto.getId_post());
            if (p != null) {
                // Inverte o estado (Se era 1 vira 0, se era 0 vira 1)
                if (p.eu_curti == 1) {
                    p.eu_curti = 0;
                    p.curtidas = Math.max(0, p.curtidas - 1);
                } else {
                    p.eu_curti = 1;
                    p.curtidas += 1;
                }
                p.sincronizado = false;
                db.postDao().atualizar(p);
            }

            runOnUiThread(() -> carregarPostsDoServidor());

            try {
                CurtidaDto dto = new CurtidaDto(postDto.getId_post(), meuId);
                Response<okhttp3.ResponseBody> r = ApiClient.getApiService().curtirPost(dto).execute();
                if (r.isSuccessful() && p != null) {
                    p.sincronizado = true;
                    db.postDao().atualizar(p);
                }
            } catch (Exception e) {}
        }).start();
    }

    private void enviarComentario(int idPost, String texto, EditText edtNovo, List<ComentarioDto> listaComentarios, ComentarioAdapter adapterComentarios) {
        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        int meuId = pref.getInt("user_id", -1);

        new Thread(() -> {
            AppDatabase db = AppDatabase.getInstance(this);

            CommentEntity cEntity = new CommentEntity();
            cEntity.postId = idPost;
            cEntity.autorId = meuId;
            cEntity.autorNome = pref.getString("user_name", "Você");
            cEntity.texto = texto;
            cEntity.timestamp = System.currentTimeMillis();
            cEntity.sincronizado = false;
            long idLocal = db.commentDao().inserir(cEntity);

            runOnUiThread(() -> {
                edtNovo.setText("");
                ComentarioDto novoDto = new ComentarioDto(idPost, meuId, texto);
                novoDto.setNome(pref.getString("user_name", "Você"));
                novoDto.setId_comentario((int) idLocal); // Guarda o ID local para poder deletar
                listaComentarios.add(novoDto);
                adapterComentarios.notifyDataSetChanged();
                Toast.makeText(FeedActivity.this, "Comentário salvo!", Toast.LENGTH_SHORT).show();
            });

            try {
                ComentarioDto dto = new ComentarioDto(idPost, meuId, texto);
                Response<okhttp3.ResponseBody> r = ApiClient.getApiService().enviarComentario(dto).execute();
                if (r.isSuccessful()) {
                    cEntity.sincronizado = true;
                    db.commentDao().atualizar(cEntity);
                }
            } catch (Exception e) {}
        }).start();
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

            if (p.getFoto_perfil() != null && !p.getFoto_perfil().isEmpty() && !p.getFoto_perfil().equals("vazio")) {
                h.imgAutorPost.setImageBitmap(decodificarBase64(p.getFoto_perfil()));
            } else {
                h.imgAutorPost.setImageResource(R.drawable.outline_account_circle_24);
            }

            if (p.getImagem_post() != null && !p.getImagem_post().isEmpty() && !p.getImagem_post().equals("vazio")) {
                h.imgPost.setVisibility(View.VISIBLE);
                h.imgPost.setImageBitmap(decodificarBase64(p.getImagem_post()));
            } else {
                h.imgPost.setVisibility(View.GONE);
            }

            if (p.getEu_curti() == 1) {
                h.btnCurtirPost.getCompoundDrawablesRelative()[0].setColorFilter(Color.parseColor("#FF4B4B"), android.graphics.PorterDuff.Mode.SRC_IN);
                h.btnCurtirPost.setTextColor(Color.parseColor("#FF4B4B"));
            } else {
                h.btnCurtirPost.getCompoundDrawablesRelative()[0].setColorFilter(Color.parseColor("#A0B0C0"), android.graphics.PorterDuff.Mode.SRC_IN);
                h.btnCurtirPost.setTextColor(Color.parseColor("#A0B0C0"));
            }

            h.btnCurtirPost.setOnClickListener(v -> curtirPost(p));
            h.btnComentarPost.setOnClickListener(v -> abrirDialogComentarios(p.getId_post()));

            h.btnCompartilharPost.setOnClickListener(v -> {
                android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                String textoParaCompartilhar = p.getNome() + " publicou no FreelaDuo:\n\n" + p.getConteudo();
                shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, textoParaCompartilhar);
                v.getContext().startActivity(android.content.Intent.createChooser(shareIntent, "Compartilhar post via"));
            });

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
        } catch (Exception e) { return null; }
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
                return sdfHora.format(dataPost) + " • 🌐 (" + diffMin + " min)";
            }
            if (diffHoras < 24) return "Há " + diffHoras + " h • 🌐";
            if (diffDias == 1) return "1 dia • 🌐";
            return diffDias + " dias • 🌐";
        } catch (Exception e) { return dataRaw + " • 🌐"; }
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

        btnEnviar.setOnClickListener(v -> {
            String texto = edtNovo.getText().toString().trim();
            if (texto.isEmpty()) {
                Toast.makeText(this, "Digite um comentário primeiro!", Toast.LENGTH_SHORT).show();
                return;
            }
            enviarComentario(idPost, texto, edtNovo, listaComentarios, adapterComentarios);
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
            h.txt1.setText(c.getNome() != null ? c.getNome() : "Você");
            h.txt2.setText(c.getTexto());

            // LÓGICA DE APAGAR O COMENTÁRIO (Clique Longo)
            h.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(v.getContext())
                        .setMessage("Apagar comentário?")
                        .setPositiveButton("Sim", (d, w) -> {
                            int pos = h.getAdapterPosition();
                            if (pos != RecyclerView.NO_POSITION) {
                                comentarios.remove(pos);
                                notifyItemRemoved(pos);
                                notifyItemRangeChanged(pos, comentarios.size());

                                // Deleta do Room e do Servidor (se tiver net)
                                new Thread(() -> {
                                    AppDatabase db = AppDatabase.getInstance(v.getContext());
                                    if (c.getId_comentario() > 0) {
                                        db.commentDao().deletarPorId(c.getId_comentario());
                                    }
                                    try {
                                        if (c.getId_comentario() > 0) {
                                            ApiClient.getApiService().deletarComentario(c.getId_comentario()).execute();
                                        }
                                    } catch (Exception e) {}
                                }).start();
                                Toast.makeText(v.getContext(), "Comentário apagado!", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("Não", null)
                        .show();
                return true;
            });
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