package com.ecotech.app.activities;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.ecotech.app.R;
import com.ecotech.app.database.EquipamentoDAO;
import com.ecotech.app.models.Equipamento;
import com.ecotech.app.models.Fotografia;
import com.ecotech.app.navigation.InternalHeader;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class FotografiasActivity extends AppCompatActivity {

    private static final int PEDIDO_PERMISSAO_CAMERA = 41;
    private static final String ESTADO_FOTO_PENDENTE = "foto_pendente";
    private static final String ESTADO_EQUIPAMENTO = "equipamento_selecionado";

    private Spinner spinnerEquipamento;
    private ImageView imageFoto;
    private TextView txtInfoFoto;
    private ListView listaFotografias;
    private Button btnTirarFoto;

    private EquipamentoDAO equipamentoDAO;
    private ArrayList<Equipamento> equipamentos = new ArrayList<>();
    private ArrayList<Fotografia> fotografias = new ArrayList<>();
    private File fotografiaPendente;
    private Long equipamentoSelecionadoId;
    private Long equipamentoForcadoId;
    private Long fotografiaInicialId;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fotografias);
        InternalHeader.configurar(this, "Fotografias dos equipamentos");

        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                this::tratarResultadoCamera
        );

        spinnerEquipamento = findViewById(R.id.spinnerEquipamentoFoto);
        imageFoto = findViewById(R.id.imageFoto);
        txtInfoFoto = findViewById(R.id.txtInfoFoto);
        listaFotografias = findViewById(R.id.listaFotografias);
        btnTirarFoto = findViewById(R.id.btnTirarFoto);

        equipamentoDAO = new EquipamentoDAO(this);
        long idEquipamentoIntent = getIntent().getLongExtra("equipamento_id", -1L);
        if (idEquipamentoIntent > 0) {
            equipamentoForcadoId = idEquipamentoIntent;
            equipamentoSelecionadoId = equipamentoForcadoId;
        }
        long idFotografiaIntent = getIntent().getLongExtra("fotografia_id", -1L);
        if (idFotografiaIntent > 0) {
            fotografiaInicialId = idFotografiaIntent;
        }
        if (savedInstanceState != null) {
            String caminhoPendente = savedInstanceState.getString(
                    ESTADO_FOTO_PENDENTE
            );
            if (caminhoPendente != null) {
                fotografiaPendente = new File(caminhoPendente);
            }
            if (savedInstanceState.containsKey(ESTADO_EQUIPAMENTO)) {
                equipamentoSelecionadoId = savedInstanceState.getLong(
                        ESTADO_EQUIPAMENTO
                );
            }
        }

        carregarEquipamentos();
        carregarFotografias();

        btnTirarFoto.setOnClickListener(v -> verificarPermissaoECapturar());
        listaFotografias.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < fotografias.size()) {
                exibirFotografia(fotografias.get(position));
            }
        });
        listaFotografias.setOnItemLongClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < fotografias.size()) {
                confirmarExclusao(fotografias.get(position));
            }
            return true;
        });
    }

    private void carregarEquipamentos() {
        equipamentos = equipamentoDAO.listarEquipamentos();
        ArrayList<String> opcoes = new ArrayList<>();
        opcoes.add("Sem associação");
        for (Equipamento equipamento : equipamentos) {
            opcoes.add(equipamento.getNome());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                opcoes
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerEquipamento.setAdapter(adapter);
        spinnerEquipamento.setEnabled(equipamentoForcadoId == null);
        spinnerEquipamento.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            android.widget.AdapterView<?> parent,
                            android.view.View view,
                            int position,
                            long id
                    ) {
                        equipamentoSelecionadoId = position == 0
                                ? null
                                : equipamentos.get(position - 1).getId();
                    }

                    @Override
                    public void onNothingSelected(
                            android.widget.AdapterView<?> parent
                    ) {
                        equipamentoSelecionadoId = null;
                    }
                }
        );

        if (equipamentoSelecionadoId != null) {
            for (int i = 0; i < equipamentos.size(); i++) {
                if (equipamentos.get(i).getId() != null
                        && equipamentos.get(i).getId().equals(
                                equipamentoSelecionadoId
                        )) {
                    spinnerEquipamento.setSelection(i + 1);
                    return;
                }
            }
            equipamentoSelecionadoId = null;
        }
        spinnerEquipamento.setSelection(0);
    }

    private void verificarPermissaoECapturar() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED) {
            abrirCamera();
            return;
        }

        if (ActivityCompat.shouldShowRequestPermissionRationale(
                this,
                Manifest.permission.CAMERA
        )) {
            new AlertDialog.Builder(this)
                    .setTitle("Permissão da câmera")
                    .setMessage(
                            "O EcoTech precisa da câmera para tirar uma "
                                    + "fotografia do equipamento."
                    )
                    .setPositiveButton("Continuar", (dialog, which) ->
                            solicitarPermissaoCamera())
                    .setNegativeButton("Cancelar", null)
                    .show();
        } else {
            solicitarPermissaoCamera();
        }
    }

    private void solicitarPermissaoCamera() {
        ActivityCompat.requestPermissions(
                this,
                new String[]{Manifest.permission.CAMERA},
                PEDIDO_PERMISSAO_CAMERA
        );
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != PEDIDO_PERMISSAO_CAMERA) {
            return;
        }

        if (grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            abrirCamera();
        } else {
            Toast.makeText(
                    this,
                    "Permita o acesso à câmera para tirar uma fotografia.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void abrirCamera() {
        try {
            File pastaFotos = getExternalFilesDir(
                    Environment.DIRECTORY_PICTURES
            );
            if (pastaFotos == null) {
                throw new IOException("Pasta de fotos indisponível.");
            }

            File pastaEcoTech = new File(pastaFotos, "EcoTech");
            if (!pastaEcoTech.exists() && !pastaEcoTech.mkdirs()) {
                throw new IOException("Não foi possível criar a pasta de fotos.");
            }

            String nome = "ECOTECH_"
                    + new SimpleDateFormat(
                            "yyyyMMdd_HHmmss",
                            Locale.US
                    ).format(new Date())
                    + ".jpg";
            fotografiaPendente = new File(pastaEcoTech, nome);

            Uri uriFoto = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    fotografiaPendente
            );

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, uriFoto);
            intent.setClipData(ClipData.newRawUri("Fotografia EcoTech", uriFoto));
            intent.addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            );
            cameraLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            apagarFotoPendente();
            Toast.makeText(
                    this,
                    "Não há um aplicativo de câmera disponível neste dispositivo.",
                    Toast.LENGTH_LONG
            ).show();
        } catch (IOException | IllegalArgumentException | SecurityException e) {
            apagarFotoPendente();
            Toast.makeText(
                    this,
                    "Não foi possível iniciar a câmera: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void tratarResultadoCamera(ActivityResult resultado) {
        if (resultado.getResultCode() != RESULT_OK) {
            apagarFotoPendente();
            txtInfoFoto.setText("Captura cancelada.");
            return;
        }

        if (fotografiaPendente == null) {
            Toast.makeText(this, "Não foi possível localizar a foto.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (!fotografiaPendente.exists() || fotografiaPendente.length() == 0) {
            Bitmap miniatura = resultado.getData() == null
                    || resultado.getData().getExtras() == null
                    ? null
                    : (Bitmap) resultado.getData().getExtras().get("data");
            if (miniatura != null) {
                try (FileOutputStream stream = new FileOutputStream(
                        fotografiaPendente
                )) {
                    miniatura.compress(Bitmap.CompressFormat.JPEG, 90, stream);
                    stream.flush();
                } catch (IOException e) {
                    apagarFotoPendente();
                    Toast.makeText(
                            this,
                            "A câmera não conseguiu salvar a fotografia.",
                            Toast.LENGTH_LONG
                    ).show();
                    return;
                }
            }
        }

        if (!fotografiaPendente.exists() || fotografiaPendente.length() == 0) {
            apagarFotoPendente();
            Toast.makeText(
                    this,
                    "A câmera retornou sem uma fotografia válida.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String caminho = fotografiaPendente.getAbsolutePath();
        String dataCaptura = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm",
                Locale.getDefault()
        ).format(new Date());
        long idFotografia = -1;
        try {
            idFotografia = equipamentoDAO.salvarFotografia(
                    equipamentoSelecionadoId,
                    caminho,
                    dataCaptura
            );
            if (idFotografia == -1) {
                Toast.makeText(
                        this,
                        "A foto foi salva, mas não entrou no histórico.",
                        Toast.LENGTH_LONG
                ).show();
            }
        } catch (RuntimeException e) {
            Toast.makeText(
                    this,
                    "A foto foi salva, mas não foi possível registrá-la: "
                            + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }

        String nomeEquipamento = obterNomeEquipamentoSelecionado();
        Fotografia fotografiaCapturada = new Fotografia(
                idFotografia,
                equipamentoSelecionadoId,
                caminho,
                dataCaptura,
                nomeEquipamento
        );
        fotografiaPendente = null;
        carregarFotografias();
        exibirFotografia(fotografiaCapturada);
        Toast.makeText(this, "Fotografia capturada.", Toast.LENGTH_SHORT).show();
    }

    private String obterNomeEquipamentoSelecionado() {
        if (equipamentoSelecionadoId == null) {
            return null;
        }
        for (Equipamento equipamento : equipamentos) {
            if (equipamentoSelecionadoId.equals(equipamento.getId())) {
                return equipamento.getNome();
            }
        }
        return null;
    }

    private void carregarFotografias() {
        boolean erroAoCarregar = false;
        try {
            fotografias = equipamentoForcadoId == null
                    ? equipamentoDAO.listarFotografias()
                    : equipamentoDAO.listarFotografiasDoEquipamento(equipamentoForcadoId);
        } catch (RuntimeException e) {
            fotografias = new ArrayList<>();
            erroAoCarregar = true;
            txtInfoFoto.setText(
                    "Não foi possível carregar o histórico de fotografias."
            );
        }
        ArrayAdapter<Fotografia> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                fotografias
        );
        listaFotografias.setAdapter(adapter);

        if (erroAoCarregar) {
            return;
        }
        if (fotografias.isEmpty()) {
            imageFoto.setImageDrawable(null);
            txtInfoFoto.setText("As fotos recentes aparecerão aqui.");
        } else {
            Fotografia inicial = null;
            if (fotografiaInicialId != null) {
                for (Fotografia fotografia : fotografias) {
                    if (fotografia.getId() == fotografiaInicialId) {
                        inicial = fotografia;
                        break;
                    }
                }
                fotografiaInicialId = null;
            }
            exibirFotografia(inicial == null ? fotografias.get(0) : inicial);
        }
    }

    private void confirmarExclusao(Fotografia fotografia) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir fotografia")
                .setMessage("Excluir a fotografia de " + fotografia.getDataCaptura() + "?")
                .setPositiveButton("Excluir", (dialog, which) -> excluirFotografia(fotografia))
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void excluirFotografia(Fotografia fotografia) {
        File arquivo = new File(fotografia.getCaminho());
        if (arquivo.exists() && !arquivo.delete()) {
            Toast.makeText(this, "Não foi possível remover o arquivo da fotografia.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        try {
            if (equipamentoDAO.deletarFotografia(fotografia.getId()) == 1) {
                Toast.makeText(this, "Fotografia excluída.", Toast.LENGTH_SHORT).show();
                carregarFotografias();
            } else {
                Toast.makeText(this, "O registro da fotografia não foi encontrado.",
                        Toast.LENGTH_LONG).show();
            }
        } catch (RuntimeException e) {
            Toast.makeText(this, "Não foi possível atualizar o histórico de fotografias.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void exibirFotografia(Fotografia fotografia) {
        Bitmap imagem = decodificarImagem(fotografia.getCaminho());
        if (imagem == null) {
            imageFoto.setImageDrawable(null);
            txtInfoFoto.setText("O arquivo desta fotografia não está disponível.");
            return;
        }

        imageFoto.setImageBitmap(imagem);
        String associacao = fotografia.getNomeEquipamento() == null
                || fotografia.getNomeEquipamento().trim().isEmpty()
                ? "Sem equipamento associado"
                : "Equipamento: " + fotografia.getNomeEquipamento();
        txtInfoFoto.setText(fotografia.getDataCaptura() + " - " + associacao);
    }

    private Bitmap decodificarImagem(String caminho) {
        BitmapFactory.Options limites = new BitmapFactory.Options();
        limites.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(caminho, limites);
        if (limites.outWidth <= 0 || limites.outHeight <= 0) {
            return null;
        }

        int larguraAlvo = imageFoto.getWidth();
        int alturaAlvo = imageFoto.getHeight();
        if (larguraAlvo <= 0) {
            larguraAlvo = getResources().getDisplayMetrics().widthPixels
                    - (int) (32 * getResources().getDisplayMetrics().density);
        }
        if (alturaAlvo <= 0) {
            alturaAlvo = (int) (210 * getResources().getDisplayMetrics().density);
        }
        larguraAlvo = Math.max(larguraAlvo, 1);
        alturaAlvo = Math.max(alturaAlvo, 1);
        int amostra = 1;
        while (limites.outWidth / (amostra * 2) >= larguraAlvo
                && limites.outHeight / (amostra * 2) >= alturaAlvo) {
            amostra *= 2;
        }

        BitmapFactory.Options opcoes = new BitmapFactory.Options();
        opcoes.inSampleSize = amostra;
        return BitmapFactory.decodeFile(caminho, opcoes);
    }

    private void apagarFotoPendente() {
        if (fotografiaPendente != null && fotografiaPendente.exists()) {
            fotografiaPendente.delete();
        }
        fotografiaPendente = null;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        if (fotografiaPendente != null) {
            outState.putString(
                    ESTADO_FOTO_PENDENTE,
                    fotografiaPendente.getAbsolutePath()
            );
        }
        if (equipamentoSelecionadoId != null) {
            outState.putLong(ESTADO_EQUIPAMENTO, equipamentoSelecionadoId);
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (equipamentoDAO != null) {
            equipamentoDAO.close();
        }
        super.onDestroy();
    }
}
