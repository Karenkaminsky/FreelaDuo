package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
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
                Toast.makeText(ListaChatsActivity.this, "Erro ao carregar chats.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class ConversaAdapter extends RecyclerView.Adapter<ConversaAdapter.VH> {
        private final List<MensagemPrivadaDto> chats;

        ConversaAdapter(List<MensagemPrivadaDto> chats) { this.chats = chats; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            MensagemPrivadaDto m = chats.get(position);

            h.txt1.setText(m.getNome_contato() != null ? m.getNome_contato() : "Usuário");
            h.txt2.setText(m.getTexto());

            h.itemView.setOnClickListener(v -> {
                // Se eu fui o remetente, o contato é o destinatário. Senão, o contato é o remetente.
                int idContato = (m.getId_remetente() == meuId) ? m.getId_destinatario() : m.getId_remetente();

                Intent intent = new Intent(v.getContext(), ChatPrivadoActivity.class);
                intent.putExtra("id_contato", idContato);
                intent.putExtra("nome_contato", m.getNome_contato());
                v.getContext().startActivity(intent);
            });
        }

        @Override
        public int getItemCount() { return chats.size(); }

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