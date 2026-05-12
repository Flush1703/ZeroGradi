package com.unimib.zerogradi.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.unimib.zerogradi.R;
import com.unimib.zerogradi.database.entities.LocaleEntity;

public class LocaleAdapter extends ListAdapter<LocaleEntity, LocaleAdapter.LocaleViewHolder> {

    public interface OnLocaleClickListener {
        void onEdit(LocaleEntity locale);
        void onDelete(LocaleEntity locale);
    }

    private final OnLocaleClickListener listener;

    public LocaleAdapter(OnLocaleClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<LocaleEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<LocaleEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull LocaleEntity a, @NonNull LocaleEntity b) {
                    return a.id == b.id;
                }
                @Override
                public boolean areContentsTheSame(@NonNull LocaleEntity a, @NonNull LocaleEntity b) {
                    return java.util.Objects.equals(a.nome, b.nome) &&
                           java.util.Objects.equals(a.indirizzo, b.indirizzo);
                }
            };

    @NonNull
    @Override
    public LocaleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_locale, parent, false);
        return new LocaleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LocaleViewHolder holder, int position) {
        LocaleEntity locale = getItem(position);
        holder.bind(locale, listener);
    }

    public static class LocaleViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNome;
        private final TextView tvIndirizzo;

        public LocaleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(R.id.tvLocaleNome);
            tvIndirizzo = itemView.findViewById(R.id.tvLocaleIndirizzo);
        }

        public void bind(LocaleEntity locale, OnLocaleClickListener listener) {
            tvNome.setText(locale.getNome());
            if (locale.getIndirizzo() != null && !locale.getIndirizzo().isEmpty()) {
                tvIndirizzo.setText(locale.getIndirizzo());
                tvIndirizzo.setVisibility(View.VISIBLE);
            } else {
                tvIndirizzo.setVisibility(View.GONE);
            }

            itemView.setOnClickListener(v -> listener.onEdit(locale));
            itemView.setOnLongClickListener(v -> {
                listener.onDelete(locale);
                return true;
            });
        }
    }
}
