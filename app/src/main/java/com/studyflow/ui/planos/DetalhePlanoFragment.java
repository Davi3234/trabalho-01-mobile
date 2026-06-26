package com.studyflow.ui.planos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.studyflow.R;
import com.studyflow.adapter.TopicoAdapter;
import com.studyflow.data.database.StudyFlowDatabase;
import com.studyflow.databinding.FragmentDetalhePlanoBinding;
import com.studyflow.model.PlanoEstudo;
import com.studyflow.model.SessaoEstudo;
import com.studyflow.model.TopicoEstudo;
import com.studyflow.util.Constants;
import com.studyflow.util.DateUtils;

import java.util.List;
import java.util.concurrent.Executors;

public class DetalhePlanoFragment extends Fragment {

    private FragmentDetalhePlanoBinding binding;
    private TopicoAdapter adapter;
    private long planoId;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDetalhePlanoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            planoId = getArguments().getLong(Constants.ARG_PLANO_ID, -1);
        }

        configurarRecyclerView();
        carregarDados();
    }

    private void configurarRecyclerView() {
        adapter = new TopicoAdapter();
        binding.rvTopicos.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvTopicos.setAdapter(adapter);
    }

    private void carregarDados() {
        if (planoId < 0) return;
        Executors.newSingleThreadExecutor().execute(() -> {
            StudyFlowDatabase db = StudyFlowDatabase.getInstance(requireContext());
            PlanoEstudo plano = db.planoEstudoDao().findById(planoId);
            List<TopicoEstudo> topicos = db.topicoEstudoDao().findByPlano(planoId);
            List<SessaoEstudo> sessoes = db.sessaoEstudoDao().findByPlano(planoId);

            requireActivity().runOnUiThread(() -> {
                if (binding == null) return;
                if (plano != null) {
                    binding.tvDetalhePlanoNome.setText(plano.getNome());
                    binding.tvDetalhePlanoMateria.setText(plano.getMateria());
                    binding.tvDetalhePlanoObjetivo.setText(plano.getObjetivo());
                    binding.tvDetalhePlanoDias.setText(plano.getDiasDisponiveis() + " dias");
                    binding.tvDetalhePlanoSessoes.setText(plano.getSessoesPorSemana() + " sessões/semana");
                }
                adapter.setTopicos(topicos);
                binding.tvSemTopicos.setVisibility(topicos.isEmpty() ? View.VISIBLE : View.GONE);
                exibirSessoes(sessoes);
            });
        });
    }

    private void exibirSessoes(List<SessaoEstudo> sessoes) {
        binding.llSessoesPlano.removeAllViews();
        if (sessoes.isEmpty()) {
            binding.tvSemSessoes.setVisibility(View.VISIBLE);
            return;
        }
        binding.tvSemSessoes.setVisibility(View.GONE);
        int dp8 = (int) (8 * getResources().getDisplayMetrics().density);
        int dp12 = (int) (12 * getResources().getDisplayMetrics().density);

        for (SessaoEstudo sessao : sessoes) {
            MaterialCardView card = new MaterialCardView(requireContext());
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, dp8);
            card.setLayoutParams(cardParams);
            card.setRadius(dp12);

            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp12, dp8, dp8, dp8);

            android.widget.TextView tvData = new android.widget.TextView(requireContext());
            tvData.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tvData.setText(DateUtils.formatDateTime(sessao.getDataInicio()));

            com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(requireContext());
            chip.setClickable(false);
            chip.setCheckable(false);
            android.content.res.ColorStateList white =
                    android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE);
            if (SessaoEstudo.STATUS_CONCLUIDA.equals(sessao.getStatus())) {
                chip.setText("Concluída");
                chip.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#388E3C")));
                chip.setTextColor(white);
            } else if (SessaoEstudo.STATUS_ATIVA.equals(sessao.getStatus())) {
                chip.setText("Em andamento");
                chip.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#1565C0")));
                chip.setTextColor(white);
            } else {
                chip.setText("Planejada");
            }

            row.addView(tvData);
            row.addView(chip);

            if (SessaoEstudo.STATUS_PLANEJADA.equals(sessao.getStatus())) {
                MaterialButton btn = new MaterialButton(
                        new android.view.ContextThemeWrapper(requireContext(),
                                com.google.android.material.R.style.Widget_MaterialComponents_Button_TextButton),
                        null, 0);
                btn.setText("Iniciar");
                btn.setOnClickListener(v -> {
                    Bundle args = new Bundle();
                    args.putLong(Constants.ARG_SESSAO_ID, sessao.getId());
                    Navigation.findNavController(requireView())
                            .navigate(R.id.action_detalhePlano_to_sessaoAtiva, args);
                });
                row.addView(btn);
            }

            card.addView(row);
            binding.llSessoesPlano.addView(card);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
