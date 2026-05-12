package com.unimib.zerogradi.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.unimib.zerogradi.database.entities.MaterialeEntity;
import com.unimib.zerogradi.databinding.ItemCatalogoMaterialeBinding;

/**
 * Adapter per il catalogo materiali nella schermata Impostazioni
 */
public class MaterialeCatalogoAdapter
        extends ListAdapter<MaterialeEntity, MaterialeCatalogoAdapter.ViewHolder> {

    public interface OnEditListener {
        void onEdit(MaterialeEntity materiale);
    }

    public interface OnDeleteListener {
        void onDelete(MaterialeEntity materiale);
    }

    private final OnEditListener editListener;
    private final OnDeleteListener deleteListener;

    private static final DiffUtil.ItemCallback<MaterialeEntity> DIFF =
            new DiffUtil.ItemCallback<MaterialeEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull MaterialeEntity o, @NonNull MaterialeEntity n) {
                    return o.getId() == n.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull MaterialeEntity o, @NonNull MaterialeEntity n) {
                    return java.util.Objects.equals(o.getNome(), n.getNome()) &&
                            java.util.Objects.equals(o.getUnitaMisura(), n.getUnitaMisura()) &&
                            o.isDefault() == n.isDefault();
                }
            };

    public MaterialeCatalogoAdapter(OnEditListener editListener, OnDeleteListener deleteListener) {
        super(DIFF);
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemCatalogoMaterialeBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemCatalogoMaterialeBinding binding;

        ViewHolder(ItemCatalogoMaterialeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(MaterialeEntity m) {
            binding.tvNome.setText(m.getNome());

            StringBuilder sub = new StringBuilder();
            if (m.getUnitaMisura() != null && !m.getUnitaMisura().isEmpty()) {
                sub.append(m.getUnitaMisura());
            }
            if (m.isRichiede_misura()) {
                if (sub.length() > 0) sub.append("  •  ");
                sub.append("richiede misura");
            }
            binding.tvUnita.setText(sub.length() > 0 ? sub.toString() : "nessuna unità");

            // Badge "default" per materiali predefiniti
            binding.chipDefault.setVisibility(m.isDefault() ? View.VISIBLE : View.GONE);

            binding.ibEdit.setOnClickListener(v -> {
                if (editListener != null) editListener.onEdit(m);
            });

            // Materiali default non eliminabili
            binding.ibDelete.setVisibility(m.isDefault() ? View.INVISIBLE : View.VISIBLE);
            binding.ibDelete.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onDelete(m);
            });
        }
    }
}
