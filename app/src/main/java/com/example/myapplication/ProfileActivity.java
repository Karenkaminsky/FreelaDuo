package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.register.MainActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private ShapeableImageView imgProfile;
    private FloatingActionButton btnChangePhoto;
    private TextInputEditText edtName, edtTitle, edtBio;
    private MaterialButton btnSaveProfile, btnLogout, btnViewPlans;
    private Button btnDeleteAccount;
    private ImageButton btnBack;
    private TextView txtUserBadge, txtTituloTopo;
    private TextView txtCurrentPlan, txtPlanLabel, txtPlanBadge;
    private ImageView imgCurrentPlanIcon;
    private LinearLayout containerPlanIcon;
    private MaterialCardView cardPlan;

    private Uri selectedImageUri;
    private String fotoBase64Atual = null;
    private boolean isDataChanged = false;

    private static final String PREFS_PLANOS = "FreelaDuoPlanos";
    private static final String CHAVE_PLANO = "plano_atual";
    private static final int ROXO = Color.rgb(192, 132, 252);
    private static final int ROXO_FUNDO = Color.rgb(41, 32, 68);
    private static final int ROXO_BOTAO = Color.rgb(37, 32, 68);
    private static final int DOURADO = Color.rgb(251, 191, 36);
    private static final int DOURADO_FUNDO = Color.rgb(59, 48, 27);
    private static final int DOURADO_CARD = Color.rgb(33, 31, 26);

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    imgProfile.setImageURI(uri);
                    isDataChanged = true;
                    converterParaBase64(uri);
                    Toast.makeText(this, "Foto selecionada! Lembre-se de salvar.", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        imgProfile = findViewById(R.id.imgProfile);
        btnChangePhoto = findViewById(R.id.btnChangePhoto);
        edtName = findViewById(R.id.edtName);
        edtTitle = findViewById(R.id.edtTitle);
        edtBio = findViewById(R.id.edtBio);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);
        btnDeleteAccount = findViewById(R.id.btnDeleteAccount);
        btnBack = findViewById(R.id.btnBack);
        btnViewPlans = findViewById(R.id.btnViewPlans);
        txtUserBadge = findViewById(R.id.txtUserBadge);
        txtTituloTopo = findViewById(R.id.txtTituloTopo);
        cardPlan = findViewById(R.id.cardPlan);
        txtCurrentPlan = findViewById(R.id.txtCurrentPlan);
        txtPlanLabel = findViewById(R.id.txtPlanLabel);
        txtPlanBadge = findViewById(R.id.txtPlanBadge);
        imgCurrentPlanIcon = findViewById(R.id.imgCurrentPlanIcon);
        containerPlanIcon = findViewById(R.id.containerPlanIcon);

        verificarTipoConta();
        loadUserProfile();
        setupChangeListeners();
        atualizarPlanoAtual();

        btnChangePhoto.setOnClickListener(v -> galleryLauncher.launch("image/*"));

        btnChangePhoto.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Remover foto")
                    .setMessage("Deseja remover a sua foto de perfil?")
                    .setPositiveButton("Sim, remover", (dialog, which) -> {
                        fotoBase64Atual = "vazio";
                        selectedImageUri = null;
                        isDataChanged = true;
                        imgProfile.setImageResource(R.drawable.outline_account_circle_24);
                        Toast.makeText(this, "Foto removida! Clique em 'Salvar alterações'.", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
            return true;
        });

        btnSaveProfile.setOnClickListener(v -> saveUserProfile());
        btnLogout.setOnClickListener(v -> confirmLogout());
        btnDeleteAccount.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Excluir Conta")
                    .setMessage("Tem certeza que deseja excluir sua conta permanentemente?")
                    .setPositiveButton("Sim, excluir", (dialog, which) -> executarExclusaoConta())
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        btnViewPlans.setOnClickListener(v -> startActivity(new Intent(ProfileActivity.this, PlanosActivity.class)));

        btnBack.setOnClickListener(v -> verificarAlteracoesNaoSalvas());

        // Bloqueia o botão de voltar do celular
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                verificarAlteracoesNaoSalvas();
            }
        });
    } // 👈 ESSA CHAVE ESTAVA FALTANDO NO SEU CÓDIGO

    private void verificarAlteracoesNaoSalvas() {
        if (isDataChanged || (fotoBase64Atual != null && !fotoBase64Atual.equals("vazio"))) {
            new AlertDialog.Builder(this)
                    .setTitle("Alterações não salvas")
                    .setMessage("Você tem alterações que não foram salvas. Deseja sair sem salvar?")
                    .setPositiveButton("Sair sem salvar", (dialog, which) -> finish())
                    .setNegativeButton("Continuar editando", null)
                    .show();
        } else {
            finish();
        }
    }

    private void converterParaBase64(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

            int maxSize = 800;
            int width = bitmap.getWidth();
            int height = bitmap.getHeight();
            if (width > maxSize || height > maxSize) {
                float ratio = Math.min((float) maxSize / width, (float) maxSize / height);
                bitmap = Bitmap.createScaledBitmap(bitmap, (int) (width * ratio), (int) (height * ratio), true);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);
            byte[] bytes = baos.toByteArray();
            fotoBase64Atual = Base64.encodeToString(bytes, Base64.DEFAULT);
            inputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erro ao processar imagem.", Toast.LENGTH_SHORT).show();
        }
    }

    private void carregarFotoDoServidor(String base64) {
        if (base64 != null && !base64.isEmpty() && !base64.equals("vazio")) {
            try {
                byte[] decodedString = Base64.decode(base64, Base64.DEFAULT);
                Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                imgProfile.setImageBitmap(decodedByte);
            } catch (Exception e) {
                imgProfile.setImageResource(R.drawable.outline_account_circle_24);
            }
        } else {
            imgProfile.setImageResource(R.drawable.outline_account_circle_24);
        }
    }

    private void verificarTipoConta() {
        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        String tipoConta = pref.getString("tipo_conta", "Freelancer");

        if ("Empresa".equalsIgnoreCase(tipoConta)) {
            if (txtUserBadge != null) txtUserBadge.setText("✦ EMPRESA");
            if (txtTituloTopo != null) txtTituloTopo.setText("Perfil Corporativo");
        } else {
            if (txtUserBadge != null) txtUserBadge.setText("✦ FREELANCER");
            if (txtTituloTopo != null) txtTituloTopo.setText("Meu Perfil");
        }

        String fotoSalva = pref.getString("foto_perfil", null);
        carregarFotoDoServidor(fotoSalva);
        btnChangePhoto.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarPlanoAtual();
        BottomNavigationHelper.atualizarAbaSelecionada(this, R.id.nav_profile);
    }

    private void atualizarPlanoAtual() {
        SharedPreferences preferencias = getSharedPreferences(PREFS_PLANOS, MODE_PRIVATE);
        String plano = preferencias.getString(CHAVE_PLANO, "gratuito");
        boolean premium = plano.equals("premium");
        if (premium) {
            txtCurrentPlan.setText("Plano Premium");
            imgCurrentPlanIcon.setImageResource(R.drawable.outline_diamond_24);
            imgCurrentPlanIcon.setImageTintList(ColorStateList.valueOf(DOURADO));
            containerPlanIcon.setBackgroundTintList(ColorStateList.valueOf(DOURADO_FUNDO));
            cardPlan.setCardBackgroundColor(DOURADO_CARD);
            cardPlan.setStrokeColor(DOURADO);
            txtPlanLabel.setTextColor(DOURADO);
            txtPlanBadge.setTextColor(DOURADO);
            txtPlanBadge.setBackgroundTintList(ColorStateList.valueOf(DOURADO_FUNDO));
            btnViewPlans.setTextColor(DOURADO);
            btnViewPlans.setBackgroundTintList(ColorStateList.valueOf(DOURADO_FUNDO));
        } else {
            txtCurrentPlan.setText("Plano Gratuito");
            imgCurrentPlanIcon.setImageResource(R.drawable.ic_plan_gift);
            imgCurrentPlanIcon.setImageTintList(ColorStateList.valueOf(ROXO));
            containerPlanIcon.setBackgroundTintList(ColorStateList.valueOf(ROXO_FUNDO));
            cardPlan.setCardBackgroundColor(Color.parseColor("#111D30"));
            cardPlan.setStrokeColor(ROXO);
            txtPlanLabel.setTextColor(ROXO);
            txtPlanBadge.setTextColor(ROXO);
            txtPlanBadge.setBackgroundTintList(ColorStateList.valueOf(ROXO_FUNDO));
            btnViewPlans.setTextColor(ROXO);
            btnViewPlans.setBackgroundTintList(ColorStateList.valueOf(ROXO_BOTAO));
        }
    }

    private void loadUserProfile() {
        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        String nome = pref.getString("nome", "Usuário");
        edtName.setText(nome);

        String tipo = pref.getString("tipo_conta", "Freelancer");
        if ("Empresa".equalsIgnoreCase(tipo)) {
            edtTitle.setText("Empresa Parceira");
            edtBio.setText("Empresa focada em inovação e contratação de talentos.");
        } else {
            edtTitle.setText("Estagiária de TI | Estudante de Informática");
            edtBio.setText("Entusiasta de desenvolvimento mobile e suporte técnico.");
        }
        isDataChanged = false;
    }

    private void setupChangeListeners() {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { isDataChanged = true; }
            @Override public void afterTextChanged(Editable s) {}
        };
        edtName.addTextChangedListener(watcher);
        edtTitle.addTextChangedListener(watcher);
        edtBio.addTextChangedListener(watcher);
    }

    private void saveUserProfile() {
        String name = edtName.getText().toString().trim();
        if (name.isEmpty()) {
            edtName.setError("O nome é obrigatório");
            return;
        }

        edtName.clearFocus();
        edtTitle.clearFocus();
        edtBio.clearFocus();

        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        int idUsuario = pref.getInt("user_id", -1);

        if (idUsuario == -1) {
            Toast.makeText(this, "Sessão inválida. Faça login novamente.", Toast.LENGTH_SHORT).show();
            return;
        }

        AtualizarUsuarioDto dto = new AtualizarUsuarioDto(idUsuario, name, null, null, null, fotoBase64Atual);

        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("Salvando...");

        ApiClient.getApiService().atualizarUsuario(dto).enqueue(new Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(Call<okhttp3.ResponseBody> call, Response<okhttp3.ResponseBody> response) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("Salvar alterações");
                if (response.isSuccessful()) {
                    pref.edit().putString("nome", name).apply();

                    if (fotoBase64Atual != null) {
                        if (fotoBase64Atual.equals("vazio")) {
                            pref.edit().remove("foto_perfil").apply();
                        } else {
                            pref.edit().putString("foto_perfil", fotoBase64Atual).apply();
                        }
                    }

                    isDataChanged = false;
                    fotoBase64Atual = null;

                    Toast.makeText(ProfileActivity.this, "Perfil atualizado com sucesso!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(ProfileActivity.this, "Erro ao atualizar o perfil.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<okhttp3.ResponseBody> call, Throwable t) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText("Salvar alterações");
                Toast.makeText(ProfileActivity.this, "Falha de conexão: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Sair da Conta")
                .setMessage("Tem certeza de que deseja sair? Você precisará realizar o login novamente.")
                .setPositiveButton("Sair", (dialog, which) -> logoutUser())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void logoutUser() {
        SharedPreferences preferences = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        preferences.edit().clear().apply();
        Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void executarExclusaoConta() {
        SharedPreferences pref = getSharedPreferences("FreelaDuoPrefs", MODE_PRIVATE);
        int idUsuario = pref.getInt("user_id", -1);
        if (idUsuario == -1) return;

        DeletarUsuarioDto dto = new DeletarUsuarioDto(idUsuario);
        ApiClient.getApiService().deletarUsuario(dto).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProfileActivity.this, "Conta excluída com sucesso!", Toast.LENGTH_SHORT).show();
                    pref.edit().clear().apply();
                    getSharedPreferences(PREFS_PLANOS, MODE_PRIVATE).edit().clear().apply();
                    Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(ProfileActivity.this, "Erro ao excluir conta.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, "Erro de conexão.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}