package com.studyflow.ui.historico;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.studyflow.R;
import com.studyflow.adapter.HistoricoAdapter;
import com.studyflow.databinding.FragmentHistoricoBinding;
import com.studyflow.util.Constants;
import com.studyflow.viewmodel.HistoricoViewModel;

public class HistoricoFragment extends Fragment {

    private FragmentHistoricoBinding binding;
    private HistoricoViewModel viewModel;
    private HistoricoAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHistoricoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HistoricoViewModel.class);
        configurarRecyclerView();
        configurarFiltros();
        observarHistorico();
    }

    private void configurarRecyclerView() {
        adapter = new HistoricoAdapter();
        binding.rvHistorico.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHistorico.setAdapter(adapter);

        adapter.setOnItemClickListener(sessao -> {
            Bundle args = new Bundle();
            args.putLong(Constants.ARG_SESSAO_ID, sessao.getId());
            Navigation.findNavController(requireView())
                    .navigate(R.id.action_historico_to_detalheSessao, args);
        });
    }

    private void configurarFiltros() {
        binding.chipTodos.setOnClickListener(v -> {
            binding.etFiltroMateria.setText("");
            viewModel.filtrarTodos();
        });

        binding.etFiltroMateria.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String materia = v.getText().toString().trim();
                if (!materia.isEmpty()) {
                    viewModel.filtrarPorMateria(materia);
                } else {
                    viewModel.filtrarTodos();
                }
                return true;
            }
            return false;
        });
    }

    private void observarHistorico() {
        viewModel.getHistorico().observe(getViewLifecycleOwner(), sessoes -> {
            adapter.submitList(sessoes);
            binding.tvSemHistorico.setVisibility(sessoes.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
