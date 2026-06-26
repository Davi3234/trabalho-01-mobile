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
import com.studyflow.model.PlanoEstudo;

public class PlanoAdapter extends ListAdapter<PlanoEstudo, PlanoAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onClick(PlanoEstudo plano);

        void onLongClick(PlanoEstudo plano);
    }

    private OnItemClickListener listener;

    public PlanoAdapter() {
        super(DIFF_CALLBACK);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_plano, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNome;
        private final TextView tvMateria;
        private final TextView tvObjetivo;

        ViewHolder(View view) {
            super(view);
            tvNome = view.findViewById(R.id.tv_plano_nome);
            tvMateria = view.findViewById(R.id.tv_plano_materia);
            tvObjetivo = view.findViewById(R.id.tv_plano_objetivo);
        }

        void bind(PlanoEstudo plano) {
            tvNome.setText(plano.getNome());
            tvMateria.setText(plano.getMateria());
            tvObjetivo.setText(plano.getObjetivo());
            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onClick(plano);
            });
            itemView.setOnLongClickListener(v -> {
                if (listener != null) listener.onLongClick(plano);
                return true;
            });
        }
    }

    private static final DiffUtil.ItemCallback<PlanoEstudo> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<PlanoEstudo>() {
                @Override
                public boolean areItemsTheSame(@NonNull PlanoEstudo a, @NonNull PlanoEstudo b) {
                    return a.getId() == b.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull PlanoEstudo a, @NonNull PlanoEstudo b) {
                    return a.getNome().equals(b.getNome()) && a.getMateria().equals(b.getMateria());
                }
            };
}
