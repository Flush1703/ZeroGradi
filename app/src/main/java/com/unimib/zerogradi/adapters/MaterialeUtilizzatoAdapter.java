package com.unimib.zerogradi.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.unimib.zerogradi.database.entities.MaterialeUtilizzatoEntity;
import com.unimib.zerogradi.databinding.ItemMaterialeUtilizzatoBinding;

/**
 * Adapter per i materiali utilizzati in un intervento
 */
public class MaterialeUtilizzatoAdapter
        extends ListAdapter<MaterialeUtilizzatoEntity, MaterialeUtilizzatoAdapter.ViewHolder> {

    public interface OnEditListener {
        void onEdit(MaterialeUtilizzatoEntity materiale);
    }

    public interface OnDeleteListener {
        void onDelete(MaterialeUtilizzatoEntity materiale);
    }

    private final OnEditListener editListener;
    private final OnDeleteListener deleteListener;

    private static final DiffUtil.ItemCallback<MaterialeUtilizzatoEntity> DIFF =
            new DiffUtil.ItemCallback<MaterialeUtilizzatoEntity>() {
                @Override
                public boolean areItemsTheSame(@NonNull MaterialeUtilizzatoEntity o,
                                               @NonNull MaterialeUtilizzatoEntity n) {
                    return o.getId() == n.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull MaterialeUtilizzatoEntity o,
                                                  @NonNull MaterialeUtilizzatoEntity n) {
                    return o.getQuantita() == n.getQuantita() &&
                            java.util.Objects.equals(o.getMisura(), n.getMisura()) &&
                            java.util.Objects.equals(o.getNote(), n.getNote());
                }
            };

    public MaterialeUtilizzatoAdapter(OnEditListener editListener, OnDeleteListener deleteListener) {
        super(DIFF);
        this.editListener = editListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(ItemMaterialeUtilizzatoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemMaterialeUtilizzatoBinding binding;

        ViewHolder(ItemMaterialeUtilizzatoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(MaterialeUtilizzatoEntity m) {
            binding.tvNomeMateriale.setText(m.getNomeMateriale());

            // Descrizione quantità/misura
            StringBuilder sb = new StringBuilder("x").append(m.getQuantita());
            if (m.getMisura() != null && !m.getMisura().isEmpty()) {
                sb.append("  •  ").append(m.getMisura());
            }
            if (m.getNote() != null && !m.getNote().isEmpty()) {
                sb.append("  •  ").append(m.getNote());
            }
            binding.tvQuantitaMisura.setText(sb.toString());

            binding.ibEdit.setOnClickListener(v -> {
                if (editListener != null) editListener.onEdit(m);
            });

            binding.ibDelete.setOnClickListener(v -> {
                if (deleteListener != null) deleteListener.onDelete(m);
            });
        }
    }
}
