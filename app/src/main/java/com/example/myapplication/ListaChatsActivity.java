package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ListaChatsActivity extends AppCompatActivity {

    private RecyclerView recyclerConversas;
    private ConversaAdapter adapter;
    private final List<MensagemPrivadaDto> listaConversas = new ArrayList<>();
    private int meuId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_chats);

        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        meuId = pref.getInt("user_id", -1);

        recyclerConversas = findViewById(R.id.recyclerConversas);
        recyclerConversas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ConversaAdapter(listaConversas);
        recyclerConversas.setAdapter(adapter);

        carregarConversas();
    }

    private void carregarConversas() {
        if (meuId == -1) return;

        ApiClient.getApiService().listarConversas(meuId).enqueue(new Callback<List<MensagemPrivadaDto>>() {
            @Override
            public void onResponse(Call<List<MensagemPrivadaDto>> call, Response<List<MensagemPrivadaDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaConversas.clear();
                    listaConversas.addAll(response.body());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<MensagemPrivadaDto>> call, Throwable t) {
                Toast.makeText(ListaChatsActivity.this, "Erro ao carregar contatos.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class ConversaAdapter extends RecyclerView.Adapter<ConversaAdapter.VH> {
        private final List<MensagemPrivadaDto> chats;

        ConversaAdapter(List<MensagemPrivadaDto> chats) { this.chats = chats; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contato_chat, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            MensagemPrivadaDto m = chats.get(position);

            h.txtNome.setText(m.getNome_contato() != null ? m.getNome_contato() : "Empresa");
            h.txtMensagem.setText(m.getTexto());
            carregarImagem(h.imgFoto, m.getFoto_perfil(), m.getNome_contato());

            // Clique normal: Abre o chat
            h.itemView.setOnClickListener(v -> {
                int idContato = m.getId_remetente();
                Intent intent = new Intent(v.getContext(), ChatPrivadoActivity.class);
                intent.putExtra("id_contato", idContato);
                intent.putExtra("nome_contato", m.getNome_contato());
                intent.putExtra("foto_contato", m.getFoto_perfil());
                v.getContext().startActivity(intent);
            });

            // Clique longo: Apagar conversa inteira
            h.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Apagar conversa")
                        .setMessage("Deseja apagar a conversa inteira com " + m.getNome_contato() + "?\nEssa ação não pode ser desfeita.")
                        .setPositiveButton("Apagar", (dialog, which) -> {
                            MensagemPrivadaDto dtoDelete = new MensagemPrivadaDto();
                            dtoDelete.setId_remetente(meuId);
                            dtoDelete.setId_destinatario(m.getId_remetente());

                            ApiClient.getApiService().deletarConversa(dtoDelete).enqueue(new Callback<okhttp3.ResponseBody>() {
                                @Override
                                public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                                    if (response.isSuccessful()) {
                                        // 👇 CORREÇÃO DO BUG DE POSIÇÃO AQUI 👇
                                        int pos = h.getAdapterPosition();

                                        if (pos != RecyclerView.NO_POSITION) {
                                            chats.remove(pos);
                                            notifyItemRemoved(pos);
                                            notifyItemRangeChanged(pos, chats.size());
                                            Toast.makeText(v.getContext(), "Conversa apagada!", Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        try {
                                            String erro = response.errorBody().string();
                                            Toast.makeText(v.getContext(), "Erro: " + erro, Toast.LENGTH_LONG).show();
                                        } catch (Exception e) {
                                            Toast.makeText(v.getContext(), "Erro " + response.code(), Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                }
                                @Override
                                public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                                    Toast.makeText(v.getContext(), "Falha de rede: " + t.getMessage(), Toast.LENGTH_LONG).show();
                                }
                            });
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();
                return true;
            });
        }

        @Override
        public int getItemCount() { return chats.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView txtNome, txtMensagem;
            ImageView imgFoto;
            VH(@NonNull View itemView) {
                super(itemView);
                txtNome = itemView.findViewById(R.id.txtNomeContatoLista);
                txtMensagem = itemView.findViewById(R.id.txtUltimaMensagem);
                imgFoto = itemView.findViewById(R.id.imgFotoContatoLista);
            }
        }
    }

    private void carregarImagem(ImageView imageView, String base64, String nomeEmpresa) {
        try {
            if (base64 != null && !base64.isEmpty() && !base64.equals("vazio")) {
                byte[] decodedString = Base64.decode(base64, Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                imageView.setImageBitmap(decodedByte);
                return;
            }
        } catch (Exception e) {}

        String nome = nomeEmpresa.toLowerCase();
        if (nome.contains("porto")) {
            imageView.setImageResource(R.drawable.porto);
        } else if (nome.contains("einstein") || nome.contains("albert")) {
            imageView.setImageResource(R.drawable.einstein);
        } else if (nome.contains("nubank")) {
            imageView.setImageResource(R.drawable.logo_nubank);
        } else if (nome.contains("itau") || nome.contains("itaú")) {
            imageView.setImageResource(R.drawable.logo_itau);
        } else if (nome.contains("totvs")) {
            imageView.setImageResource(R.drawable.logo_totvs);
        } else if (nome.contains("nvidia")) {
            imageView.setImageResource(R.drawable.nvidia);
        } else {
            imageView.setImageResource(R.drawable.logo);
        }
    }
}