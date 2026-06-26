package com.studyflow.ui.sessoes;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.studyflow.R;
import com.studyflow.adapter.SessaoAdapter;
import com.studyflow.databinding.FragmentSessoesBinding;
import com.studyflow.util.Constants;
import com.studyflow.viewmodel.SessaoViewModel;

public class SessoesFragment extends Fragment {

    private FragmentSessoesBinding binding;
    private SessaoViewModel viewModel;
    private SessaoAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSessoesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SessaoViewModel.class);
        configurarRecyclerView();
        observarDados();
    }

    private void configurarRecyclerView() {
        adapter = new SessaoAdapter();
        binding.rvSessoes.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSessoes.setAdapter(adapter);

        adapter.setOnItemClickListener(sessao -> {
            Bundle args = new Bundle();
            args.putLong(Constants.ARG_SESSAO_ID, sessao.getId());
            Navigation.findNavController(requireView())
                    .navigate(R.id.action_sessoes_to_sessaoAtiva, args);
        });
    }

    private void observarDados() {
        viewModel.getSessoesPlanejadas().observe(getViewLifecycleOwner(), sessoes -> {
            adapter.submitList(sessoes);
            binding.tvSemSessoes.setVisibility(
                    sessoes.isEmpty() && binding.cardSessaoAtiva.getVisibility() != View.VISIBLE
                    ? View.VISIBLE : View.GONE);
        });

        viewModel.getSessaoAtiva().observe(getViewLifecycleOwner(), ativa -> {
            if (ativa != null) {
                binding.cardSessaoAtiva.setVisibility(View.VISIBLE);
                binding.tvSemSessoes.setVisibility(View.GONE);
                binding.tvSessaoAtivaInfo.setText("Iniciada em " + com.studyflow.util.DateUtils.formatTime(ativa.getDataInicioReal()));
                binding.btnRetomarSessao.setOnClickListener(v -> {
                    Bundle args = new Bundle();
                    args.putLong(com.studyflow.util.Constants.ARG_SESSAO_ID, ativa.getId());
                    Navigation.findNavController(requireView())
                            .navigate(R.id.action_sessoes_to_sessaoAtiva, args);
                });
            } else {
                binding.cardSessaoAtiva.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
