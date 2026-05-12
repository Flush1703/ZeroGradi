package com.unimib.zerogradi.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.util.Log;

import com.unimib.zerogradi.database.AppDatabase;
import com.unimib.zerogradi.database.entities.GrossistaEntity;
import com.unimib.zerogradi.database.entities.InterventoEntity;
import com.unimib.zerogradi.database.entities.MaterialeUtilizzatoEntity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Generatore PDF professionale con palette verde per i rapporti di intervento
 */
public class PdfGenerator {

    private static final String TAG = "PdfGenerator";
    private static final String PDF_FOLDER = "GestioneInterventi/PDF";

    private static final int PAGE_WIDTH  = 595;
    private static final int PAGE_HEIGHT = 842;
    private static final int MARGIN      = 40;
    private static final int CONTENT_W   = PAGE_WIDTH - MARGIN * 2;

    // Palette verde professionale
    private static final int CLR_DARK_GREEN   = Color.parseColor("#1B5E20");
    private static final int CLR_MID_GREEN    = Color.parseColor("#2E7D32");
    private static final int CLR_ACCENT_GREEN = Color.parseColor("#4CAF50");
    private static final int CLR_LIGHT_GREEN  = Color.parseColor("#C8E6C9");
    private static final int CLR_XLIGHT_GREEN = Color.parseColor("#F1F8E9");
    private static final int CLR_TEXT_DARK    = Color.parseColor("#1A1A1A");
    private static final int CLR_TEXT_GRAY    = Color.parseColor("#616161");
    private static final int CLR_DIVIDER      = Color.parseColor("#C8E6C9");
    private static final int CLR_WHITE        = Color.WHITE;
    private static final int CLR_SUCCESS      = Color.parseColor("#2E7D32");
    private static final int CLR_WARNING      = Color.parseColor("#E65100");

    public interface PdfCallback {
        void onSuccess(String filePath);
        void onError(String errorMessage);
    }

    public static void generatePdf(
            Context context,
            GrossistaEntity grossista,
            InterventoEntity intervento,
            List<MaterialeUtilizzatoEntity> materiali,
            PdfCallback callback) {

        AppDatabase.databaseWriteExecutor.execute(() -> {
            try {
                String path = createPdf(context, grossista, intervento, materiali);
                callback.onSuccess(path);
            } catch (Exception e) {
                Log.e(TAG, "Errore generazione PDF", e);
                callback.onError(e.getMessage());
            }
        });
    }

    /** Genera il PDF riepilogo mensile per un grossista. Chiamare da thread background. */
    public static void generateMonthlySummary(
            Context context,
            GrossistaEntity grossista,
            int mese,
            int anno,
            List<InterventoEntity> interventi,
            PdfCallback callback) {

        try {
            String path = createMonthlySummary(context, grossista, mese, anno, interventi);
            callback.onSuccess(path);
        } catch (Exception e) {
            Log.e(TAG, "Errore riepilogo mensile", e);
            callback.onError(e.getMessage());
        }
    }

    private static final String[] MESI = {
        "Gennaio","Febbraio","Marzo","Aprile","Maggio","Giugno",
        "Luglio","Agosto","Settembre","Ottobre","Novembre","Dicembre"
    };

