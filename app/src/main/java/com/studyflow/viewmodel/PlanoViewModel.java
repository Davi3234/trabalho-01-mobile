package com.studyflow.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.studyflow.data.repository.PlanoRepository;
import com.studyflow.model.PlanoEstudo;

import java.util.List;

public class PlanoViewModel extends AndroidViewModel {

    private final PlanoRepository repository;

    private final LiveData<List<PlanoEstudo>> planos;
    private final MutableLiveData<String> mensagemErro = new MutableLiveData<>();
    private final MutableLiveData<String> mensagemSucesso = new MutableLiveData<>();
    private final MutableLiveData<Boolean> carregando = new MutableLiveData<>(false);
    private final MutableLiveData<Long> planoSalvoId = new MutableLiveData<>();

    public PlanoViewModel(@NonNull Application application) {
        super(application);
        repository = new PlanoRepository(application);
        planos = repository.findAll();
    }

    public LiveData<List<PlanoEstudo>> getPlanos() { return planos; }
    public LiveData<String> getMensagemErro() { return mensagemErro; }
    public LiveData<String> getMensagemSucesso() { return mensagemSucesso; }
    public LiveData<Boolean> getCarregando() { return carregando; }
    public LiveData<Long> getPlanoSalvoId() { return planoSalvoId; }

    public void salvarPlano(PlanoEstudo plano) {
        carregando.setValue(true);
        repository.salvar(plano, new PlanoRepository.PlanoCallback() {
            @Override
            public void onSuccess(long id) {
                planoSalvoId.postValue(id);
                gerarCronograma(id);
            }

            @Override
            public void onError(String mensagem) {
                carregando.postValue(false);
                mensagemErro.postValue(mensagem);
            }
        });
    }

    private void gerarCronograma(long planoId) {
        repository.gerarCronograma(planoId, new PlanoRepository.IaCallback() {
            @Override
            public void onSuccess() {
                carregando.postValue(false);
                mensagemSucesso.postValue("Plano criado e cronograma gerado com sucesso!");
            }

            @Override
            public void onError(String mensagem) {
                carregando.postValue(false);
                mensagemSucesso.postValue("Plano criado. " + mensagem);
            }
        });
    }

    public void deletarPlano(PlanoEstudo plano) {
        repository.deletar(plano, new PlanoRepository.IaCallback() {
            @Override
            public void onSuccess() {
                mensagemSucesso.postValue("Plano removido.");
            }

            @Override
            public void onError(String mensagem) {
                mensagemErro.postValue(mensagem);
            }
        });
    }
}
