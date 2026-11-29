package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class ContatosActivity extends AppCompatActivity {

    private RecyclerView recyclerContatos;
    private ContatoAdapter adapter;
    private final List<ContatoDto> listaContatos = new ArrayList<>();
    private int meuId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contatos);

        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        meuId = pref.getInt("user_id", -1);

        recyclerContatos = findViewById(R.id.recyclerContatos);
        recyclerContatos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContatoAdapter(listaContatos);
        recyclerContatos.setAdapter(adapter);

        carregarContatos();
    }

    private void carregarContatos() {
        if (meuId == -1) return;

        ApiClient.getApiService().listarContatos(meuId).enqueue(new Callback<List<ContatoDto>>() {
            @Override
            public void onResponse(Call<List<ContatoDto>> call, Response<List<ContatoDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaContatos.clear();
                    listaContatos.addAll(response.body());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<ContatoDto>> call, Throwable t) {
                Toast.makeText(ContatosActivity.this, "Erro ao carregar contatos.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class ContatoAdapter extends RecyclerView.Adapter<ContatoAdapter.VH> {
        private final List<ContatoDto> contatos;

        ContatoAdapter(List<ContatoDto> contatos) { this.contatos = contatos; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            ContatoDto c = contatos.get(position);
            h.txt1.setText(c.getNome());
            h.txt2.setText(c.getTipo_conta());

            h.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(v.getContext(), ChatPrivadoActivity.class);
                intent.putExtra("id_contato", c.getId_usuario());
                intent.putExtra("nome_contato", c.getNome());
                v.getContext().startActivity(intent);
            });
        }

        @Override
        public int getItemCount() { return contatos.size(); }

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