package com.unimib.zerogradi.database.entities;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * Entità Room per l'Intervento Tecnico
 * Ha una relazione foreign key con GrossistaEntity
 */
@Entity(
        tableName = "interventi",
        foreignKeys = @ForeignKey(
                entity = GrossistaEntity.class,
                parentColumns = "id",
                childColumns = "grossista_id",
                onDelete = ForeignKey.CASCADE  // Eliminando grossista si eliminano anche gli interventi
        ),
        indices = {@Index("grossista_id")}
)
public class InterventoEntity {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    public long id;

    @ColumnInfo(name = "grossista_id")
    public long grossistaId;

    @ColumnInfo(name = "data_intervento")
    public long dataIntervento;

    @ColumnInfo(name = "ora_intervento")
    public String oraIntervento;

    @ColumnInfo(name = "tecnico")
    public String tecnico;

    @ColumnInfo(name = "descrizione")
    public String descrizione;

    @ColumnInfo(name = "problema_riscontrato")
    public String problemaRiscontrato;

    @ColumnInfo(name = "soluzione_applicata")
    public String soluzioneApplicata;

    @ColumnInfo(name = "note_finali")
    public String noteFinali;

    // Stato: "completato" o "da_completare"
    @ColumnInfo(name = "stato")
    public String stato;

    // Riferimento opzionale al locale in cui è stato effettuato l'intervento
    @ColumnInfo(name = "locale_id")
    public Long localeId;  // nullable

    // Path del file PNG della firma salvata in storage esterno/Download
    @ColumnInfo(name = "firma_path")
    public String firmaPath;

    @ColumnInfo(name = "data_creazione")
    public long dataCreazione;

    @ColumnInfo(name = "pdf_path")
    public String pdfPath;

    // Costruttore
    public InterventoEntity() {
        this.dataCreazione = System.currentTimeMillis();
        this.stato = "da_completare";
    }

    // Getters e Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getGrossistaId() { return grossistaId; }
    public void setGrossistaId(long grossistaId) { this.grossistaId = grossistaId; }

    public long getDataIntervento() { return dataIntervento; }
    public void setDataIntervento(long dataIntervento) { this.dataIntervento = dataIntervento; }

    public String getOraIntervento() { return oraIntervento; }
    public void setOraIntervento(String oraIntervento) { this.oraIntervento = oraIntervento; }

    public String getTecnico() { return tecnico; }
    public void setTecnico(String tecnico) { this.tecnico = tecnico; }

    public String getDescrizione() { return descrizione; }
    public void setDescrizione(String descrizione) { this.descrizione = descrizione; }

    public String getProblemaRiscontrato() { return problemaRiscontrato; }
    public void setProblemaRiscontrato(String problema) { this.problemaRiscontrato = problema; }

    public String getSoluzioneApplicata() { return soluzioneApplicata; }
    public void setSoluzioneApplicata(String soluzione) { this.soluzioneApplicata = soluzione; }

    public String getNoteFinali() { return noteFinali; }
    public void setNoteFinali(String noteFinali) { this.noteFinali = noteFinali; }

    public String getStato() { return stato; }
    public void setStato(String stato) { this.stato = stato; }

    public Long getLocaleId() { return localeId; }
    public void setLocaleId(Long localeId) { this.localeId = localeId; }

    public String getFirmaPath() { return firmaPath; }
    public void setFirmaPath(String firmaPath) { this.firmaPath = firmaPath; }

    public long getDataCreazione() { return dataCreazione; }
    public void setDataCreazione(long dataCreazione) { this.dataCreazione = dataCreazione; }

    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }

    public boolean isCompletato() {
        return "completato".equals(stato);
    }
}