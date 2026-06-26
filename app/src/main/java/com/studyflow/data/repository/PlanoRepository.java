package com.studyflow.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.studyflow.data.database.StudyFlowDatabase;
import com.studyflow.data.network.OllamaApiService;
import com.studyflow.data.network.RetrofitClient;
import com.studyflow.model.OllamaRequest;
import com.studyflow.model.OllamaResponse;
import com.studyflow.model.PlanoEstudo;
import com.studyflow.model.SessaoEstudo;
import com.studyflow.model.SessaoTopico;
import com.studyflow.model.TopicoEstudo;
import com.studyflow.util.Constants;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.LinkedHashMap;
import java.util.Map;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PlanoRepository {

    private final StudyFlowDatabase db;
    private final Context context;
    private final ExecutorService executor;

    public interface PlanoCallback {
        void onSuccess(long planoId);
        void onError(String mensagem);
    }

    public interface IaCallback {
        void onSuccess();
        void onError(String mensagem);
    }

    public PlanoRepository(Context context) {
        this.context = context.getApplicationContext();
        this.db = StudyFlowDatabase.getInstance(this.context);
        this.executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<PlanoEstudo>> findAll() {
        return db.planoEstudoDao().findAll();
    }

    public void findById(long id, PlanoCallback callback) {
        executor.execute(() -> {
            PlanoEstudo plano = db.planoEstudoDao().findById(id);
            if (plano != null) callback.onSuccess(plano.getId());
            else callback.onError("Plano não encontrado.");
        });
    }

    public void salvar(PlanoEstudo plano, PlanoCallback callback) {
        executor.execute(() -> {
            plano.setDataCriacao(System.currentTimeMillis());
            long id = db.planoEstudoDao().insert(plano);
            callback.onSuccess(id);
        });
    }

    public void deletar(PlanoEstudo plano, IaCallback callback) {
        executor.execute(() -> {
            db.planoEstudoDao().delete(plano);
            callback.onSuccess();
        });
    }

    public void gerarCronograma(long planoId, IaCallback callback) {
        executor.execute(() -> {
            PlanoEstudo plano = db.planoEstudoDao().findById(planoId);
            if (plano == null) {
                callback.onError("Plano não encontrado.");
                return;
            }

            String prompt = buildPromptCronograma(plano);
            OllamaRequest request = new OllamaRequest(Constants.OLLAMA_MODEL, prompt);

            OllamaApiService service = RetrofitClient.getInstance(context).getApiService();
            service.generate(request).enqueue(new Callback<OllamaResponse>() {
                @Override
                public void onResponse(Call<OllamaResponse> call, Response<OllamaResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String iaResponse = response.body().getResponse();
                        executor.execute(() -> {
                            try {
                                processarRespostaCronograma(planoId, iaResponse);
                            } catch (Exception e) {
                                criarSessoesFallback(planoId);
                            }
                            callback.onSuccess();
                        });
                    } else {
                        callback.onError("IA indisponível no momento. O plano foi salvo sem cronograma.");
                    }
                }

                @Override
                public void onFailure(Call<OllamaResponse> call, Throwable t) {
                    callback.onError("Não foi possível conectar à IA. Verifique a URL nas configurações.");
                }
            });
        });
    }

    private String buildPromptCronograma(PlanoEstudo plano) {
        int semanas = Math.max(1, plano.getDiasDisponiveis() / 7);
        int spw = Math.max(1, plano.getSessoesPorSemana());
        int totalSessoes = Math.min(8, semanas * spw);
        String[] dias = {"Segunda-feira", "Quarta-feira", "Sexta-feira", "Terça-feira", "Quinta-feira", "Sábado"};
        StringBuilder exemplos = new StringBuilder();
        for (int i = 0; i < totalSessoes; i++) {
            int semana = (i / spw) + 1;
            String dia = dias[i % Math.min(spw, dias.length)];
            if (i > 0) exemplos.append(",");
            exemplos.append("{\"semana\":").append(semana)
                    .append(",\"dia\":\"").append(dia)
                    .append("\",\"nome\":\"Tópico ").append(i + 1).append("\"}");
        }
        return "JSON de " + totalSessoes + " tópicos de estudo sobre " + plano.getMateria() + " (" + plano.getObjetivo() + ").\n" +
               "Responda APENAS com o JSON abaixo preenchido, SEM explicações, SEM reticências:\n" +
               "{\"topicos\":[" + exemplos + "]}";
    }

    private void processarRespostaCronograma(long planoId, String iaResponse) throws Exception {
        String jsonStr = extrairJson(iaResponse);
        JSONObject json = new JSONObject(jsonStr);
        JSONArray topicosArray = json.getJSONArray("topicos");

        List<TopicoEstudo> topicos = new ArrayList<>();
        for (int i = 0; i < topicosArray.length(); i++) {
            JSONObject obj = topicosArray.getJSONObject(i);
            TopicoEstudo topico = new TopicoEstudo();
            topico.setPlanoId(planoId);
            topico.setSemana(obj.optInt("semana", (i / 3) + 1));
            topico.setDia(obj.optString("dia", "Segunda-feira"));
            topico.setNome(obj.optString("nome", "Sessão " + (i + 1)));
            topico.setConcluido(false);
            topicos.add(topico);
        }

        criarSessoesDoPlano(planoId, topicos);
    }

    private String extrairJson(String texto) {
        int inicio = texto.indexOf('{');
        int fim = texto.lastIndexOf('}');
        if (inicio >= 0 && fim > inicio) {
            return texto.substring(inicio, fim + 1);
        }
        return texto.trim();
    }

    private void criarSessoesFallback(long planoId) {
        PlanoEstudo plano = db.planoEstudoDao().findById(planoId);
        if (plano == null) return;
        int semanas = Math.max(1, plano.getDiasDisponiveis() / 7);
        int sessoesPorSemana = Math.max(1, plano.getSessoesPorSemana());
        String[] dias = {"Segunda-feira", "Quarta-feira", "Sexta-feira", "Terça-feira", "Quinta-feira", "Sábado", "Domingo"};
        List<TopicoEstudo> topicos = new ArrayList<>();
        for (int s = 1; s <= semanas; s++) {
            for (int d = 0; d < sessoesPorSemana; d++) {
                TopicoEstudo t = new TopicoEstudo();
                t.setPlanoId(planoId);
                t.setSemana(s);
                t.setDia(dias[d % dias.length]);
                t.setNome("Semana " + s + " — Sessão " + (d + 1));
                t.setConcluido(false);
                topicos.add(t);
            }
        }
        criarSessoesDoPlano(planoId, topicos);
    }

    private void criarSessoesDoPlano(long planoId, List<TopicoEstudo> topicos) {
        PlanoEstudo plano = db.planoEstudoDao().findById(planoId);
        if (plano == null || topicos.isEmpty()) return;

        Map<String, List<TopicoEstudo>> porDia = new LinkedHashMap<>();
        for (TopicoEstudo t : topicos) {
            String chave = "S" + t.getSemana() + "_" + t.getDia();
            if (!porDia.containsKey(chave)) porDia.put(chave, new ArrayList<>());
            porDia.get(chave).add(t);
        }

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 8);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);

        int diaOffset = 0;
        int intervalo = plano.getSessoesPorSemana() > 0 ? (7 / plano.getSessoesPorSemana()) : 2;

        for (Map.Entry<String, List<TopicoEstudo>> entry : porDia.entrySet()) {
            Calendar sessaoCal = (Calendar) cal.clone();
            sessaoCal.add(Calendar.DAY_OF_YEAR, diaOffset);

            SessaoEstudo sessao = new SessaoEstudo();
            sessao.setPlanoId(planoId);
            sessao.setDataInicio(sessaoCal.getTimeInMillis());
            sessao.setTempoPrevistoMinutos(Constants.DEFAULT_SESSION_DURATION_MINUTES);
            sessao.setStatus(SessaoEstudo.STATUS_PLANEJADA);
            long sessaoId = db.sessaoEstudoDao().insert(sessao);

            List<SessaoTopico> sessaoTopicos = new ArrayList<>();
            for (TopicoEstudo t : entry.getValue()) {
                long topicoId = db.topicoEstudoDao().insert(t);
                SessaoTopico st = new SessaoTopico();
                st.setSessaoId(sessaoId);
                st.setTopicoId(topicoId);
                st.setConcluido(false);
                sessaoTopicos.add(st);
            }
            db.sessaoTopicoDao().insertAll(sessaoTopicos);

            diaOffset += intervalo;
        }
    }
}