    private static String createMonthlySummary(
            Context context,
            GrossistaEntity grossista,
            int mese,
            int anno,
            List<InterventoEntity> interventi) throws IOException {

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo =
                new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        int[] y = {0};

        // ── Header ──────────────────────────────────────────────────────────
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(CLR_DARK_GREEN);
        canvas.drawRect(0, 0, PAGE_WIDTH, 85, bg);
        Paint accent = new Paint();
        accent.setColor(CLR_ACCENT_GREEN);
        canvas.drawRect(0, 80, PAGE_WIDTH, 85, accent);

        Paint titleP = new Paint(Paint.ANTI_ALIAS_FLAG);
        titleP.setColor(CLR_WHITE);
        titleP.setTextSize(16);
        titleP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("RIEPILOGO MENSILE INTERVENTI", MARGIN, 32, titleP);

        Paint subP = new Paint(Paint.ANTI_ALIAS_FLAG);
        subP.setColor(CLR_LIGHT_GREEN);
        subP.setTextSize(11);
        canvas.drawText(grossista.getNomeAttivita() + "  ·  "
                + MESI[mese - 1] + " " + anno, MARGIN, 54, subP);

        Paint brandP = new Paint(Paint.ANTI_ALIAS_FLAG);
        brandP.setColor(CLR_ACCENT_GREEN);
        brandP.setTextSize(11);
        brandP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        brandP.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("ZeroGradi", PAGE_WIDTH - MARGIN, 30, brandP);

        String now = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        Paint dateP = new Paint(Paint.ANTI_ALIAS_FLAG);
        dateP.setColor(Color.argb(200, 200, 230, 200));
        dateP.setTextSize(9);
        dateP.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Generato il " + now, PAGE_WIDTH - MARGIN, 54, dateP);
        y[0] = 100;

        // ── Riepilogo totali ─────────────────────────────────────────────────
        long completati = 0;
        for (InterventoEntity i : interventi) if (i.isCompletato()) completati++;
        long daFare = interventi.size() - completati;

        Paint summBg = new Paint();
        summBg.setColor(CLR_XLIGHT_GREEN);
        canvas.drawRect(MARGIN, y[0], PAGE_WIDTH - MARGIN, y[0] + 32, summBg);
        Paint summBorder = new Paint();
        summBorder.setColor(CLR_DIVIDER);
        summBorder.setStyle(Paint.Style.STROKE);
        summBorder.setStrokeWidth(1);
        canvas.drawRect(MARGIN, y[0], PAGE_WIDTH - MARGIN, y[0] + 32, summBorder);

        Paint summTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
        summTxt.setColor(CLR_TEXT_DARK);
        summTxt.setTextSize(10);
        summTxt.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        int cellW3 = CONTENT_W / 3;
        canvas.drawText("Totale: " + interventi.size(), MARGIN + 8, y[0] + 20, summTxt);
        Paint okP = new Paint(Paint.ANTI_ALIAS_FLAG);
        okP.setColor(CLR_SUCCESS);
        okP.setTextSize(10);
        okP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("Completati: " + completati, MARGIN + cellW3 + 8, y[0] + 20, okP);
        Paint warnP = new Paint(Paint.ANTI_ALIAS_FLAG);
        warnP.setColor(CLR_WARNING);
        warnP.setTextSize(10);
        warnP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("Da completare: " + daFare, MARGIN + cellW3 * 2 + 8, y[0] + 20, warnP);
        y[0] += 40;

        // ── Tabella interventi ───────────────────────────────────────────────
        drawSummaryTable(canvas, interventi, y);

        // ── Footer ──────────────────────────────────────────────────────────
        drawFooter(canvas, grossista.getNomeAttivita());

        document.finishPage(page);
        String filePath = saveMonthlySummaryPdf(context, document, grossista, mese, anno);
        document.close();
        return filePath;
    }

    private static void drawSummaryTable(Canvas canvas, List<InterventoEntity> interventi, int[] y) {
        // Colonne: Data 17% | Tecnico 22% | Descrizione 46% | Stato 15%
        int c1 = MARGIN + 4;
        int c2 = MARGIN + (int)(CONTENT_W * 0.17f);
        int c3 = MARGIN + (int)(CONTENT_W * 0.39f);
        int c4 = MARGIN + (int)(CONTENT_W * 0.85f);

        int hdrH = 22, rowH = 20;

        // Header
        Paint hdrBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        hdrBg.setColor(CLR_MID_GREEN);
        canvas.drawRect(MARGIN, y[0], PAGE_WIDTH - MARGIN, y[0] + hdrH, hdrBg);

        Paint hdr = new Paint(Paint.ANTI_ALIAS_FLAG);
        hdr.setColor(CLR_WHITE);
        hdr.setTextSize(9);
        hdr.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("DATA", c1, y[0] + 15, hdr);
        canvas.drawText("TECNICO", c2, y[0] + 15, hdr);
        canvas.drawText("DESCRIZIONE", c3, y[0] + 15, hdr);
        canvas.drawText("STATO", c4, y[0] + 15, hdr);
        y[0] += hdrH;

        Paint rowTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
        rowTxt.setColor(CLR_TEXT_DARK);
        rowTxt.setTextSize(9);

        Paint altBg = new Paint();
        altBg.setColor(CLR_XLIGHT_GREEN);

        Paint divP = new Paint();
        divP.setColor(CLR_DIVIDER);
        divP.setStrokeWidth(0.5f);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yy", Locale.getDefault());

        int descMaxW = (int)(CONTENT_W * 0.46f) - 6;
        int tecMaxW  = (int)(CONTENT_W * 0.22f) - 4;

        for (int i = 0; i < interventi.size(); i++) {
            InterventoEntity iv = interventi.get(i);
            if (i % 2 == 0) {
                canvas.drawRect(MARGIN, y[0], PAGE_WIDTH - MARGIN, y[0] + rowH, altBg);
            }
            int base = y[0] + 13;

            canvas.drawText(sdf.format(new Date(iv.getDataIntervento())), c1, base, rowTxt);

            String tec = iv.getTecnico() != null ? iv.getTecnico() : "—";
            canvas.drawText(truncateText(tec, rowTxt, tecMaxW), c2, base, rowTxt);

            String desc = iv.getDescrizione() != null ? iv.getDescrizione() : "—";
            canvas.drawText(truncateText(desc, rowTxt, descMaxW), c3, base, rowTxt);

            Paint statoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            statoPaint.setColor(iv.isCompletato() ? CLR_SUCCESS : CLR_WARNING);
            statoPaint.setTextSize(8);
            statoPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            canvas.drawText(iv.isCompletato() ? "OK" : "PEND.", c4, base, statoPaint);

            canvas.drawLine(MARGIN, y[0] + rowH, PAGE_WIDTH - MARGIN, y[0] + rowH, divP);
            y[0] += rowH;
        }
        y[0] += 8;
    }

