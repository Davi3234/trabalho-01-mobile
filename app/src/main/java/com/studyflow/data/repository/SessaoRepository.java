package com.studyflow.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.studyflow.data.database.StudyFlowDatabase;
import com.studyflow.model.RegistroSessao;
import com.studyflow.model.SessaoEstudo;
import com.studyflow.model.SessaoTopico;
import com.studyflow.model.SessaoTopicoComNome;
import com.studyflow.model.TopicoEstudo;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SessaoRepository {

    private final StudyFlowDatabase db;
    private final ExecutorService executor;

    public interface Callback {
        void onSuccess();
        void onError(String mensagem);
    }

    public SessaoRepository(Context context) {
        this.db = StudyFlowDatabase.getInstance(context.getApplicationContext());
        this.executor = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<SessaoEstudo>> findPlanejadas() {
        return db.sessaoEstudoDao().findByStatus(SessaoEstudo.STATUS_PLANEJADA);
    }

    public LiveData<SessaoEstudo> findSessaoAtiva() {
        return db.sessaoEstudoDao().findAtivaLive();
    }

    public LiveData<SessaoEstudo> findProxima() {
        return db.sessaoEstudoDao().findProxima();
    }

    public void iniciarSessao(long sessaoId, Callback callback) {
        executor.execute(() -> {
            SessaoEstudo ativa = db.sessaoEstudoDao().findAtiva();
            if (ativa != null) {
                callback.onError("Já existe uma sessão ativa. Finalize-a antes de iniciar outra.");
                return;
            }
            SessaoEstudo sessao = db.sessaoEstudoDao().findById(sessaoId);
            if (sessao == null) {
                callback.onError("Sessão não encontrada.");
                return;
            }
            sessao.setStatus(SessaoEstudo.STATUS_ATIVA);
            sessao.setDataInicioReal(System.currentTimeMillis());
            db.sessaoEstudoDao().update(sessao);
            callback.onSuccess();
        });
    }

    public void registrarDistracao(long sessaoId) {
        executor.execute(() -> {
            SessaoEstudo sessao = db.sessaoEstudoDao().findById(sessaoId);
            if (sessao != null) {
                sessao.setNumeroDistracoes(sessao.getNumeroDistracoes() + 1);
                db.sessaoEstudoDao().update(sessao);
            }
        });
    }

    public void atualizarTopico(SessaoTopico sessaoTopico) {
        executor.execute(() -> db.sessaoTopicoDao().update(sessaoTopico));
    }

    public List<SessaoTopicoComNome> getTopicosDaSessao(long sessaoId) {
        return db.sessaoTopicoDao().findBySessao(sessaoId);
    }

    public void finalizarSessao(long sessaoId, int tempoEstudadoMinutos, String observacoes, Callback callback) {
        executor.execute(() -> {
            SessaoEstudo sessao = db.sessaoEstudoDao().findById(sessaoId);
            if (sessao == null) {
                callback.onError("Sessão não encontrada.");
                return;
            }
            sessao.setStatus(SessaoEstudo.STATUS_CONCLUIDA);
            sessao.setDataFim(System.currentTimeMillis());
            sessao.setTempoEstudado(tempoEstudadoMinutos);
            db.sessaoEstudoDao().update(sessao);

            RegistroSessao registro = db.registroSessaoDao().findBySessao(sessaoId);
            boolean isNew = registro == null;
            if (isNew) {
                registro = new RegistroSessao();
                registro.setSessaoId(sessaoId);
            }
            if (observacoes != null && !observacoes.isEmpty()) {
                registro.setObservacoes(observacoes);
            }
            if (isNew) {
                db.registroSessaoDao().insert(registro);
            } else {
                db.registroSessaoDao().update(registro);
            }
            callback.onSuccess();
        });
    }

    public SessaoEstudo findById(long id) {
        return db.sessaoEstudoDao().findById(id);
    }

    public void deletarTopico(long sessaoTopicoId, Callback callback) {
        executor.execute(() -> {
            db.sessaoTopicoDao().deleteById(sessaoTopicoId);
            callback.onSuccess();
        });
    }

    public void adicionarTopico(long sessaoId, long planoId, String nome, Callback callback) {
        executor.execute(() -> {
            TopicoEstudo topico = new TopicoEstudo();
            topico.setPlanoId(planoId);
            topico.setSemana(0);
            topico.setDia("Extra");
            topico.setNome(nome);
            topico.setConcluido(false);
            long topicoId = db.topicoEstudoDao().insert(topico);

            SessaoTopico st = new SessaoTopico();
            st.setSessaoId(sessaoId);
            st.setTopicoId(topicoId);
            st.setConcluido(false);
            db.sessaoTopicoDao().insert(st);
            callback.onSuccess();
        });
    }
}
