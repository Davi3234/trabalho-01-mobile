package com.studyflow.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.studyflow.data.repository.HistoricoRepository;
import com.studyflow.data.repository.SessaoRepository;
import com.studyflow.model.SessaoEstudo;
import com.studyflow.util.DateUtils;

import java.util.List;
import java.util.concurrent.Executors;

public class DashboardViewModel extends AndroidViewModel {

    private final SessaoRepository sessaoRepository;
    private final HistoricoRepository historicoRepository;

    private final LiveData<SessaoEstudo> proximaSessao;
    private final LiveData<Integer> totalSessoesConcluidas;
    private final LiveData<Integer> tempoTotalEstudado;
    private final LiveData<Integer> totalDistracoes;
    private final MutableLiveData<Integer> sequenciaDias = new MutableLiveData<>(0);

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        sessaoRepository = new SessaoRepository(application);
        historicoRepository = new HistoricoRepository(application);

        proximaSessao = sessaoRepository.findProxima();
        totalSessoesConcluidas = historicoRepository.countSessoesConcluidas();
        tempoTotalEstudado = historicoRepository.sumTempoEstudado();
        totalDistracoes = historicoRepository.sumDistracoes();

        calcularSequencia();
    }

    public LiveData<SessaoEstudo> getProximaSessao() { return proximaSessao; }
    public LiveData<Integer> getTotalSessoesConcluidas() { return totalSessoesConcluidas; }
    public LiveData<Integer> getTempoTotalEstudado() { return tempoTotalEstudado; }
    public LiveData<Integer> getTotalDistracoes() { return totalDistracoes; }
    public LiveData<Integer> getSequenciaDias() { return sequenciaDias; }

    public void calcularSequencia() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Long> datas = historicoRepository.getDatasFimConcluidas();
            int streak = DateUtils.calculateStreak(datas);
            sequenciaDias.postValue(streak);
        });
    }
}
