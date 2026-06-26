package com.studyflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.studyflow.R;
import com.studyflow.model.SessaoComPlano;
import com.studyflow.util.DateUtils;
import com.studyflow.util.TimeUtils;

public class HistoricoAdapter extends ListAdapter<SessaoComPlano, HistoricoAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onClick(SessaoComPlano sessao);
    }

    private OnItemClickListener listener;

    public HistoricoAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_historico, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvData;
        private final TextView tvMateria;
        private final TextView tvTempo;
        private final TextView tvDistracoes;

        ViewHolder(View view) {
            super(view);
            tvData = view.findViewById(R.id.tv_hist_data);
            tvMateria = view.findViewById(R.id.tv_hist_materia);
            tvTempo = view.findViewById(R.id.tv_hist_tempo);
            tvDistracoes = view.findViewById(R.id.tv_hist_distracoes);
        }

        void bind(SessaoComPlano sessao) {
            tvData.setText(DateUtils.formatDate(sessao.getDataFim()));
            tvMateria.setText(sessao.getMateria());
            tvTempo.setText(TimeUtils.formatMinutes(sessao.getTempoEstudado()));
            tvDistracoes.setText(sessao.getNumeroDistracoes() + " dist.");
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onClick(sessao);
            });
        }
    }

    private static final DiffUtil.ItemCallback<SessaoComPlano> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<SessaoComPlano>() {
                @Override
                public boolean areItemsTheSame(@NonNull SessaoComPlano a, @NonNull SessaoComPlano b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull SessaoComPlano a, @NonNull SessaoComPlano b) {
                    return a.getDataFim() == b.getDataFim() &&
                           a.getTempoEstudado() == b.getTempoEstudado();
                }
            };
}