    private static String saveMonthlySummaryPdf(
            Context context, PdfDocument document,
            GrossistaEntity grossista, int mese, int anno) throws IOException {

        File pdfDir = new File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                PDF_FOLDER);
        if (!pdfDir.exists()) pdfDir.mkdirs();

        String nome = grossista.getNomeAttivita()
                .replaceAll("[^a-zA-Z0-9_\\-]", "_")
                .replaceAll("_{2,}", "_");
        String fileName = "Riepilogo_" + nome + "_"
                + String.format(Locale.getDefault(), "%02d", mese) + "_" + anno + ".pdf";
        File pdfFile = new File(pdfDir, fileName);

        try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
            document.writeTo(fos);
        }
        return pdfFile.getAbsolutePath();
    }

    private static String createPdf(
            Context context,
            GrossistaEntity grossista,
            InterventoEntity intervento,
            List<MaterialeUtilizzatoEntity> materiali) throws IOException {

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        int[] y = {0};

        drawHeader(canvas, grossista, y);
        drawInfoBar(canvas, intervento, y);

        drawSection(canvas, "DATI CLIENTE", y);
        drawRow(canvas, "Attività", grossista.getNomeAttivita(), y);
        if (notEmpty(grossista.getRagioneSociale()))
            drawRow(canvas, "Ragione Sociale", grossista.getRagioneSociale(), y);
        String addr = grossista.getIndirizzoCompleto();
        if (notEmpty(addr))
            drawRow(canvas, "Indirizzo", addr, y);
        if (notEmpty(grossista.getTelefono()))
            drawRow(canvas, "Telefono", grossista.getTelefono(), y);
        if (notEmpty(grossista.getEmail()))
            drawRow(canvas, "Email", grossista.getEmail(), y);
        if (notEmpty(grossista.getReferente()))
            drawRow(canvas, "Referente", grossista.getReferente(), y);

        y[0] += 6;

        drawSection(canvas, "DETTAGLI INTERVENTO", y);
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String dataStr = sdf.format(new Date(intervento.getDataIntervento()));
        if (notEmpty(intervento.getOraIntervento()))
            dataStr += " – ore " + intervento.getOraIntervento();
        drawRow(canvas, "Data", dataStr, y);
        if (notEmpty(intervento.getTecnico()))
            drawRow(canvas, "Tecnico", intervento.getTecnico(), y);
        drawStatoBadge(canvas, intervento.isCompletato(), y);
        y[0] += 6;

        if (notEmpty(intervento.getDescrizione())) {
            drawSection(canvas, "DESCRIZIONE INTERVENTO", y);
            drawTextBlock(canvas, intervento.getDescrizione(), y);
        }

        if (notEmpty(intervento.getProblemaRiscontrato())) {
            drawSection(canvas, "PROBLEMA RISCONTRATO", y);
            drawTextBlock(canvas, intervento.getProblemaRiscontrato(), y);
        }

        if (notEmpty(intervento.getSoluzioneApplicata())) {
            drawSection(canvas, "SOLUZIONE APPLICATA", y);
            drawTextBlock(canvas, intervento.getSoluzioneApplicata(), y);
        }

        if (materiali != null && !materiali.isEmpty()) {
            drawSection(canvas, "MATERIALI UTILIZZATI", y);
            drawMaterialiTable(canvas, materiali, y);
        }

        if (notEmpty(intervento.getNoteFinali())) {
            drawSection(canvas, "NOTE FINALI", y);
            drawTextBlock(canvas, intervento.getNoteFinali(), y);
        }

        drawFirmaSection(canvas, intervento.getFirmaPath(), y);
        drawFooter(canvas, grossista.getNomeAttivita());

        document.finishPage(page);
        String filePath = savePdf(context, document, grossista, intervento);
        document.close();
        return filePath;
    }

    // ─── HEADER ──────────────────────────────────────────────────────────────

    private static void drawHeader(Canvas canvas, GrossistaEntity grossista, int[] y) {
        // Sfondo scuro
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(CLR_DARK_GREEN);
        canvas.drawRect(0, 0, PAGE_WIDTH, 85, bg);

        // Banda accent in basso
        Paint accent = new Paint();
        accent.setColor(CLR_ACCENT_GREEN);
        canvas.drawRect(0, 80, PAGE_WIDTH, 85, accent);

        // Titolo documento
        Paint title = new Paint(Paint.ANTI_ALIAS_FLAG);
        title.setColor(CLR_WHITE);
        title.setTextSize(20);
        title.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("RAPPORTO DI INTERVENTO TECNICO", MARGIN, 34, title);

        // Sottotitolo con nome grossista
        Paint sub = new Paint(Paint.ANTI_ALIAS_FLAG);
        sub.setColor(CLR_LIGHT_GREEN);
        sub.setTextSize(11);
        String cliente = "Cliente: " + (grossista.getNomeAttivita() != null ? grossista.getNomeAttivita() : "");
        canvas.drawText(cliente, MARGIN, 54, sub);

        // Data generazione (destra)
        Paint dateP = new Paint(Paint.ANTI_ALIAS_FLAG);
        dateP.setColor(Color.argb(200, 200, 230, 200));
        dateP.setTextSize(9);
        dateP.setTextAlign(Paint.Align.RIGHT);
        String now = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        canvas.drawText("Generato il " + now, PAGE_WIDTH - MARGIN, 54, dateP);

        // Etichetta "ZeroGradi" brand (destra, alto)
        Paint brand = new Paint(Paint.ANTI_ALIAS_FLAG);
        brand.setColor(CLR_ACCENT_GREEN);
        brand.setTextSize(13);
        brand.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        brand.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("ZeroGradi", PAGE_WIDTH - MARGIN, 30, brand);

        y[0] = 98;
    }

    // ─── INFO BAR (data + tecnico + stato) ──────────────────────────────────

    private static void drawInfoBar(Canvas canvas, InterventoEntity intervento, int[] y) {
        int barH = 30;
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(CLR_XLIGHT_GREEN);
        canvas.drawRect(MARGIN, y[0], PAGE_WIDTH - MARGIN, y[0] + barH, bg);

        Paint border = new Paint();
        border.setColor(CLR_DIVIDER);
        border.setStyle(Paint.Style.STROKE);
        border.setStrokeWidth(1);
        canvas.drawRect(MARGIN, y[0], PAGE_WIDTH - MARGIN, y[0] + barH, border);

        // Tre celle di uguale larghezza
        int cellW = CONTENT_W / 3;
        int textY = y[0] + 19;

        Paint lbl = new Paint(Paint.ANTI_ALIAS_FLAG);
        lbl.setColor(CLR_TEXT_GRAY);
        lbl.setTextSize(8);

        Paint val = new Paint(Paint.ANTI_ALIAS_FLAG);
        val.setColor(CLR_TEXT_DARK);
        val.setTextSize(9);
        val.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String data = sdf.format(new Date(intervento.getDataIntervento()));
        if (notEmpty(intervento.getOraIntervento())) data += "  " + intervento.getOraIntervento();
        String tecnico = notEmpty(intervento.getTecnico()) ? intervento.getTecnico() : "—";

        // Cella 1: Data
        canvas.drawText("DATA", MARGIN + 8, textY - 9, lbl);
        canvas.drawText(data, MARGIN + 8, textY, val);

        // Cella 2: Tecnico
        int c2 = MARGIN + cellW;
        canvas.drawText("TECNICO", c2 + 8, textY - 9, lbl);
        canvas.drawText(tecnico, c2 + 8, textY, val);

        // Cella 3: Stato (colorato)
        int c3 = MARGIN + cellW * 2;
        canvas.drawText("STATO", c3 + 8, textY - 9, lbl);
        Paint statoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        statoPaint.setColor(intervento.isCompletato() ? CLR_SUCCESS : CLR_WARNING);
        statoPaint.setTextSize(9);
        statoPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(intervento.isCompletato() ? "COMPLETATO" : "DA COMPLETARE",
                c3 + 8, textY, statoPaint);

        y[0] += barH + 6;
    }

    // ─── SEZIONE ─────────────────────────────────────────────────────────────

    private static void drawSection(Canvas canvas, String title, int[] y) {
        y[0] += 8;
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(CLR_MID_GREEN);
        canvas.drawRect(MARGIN, y[0], PAGE_WIDTH - MARGIN, y[0] + 22, bg);

        // Barra accent laterale
        Paint accent = new Paint();
        accent.setColor(CLR_ACCENT_GREEN);
        canvas.drawRect(MARGIN, y[0], MARGIN + 4, y[0] + 22, accent);

        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(CLR_WHITE);
        txt.setTextSize(10);
        txt.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(title, MARGIN + 10, y[0] + 15, txt);

        y[0] += 28;
    }

    // ─── RIGA LABEL / VALORE ─────────────────────────────────────────────────

    private static void drawRow(Canvas canvas, String label, String value, int[] y) {
        if (!notEmpty(value)) return;

        int rowH = 22;
        int baseline = y[0] + 15; // baseline dal top della riga

        Paint labelP = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelP.setColor(CLR_TEXT_GRAY);
        labelP.setTextSize(9);
        labelP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));

        Paint valP = new Paint(Paint.ANTI_ALIAS_FLAG);
        valP.setColor(CLR_TEXT_DARK);
        valP.setTextSize(10);

        canvas.drawText(label + ":", MARGIN + 6, baseline, labelP);
        canvas.drawText(value, MARGIN + 120, baseline, valP);

        Paint div = new Paint();
        div.setColor(CLR_DIVIDER);
        div.setStrokeWidth(0.5f);
        canvas.drawLine(MARGIN, y[0] + rowH - 1, PAGE_WIDTH - MARGIN, y[0] + rowH - 1, div);

        y[0] += rowH;
    }

    // ─── BLOCCO TESTO MULTILINEA ─────────────────────────────────────────────

    private static void drawTextBlock(Canvas canvas, String text, int[] y) {
        if (!notEmpty(text)) return;

        int pad = 8;
        int leftBarW = 4;
        int textX = MARGIN + leftBarW + pad;
        int availW = CONTENT_W - leftBarW - pad * 2;

        TextPaint tp = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(CLR_TEXT_DARK);
        tp.setTextSize(10);

        // StaticLayout gestisce correttamente a-capo proporzionale
        StaticLayout sl = StaticLayout.Builder
                .obtain(text, 0, text.length(), tp, availW)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(3f, 1f)
                .setIncludePad(false)
                .build();

        int blockH = sl.getHeight();
        int totalH = blockH + pad * 2;

        // Sfondo
        Paint bgP = new Paint();
        bgP.setColor(CLR_XLIGHT_GREEN);
        canvas.drawRect(MARGIN, y[0], PAGE_WIDTH - MARGIN, y[0] + totalH, bgP);

        // Barra sinistra verde
        Paint bar = new Paint();
        bar.setColor(CLR_ACCENT_GREEN);
        canvas.drawRect(MARGIN, y[0], MARGIN + leftBarW, y[0] + totalH, bar);

        // Testo
        canvas.save();
        canvas.translate(textX, y[0] + pad);
        sl.draw(canvas);
        canvas.restore();

        y[0] += totalH + 6;
    }

    // ─── BADGE STATO ─────────────────────────────────────────────────────────

    private static void drawStatoBadge(Canvas canvas, boolean completato, int[] y) {
        int bgColor = completato ? CLR_SUCCESS : CLR_WARNING;
        Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
        bg.setColor(bgColor);
        bg.setStyle(Paint.Style.FILL);

        RectF rect = new RectF(MARGIN + 4, y[0], MARGIN + 145, y[0] + 20);
        canvas.drawRoundRect(rect, 10, 10, bg);

        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(CLR_WHITE);
        txt.setTextSize(10);
        txt.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText(completato ? "✓  COMPLETATO" : "⏳  DA COMPLETARE",
                MARGIN + 14, y[0] + 14, txt);

        y[0] += 28;
    }

    // ─── TABELLA MATERIALI ───────────────────────────────────────────────────
    // Colonne: Nome 60% | Qtà 12% | Misura/Note 28%
    private static void drawMaterialiTable(Canvas canvas, List<MaterialeUtilizzatoEntity> materiali, int[] y) {
        int col1 = MARGIN + 6;              // Nome start
        int col2 = MARGIN + (int)(CONTENT_W * 0.62f); // Qtà start
        int col3 = MARGIN + (int)(CONTENT_W * 0.74f); // Misura/Note start

        int rowH = 20;
        int hdrH = 22;

        // Header
        Paint hdrBg = new Paint(Paint.ANTI_ALIAS_FLAG);
        hdrBg.setColor(CLR_LIGHT_GREEN);
        canvas.drawRect(MARGIN, y[0], PAGE_WIDTH - MARGIN, y[0] + hdrH, hdrBg);

        Paint hdr = new Paint(Paint.ANTI_ALIAS_FLAG);
        hdr.setColor(CLR_MID_GREEN);
        hdr.setTextSize(9);
        hdr.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        canvas.drawText("MATERIALE", col1, y[0] + 15, hdr);
        canvas.drawText("QTÀ", col2, y[0] + 15, hdr);
        canvas.drawText("MISURA / NOTE", col3, y[0] + 15, hdr);
        y[0] += hdrH;

        Paint rowTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
        rowTxt.setColor(CLR_TEXT_DARK);
        rowTxt.setTextSize(10);

        Paint altBg = new Paint();
        altBg.setColor(CLR_XLIGHT_GREEN);

        Paint borderP = new Paint();
        borderP.setColor(CLR_DIVIDER);
        borderP.setStrokeWidth(0.5f);

        int nomeMaxW = (int)(CONTENT_W * 0.60f) - 10;

        for (int i = 0; i < materiali.size(); i++) {
            MaterialeUtilizzatoEntity m = materiali.get(i);
            if (i % 2 == 0) {
                canvas.drawRect(MARGIN, y[0], PAGE_WIDTH - MARGIN, y[0] + rowH, altBg);
            }
            int baseline = y[0] + 14;

            // Tronca il nome se troppo lungo
            String nome = m.getNomeMateriale() != null ? m.getNomeMateriale() : "";
            nome = truncateText(nome, rowTxt, nomeMaxW);

            canvas.drawText(nome, col1, baseline, rowTxt);
            canvas.drawText(String.valueOf(m.getQuantita()), col2, baseline, rowTxt);

            String misuraNote = "";
            if (notEmpty(m.getMisura())) misuraNote = m.getMisura();
            if (notEmpty(m.getNote()))
                misuraNote += (misuraNote.isEmpty() ? "" : "  " ) + m.getNote();
            canvas.drawText(misuraNote, col3, baseline, rowTxt);

            canvas.drawLine(MARGIN, y[0] + rowH, PAGE_WIDTH - MARGIN, y[0] + rowH, borderP);
            y[0] += rowH;
        }
        y[0] += 8;
    }

    private static String truncateText(String text, Paint paint, int maxWidth) {
        if (paint.measureText(text) <= maxWidth) return text;
        while (text.length() > 0 && paint.measureText(text + "…") > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }
        return text + "…";
    }

    // ─── SEZIONE FIRMA ───────────────────────────────────────────────────────

    private static void drawFirmaSection(Canvas canvas, String firmaPath, int[] y) {
        y[0] += 10;
        drawSection(canvas, "FIRMA CLIENTE", y);

        if (notEmpty(firmaPath)) {
            try {
                Bitmap firma = BitmapFactory.decodeFile(firmaPath);
                if (firma != null) {
                    int maxW = 200, maxH = 80;
                    float scaleX = (float) maxW / firma.getWidth();
                    float scaleY = (float) maxH / firma.getHeight();
                    float scale  = Math.min(scaleX, scaleY);
                    int w = (int) (firma.getWidth() * scale);
                    int h = (int) (firma.getHeight() * scale);

                    Paint borderP = new Paint();
                    borderP.setColor(CLR_DIVIDER);
                    borderP.setStyle(Paint.Style.STROKE);
                    borderP.setStrokeWidth(1);
                    canvas.drawRect(MARGIN - 2, y[0] - 2, MARGIN + w + 2, y[0] + h + 2, borderP);

                    canvas.drawBitmap(firma, null, new Rect(MARGIN, y[0], MARGIN + w, y[0] + h), null);
                    y[0] += h + 8;
                }
            } catch (Exception e) {
                Log.e(TAG, "Errore caricamento firma", e);
            }
        }

        // Linea firma manuale
        Paint lineP = new Paint();
        lineP.setColor(CLR_TEXT_GRAY);
        lineP.setStrokeWidth(1);
        canvas.drawLine(MARGIN, y[0], MARGIN + 200, y[0], lineP);

        Paint labelP = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelP.setColor(CLR_TEXT_GRAY);
        labelP.setTextSize(8);
        canvas.drawText("Firma e Timbro Cliente", MARGIN, y[0] + 10, labelP);

        // Data firma (destra)
        Paint dateP = new Paint(Paint.ANTI_ALIAS_FLAG);
        dateP.setColor(CLR_TEXT_GRAY);
        dateP.setTextSize(8);
        canvas.drawLine(PAGE_WIDTH - MARGIN - 120, y[0], PAGE_WIDTH - MARGIN, y[0], lineP);
        canvas.drawText("Data: ____/____/________", PAGE_WIDTH - MARGIN - 120, y[0] + 10, dateP);

        y[0] += 20;
    }

    // ─── FOOTER ──────────────────────────────────────────────────────────────

    private static void drawFooter(Canvas canvas, String nomeAttivita) {
        int footerY = PAGE_HEIGHT - 28;

        // Banda footer verde
        Paint band = new Paint();
        band.setColor(CLR_MID_GREEN);
        canvas.drawRect(0, footerY - 14, PAGE_WIDTH, footerY - 12, band);

        Paint txt = new Paint(Paint.ANTI_ALIAS_FLAG);
        txt.setColor(CLR_TEXT_GRAY);
        txt.setTextSize(8);
        canvas.drawText("Documento generato da ZeroGradi – Gestione Interventi Tecnici", MARGIN, footerY, txt);

        Paint right = new Paint(Paint.ANTI_ALIAS_FLAG);
        right.setColor(CLR_MID_GREEN);
        right.setTextSize(8);
        right.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        right.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText("Pagina 1", PAGE_WIDTH - MARGIN, footerY, right);
    }

    // ─── UTILITY ─────────────────────────────────────────────────────────────

    private static boolean notEmpty(String s) {
        return s != null && !s.isEmpty();
    }

    private static String savePdf(Context context, PdfDocument document,
            GrossistaEntity grossista, InterventoEntity intervento) throws IOException {

        File pdfDir = new File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                PDF_FOLDER);
        if (!pdfDir.exists()) pdfDir.mkdirs();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd", Locale.getDefault());
        String dataStr = sdf.format(new Date(intervento.getDataIntervento()));
        String nome = grossista.getNomeAttivita()
                .replaceAll("[^a-zA-Z0-9_\\-]", "_")
                .replaceAll("_{2,}", "_");

        String fileName = "Intervento_" + nome + "_" + dataStr + ".pdf";
        File pdfFile = new File(pdfDir, fileName);
        if (pdfFile.exists()) {
            String ts = new SimpleDateFormat("HHmmss", Locale.getDefault()).format(new Date());
            fileName = "Intervento_" + nome + "_" + dataStr + "_" + ts + ".pdf";
            pdfFile = new File(pdfDir, fileName);
        }

        try (FileOutputStream fos = new FileOutputStream(pdfFile)) {
            document.writeTo(fos);
        }
        return pdfFile.getAbsolutePath();
    }
}
