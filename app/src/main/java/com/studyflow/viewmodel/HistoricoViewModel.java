package com.studyflow.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.studyflow.data.repository.HistoricoRepository;
import com.studyflow.model.RegistroSessao;
import com.studyflow.model.SessaoComPlano;
import com.studyflow.model.SessaoTopicoComNome;

import java.util.List;
import java.util.concurrent.Executors;

public class HistoricoViewModel extends AndroidViewModel {

    private final HistoricoRepository repository;

    private final MediatorLiveData<List<SessaoComPlano>> historicoAtual = new MediatorLiveData<>();
    private LiveData<List<SessaoComPlano>> fonteAtual;

    private final MutableLiveData<String> mensagemErro = new MutableLiveData<>();
    private final MutableLiveData<String> mensagemSucesso = new MutableLiveData<>();
    private final MutableLiveData<Boolean> carregandoResumo = new MutableLiveData<>(false);

    public HistoricoViewModel(@NonNull Application application) {
        super(application);
        repository = new HistoricoRepository(application);
        trocarFonte(repository.findConcluidas());
    }

    private void trocarFonte(LiveData<List<SessaoComPlano>> novaFonte) {
        if (fonteAtual != null) historicoAtual.removeSource(fonteAtual);
        fonteAtual = novaFonte;
        historicoAtual.addSource(fonteAtual, historicoAtual::setValue);
    }

    public LiveData<List<SessaoComPlano>> getHistorico() { return historicoAtual; }
    public LiveData<String> getMensagemErro() { return mensagemErro; }
    public LiveData<String> getMensagemSucesso() { return mensagemSucesso; }
    public LiveData<Boolean> getCarregandoResumo() { return carregandoResumo; }

    public void filtrarTodos() {
        trocarFonte(repository.findConcluidas());
    }

    public void filtrarPorPlano(long planoId) {
        trocarFonte(repository.findByPlano(planoId));
    }

    public void filtrarPorMateria(String materia) {
        trocarFonte(repository.findByMateria(materia));
    }

    public void filtrarPorPeriodo(long inicio, long fim) {
        trocarFonte(repository.findByPeriodo(inicio, fim));
    }

    public void gerarResumoIA(long sessaoId) {
        carregandoResumo.setValue(true);
        repository.gerarResumoIA(sessaoId, new HistoricoRepository.ResumoCallback() {
            @Override
            public void onSuccess(String resumo) {
                carregandoResumo.postValue(false);
                mensagemSucesso.postValue("Resumo gerado com sucesso!");
            }

            @Override
            public void onError(String mensagem) {
                carregandoResumo.postValue(false);
                mensagemErro.postValue(mensagem);
            }
        });
    }

    public void salvarFotoAsync(long sessaoId, String fotoUri) {
        Executors.newSingleThreadExecutor().execute(() -> repository.salvarFoto(sessaoId, fotoUri));
    }

    public void getRegistroAsync(long sessaoId, RegistroCallback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            RegistroSessao registro = repository.getRegistro(sessaoId);
            callback.onResult(registro);
        });
    }

    public void getTopicosAsync(long sessaoId, TopicosCallback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<SessaoTopicoComNome> topicos = repository.getTopicos(sessaoId);
            callback.onResult(topicos);
        });
    }

    public void getSessaoAsync(long sessaoId, SessaoCallback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            SessaoComPlano sessao = repository.getSessao(sessaoId);
            callback.onResult(sessao);
        });
    }

    public interface RegistroCallback {
        void onResult(RegistroSessao registro);
    }

    public interface TopicosCallback {
        void onResult(List<SessaoTopicoComNome> topicos);
    }

    public interface SessaoCallback {
        void onResult(SessaoComPlano sessao);
    }
}
