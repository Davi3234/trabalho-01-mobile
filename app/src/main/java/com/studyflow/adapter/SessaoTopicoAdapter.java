package com.studyflow.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.studyflow.R;
import com.studyflow.model.SessaoTopicoComNome;

import java.util.ArrayList;
import java.util.List;

public class SessaoTopicoAdapter extends RecyclerView.Adapter<SessaoTopicoAdapter.ViewHolder> {

    public interface OnTopicoCheckedListener {
        void onChecked(SessaoTopicoComNome topico, boolean concluido);
    }

    public interface OnTopicoDeleteListener {
        void onDelete(SessaoTopicoComNome topico);
    }

    private List<SessaoTopicoComNome> topicos = new ArrayList<>();
    private OnTopicoCheckedListener listener;
    private OnTopicoDeleteListener deleteListener;
    private boolean editavel = true;

    public void setTopicos(List<SessaoTopicoComNome> topicos) {
        this.topicos = topicos != null ? topicos : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnTopicoCheckedListener(OnTopicoCheckedListener listener) {
        this.listener = listener;
    }

    public void setOnTopicoDeleteListener(OnTopicoDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setEditavel(boolean editavel) {
        this.editavel = editavel;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sessao_topico, parent, false);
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

    class ViewHolder extends RecyclerView.ViewHolder {
        private final CheckBox checkBox;
        private final MaterialButton btnDelete;

        ViewHolder(View view) {
            super(view);
            checkBox = view.findViewById(R.id.cb_topico);
            btnDelete = view.findViewById(R.id.btn_delete_topico);
        }

        void bind(SessaoTopicoComNome topico) {
            checkBox.setOnCheckedChangeListener(null);
            checkBox.setText(topico.getNomeTopico());
            checkBox.setChecked(topico.isConcluido());
            checkBox.setEnabled(editavel);
            checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                topico.setConcluido(isChecked);
                if (listener != null) listener.onChecked(topico, isChecked);
            });
            btnDelete.setVisibility(editavel ? View.VISIBLE : View.GONE);
            btnDelete.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onDelete(topico);
            });
        }
    }
}
