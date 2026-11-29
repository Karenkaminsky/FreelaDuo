package com.example.myapplication;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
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
    private String nomeContato, fotoContatoBase64, minhaFotoBase64;
    private MensagemAdapter adapter;
    private final List<MensagemPrivadaDto> listaMensagens = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_privado);

        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        meuId = pref.getInt("user_id", -1);
        minhaFotoBase64 = pref.getString("foto_perfil", null); // Pega sua foto

        contatoId = getIntent().getIntExtra("id_contato", -1);
        nomeContato = getIntent().getStringExtra("nome_contato");
        fotoContatoBase64 = getIntent().getStringExtra("foto_contato");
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
                Toast.makeText(ChatPrivadoActivity.this, "Erro ao carregar.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void enviarMensagem() {
        String texto = edtMensagem.getText().toString().trim();
        if (texto.isEmpty()) return;

        // 1. Cria o objeto da mensagem
        MensagemPrivadaDto novaMsg = new MensagemPrivadaDto();
        novaMsg.setId_remetente(meuId);
        novaMsg.setId_destinatario(contatoId);
        novaMsg.setTexto(texto);

        // 2. UPDATE OTIMISTA: Coloca a mensagem na tela NA HORA
        listaMensagens.add(novaMsg);
        adapter.notifyItemInserted(listaMensagens.size() - 1);
        recyclerMensagens.scrollToPosition(listaMensagens.size() - 1);
        edtMensagem.setText("");

        // 3. Envia para o servidor
        ApiClient.getApiService().enviarMensagemPrivada(novaMsg).enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                if (response.isSuccessful()) {
                    // Quando o servidor terminar (depois dos 2s), ele recarrega a lista oficial do banco
                    carregarMensagens();
                } else {
                    Toast.makeText(ChatPrivadoActivity.this, "Erro ao enviar.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                Toast.makeText(ChatPrivadoActivity.this, "Falha ao enviar.", Toast.LENGTH_SHORT).show();
                // Se falhar, remove a mensagem da tela para não ficar fantasma
                listaMensagens.remove(novaMsg);
                adapter.notifyDataSetChanged();
            }
        });
    }

    // Função para excluir a mensagem
    private void confirmarExclusao(MensagemPrivadaDto msg) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir mensagem")
                .setMessage("Deseja apagar esta mensagem?")
                .setPositiveButton("Sim", (dialog, which) -> {
                    // Aqui você chamaria a API para deletar a mensagem do banco
                    // Como não fizemos o endpoint de deletar mensagem, vamos só remover da tela por enquanto
                    listaMensagens.remove(msg);
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Mensagem removida!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Não", null)
                .show();
    }

    private class MensagemAdapter extends RecyclerView.Adapter<MensagemAdapter.VH> {
        private final List<MensagemPrivadaDto> msgs;

        MensagemAdapter(List<MensagemPrivadaDto> msgs) { this.msgs = msgs; }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_mensagem_chat, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            MensagemPrivadaDto m = msgs.get(position);
            h.texto.setText(m.getTexto());

            boolean isMinha = (m.getId_remetente() == meuId);

            RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) h.texto.getLayoutParams();

            if (isMinha) {
                // Configuração para mensagens do usuário logado (Direita)
                params.addRule(RelativeLayout.ALIGN_PARENT_END, RelativeLayout.TRUE);
                params.removeRule(RelativeLayout.RIGHT_OF);
                params.removeRule(RelativeLayout.END_OF);
                params.setMargins(40, 0, 0, 0);

                h.imgEsquerda.setVisibility(View.GONE);
                h.imgDireita.setVisibility(View.VISIBLE);
                carregarImagem(h.imgDireita, minhaFotoBase64);
            } else {
                // Configuração para mensagens da empresa (Esquerda)
                params.removeRule(RelativeLayout.ALIGN_PARENT_END);
                params.addRule(RelativeLayout.END_OF, R.id.imgFotoEsquerda);
                params.setMargins(8, 0, 40, 0);

                h.imgDireita.setVisibility(View.GONE);
                h.imgEsquerda.setVisibility(View.VISIBLE);
                carregarImagem(h.imgEsquerda, fotoContatoBase64);
            }
            h.texto.setLayoutParams(params);

            GradientDrawable shape = new GradientDrawable();
            shape.setColor(isMinha ? Color.parseColor("#6A5ACD") : Color.parseColor("#1E324D"));
            shape.setCornerRadius(30);
            h.texto.setBackground(shape);

            // Clique longo para excluir
            h.texto.setOnLongClickListener(v -> {
                confirmarExclusao(m);
                return true;
            });
        }

        @Override
        public int getItemCount() { return msgs.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView texto;
            ImageView imgEsquerda, imgDireita;

            VH(@NonNull View itemView) {
                super(itemView);
                this.texto = itemView.findViewById(R.id.txtMensagemBalao);
                this.imgEsquerda = itemView.findViewById(R.id.imgFotoEsquerda);
                this.imgDireita = itemView.findViewById(R.id.imgFotoDireita);
            }
        }
    }

    private void carregarImagem(ImageView imageView, String base64) {
        if (base64 != null && !base64.isEmpty() && !base64.equals("vazio")) {
            try {
                byte[] decodedString = Base64.decode(base64, Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                imageView.setImageBitmap(decodedByte);
            } catch (Exception e) {
                imageView.setImageResource(R.drawable.logo);
            }
        } else {
            imageView.setImageResource(R.drawable.logo);
        }
    }
}