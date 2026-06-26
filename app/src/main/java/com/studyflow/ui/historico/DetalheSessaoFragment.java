package com.studyflow.ui.historico;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;
import com.studyflow.adapter.SessaoTopicoAdapter;
import com.studyflow.databinding.FragmentDetalheSessaoBinding;
import com.studyflow.model.RegistroSessao;
import com.studyflow.model.SessaoComPlano;
import com.studyflow.util.Constants;
import com.studyflow.util.DateUtils;
import com.studyflow.util.TimeUtils;
import com.studyflow.viewmodel.HistoricoViewModel;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DetalheSessaoFragment extends Fragment {

    private FragmentDetalheSessaoBinding binding;
    private HistoricoViewModel viewModel;
    private SessaoTopicoAdapter topicoAdapter;
    private long sessaoId = -1;
    private Uri fotoUri;

    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && fotoUri != null) {
                    binding.ivFotoSessao.setImageURI(fotoUri);
                    binding.ivFotoSessao.setVisibility(View.VISIBLE);
                    binding.btnTirarFoto.setText("Alterar foto");
                    viewModel.salvarFotoAsync(sessaoId, fotoUri.toString());
                }
            });

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDetalheSessaoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HistoricoViewModel.class);

        if (getArguments() != null) {
            sessaoId = getArguments().getLong(Constants.ARG_SESSAO_ID, -1);
        }

        configurarRecyclerView();
        configurarBotoes();
        carregarDados();
        observarDados();
    }

    private void configurarRecyclerView() {
        topicoAdapter = new SessaoTopicoAdapter();
        topicoAdapter.setEditavel(false);
        binding.rvTopicosDetalhe.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTopicosDetalhe.setAdapter(topicoAdapter);
    }

    private void configurarBotoes() {
        binding.btnTirarFoto.setOnClickListener(v -> abrirCamera());
        binding.btnGerarResumo.setOnClickListener(v -> {
            if (sessaoId >= 0) viewModel.gerarResumoIA(sessaoId);
        });
    }

    private void carregarDados() {
        if (sessaoId < 0) return;

        viewModel.getSessaoAsync(sessaoId, sessao -> {
            requireActivity().runOnUiThread(() -> { if (binding != null) exibirInfoSessao(sessao); });
        });

        viewModel.getRegistroAsync(sessaoId, registro -> {
            requireActivity().runOnUiThread(() -> { if (binding != null) exibirRegistro(registro); });
        });

        viewModel.getTopicosAsync(sessaoId, topicos -> {
            requireActivity().runOnUiThread(() -> { if (binding != null) topicoAdapter.setTopicos(topicos); });
        });
    }

    private void exibirInfoSessao(SessaoComPlano sessao) {
        if (sessao == null) return;
        binding.tvDetalheMateria.setText(sessao.getMateria() + " — " + sessao.getNomePlano());

        if (sessao.getDataInicioReal() > 0) {
            binding.tvDetalheInicio.setText(DateUtils.formatTime(sessao.getDataInicioReal()));
        } else {
            binding.tvDetalheInicio.setText(DateUtils.formatDateTime(sessao.getDataInicio()));
        }

        if (sessao.getDataFim() > 0) {
            binding.tvDetalheFim.setText(DateUtils.formatTime(sessao.getDataFim()));
        } else {
            binding.tvDetalheFim.setText("-");
        }

        binding.tvDetalheTempo.setText(TimeUtils.formatMinutes(sessao.getTempoEstudado()));
    }

    private void exibirRegistro(RegistroSessao registro) {
        if (registro == null) return;

        if (registro.getObservacoes() != null && !registro.getObservacoes().isEmpty()) {
            binding.tvObservacoes.setText(registro.getObservacoes());
        }

        if (registro.getResumoIA() != null && !registro.getResumoIA().isEmpty()) {
            binding.tvResumoIa.setText(registro.getResumoIA());
            binding.cardResumoIa.setVisibility(View.VISIBLE);
            binding.btnGerarResumo.setVisibility(View.GONE);
        }

        if (registro.getFotoUri() != null && !registro.getFotoUri().isEmpty()) {
            binding.ivFotoSessao.setImageURI(Uri.parse(registro.getFotoUri()));
            binding.ivFotoSessao.setVisibility(View.VISIBLE);
            binding.btnTirarFoto.setText("Alterar foto");
        }
    }

    private void observarDados() {
        viewModel.getCarregandoResumo().observe(getViewLifecycleOwner(), carregando -> {
            binding.progressResumo.setVisibility(carregando ? View.VISIBLE : View.GONE);
            binding.btnGerarResumo.setEnabled(!carregando);
        });

        viewModel.getMensagemSucesso().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                carregarDados();
            }
        });

        viewModel.getMensagemErro().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void abrirCamera() {
        try {
            File fotoFile = criarArquivoFoto();
            fotoUri = FileProvider.getUriForFile(
                    requireContext(),
                    requireContext().getPackageName() + ".provider",
                    fotoFile
            );
            cameraLauncher.launch(fotoUri);
        } catch (IOException e) {
            Snackbar.make(binding.getRoot(), "Erro ao acessar a câmera.", Snackbar.LENGTH_SHORT).show();
        }
    }

    private File criarArquivoFoto() throws IOException {
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String fileName = "SESSAO_" + timestamp;
        File dir = requireContext().getExternalFilesDir("fotos");
        return File.createTempFile(fileName, ".jpg", dir);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
