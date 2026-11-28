package com.example.myapplication;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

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

    private String canalSelecionado = "geral";

    private final String[] canais = {
            "geral", "oportunidades", "projetos", "duvidas"
    };

    private final Map<String, ArrayList<Mensagem>> mensagensPorCanal = new HashMap<>();

    private static class Mensagem {
        String nome;
        String texto;
        int imagem;
        boolean isMinha; // NOVO: Para diferenciar mensagens do usuário logado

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
        ajustarTeclado();
    }

    private void ajustarTeclado() {
        final View activityRootView = findViewById(android.R.id.content);
        activityRootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                int heightDiff = activityRootView.getRootView().getHeight() - activityRootView.getHeight();
                if (heightDiff > dp(200)) {
                    if (principalLayout != null) {
                        principalLayout.setPadding(dp(16), dp(8), dp(16), dp(16));
                    }
                    findViewById(R.id.bottomNavigation).setVisibility(View.GONE);
                } else {
                    if (principalLayout != null) {
                        principalLayout.setPadding(dp(16), dp(8), dp(16), dp(12));
                    }
                    findViewById(R.id.bottomNavigation).setVisibility(View.VISIBLE);
                }
            }
        });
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

        // O cabeçalho do canal foi REMOVIDO daqui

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

        // =========================================================
        // NOVO: MENU DE OPÇÕES AO SEGURAR A MENSAGEM
        // =========================================================
        cartao.setOnLongClickListener(v -> {
            PopupMenu popup = new PopupMenu(Comunidade.this, cartao);
            popup.getMenu().add(1, 1, 1, "Copiar");
            popup.getMenu().add(1, 2, 2, "Editar");
            popup.getMenu().add(1, 3, 3, "Excluir");

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == 1) {
                    ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    ClipData clip = ClipData.newPlainText("Mensagem", mensagem.texto);
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(Comunidade.this, "Mensagem copiada!", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == 2) {
                    Toast.makeText(Comunidade.this, "Funcionalidade de editar em breve.", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == 3) {
                    Toast.makeText(Comunidade.this, "Funcionalidade de excluir em breve.", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });
            popup.show();
            return true;
        });
        // =========================================================

        linha.addView(cartao, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        LinearLayout.LayoutParams linhaParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        linhaParams.bottomMargin = dp(12);

        listaMensagens.addView(linha, linhaParams);
    }

    private void enviarMensagem() {
        String texto = campoMensagem.getText().toString().trim();
        if (texto.isEmpty()) return;

        // Agora a mensagem do usuário é salva na lista do canal atual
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