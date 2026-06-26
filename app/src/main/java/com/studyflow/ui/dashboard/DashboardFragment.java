package com.studyflow.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.studyflow.R;
import com.studyflow.databinding.FragmentDashboardBinding;
import com.studyflow.model.SessaoEstudo;
import com.studyflow.util.Constants;
import com.studyflow.util.DateUtils;
import com.studyflow.util.TimeUtils;
import com.studyflow.viewmodel.DashboardViewModel;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private DashboardViewModel viewModel;
    private SessaoEstudo proximaSessao;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        observarDados();
        configurarBotoes();
    }

    private void observarDados() {
        viewModel.getProximaSessao().observe(getViewLifecycleOwner(), sessao -> {
            proximaSessao = sessao;
            if (sessao != null) {
                binding.cardProximaSessao.setVisibility(View.VISIBLE);
                binding.tvSemSessao.setVisibility(View.GONE);
                binding.tvProximaData.setText(DateUtils.formatDate(sessao.getDataInicio()));
                binding.tvProximaHorario.setText(DateUtils.formatTime(sessao.getDataInicio()));
                binding.tvProximaTempo.setText(TimeUtils.formatMinutes(sessao.getTempoPrevistoMinutos()));
                binding.btnIniciarSessao.setEnabled(true);
            } else {
                binding.cardProximaSessao.setVisibility(View.GONE);
                binding.tvSemSessao.setVisibility(View.VISIBLE);
                binding.btnIniciarSessao.setEnabled(false);
            }
        });

        viewModel.getTotalSessoesConcluidas().observe(getViewLifecycleOwner(), total -> {
            binding.tvStatSessoes.setText(String.valueOf(total != null ? total : 0));
        });

        viewModel.getTempoTotalEstudado().observe(getViewLifecycleOwner(), tempo -> {
            binding.tvStatTempo.setText(TimeUtils.formatMinutes(tempo != null ? tempo : 0));
        });

        viewModel.getTotalDistracoes().observe(getViewLifecycleOwner(), dist -> {
            binding.tvStatDistracoes.setText(String.valueOf(dist != null ? dist : 0));
        });

        viewModel.getSequenciaDias().observe(getViewLifecycleOwner(), streak -> {
            binding.tvStatStreak.setText(streak + " dias");
        });
    }

    private void configurarBotoes() {
        binding.btnIniciarSessao.setOnClickListener(v -> {
            if (proximaSessao != null) {
                Bundle args = new Bundle();
                args.putLong(Constants.ARG_SESSAO_ID, proximaSessao.getId());
                Navigation.findNavController(v)
                        .navigate(R.id.action_dashboard_to_sessaoAtiva, args);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
