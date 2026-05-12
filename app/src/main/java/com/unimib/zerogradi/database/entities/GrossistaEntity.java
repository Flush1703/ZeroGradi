package com.unimib.zerogradi.database.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Entità Room per il Grossista
 * Mappa la tabella "grossisti" nel database locale
 */
@Entity(tableName = "grossisti")
public class GrossistaEntity {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "nome_attivita")
    public String nomeAttivita;

    @ColumnInfo(name = "ragione_sociale")
    public String ragioneSociale;

    @ColumnInfo(name = "indirizzo")
    public String indirizzo;

    @ColumnInfo(name = "citta")
    public String citta;

    @ColumnInfo(name = "cap")
    public String cap;

    @ColumnInfo(name = "provincia")
    public String provincia;

    @ColumnInfo(name = "telefono")
    public String telefono;

    @ColumnInfo(name = "email")
    public String email;

    @ColumnInfo(name = "referente")
    public String referente;

    @ColumnInfo(name = "note")
    public String note;

    @ColumnInfo(name = "data_creazione")
    public long dataCreazione;

    // Costruttore vuoto richiesto da Room
    public GrossistaEntity() {
        this.dataCreazione = System.currentTimeMillis();
    }

    // Getters e Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNomeAttivita() { return nomeAttivita; }
    public void setNomeAttivita(String nomeAttivita) { this.nomeAttivita = nomeAttivita; }

    public String getRagioneSociale() { return ragioneSociale; }
    public void setRagioneSociale(String ragioneSociale) { this.ragioneSociale = ragioneSociale; }

    public String getIndirizzo() { return indirizzo; }
    public void setIndirizzo(String indirizzo) { this.indirizzo = indirizzo; }

    public String getCitta() { return citta; }
    public void setCitta(String citta) { this.citta = citta; }

    public String getCap() { return cap; }
    public void setCap(String cap) { this.cap = cap; }

    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getReferente() { return referente; }
    public void setReferente(String referente) { this.referente = referente; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public long getDataCreazione() { return dataCreazione; }
    public void setDataCreazione(long dataCreazione) { this.dataCreazione = dataCreazione; }

    /**
     * Restituisce l'indirizzo completo formattato
     */
    public String getIndirizzoCompleto() {
        StringBuilder sb = new StringBuilder();
        if (indirizzo != null && !indirizzo.isEmpty()) sb.append(indirizzo);
        if (citta != null && !citta.isEmpty()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(citta);
        }
        if (cap != null && !cap.isEmpty()) sb.append(" ").append(cap);
        if (provincia != null && !provincia.isEmpty()) sb.append(" (").append(provincia).append(")");
        return sb.toString();
    }
}