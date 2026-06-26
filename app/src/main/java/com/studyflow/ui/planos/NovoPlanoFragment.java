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

import com.google.android.material.snackbar.Snackbar;
import com.studyflow.databinding.FragmentNovoPlanoBinding;
import com.studyflow.model.PlanoEstudo;
import com.studyflow.viewmodel.PlanoViewModel;

public class NovoPlanoFragment extends Fragment {

    private FragmentNovoPlanoBinding binding;
    private PlanoViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentNovoPlanoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(PlanoViewModel.class);
        observarDados();
        configurarBotoes();
    }

    private void observarDados() {
        viewModel.getCarregando().observe(getViewLifecycleOwner(), carregando -> {
            binding.progressBar.setVisibility(carregando ? View.VISIBLE : View.GONE);
            binding.btnSalvar.setEnabled(!carregando);
            binding.tvStatusIa.setVisibility(carregando ? View.VISIBLE : View.GONE);
        });

        viewModel.getMensagemErro().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_LONG).show();
            }
        });

        viewModel.getMensagemSucesso().observe(getViewLifecycleOwner(), msg -> {
            if (msg != null && !msg.isEmpty()) {
                Navigation.findNavController(requireView()).navigateUp();
            }
        });
    }

    private void configurarBotoes() {
        binding.btnSalvar.setOnClickListener(v -> {
            if (validarFormulario()) {
                PlanoEstudo plano = coletarDados();
                viewModel.salvarPlano(plano);
            }
        });

        binding.btnCancelar.setOnClickListener(v ->
                Navigation.findNavController(requireView()).navigateUp());
    }

    private boolean validarFormulario() {
        boolean valido = true;

        String nome = getText(binding.etNome);
        if (nome.isEmpty()) {
            binding.tilNome.setError("Informe o nome do plano");
            valido = false;
        } else {
            binding.tilNome.setError(null);
        }

        String materia = getText(binding.etMateria);
        if (materia.isEmpty()) {
            binding.tilMateria.setError("Informe a matéria");
            valido = false;
        } else {
            binding.tilMateria.setError(null);
        }

        String objetivo = getText(binding.etObjetivo);
        if (objetivo.isEmpty()) {
            binding.tilObjetivo.setError("Informe o objetivo");
            valido = false;
        } else {
            binding.tilObjetivo.setError(null);
        }

        String dias = getText(binding.etDias);
        if (dias.isEmpty() || Integer.parseInt(dias) < 1) {
            binding.tilDias.setError("Mínimo de 1 dia");
            valido = false;
        } else {
            binding.tilDias.setError(null);
        }

        String sessoes = getText(binding.etSessoes);
        if (sessoes.isEmpty() || Integer.parseInt(sessoes) < 1) {
            binding.tilSessoes.setError("Mínimo de 1 sessão por semana");
            valido = false;
        } else {
            binding.tilSessoes.setError(null);
        }

        return valido;
    }

    private PlanoEstudo coletarDados() {
        PlanoEstudo plano = new PlanoEstudo();
        plano.setNome(getText(binding.etNome));
        plano.setMateria(getText(binding.etMateria));
        plano.setObjetivo(getText(binding.etObjetivo));
        plano.setDiasDisponiveis(Integer.parseInt(getText(binding.etDias)));
        plano.setSessoesPorSemana(Integer.parseInt(getText(binding.etSessoes)));
        return plano;
    }

    private String getText(android.widget.EditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
