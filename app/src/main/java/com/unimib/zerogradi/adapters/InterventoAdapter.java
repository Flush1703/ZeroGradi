package com.unimib.zerogradi.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.unimib.zerogradi.database.entities.InterventoConDettagli;
import com.unimib.zerogradi.database.entities.InterventoEntity;
import com.unimib.zerogradi.databinding.ItemInterventoBinding;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

public class InterventoAdapter extends ListAdapter<InterventoConDettagli, InterventoAdapter.ViewHolder> {

    public interface OnInterventoClickListener {
        void onClick(InterventoEntity intervento);
    }

    private final OnInterventoClickListener clickListener;
    private boolean showGrossistaNome = true;

    private static final DiffUtil.ItemCallback<InterventoConDettagli> DIFF =
            new DiffUtil.ItemCallback<InterventoConDettagli>() {
                @Override
                public boolean areItemsTheSame(@NonNull InterventoConDettagli o, @NonNull InterventoConDettagli n) {
                    return o.intervento.getId() == n.intervento.getId();
                }
                @Override
                public boolean areContentsTheSame(@NonNull InterventoConDettagli o, @NonNull InterventoConDettagli n) {
                    return Objects.equals(o.intervento.getStato(), n.intervento.getStato()) &&
                            Objects.equals(o.intervento.getDescrizione(), n.intervento.getDescrizione()) &&
                            o.intervento.getDataIntervento() == n.intervento.getDataIntervento() &&
                            Objects.equals(o.grossistaNome, n.grossistaNome) &&
                            Objects.equals(o.localeNome, n.localeNome);
                }
            };

    public InterventoAdapter(OnInterventoClickListener clickListener) {
        super(DIFF);
        this.clickListener = clickListener;
    }

    public void setShowGrossistaNome(boolean show) {
        this.showGrossistaNome = show;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemInterventoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position), showGrossistaNome);
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemInterventoBinding binding;
        private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        ViewHolder(ItemInterventoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(InterventoConDettagli item, boolean showGrossista) {
            InterventoEntity i = item.intervento;

            String data = sdf.format(new Date(i.getDataIntervento()));
            String ora = i.getOraIntervento();
            binding.tvData.setText(ora != null && !ora.isEmpty() ? data + " • " + ora : data);

            String tecnico = i.getTecnico();
            binding.tvTecnico.setText(tecnico != null && !tecnico.isEmpty() ? tecnico : "—");

            String desc = i.getDescrizione();
            binding.tvDescrizione.setText(desc != null && !desc.isEmpty() ? desc : "Nessuna descrizione");

            boolean completato = i.isCompletato();
            binding.chipStato.setText(completato ? "Completato" : "Da completare");
            binding.chipStato.setChipBackgroundColorResource(
                    completato ? com.unimib.zerogradi.R.color.color_success_container
                               : com.unimib.zerogradi.R.color.color_warning_container);

            // Grossista
            if (showGrossista && item.grossistaNome != null && !item.grossistaNome.isEmpty()) {
                binding.tvGrossistaNome.setText(item.grossistaNome);
                binding.tvGrossistaNome.setVisibility(View.VISIBLE);
            } else {
                binding.tvGrossistaNome.setVisibility(View.GONE);
            }

            // Locale
            if (item.localeNome != null && !item.localeNome.isEmpty()) {
                binding.tvLocaleNome.setText(item.localeNome);
                binding.tvLocaleNome.setVisibility(View.VISIBLE);
            } else {
                binding.tvLocaleNome.setVisibility(View.GONE);
            }

            binding.getRoot().setOnClickListener(v -> {
                if (clickListener != null) clickListener.onClick(i);
            });
        }
    }
}
