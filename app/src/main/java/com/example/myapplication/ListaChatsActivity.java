package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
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
            // Inflando um layout customizado que criaremos abaixo
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_contato_chat, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            MensagemPrivadaDto m = chats.get(position);

            h.txtNome.setText(m.getNome_contato() != null ? m.getNome_contato() : "Empresa");
            h.txtMensagem.setText(m.getTexto());

            // Carrega a foto da empresa (Base64) ou a logo padrão
            if (m.getFoto_perfil() != null && !m.getFoto_perfil().isEmpty()) {
                byte[] decodedString = Base64.decode(m.getFoto_perfil(), Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                h.imgFoto.setImageBitmap(decodedByte);
            } else {
                h.imgFoto.setImageResource(R.drawable.logo);
            }

            h.itemView.setOnClickListener(v -> {
                int idContato = m.getId_remetente();
                Intent intent = new Intent(v.getContext(), ChatPrivadoActivity.class);
                intent.putExtra("id_contato", idContato);
                intent.putExtra("nome_contato", m.getNome_contato());
                intent.putExtra("foto_contato", m.getFoto_perfil());
                v.getContext().startActivity(intent);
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
}