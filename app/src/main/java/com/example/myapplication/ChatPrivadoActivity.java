package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChatPrivadoActivity extends AppCompatActivity {

    private RecyclerView recyclerMensagens;
    private EditText edtMensagem;
    private FloatingActionButton fabEnviar;
    private TextView txtNomeContato;
    private ImageButton btnVoltar;

    private int meuId, contatoId;
    private String nomeContato;
    private MensagemAdapter adapter;
    private final List<MensagemPrivadaDto> listaMensagens = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_privado);

        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        meuId = pref.getInt("user_id", -1);

        contatoId = getIntent().getIntExtra("id_contato", -1);
        nomeContato = getIntent().getStringExtra("nome_contato");
        if (nomeContato == null) nomeContato = "Usuário";

        txtNomeContato = findViewById(R.id.txtNomeContato);
        txtNomeContato.setText(nomeContato);

        btnVoltar = findViewById(R.id.btnVoltarChat);
        btnVoltar.setOnClickListener(v -> finish());

        edtMensagem = findViewById(R.id.edtMensagemChat);
        fabEnviar = findViewById(R.id.fabEnviarChat);
        recyclerMensagens = findViewById(R.id.recyclerMensagensChat);

        recyclerMensagens.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MensagemAdapter(listaMensagens);
        recyclerMensagens.setAdapter(adapter);

        fabEnviar.setOnClickListener(v -> enviarMensagem());

        carregarMensagens();
    }

    private void carregarMensagens() {
        ApiClient.getApiService().listarMensagensChat(meuId, contatoId).enqueue(new Callback<List<MensagemPrivadaDto>>() {
            @Override
            public void onResponse(Call<List<MensagemPrivadaDto>> call, Response<List<MensagemPrivadaDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    listaMensagens.clear();
                    listaMensagens.addAll(response.body());
                    adapter.notifyDataSetChanged();
                    if (!listaMensagens.isEmpty()) {
                        recyclerMensagens.scrollToPosition(listaMensagens.size() - 1);
                    }
                }
            }
            @Override
            public void onFailure(Call<List<MensagemPrivadaDto>> call, Throwable t) {
                Toast.makeText(ChatPrivadoActivity.this, "Erro ao carregar mensagens.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void enviarMensagem() {
        String texto = edtMensagem.getText().toString().trim();
        if (texto.isEmpty()) return;

        MensagemPrivadaDto novaMsg = new MensagemPrivadaDto();
        novaMsg.setId_remetente(meuId);
        novaMsg.setId_destinatario(contatoId);
        novaMsg.setTexto(texto);

        edtMensagem.setText("");

        ApiClient.getApiService().enviarMensagemPrivada(novaMsg).enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                if (response.isSuccessful()) {
                    carregarMensagens();
                }
            }
            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                Toast.makeText(ChatPrivadoActivity.this, "Falha ao enviar.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private class MensagemAdapter extends RecyclerView.Adapter<MensagemAdapter.VH> {
        private final List<MensagemPrivadaDto> msgs;

        MensagemAdapter(List<MensagemPrivadaDto> msgs) { this.msgs = msgs; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            LinearLayout layout = new LinearLayout(parent.getContext());
            layout.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            layout.setPadding(8, 8, 8, 8);

            TextView texto = new TextView(parent.getContext());
            texto.setPadding(24, 16, 24, 16);
            texto.setTextSize(14);
            texto.setTextColor(android.graphics.Color.WHITE);

            // Parâmetros para o TextView ficar dentro da LinearLayout
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            texto.setLayoutParams(textParams);

            layout.addView(texto);

            return new VH(layout, texto);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            MensagemPrivadaDto m = msgs.get(position);
            h.texto.setText(m.getTexto());

            boolean isMinha = (m.getId_remetente() == meuId);

            // Pega os parâmetros da LinearLayout que envolve o texto
            LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) h.layout.getLayoutParams();

            if (isMinha) {
                layoutParams.gravity = Gravity.END;
            } else {
                layoutParams.gravity = Gravity.START;
            }
            h.layout.setLayoutParams(layoutParams);

            // Arredondar os cantos do balão
            android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
            shape.setColor(isMinha ? android.graphics.Color.parseColor("#6A5ACD") : android.graphics.Color.parseColor("#1E324D"));
            shape.setCornerRadius(30);
            h.texto.setBackground(shape);
        }

        @Override
        public int getItemCount() { return msgs.size(); }

        class VH extends RecyclerView.ViewHolder {
            LinearLayout layout;
            TextView texto;
            VH(@NonNull View itemView, TextView texto) {
                super(itemView);
                this.layout = (LinearLayout) itemView;
                this.texto = texto;
            }
        }
    }
}