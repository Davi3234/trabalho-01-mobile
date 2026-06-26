package com.studyflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.studyflow.R;
import com.studyflow.model.TopicoEstudo;

import java.util.ArrayList;
import java.util.List;

public class TopicoAdapter extends RecyclerView.Adapter<TopicoAdapter.ViewHolder> {

    private List<TopicoEstudo> topicos = new ArrayList<>();

    public void setTopicos(List<TopicoEstudo> topicos) {
        this.topicos = topicos != null ? topicos : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_topico, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(topicos.get(position));
    }

    @Override
    public int getItemCount() {
        return topicos.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvSemana;
        private final TextView tvDia;
        private final TextView tvNome;

        ViewHolder(View view) {
            super(view);
            tvSemana = view.findViewById(R.id.tv_topico_semana);
            tvDia = view.findViewById(R.id.tv_topico_dia);
            tvNome = view.findViewById(R.id.tv_topico_nome);
        }

        void bind(TopicoEstudo topico) {
            tvSemana.setText("Semana " + topico.getSemana());
            tvDia.setText(topico.getDia());
            tvNome.setText(topico.getNome());
        }
    }
}
