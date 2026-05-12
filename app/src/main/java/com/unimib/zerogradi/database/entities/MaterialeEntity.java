package com.unimib.zerogradi.database.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entità per il catalogo materiali (predefiniti + personalizzati)
 */
@Entity(tableName = "materiali")
public class MaterialeEntity {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "nome")
    public String nome;

    // true = materiale di default (non eliminabile), false = personalizzato
    @ColumnInfo(name = "is_default")
    public boolean isDefault;

    // true = richiede campo misura
    @ColumnInfo(name = "richiede_misura")
    public boolean richiede_misura;

    // unità di misura es: "metri", "pezzi", "kg"
    @ColumnInfo(name = "unita_misura")
    public String unitaMisura;

    @ColumnInfo(name = "ordine")
    public int ordine;

    public MaterialeEntity() {}

    public MaterialeEntity(String nome, boolean isDefault, boolean richiede_misura, String unitaMisura, int ordine) {
        this.nome = nome;
        this.isDefault = isDefault;
        this.richiede_misura = richiede_misura;
        this.unitaMisura = unitaMisura;
        this.ordine = ordine;
    }

    // Getters & Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }
    public boolean isRichiede_misura() { return richiede_misura; }
    public void setRichiede_misura(boolean richiede_misura) { this.richiede_misura = richiede_misura; }
    public String getUnitaMisura() { return unitaMisura; }
    public void setUnitaMisura(String unitaMisura) { this.unitaMisura = unitaMisura; }
    public int getOrdine() { return ordine; }
    public void setOrdine(int ordine) { this.ordine = ordine; }
}