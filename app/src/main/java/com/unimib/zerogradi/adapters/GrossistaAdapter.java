package com.unimib.zerogradi.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.unimib.zerogradi.database.entities.GrossistaEntity;
import com.unimib.zerogradi.databinding.ItemGrossistaBinding;

/**
 * Adapter moderno con ListAdapter e DiffUtil per aggiornamenti efficienti della lista grossisti
 */
public class GrossistaAdapter extends ListAdapter<GrossistaEntity, GrossistaAdapter.ViewHolder> {

    public interface OnGrossistaClickListener {
        void onClick(GrossistaEntity grossista);
    }

    private final OnGrossistaClickListener clickListener;
    private final OnGrossistaClickListener longClickListener;

    private static final DiffUtil.ItemCallback<GrossistaEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<GrossistaEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull GrossistaEntity o, @NonNull GrossistaEntity n) {
                    return o.getId() == n.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull GrossistaEntity o, @NonNull GrossistaEntity n) {
                    return java.util.Objects.equals(o.getNomeAttivita(), n.getNomeAttivita()) &&
                            java.util.Objects.equals(o.getCitta(), n.getCitta()) &&
                            java.util.Objects.equals(o.getReferente(), n.getReferente());
                }
            };

    public GrossistaAdapter(OnGrossistaClickListener clickListener,
                            OnGrossistaClickListener longClickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemGrossistaBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemGrossistaBinding binding;

        ViewHolder(ItemGrossistaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(GrossistaEntity g) {
            binding.tvNomeAttivita.setText(g.getNomeAttivita());

            if (g.getRagioneSociale() != null && !g.getRagioneSociale().isEmpty()
                    && !g.getRagioneSociale().equals(g.getNomeAttivita())) {
                binding.tvRagioneSociale.setText(g.getRagioneSociale());
                binding.tvRagioneSociale.setVisibility(View.VISIBLE);
            } else {
                binding.tvRagioneSociale.setVisibility(View.GONE);
            }

            String indirizzo = g.getIndirizzoCompleto();
            if (indirizzo != null && !indirizzo.isEmpty()) {
                binding.tvIndirizzo.setText(indirizzo);
                binding.tvIndirizzo.setVisibility(View.VISIBLE);
            } else {
                binding.tvIndirizzo.setVisibility(View.GONE);
            }

            if (g.getReferente() != null && !g.getReferente().isEmpty()) {
                binding.tvReferente.setText("Ref: " + g.getReferente());
                binding.tvReferente.setVisibility(View.VISIBLE);
            } else {
                binding.tvReferente.setVisibility(View.GONE);
            }

            String nome = g.getNomeAttivita();
            binding.tvAvatar.setText(nome != null && !nome.isEmpty() ?
                    String.valueOf(nome.charAt(0)).toUpperCase() : "?");

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) clickListener.onClick(g);
            });

            binding.getRoot().setOnLongClickListener(v -> {
                if (longClickListener != null) longClickListener.onClick(g);
                return true;
            });
        }
    }
}
