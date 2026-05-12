package com.unimib.zerogradi.database.entities;

import androidx.room.ColumnInfo;
import androidx.room.Embedded;

public class InterventoConDettagli {

    @Embedded
    public InterventoEntity intervento;

    @ColumnInfo(name = "grossista_nome")
    public String grossistaNome;

    @ColumnInfo(name = "locale_nome")
    public String localeNome;
}
