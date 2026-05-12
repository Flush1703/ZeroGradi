package com.unimib.zerogradi.database.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Materiale specificamente utilizzato in un intervento
 * Relazione N:M tra Intervento e Materiale
 */
@Entity(
        tableName = "materiali_utilizzati",
        foreignKeys = {
                @ForeignKey(
                        entity = InterventoEntity.class,
                        parentColumns = "id",
                        childColumns = "intervento_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = MaterialeEntity.class,
                        parentColumns = "id",
                        childColumns = "materiale_id",
                        onDelete = ForeignKey.RESTRICT
                )
        },
        indices = {
                @Index("intervento_id"),
                @Index("materiale_id")
        }
)
public class MaterialeUtilizzatoEntity {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "intervento_id")
    public long interventoId;

    @ColumnInfo(name = "materiale_id")
    public long materialeId;

    // Nome snapshot al momento dell'inserimento (per storico)
    @ColumnInfo(name = "nome_materiale")
    public String nomeMateriale;

    @ColumnInfo(name = "quantita")
    public int quantita;

    @ColumnInfo(name = "misura")
    public String misura;

    @ColumnInfo(name = "note")
    public String note;

    public MaterialeUtilizzatoEntity() {}

    // Getters & Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getInterventoId() { return interventoId; }
    public void setInterventoId(long interventoId) { this.interventoId = interventoId; }

    public long getMaterialeId() { return materialeId; }
    public void setMaterialeId(long materialeId) { this.materialeId = materialeId; }

    public String getNomeMateriale() { return nomeMateriale; }
    public void setNomeMateriale(String nomeMateriale) { this.nomeMateriale = nomeMateriale; }

    public int getQuantita() { return quantita; }
    public void setQuantita(int quantita) { this.quantita = quantita; }

    public String getMisura() { return misura; }
    public void setMisura(String misura) { this.misura = misura; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    /**
     * Descrizione formattata per il PDF
     */
    public String getDescrizioneFormattata() {
        StringBuilder sb = new StringBuilder();
        sb.append(nomeMateriale != null ? nomeMateriale : "");
        sb.append(" x").append(quantita);
        if (misura != null && !misura.isEmpty()) {
            sb.append(" - ").append(misura);
        }
        if (note != null && !note.isEmpty()) {
            sb.append(" (").append(note).append(")");
        }
        return sb.toString();
    }
}