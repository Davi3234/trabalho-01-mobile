package com.studyflow.ui.planos;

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

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.studyflow.R;
import com.studyflow.adapter.PlanoAdapter;
import com.studyflow.databinding.FragmentPlanosBinding;
import com.studyflow.util.Constants;
import com.studyflow.viewmodel.PlanoViewModel;

public class PlanosFragment extends Fragment {

    private FragmentPlanosBinding binding;
    private PlanoViewModel viewModel;
    private PlanoAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPlanosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(PlanoViewModel.class);
        configurarRecyclerView();
        observarDados();
        configurarBotoes();
    }

    private void configurarRecyclerView() {
        adapter = new PlanoAdapter();
        binding.rvPlanos.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPlanos.setAdapter(adapter);

        adapter.setOnItemClickListener(new PlanoAdapter.OnItemClickListener() {
            @Override
            public void onClick(com.studyflow.model.PlanoEstudo plano) {
                Bundle args = new Bundle();
                args.putLong(Constants.ARG_PLANO_ID, plano.getId());
                Navigation.findNavController(requireView())
                        .navigate(R.id.action_planos_to_detalhePlano, args);
            }

            @Override
            public void onLongClick(com.studyflow.model.PlanoEstudo plano) {
                new MaterialAlertDialogBuilder(requireContext())
                        .setTitle("Remover plano")
                        .setMessage("Deseja remover o plano \"" + plano.getNome() + "\"?")
                        .setPositiveButton("Remover", (d, w) -> viewModel.deletarPlano(plano))
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });
    }

    private void observarDados() {
        viewModel.getPlanos().observe(getViewLifecycleOwner(), planos -> {
            adapter.submitList(planos);
            binding.tvSemPlanos.setVisibility(planos.isEmpty() ? View.VISIBLE : View.GONE);
        });

        viewModel.getMensagemErro().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getMensagemSucesso().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void configurarBotoes() {
        binding.fabNovoPlano.setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.action_planos_to_novoPlano));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
