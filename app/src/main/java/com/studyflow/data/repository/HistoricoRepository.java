package com.studyflow.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.studyflow.data.database.StudyFlowDatabase;
import com.studyflow.data.network.OllamaApiService;
import com.studyflow.data.network.RetrofitClient;
import com.studyflow.model.OllamaRequest;
import com.studyflow.model.OllamaResponse;
import com.studyflow.model.RegistroSessao;
import com.studyflow.model.SessaoComPlano;
import com.studyflow.model.SessaoTopicoComNome;
import com.studyflow.util.Constants;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoricoRepository {

    private final StudyFlowDatabase db;
    private final Context context;
    private final ExecutorService executor;

    public interface ResumoCallback {
        void onSuccess(String resumo);
        void onError(String mensagem);
    }

    public HistoricoRepository(Context context) {
        this.context = context.getApplicationContext();
        this.db = StudyFlowDatabase.getInstance(this.context);
        this.executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<SessaoComPlano>> findConcluidas() {
        return db.sessaoEstudoDao().findConcluidasComPlano();
    }

    public LiveData<List<SessaoComPlano>> findByPlano(long planoId) {
        return db.sessaoEstudoDao().findByPlanoComPlano(planoId);
    }

    public LiveData<List<SessaoComPlano>> findByMateria(String materia) {
        return db.sessaoEstudoDao().findByMateriaComPlano(materia);
    }

    public LiveData<List<SessaoComPlano>> findByPeriodo(long inicio, long fim) {
        return db.sessaoEstudoDao().findByPeriodo(inicio, fim);
    }

    public SessaoComPlano getSessao(long sessaoId) {
        return db.sessaoEstudoDao().findByIdComPlano(sessaoId);
    }

    public RegistroSessao getRegistro(long sessaoId) {
        return db.registroSessaoDao().findBySessao(sessaoId);
    }

    public List<SessaoTopicoComNome> getTopicos(long sessaoId) {
        return db.sessaoTopicoDao().findBySessao(sessaoId);
    }

    public void salvarFoto(long sessaoId, String fotoUri) {
        executor.execute(() -> {
            RegistroSessao registro = db.registroSessaoDao().findBySessao(sessaoId);
            if (registro != null) {
                registro.setFotoUri(fotoUri);
                db.registroSessaoDao().update(registro);
            } else {
                RegistroSessao novo = new RegistroSessao();
                novo.setSessaoId(sessaoId);
                novo.setFotoUri(fotoUri);
                db.registroSessaoDao().insert(novo);
            }
        });
    }

    public void gerarResumoIA(long sessaoId, ResumoCallback callback) {
        executor.execute(() -> {
            List<SessaoTopicoComNome> topicos = db.sessaoTopicoDao().findBySessao(sessaoId);
            if (topicos.isEmpty()) {
                callback.onError("Nenhum tópico encontrado para esta sessão.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (SessaoTopicoComNome t : topicos) {
                if (t.isConcluido()) sb.append(t.getNomeTopico()).append(", ");
            }
            if (sb.length() == 0) {
                callback.onError("Nenhum tópico concluído nesta sessão.");
                return;
            }

            String topicosTexto = sb.toString().replaceAll(", $", "");
            String prompt = "Crie um breve resumo (2 a 3 frases) sobre o que foi estudado nesta sessão.\n" +
                            "Tópicos estudados: " + topicosTexto + "\n" +
                            "Escreva o resumo em português, de forma didática e motivadora.";

            OllamaRequest request = new OllamaRequest(Constants.OLLAMA_MODEL, prompt);
            OllamaApiService service = RetrofitClient.getInstance(context).getApiService();

            service.generate(request).enqueue(new Callback<OllamaResponse>() {
                @Override
                public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String resumo = response.body().getResponse();
                        executor.execute(() -> {
                            RegistroSessao registro = db.registroSessaoDao().findBySessao(sessaoId);
                            if (registro != null) {
                                registro.setResumoIA(resumo);
                                db.registroSessaoDao().update(registro);
                            }
                            callback.onSuccess(resumo);
                        });
                    } else {
                        callback.onError("IA indisponível no momento.");
                    }
                }

                @Override
                public void onFailure(Call<OllamaResponse> call, Throwable t) {
                    callback.onError("Não foi possível conectar à IA.");
                }
            });
        });
    }

    public LiveData<Integer> countSessoesConcluidas() {
        return db.sessaoEstudoDao().countConcluidas();
    }

    public LiveData<Integer> sumTempoEstudado() {
        return db.sessaoEstudoDao().sumTempoEstudado();
    }

    public LiveData<Integer> sumDistracoes() {
        return db.sessaoEstudoDao().sumDistracoes();
    }

    public List<Long> getDatasFimConcluidas() {
        return db.sessaoEstudoDao().findDatasFimConcluidas();
    }
}
