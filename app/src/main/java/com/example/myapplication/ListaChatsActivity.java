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
                } else {
                    carregarContatosOffline();
                }
            }

            @Override
            public void onFailure(Call<List<MensagemPrivadaDto>> call, Throwable t) {
                // Caiu a internet: Carrega os contatos padrão direto no app!
                carregarContatosOffline();
            }
        });
    }

    private void carregarContatosOffline() {
        if (!listaConversas.isEmpty()) return; // Se já tem na tela, não faz nada

        listaConversas.clear();

        MensagemPrivadaDto nubank = new MensagemPrivadaDto();
        nubank.setId_remetente(2);
        nubank.setNome_contato("Nubank");
        nubank.setTexto("Olá! Como podemos ajudar?");
        listaConversas.add(nubank);

        MensagemPrivadaDto itau = new MensagemPrivadaDto();
        itau.setId_remetente(3);
        itau.setNome_contato("Itaú");
        itau.setTexto("Bem-vindo ao RH Itaú.");
        listaConversas.add(itau);

        MensagemPrivadaDto porto = new MensagemPrivadaDto();
        porto.setId_remetente(4);
        porto.setNome_contato("Porto Seguro");
        porto.setTexto("Vagas abertas para desenvolvedores.");
        listaConversas.add(porto);

        MensagemPrivadaDto totvs = new MensagemPrivadaDto();
        totvs.setId_remetente(5);
        totvs.setNome_contato("Totvs");
        totvs.setTexto("Olá, candidate-se às nossas vagas.");
        listaConversas.add(totvs);

        adapter.notifyDataSetChanged();
        Toast.makeText(this, "" +
                "Exibindo contatos locais.", Toast.LENGTH_SHORT).show();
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

            h.itemView.setOnClickListener(v -> {
                int idContato = m.getId_remetente();
                Intent intent = new Intent(v.getContext(), ChatPrivadoActivity.class);
                intent.putExtra("id_contato", idContato);
                intent.putExtra("nome_contato", m.getNome_contato());
                intent.putExtra("foto_contato", m.getFoto_perfil());
                v.getContext().startActivity(intent);
            });

            h.itemView.setOnLongClickListener(v -> {
                new AlertDialog.Builder(v.getContext())
                        .setTitle("Apagar conversa")
                        .setMessage("Deseja apagar a conversa inteira com " + m.getNome_contato() + "?")
                        .setPositiveButton("Apagar", (dialog, which) -> {
                            int pos = h.getAdapterPosition();
                            if (pos != RecyclerView.NO_POSITION) {
                                chats.remove(pos);
                                notifyItemRemoved(pos);
                                Toast.makeText(v.getContext(), "Conversa apagada localmente!", Toast.LENGTH_SHORT).show();
                            }

                            // Tenta apagar no servidor em background sem travar a tela
                            new Thread(() -> {
                                try {
                                    MensagemPrivadaDto dtoDelete = new MensagemPrivadaDto();
                                    dtoDelete.setId_remetente(meuId);
                                    dtoDelete.setId_destinatario(m.getId_remetente());
                                    ApiClient.getApiService().deletarConversa(dtoDelete).execute();
                                } catch (Exception ignored) {}
                            }).start();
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