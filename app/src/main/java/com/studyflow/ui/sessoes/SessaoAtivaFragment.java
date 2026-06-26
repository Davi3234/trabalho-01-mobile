package com.studyflow.ui.sessoes;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.studyflow.R;
import com.studyflow.adapter.SessaoTopicoAdapter;
import com.studyflow.data.database.StudyFlowDatabase;
import com.studyflow.databinding.FragmentSessaoAtivaBinding;
import com.studyflow.model.PlanoEstudo;
import com.studyflow.model.SessaoEstudo;
import com.studyflow.model.SessaoTopico;
import com.studyflow.util.Constants;
import com.studyflow.util.TimeUtils;
import com.studyflow.viewmodel.SessaoViewModel;

import java.util.concurrent.Executors;

public class SessaoAtivaFragment extends Fragment {

    private FragmentSessaoAtivaBinding binding;
    private SessaoViewModel viewModel;
    private SessaoTopicoAdapter topicoAdapter;
    private long sessaoId = -1;
    private boolean pausado = false;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSessaoAtivaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(SessaoViewModel.class);

        if (getArguments() != null) {
            sessaoId = getArguments().getLong(Constants.ARG_SESSAO_ID, -1);
        }

        configurarRecyclerView();
        configurarBotoes();
        observarDados();
        carregarInfoSessao();

        if (sessaoId >= 0) {
            viewModel.iniciarSessao(sessaoId);
        }
    }

    private void configurarRecyclerView() {
        topicoAdapter = new SessaoTopicoAdapter();
        binding.rvTopicosAtivos.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTopicosAtivos.setAdapter(topicoAdapter);

        topicoAdapter.setOnTopicoCheckedListener((topico, concluido) -> {
            SessaoTopico st = new SessaoTopico();
            st.setId(topico.getId());
            st.setSessaoId(topico.getSessaoId());
            st.setTopicoId(topico.getTopicoId());
            st.setConcluido(concluido);
            viewModel.atualizarTopico(st);
        });

        topicoAdapter.setOnTopicoDeleteListener(topico -> viewModel.deletarTopico(topico));
    }

    private void carregarInfoSessao() {
        if (sessaoId < 0) return;
        Executors.newSingleThreadExecutor().execute(() -> {
            StudyFlowDatabase db = StudyFlowDatabase.getInstance(requireContext());
            SessaoEstudo sessao = db.sessaoEstudoDao().findById(sessaoId);
            if (sessao == null) return;
            PlanoEstudo plano = db.planoEstudoDao().findById(sessao.getPlanoId());

            requireActivity().runOnUiThread(() -> {
                if (binding == null) return;
                if (plano != null) binding.tvSessaoMateria.setText(plano.getMateria());
                binding.tvSessaoTempoPrevisto.setText(
                        TimeUtils.formatMinutes(sessao.getTempoPrevistoMinutos()));
            });
        });
    }

    private void configurarBotoes() {
        binding.btnFinalizarSessao.setOnClickListener(v -> confirmarFinalizacao());
        binding.btnAdicionarTopico.setOnClickListener(v -> mostrarDialogAdicionarTopico());

        binding.btnModoFoco.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Modo Foco")
                        .setMessage("Deseja ativar o Modo Foco ou Não Perturbe?")
                        .setPositiveButton("Não Perturbe", (d, w) -> abrirNaoPerturbe())
                        .setNeutralButton("Modo Foco", (d, w) -> abrirModoFoco())
                        .setNegativeButton("Cancelar", null)
                        .show());
    }

    private void confirmarFinalizacao() {
        String obs = binding.etObservacoes.getText() != null
                ? binding.etObservacoes.getText().toString().trim() : "";
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Finalizar sessão")
                .setMessage("Deseja finalizar a sessão de estudo agora?")
                .setPositiveButton("Finalizar", (d, w) -> viewModel.finalizarSessao(obs))
                .setNegativeButton("Continuar", null)
                .show();
    }

    private void observarDados() {
        viewModel.getMensagemErro().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getMensagemAviso().observe(getViewLifecycleOwner(), aviso -> {
            if (aviso != null && !aviso.isEmpty()) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Distração registrada")
                        .setMessage(aviso)
                        .setPositiveButton("Continuar", null)
                        .show();
            }
        });

        viewModel.getTopicosAtivos().observe(getViewLifecycleOwner(), topicos -> {
            if (topicos != null) topicoAdapter.setTopicos(topicos);
        });

        viewModel.getTempoDecorrido().observe(getViewLifecycleOwner(), millis -> {
            if (millis != null) binding.tvTempoDecorrido.setText(TimeUtils.formatMillisToTimer(millis));
        });

        viewModel.getTempoRestante().observe(getViewLifecycleOwner(), millis -> {
            if (millis != null) binding.tvTempoRestante.setText(TimeUtils.formatMillisToTimer(millis));
        });

        viewModel.getSessaoConcluida().observe(getViewLifecycleOwner(), concluida -> {
            if (Boolean.TRUE.equals(concluida)) {
                navegarParaFinalizacao();
            }
        });
    }

    private void navegarParaFinalizacao() {
        Bundle args = new Bundle();
        args.putLong(Constants.ARG_SESSAO_ID, sessaoId);
        Navigation.findNavController(requireView())
                .navigate(R.id.action_sessaoAtiva_to_detalheSessao, args);
    }

    private void mostrarDialogAdicionarTopico() {
        TextInputLayout til = new TextInputLayout(requireContext());
        til.setHint("Nome do tópico");
        til.setPadding(48, 16, 48, 0);
        TextInputEditText et = new TextInputEditText(requireContext());
        til.addView(et);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Adicionar Tópico")
                .setView(til)
                .setPositiveButton("Adicionar", (d, w) -> {
                    String nome = et.getText() != null ? et.getText().toString().trim() : "";
                    if (!nome.isEmpty()) viewModel.adicionarTopico(nome);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void abrirNaoPerturbe() {
        try {
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS));
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "Não foi possível abrir as configurações.", Snackbar.LENGTH_SHORT).show();
        }
    }

    private void abrirModoFoco() {
        try {
            Intent intent = new Intent();
            intent.setAction("android.settings.ZEN_MODE_SETTINGS");
            startActivity(intent);
        } catch (Exception e) {
            Snackbar.make(binding.getRoot(), "Modo foco não disponível neste dispositivo.", Snackbar.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (!pausado) {
            pausado = true;
            viewModel.registrarDistracao();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        pausado = false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
