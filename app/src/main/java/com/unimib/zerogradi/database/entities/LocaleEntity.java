package com.unimib.zerogradi.database.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "locali")
public class LocaleEntity {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "nome")
    public String nome;

    @ColumnInfo(name = "indirizzo")
    public String indirizzo;

    @ColumnInfo(name = "note")
    public String note;

    @ColumnInfo(name = "data_creazione")
    public long dataCreazione;

    public LocaleEntity() {
        this.dataCreazione = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getIndirizzo() { return indirizzo; }
    public void setIndirizzo(String indirizzo) { this.indirizzo = indirizzo; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public long getDataCreazione() { return dataCreazione; }
    public void setDataCreazione(long dataCreazione) { this.dataCreazione = dataCreazione; }

    @Override
    public String toString() { return nome != null ? nome : ""; }
}
