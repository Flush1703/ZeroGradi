package com.unimib.zerogradi.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.NumberPicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.unimib.zerogradi.R;
import com.unimib.zerogradi.adapters.InterventoAdapter;
import com.unimib.zerogradi.database.AppDatabase;
import com.unimib.zerogradi.database.entities.GrossistaEntity;
import com.unimib.zerogradi.database.entities.InterventoEntity;
import com.unimib.zerogradi.databinding.ActivityGrossistaInterventoBinding;
import com.unimib.zerogradi.utils.PdfGenerator;
import com.unimib.zerogradi.viewmodels.GrossistaViewModel;
import com.unimib.zerogradi.viewmodels.InterventoViewModel;
import java.util.Calendar;
import java.util.List;

/**
 * Mostra il dettaglio di un grossista con la lista dei suoi interventi
 */
public class GrossistaInterventoActivity extends AppCompatActivity {

    public static final String EXTRA_GROSSISTA_ID = "grossista_id";

    private ActivityGrossistaInterventoBinding binding;
    private GrossistaViewModel grossistaViewModel;
    private InterventoViewModel interventoViewModel;
    private InterventoAdapter interventoAdapter;
    private long grossistaId;
    private GrossistaEntity currentGrossista;

    public static Intent newIntent(Context context, long grossistaId) {
        Intent intent = new Intent(context, GrossistaInterventoActivity.class);
        intent.putExtra(EXTRA_GROSSISTA_ID, grossistaId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGrossistaInterventoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        grossistaId = getIntent().getLongExtra(EXTRA_GROSSISTA_ID, -1);

        grossistaViewModel = new ViewModelProvider(this).get(GrossistaViewModel.class);
        interventoViewModel = new ViewModelProvider(this).get(InterventoViewModel.class);
        interventoViewModel.setCurrentGrossistaId(grossistaId);

        setupRecyclerView();
        observeData();

        binding.fabNuovoIntervento.setOnClickListener(v ->
                startActivity(InterventoDetailActivity.newIntent(this, grossistaId))
        );

        binding.fabRiepilogoMensile.setOnClickListener(v -> showMesePicker());
    }

    private void setupRecyclerView() {
        interventoAdapter = new InterventoAdapter(intervento ->
                startActivity(InterventoDetailActivity.editIntent(this, intervento.getId(), grossistaId))
        );
        interventoAdapter.setShowGrossistaNome(false);
        binding.rvInterventi.setLayoutManager(new LinearLayoutManager(this));
        binding.rvInterventi.setAdapter(interventoAdapter);
    }

private void observeData() {
        grossistaViewModel.getGrossistaById(grossistaId).observe(this, grossista -> {
            if (grossista == null) return;
            currentGrossista = grossista;

            getSupportActionBar().setTitle(grossista.getNomeAttivita());

            String indirizzo = grossista.getIndirizzoCompleto();
            binding.tvIndirizzo.setText(indirizzo != null && !indirizzo.isEmpty()
                    ? indirizzo : "—");

            String tel = grossista.getTelefono();
            binding.tvTelefono.setText(tel != null && !tel.isEmpty() ? tel : "—");

            String ref = grossista.getReferente();
            if (ref != null && !ref.isEmpty()) {
                binding.tvReferente.setText("Ref: " + ref);
                binding.tvReferente.setVisibility(View.VISIBLE);
            } else {
                binding.tvReferente.setVisibility(View.GONE);
            }
        });

        interventoViewModel.interventiDelGrossista.observe(this, interventi -> {
            interventoAdapter.submitList(interventi);
            boolean empty = (interventi == null || interventi.isEmpty());
            binding.rvInterventi.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.tvNoInterventi.setVisibility(empty ? View.VISIBLE : View.GONE);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_grossista_intervento, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_delete) {
            confirmDeleteGrossista();
            return true;
        } else if (id == R.id.action_riepilogo_mensile) {
            showMesePicker();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDeleteGrossista() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.grossista_elimina_titolo)
                .setMessage(R.string.grossista_elimina_msg)
                .setPositiveButton(R.string.azione_elimina, (d, w) -> {
                    grossistaViewModel.deleteById(grossistaId);
                    finish();
                })
                .setNegativeButton(R.string.azione_annulla, null)
                .show();
    }

    private void showMesePicker() {
        Calendar now = Calendar.getInstance();

        // Due NumberPicker: mese (1–12) e anno (ultimi 5 anni)
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        layout.setPadding(64, 32, 64, 0);

        NumberPicker mesPicker = new NumberPicker(this);
        mesPicker.setMinValue(1);
        mesPicker.setMaxValue(12);
        mesPicker.setValue(now.get(Calendar.MONTH) + 1);
        mesPicker.setDisplayedValues(new String[]{
                "Gen", "Feb", "Mar", "Apr", "Mag", "Giu",
                "Lug", "Ago", "Set", "Ott", "Nov", "Dic"
        });

        NumberPicker annoPicker = new NumberPicker(this);
        int annoCorrente = now.get(Calendar.YEAR);
        annoPicker.setMinValue(annoCorrente - 4);
        annoPicker.setMaxValue(annoCorrente);
        annoPicker.setValue(annoCorrente);

        android.widget.LinearLayout.LayoutParams params =
                new android.widget.LinearLayout.LayoutParams(0,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        params.setMargins(0, 0, 16, 0);
        layout.addView(mesPicker, params);
        layout.addView(annoPicker, new android.widget.LinearLayout.LayoutParams(0,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        new MaterialAlertDialogBuilder(this)
                .setTitle("Seleziona mese")
                .setView(layout)
                .setPositiveButton("Genera PDF", (d, w) ->
                        generateRiepilogoMensile(mesPicker.getValue(), annoPicker.getValue()))
                .setNegativeButton("Annulla", null)
                .show();
    }

    private void generateRiepilogoMensile(int mese, int anno) {
        if (currentGrossista == null) {
            Toast.makeText(this, "Dati grossista non disponibili", Toast.LENGTH_SHORT).show();
            return;
        }

        // Calcola l'intervallo di date del mese selezionato
        Calendar inizio = Calendar.getInstance();
        inizio.set(anno, mese - 1, 1, 0, 0, 0);
        inizio.set(Calendar.MILLISECOND, 0);

        Calendar fine = Calendar.getInstance();
        fine.set(anno, mese - 1, inizio.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59);
        fine.set(Calendar.MILLISECOND, 999);

        Snackbar.make(binding.getRoot(), "Generazione PDF in corso…", Snackbar.LENGTH_SHORT).show();

        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<InterventoEntity> interventi = AppDatabase.getDatabase(this)
                    .interventoDao()
                    .getInterventiMensiliSync(grossistaId, inizio.getTimeInMillis(), fine.getTimeInMillis());

            if (interventi.isEmpty()) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Nessun intervento nel mese selezionato", Toast.LENGTH_SHORT).show());
                return;
            }

            PdfGenerator.generateMonthlySummary(this, currentGrossista, mese, anno, interventi,
                    new PdfGenerator.PdfCallback() {
                        @Override
                        public void onSuccess(String filePath) {
                            runOnUiThread(() -> {
                                Snackbar snack = Snackbar.make(binding.getRoot(),
                                        "PDF salvato in Download/GestioneInterventi/PDF/",
                                        Snackbar.LENGTH_LONG);
                                snack.setAction("Apri", v -> openPdf(filePath));
                                snack.show();
                            });
                        }
                        @Override
                        public void onError(String errorMessage) {
                            runOnUiThread(() -> Toast.makeText(GrossistaInterventoActivity.this,
                                    "Errore: " + errorMessage, Toast.LENGTH_LONG).show());
                        }
                    });
        });
    }

    private void openPdf(String filePath) {
        try {
            android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
                    this, getPackageName() + ".fileprovider", new java.io.File(filePath));
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, getString(R.string.pdf_nessuna_app), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
