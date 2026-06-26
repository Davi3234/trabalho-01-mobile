package com.studyflow.ui.configuracoes;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;
import com.studyflow.databinding.FragmentConfiguracoesBinding;
import com.studyflow.data.network.RetrofitClient;
import com.studyflow.util.Constants;

public class ConfiguracoesFragment extends Fragment {

    private FragmentConfiguracoesBinding binding;
    private SharedPreferences prefs;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentConfiguracoesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        prefs = requireContext().getSharedPreferences(Constants.PREFS_NAME, requireContext().MODE_PRIVATE);
        carregarConfiguracoes();
        configurarBotoes();
    }

    private void carregarConfiguracoes() {
        boolean notificacoesHabilitadas = prefs.getBoolean(Constants.PREF_NOTIFICATIONS_ENABLED, true);
        int advance = prefs.getInt(Constants.PREF_NOTIFICATION_ADVANCE_MINUTES,
                Constants.DEFAULT_NOTIFICATION_ADVANCE_MINUTES);
        String url = prefs.getString(Constants.PREF_OLLAMA_BASE_URL, Constants.DEFAULT_OLLAMA_BASE_URL);

        binding.switchNotificacoes.setChecked(notificacoesHabilitadas);
        binding.etAdvanceMinutes.setText(String.valueOf(advance));
        binding.etOllamaUrl.setText(url);
        binding.layoutNotificacoes.setVisibility(notificacoesHabilitadas ? View.VISIBLE : View.GONE);

        binding.switchNotificacoes.setOnCheckedChangeListener((btn, isChecked) ->
                binding.layoutNotificacoes.setVisibility(isChecked ? View.VISIBLE : View.GONE));
    }

    private void configurarBotoes() {
        binding.btnSalvarConfiguracoes.setOnClickListener(v -> salvarConfiguracoes());
    }

    private void salvarConfiguracoes() {
        boolean notificacoesHabilitadas = binding.switchNotificacoes.isChecked();
        String advanceStr = binding.etAdvanceMinutes.getText() != null
                ? binding.etAdvanceMinutes.getText().toString().trim() : "";
        String url = binding.etOllamaUrl.getText() != null
                ? binding.etOllamaUrl.getText().toString().trim() : "";

        if (advanceStr.isEmpty()) {
            binding.tilAdvanceMinutes.setError("Informe a antecedência em minutos");
            return;
        }
        if (url.isEmpty()) {
            binding.tilOllamaUrl.setError("Informe a URL da API");
            return;
        }

        int advance = Integer.parseInt(advanceStr);
        if (!url.startsWith("http")) {
            binding.tilOllamaUrl.setError("URL deve iniciar com http://");
            return;
        }

        prefs.edit()
                .putBoolean(Constants.PREF_NOTIFICATIONS_ENABLED, notificacoesHabilitadas)
                .putInt(Constants.PREF_NOTIFICATION_ADVANCE_MINUTES, advance)
                .putString(Constants.PREF_OLLAMA_BASE_URL, url)
                .apply();

        RetrofitClient.invalidate();

        Snackbar.make(binding.getRoot(), "Configurações salvas!", Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
