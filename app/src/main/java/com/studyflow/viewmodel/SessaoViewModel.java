package com.studyflow.viewmodel;

import android.app.Application;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.studyflow.data.repository.SessaoRepository;
import com.studyflow.model.SessaoEstudo;
import com.studyflow.model.SessaoTopico;
import com.studyflow.model.SessaoTopicoComNome;

import java.util.List;
import java.util.concurrent.Executors;

public class SessaoViewModel extends AndroidViewModel {

    private final SessaoRepository repository;

    private final LiveData<List<SessaoEstudo>> sessoesPlanejadas;
    private final LiveData<SessaoEstudo> sessaoAtiva;
    private final MutableLiveData<String> mensagemErro = new MutableLiveData<>();
    private final MutableLiveData<String> mensagemAviso = new MutableLiveData<>();
    private final MutableLiveData<Boolean> sessaoIniciada = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> sessaoConcluida = new MutableLiveData<>(false);
    private final MutableLiveData<List<SessaoTopicoComNome>> topicosAtivos = new MutableLiveData<>();
    private final MutableLiveData<Long> tempoDecorrido = new MutableLiveData<>(0L);
    private final MutableLiveData<Long> tempoRestante = new MutableLiveData<>(0L);

    private CountDownTimer countDownTimer;
    private long sessaoAtualId = -1;
    private long planoAtualId = -1;
    private long tempoInicioMillis;
    private int tempoPrevisto;
    private boolean finalizando = false;

    public SessaoViewModel(@NonNull Application application) {
        super(application);
        repository = new SessaoRepository(application);
        sessoesPlanejadas = repository.findPlanejadas();
        sessaoAtiva = repository.findSessaoAtiva();
    }

    public LiveData<List<SessaoEstudo>> getSessoesPlanejadas() { return sessoesPlanejadas; }
    public LiveData<SessaoEstudo> getSessaoAtiva() { return sessaoAtiva; }
    public LiveData<String> getMensagemErro() { return mensagemErro; }
    public LiveData<String> getMensagemAviso() { return mensagemAviso; }
    public LiveData<Boolean> getSessaoIniciada() { return sessaoIniciada; }
    public LiveData<Boolean> getSessaoConcluida() { return sessaoConcluida; }
    public LiveData<List<SessaoTopicoComNome>> getTopicosAtivos() { return topicosAtivos; }
    public LiveData<Long> getTempoDecorrido() { return tempoDecorrido; }
    public LiveData<Long> getTempoRestante() { return tempoRestante; }
    public long getSessaoAtualId() { return sessaoAtualId; }

    public void iniciarSessao(long sessaoId) {
        sessaoAtualId = sessaoId;
        repository.iniciarSessao(sessaoId, new SessaoRepository.Callback() {
            @Override
            public void onSuccess() {
                carregarTopicos(sessaoId);
                Executors.newSingleThreadExecutor().execute(() -> {
                    SessaoEstudo s = repository.findById(sessaoId);
                    if (s != null) {
                        tempoPrevisto = s.getTempoPrevistoMinutos();
                        planoAtualId = s.getPlanoId();
                        tempoInicioMillis = System.currentTimeMillis();
                        new Handler(Looper.getMainLooper()).post(() -> iniciarTimer(tempoPrevisto));
                    }
                });
                sessaoIniciada.postValue(true);
            }

            @Override
            public void onError(String mensagem) {
                mensagemErro.postValue(mensagem);
            }
        });
    }

    private void carregarTopicos(long sessaoId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<SessaoTopicoComNome> topicos = repository.getTopicosDaSessao(sessaoId);
            topicosAtivos.postValue(topicos);
        });
    }

    private void iniciarTimer(int minutos) {
        long duracaoMillis = (long) minutos * 60 * 1000;
        if (countDownTimer != null) countDownTimer.cancel();
        countDownTimer = new CountDownTimer(duracaoMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tempoRestante.postValue(millisUntilFinished);
                tempoDecorrido.postValue(duracaoMillis - millisUntilFinished);
            }

            @Override
            public void onFinish() {
                tempoRestante.postValue(0L);
                tempoDecorrido.postValue(duracaoMillis);
            }
        }.start();
    }

    public void registrarDistracao() {
        if (sessaoAtualId > 0 && !finalizando) {
            repository.registrarDistracao(sessaoAtualId);
            mensagemAviso.postValue("Você saiu da sessão de foco. Deseja continuar?");
        }
    }

    public boolean isFinalizando() { return finalizando; }

    public void atualizarTopico(SessaoTopico sessaoTopico) {
        repository.atualizarTopico(sessaoTopico);
    }

    public void deletarTopico(SessaoTopicoComNome topico) {
        repository.deletarTopico(topico.getId(), new SessaoRepository.Callback() {
            @Override public void onSuccess() { carregarTopicos(sessaoAtualId); }
            @Override public void onError(String mensagem) { mensagemErro.postValue(mensagem); }
        });
    }

    public void adicionarTopico(String nome) {
        if (sessaoAtualId < 0 || planoAtualId < 0) return;
        repository.adicionarTopico(sessaoAtualId, planoAtualId, nome, new SessaoRepository.Callback() {
            @Override public void onSuccess() { carregarTopicos(sessaoAtualId); }
            @Override public void onError(String mensagem) { mensagemErro.postValue(mensagem); }
        });
    }

    public void finalizarSessao(String observacoes) {
        if (sessaoAtualId < 0) return;
        finalizando = true;
        if (countDownTimer != null) countDownTimer.cancel();

        int tempoEstudado = (int) ((System.currentTimeMillis() - tempoInicioMillis) / 60000);
        repository.finalizarSessao(sessaoAtualId, tempoEstudado, observacoes, new SessaoRepository.Callback() {
            @Override
            public void onSuccess() {
                sessaoConcluida.postValue(true);
            }

            @Override
            public void onError(String mensagem) {
                mensagemErro.postValue(mensagem);
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}
