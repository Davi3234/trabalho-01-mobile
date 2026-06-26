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
import com.studyflow.model.SessaoEstudo;
import com.studyflow.util.DateUtils;
import com.studyflow.util.TimeUtils;

public class SessaoAdapter extends ListAdapter<SessaoEstudo, SessaoAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onClick(SessaoEstudo sessao);
    }

    private OnItemClickListener listener;

    public SessaoAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sessao, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvData;
        private final TextView tvHorario;
        private final TextView tvTempo;
        private final TextView tvStatus;

        ViewHolder(View view) {
            super(view);
            tvData = view.findViewById(R.id.tv_sessao_data);
            tvHorario = view.findViewById(R.id.tv_sessao_horario);
            tvTempo = view.findViewById(R.id.tv_sessao_tempo);
            tvStatus = view.findViewById(R.id.tv_sessao_status);
        }

        void bind(SessaoEstudo sessao) {
            tvData.setText(DateUtils.formatDate(sessao.getDataInicio()));
            tvHorario.setText(DateUtils.formatTime(sessao.getDataInicio()));
            tvTempo.setText(TimeUtils.formatMinutes(sessao.getTempoPrevistoMinutos()));
            tvStatus.setText(sessao.getStatus());
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onClick(sessao);
            });
        }
    }

    private static final DiffUtil.ItemCallback<SessaoEstudo> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<SessaoEstudo>() {
                @Override
                public boolean areItemsTheSame(@NonNull SessaoEstudo a, @NonNull SessaoEstudo b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull SessaoEstudo a, @NonNull SessaoEstudo b) {
                    return a.getStatus().equals(b.getStatus()) &&
                           a.getDataInicio() == b.getDataInicio();
                }
            };
}
