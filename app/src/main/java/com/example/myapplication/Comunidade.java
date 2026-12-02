package com.example.myapplication;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Comunidade extends AppCompatActivity {

    private final int FUNDO = Color.rgb(7, 13, 23);
    private final int CARD = Color.rgb(18, 28, 45);
    private final int ROXO = Color.rgb(106, 90, 205);
    private final int LILAS = Color.rgb(192, 132, 252);
    private final int TEXTO = Color.rgb(240, 243, 250);
    private final int SECUNDARIO = Color.rgb(160, 174, 197);

    private FrameLayout areaConteudo;
    private LinearLayout listaCanais;
    private LinearLayout listaMensagens;
    private ScrollView scrollMensagens;
    private EditText campoMensagem;
    private LinearLayout principalLayout;

    private FloatingActionButton fabChat;

    private String canalSelecionado = "geral";

    private final String[] canais = {
            "geral", "oportunidades", "projetos", "duvidas"
    };

    private final Map<String, ArrayList<Mensagem>> mensagensPorCanal = new HashMap<>();

    private static class Mensagem {
        String nome;
        String texto;
        int imagem;
        boolean isMinha;

        Mensagem(String nome, String texto, int imagem) {
            this(nome, texto, imagem, false);
        }

        Mensagem(String nome, String texto, int imagem, boolean isMinha) {
            this.nome = nome;
            this.texto = texto;
            this.imagem = imagem;
            this.isMinha = isMinha;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comunidade);

        TextView identificacaoTela = findViewById(R.id.txtIdentificacaoTela);
        if (identificacaoTela != null) {
            identificacaoTela.setText("✦ COMUNIDADE");
        }

        areaConteudo = findViewById(R.id.areaConteudo);

        carregarMensagensExemplo();
        montarTela();
    }

    private void carregarMensagensExemplo() {
        ArrayList<Mensagem> geral = new ArrayList<>();
        geral.add(new Mensagem("Carol", "Oi, pessoal! Como estão os projetos de vocês?", R.drawable.carol));
        geral.add(new Mensagem("João", "Estou procurando pessoas para colaborar em um projeto novo.", R.drawable.joao));
        geral.add(new Mensagem("Lucas", "Também estou por aqui! Vamos trocar algumas ideias.", R.drawable.lucas));
        mensagensPorCanal.put("geral", geral);

        ArrayList<Mensagem> oportunidades = new ArrayList<>();
        oportunidades.add(new Mensagem("Nubank", "VAGA ABERTA: Desenvolvedor(a) Front-end Jr.\n\nEstamos buscando profissionais criativos e apaixonados por tecnologia para integrar nosso time de desenvolvimento!\n\nRequisitos: conhecimentos em HTML, CSS, JavaScript e React.\n\nModelo: Remoto | Tipo: CLT", R.drawable.logo_nubank));
        oportunidades.add(new Mensagem("Itaú", "VAGA ABERTA: Desenvolvedor(a) Back-end Jr.\n\nEstamos em busca de talentos para atuar no desenvolvimento e evolução de soluções financeiras digitais!\n\nRequisitos: conhecimentos em Java, Spring Boot, APIs REST e SQL.\n\nModelo: Híbrido | Tipo: CLT", R.drawable.logo_itau));
        oportunidades.add(new Mensagem("TOTVS", "VAGA ABERTA: Desenvolvedor(a) Full Stack\n\nProjeto desafiador de modernização de sistemas!\n\nRequisitos: C#, .NET e JavaScript.\n\nModelo: Remoto | Tipo: PJ", R.drawable.logo_totvs));

        oportunidades.add(new Mensagem("Nvidia", "VAGA ABERTA: Engenheiro(a) de Software\n\nEstamos em busca de talentos para atuar no desenvolvimento de sistemas de IA!\n\nRequisitos: Python, C++ e Machine Learning.\n\nModelo: Híbrido | Tipo: CLT", R.drawable.nvidia));
        oportunidades.add(new Mensagem("Porto Seguro", "VAGA ABERTA: Especialista em Cibersegurança (Freelancer)\n\nBuscamos profissional para análise de vulnerabilidades e proteção de dados dos nossos clientes.\n\nRequisitos: Pentest, ISO 27001 e Firewalls.\n\nModelo: Remoto | Tipo: Freelancer", R.drawable.porto));
        oportunidades.add(new Mensagem("Hospital Albert Einstein", "VAGA ABERTA: Analista de Segurança da Informação (Freelancer)\n\nProjeto focado na proteção de prontuários eletrônicos e infraestrutura hospitalar.\n\nRequisitos: SOC, LGPD e Criptografia.\n\nModelo: Presencial | Tipo: Freelancer", R.drawable.einstein));

        mensagensPorCanal.put("oportunidades", oportunidades);

        ArrayList<Mensagem> projetos = new ArrayList<>();
        projetos.add(new Mensagem("Miguel", "Estou desenvolvendo uma aplicação e gostaria de encontrar parceiros.", R.drawable.miguel));
        mensagensPorCanal.put("projetos", projetos);

        ArrayList<Mensagem> duvidas = new ArrayList<>();
        duvidas.add(new Mensagem("Carol", "Alguém pode me ajudar com uma dúvida sobre desenvolvimento web?", R.drawable.carol));
        mensagensPorCanal.put("duvidas", duvidas);
    }

    private void montarTela() {
        principalLayout = new LinearLayout(this);
        principalLayout.setOrientation(LinearLayout.VERTICAL);
        principalLayout.setPadding(dp(16), dp(8), dp(16), dp(12));
        principalLayout.setBackgroundColor(FUNDO);

        TextView tituloCanais = criarTexto("CANAIS DA COMUNIDADE", 11, LILAS, true);
        LinearLayout.LayoutParams tituloParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tituloParams.bottomMargin = dp(10);
        principalLayout.addView(tituloCanais, tituloParams);

        HorizontalScrollView scrollCanais = new HorizontalScrollView(this);
        scrollCanais.setHorizontalScrollBarEnabled(false);
        listaCanais = new LinearLayout(this);
        listaCanais.setOrientation(LinearLayout.HORIZONTAL);
        scrollCanais.addView(listaCanais);
        principalLayout.addView(scrollCanais, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(44)));

        scrollMensagens = new ScrollView(this);
        scrollMensagens.setFillViewport(true);
        scrollMensagens.setVerticalScrollBarEnabled(false);

        listaMensagens = new LinearLayout(this);
        listaMensagens.setOrientation(LinearLayout.VERTICAL);
        listaMensagens.setPadding(0, dp(4), 0, dp(8));
        scrollMensagens.addView(listaMensagens);

        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        principalLayout.addView(scrollMensagens, scrollParams);

        LinearLayout areaEnvio = new LinearLayout(this);
        areaEnvio.setOrientation(LinearLayout.HORIZONTAL);
        areaEnvio.setGravity(Gravity.CENTER_VERTICAL);

        campoMensagem = new EditText(this);
        campoMensagem.setHint("Escreva uma mensagem...");
        campoMensagem.setHintTextColor(SECUNDARIO);
        campoMensagem.setTextColor(TEXTO);
        campoMensagem.setTextSize(14);
        campoMensagem.setSingleLine(true);
        campoMensagem.setPadding(dp(14), 0, dp(14), 0);
        campoMensagem.setBackground(fundoArredondado(CARD, 14));

        LinearLayout.LayoutParams campoParams = new LinearLayout.LayoutParams(0, dp(48), 1);
        campoParams.setMargins(0, 0, dp(8), 0);
        areaEnvio.addView(campoMensagem, campoParams);

        Button btnEnviar = new Button(this);
        btnEnviar.setText("Enviar");
        btnEnviar.setTextColor(Color.WHITE);
        btnEnviar.setTextSize(12);
        btnEnviar.setAllCaps(false);
        btnEnviar.setTypeface(null, Typeface.BOLD);
        btnEnviar.setPadding(dp(12), 0, dp(12), 0);
        btnEnviar.setBackground(fundoArredondado(ROXO, 14));

        areaEnvio.addView(btnEnviar, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)));

        btnEnviar.setOnClickListener(v -> enviarMensagem());

        LinearLayout.LayoutParams envioParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        envioParams.topMargin = dp(10);
        principalLayout.addView(areaEnvio, envioParams);

        areaConteudo.removeAllViews();
        areaConteudo.addView(principalLayout, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        fabChat = new FloatingActionButton(this);
        fabChat.setImageResource(android.R.drawable.sym_action_chat);
        fabChat.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ROXO));
        fabChat.setImageTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));

        FrameLayout.LayoutParams fabParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        fabParams.gravity = Gravity.BOTTOM | Gravity.END;
        fabParams.setMargins(0, 0, dp(24), dp(80));

        areaConteudo.addView(fabChat, fabParams);

        fabChat.setOnClickListener(v -> {
            startActivity(new Intent(Comunidade.this, ListaChatsActivity.class));
        });

        atualizarCanais();
        atualizarMensagens();
    }

    private void atualizarCanais() {
        listaCanais.removeAllViews();
        for (String canal : canais) {
            TextView botaoCanal = criarTexto("# " + canal, 12, canal.equals(canalSelecionado) ? Color.WHITE : SECUNDARIO, true);
            botaoCanal.setGravity(Gravity.CENTER);
            botaoCanal.setPadding(dp(15), 0, dp(15), 0);
            botaoCanal.setBackground(fundoArredondado(canal.equals(canalSelecionado) ? ROXO : CARD, 30));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(38));
            params.setMargins(0, 0, dp(8), 0);
            botaoCanal.setOnClickListener(v -> {
                canalSelecionado = canal;
                atualizarCanais();
                atualizarMensagens();
            });
            listaCanais.addView(botaoCanal, params);
        }
    }

    private void atualizarMensagens() {
        listaMensagens.removeAllViews();
        ArrayList<Mensagem> mensagens = mensagensPorCanal.get(canalSelecionado);

        if (mensagens != null) {
            for (Mensagem mensagem : mensagens) {
                adicionarCartaoMensagem(mensagem);
            }
        }

        scrollMensagens.post(() -> scrollMensagens.fullScroll(View.FOCUS_DOWN));
    }

    private void adicionarCartaoMensagem(Mensagem mensagem) {
        LinearLayout linha = new LinearLayout(this);
        linha.setOrientation(LinearLayout.HORIZONTAL);
        linha.setGravity(Gravity.TOP);

        ImageView foto = new ImageView(this);
        foto.setImageResource(mensagem.imagem);
        foto.setScaleType(ImageView.ScaleType.CENTER_CROP);
        foto.setBackground(fundoCircular());
        foto.setClipToOutline(true);

        LinearLayout.LayoutParams fotoParams = new LinearLayout.LayoutParams(dp(42), dp(42));
        fotoParams.setMargins(0, 0, dp(10), 0);
        linha.addView(foto, fotoParams);

        LinearLayout cartao = new LinearLayout(this);
        cartao.setOrientation(LinearLayout.VERTICAL);
        cartao.setPadding(dp(13), dp(11), dp(13), dp(11));
        cartao.setBackground(fundoArredondado(CARD, 14));

        TextView nome = criarTexto(mensagem.nome, 13, LILAS, true);
        TextView texto = criarTexto(mensagem.texto, 14, TEXTO, false);
        texto.setLineSpacing(dp(3), 1f);

        LinearLayout.LayoutParams textoParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        textoParams.topMargin = dp(5);

        cartao.addView(nome);
        cartao.addView(texto, textoParams);

        cartao.setOnLongClickListener(v -> {
            PopupMenu popup = new PopupMenu(Comunidade.this, cartao);

            if (canalSelecionado.equals("oportunidades")) {
                popup.getMenu().add(1, 10, 1, "💬 Conversar no privado");
                popup.getMenu().add(1, 11, 2, "🔗 Compartilhar vaga");
                popup.getMenu().add(1, 1, 3, "Copiar");
            } else {
                popup.getMenu().add(1, 1, 1, "Copiar");
                popup.getMenu().add(1, 2, 2, "Editar");
                popup.getMenu().add(1, 3, 3, "Excluir");
            }

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == 10) {
                    buscarEmpresaEIniciarChat(mensagem.nome, mensagem.texto);
                    return true;
                } else if (id == 11) {
                    android.content.Intent shareIntent = new android.content.Intent(android.content.Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(android.content.Intent.EXTRA_TEXT, "Vaga no FreelaDuo: " + mensagem.texto);
                    startActivity(android.content.Intent.createChooser(shareIntent, "Compartilhar vaga via"));
                    return true;
                } else if (id == 1) {
                    ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    ClipData clip = ClipData.newPlainText("Mensagem", mensagem.texto);
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(Comunidade.this, "Copiado!", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == 2) {
                    Toast.makeText(Comunidade.this, "Em breve.", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == 3) {
                    Toast.makeText(Comunidade.this, "Em breve.", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });
            popup.show();
            return true;
        });

        linha.addView(cartao, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        LinearLayout.LayoutParams linhaParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        linhaParams.bottomMargin = dp(12);

        listaMensagens.addView(linha, linhaParams);
    }

    private void buscarEmpresaEIniciarChat(String nomeEmpresa, String textoDaVaga) {
        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        int meuId = pref.getInt("user_id", -1);

        ApiClient.getApiService().listarContatos(meuId).enqueue(new Callback<List<ContatoDto>>() {
            @Override
            public void onResponse(Call<List<ContatoDto>> call, Response<List<ContatoDto>> response) {
                boolean achou = false;

                if (response.isSuccessful() && response.body() != null) {
                    for (ContatoDto c : response.body()) {
                        String nomeBanco = c.getNome().toLowerCase();
                        String nomeMensagem = nomeEmpresa.toLowerCase();

                        if (nomeBanco.contains(nomeMensagem) || nomeMensagem.contains(nomeBanco)) {
                            Intent intent = new Intent(Comunidade.this, ChatPrivadoActivity.class);
                            intent.putExtra("id_contato", c.getId_usuario());
                            intent.putExtra("nome_contato", c.getNome());
                            intent.putExtra("foto_contato", c.getFoto_perfil());
                            intent.putExtra("texto_vaga", textoDaVaga);
                            startActivity(intent);
                            achou = true;
                            break;
                        }
                    }
                }

                if (!achou) {
                    abrirChatOffline(nomeEmpresa, textoDaVaga);
                }
            }
            @Override
            public void onFailure(Call<List<ContatoDto>> call, Throwable t) {
                abrirChatOffline(nomeEmpresa, textoDaVaga);
            }
        });
    }

    private void abrirChatOffline(String nomeEmpresa, String textoDaVaga) {
        int idFixo = 1; // ID padrão
        String nome = nomeEmpresa.toLowerCase();

        if (nome.contains("nubank")) idFixo = 2;
        else if (nome.contains("itau") || nome.contains("itaú")) idFixo = 3;
        else if (nome.contains("porto")) idFixo = 4;
        else if (nome.contains("totvs")) idFixo = 5;
        else if (nome.contains("nvidia")) idFixo = 6;
        else if (nome.contains("einstein") || nome.contains("albert")) idFixo = 7;

        Intent intent = new Intent(Comunidade.this, ChatPrivadoActivity.class);
        intent.putExtra("id_contato", idFixo);
        intent.putExtra("nome_contato", nomeEmpresa);
        intent.putExtra("texto_vaga", textoDaVaga);
        startActivity(intent);
    }

    private void enviarMensagem() {
        String texto = campoMensagem.getText().toString().trim();
        if (texto.isEmpty()) return;

        mensagensPorCanal.get(canalSelecionado).add(new Mensagem("Você", texto, R.drawable.logo, true));
        campoMensagem.setText("");
        atualizarMensagens();
    }

    private TextView criarTexto(String texto, int tamanho, int cor, boolean negrito) {
        TextView view = new TextView(this);
        view.setText(texto);
        view.setTextSize(tamanho);
        view.setTextColor(cor);
        if (negrito) view.setTypeface(null, Typeface.BOLD);
        return view;
    }

    private GradientDrawable fundoArredondado(int cor, int raio) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(cor);
        drawable.setCornerRadius(dp(raio));
        return drawable;
    }

    private GradientDrawable fundoCircular() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(ROXO);
        drawable.setShape(GradientDrawable.OVAL);
        return drawable;
    }

    private int dp(float valor) {
        return (int) (valor * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNavigationHelper.atualizarAbaSelecionada(this, R.id.nav_network);
    }
}