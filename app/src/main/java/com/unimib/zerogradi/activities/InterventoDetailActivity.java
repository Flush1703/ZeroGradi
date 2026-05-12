package com.unimib.zerogradi.activities;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.google.android.material.chip.Chip;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.unimib.zerogradi.R;
import com.unimib.zerogradi.adapters.MaterialeUtilizzatoAdapter;
import com.unimib.zerogradi.database.entities.GrossistaEntity;
import com.unimib.zerogradi.database.entities.InterventoEntity;
import com.unimib.zerogradi.database.entities.LocaleEntity;
import com.unimib.zerogradi.database.entities.MaterialeEntity;
import com.unimib.zerogradi.database.entities.MaterialeUtilizzatoEntity;
import com.unimib.zerogradi.databinding.ActivityInterventoDetailBinding;
import com.unimib.zerogradi.databinding.DialogMaterialeBinding;
import com.unimib.zerogradi.database.AppDatabase;
import com.unimib.zerogradi.utils.PdfGenerator;
import com.unimib.zerogradi.viewmodels.GrossistaViewModel;
import com.unimib.zerogradi.viewmodels.InterventoViewModel;
import com.unimib.zerogradi.viewmodels.LocaleViewModel;
import com.unimib.zerogradi.viewmodels.MaterialeViewModel;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Activity per la creazione e modifica di un Intervento Tecnico
 */
public class InterventoDetailActivity extends AppCompatActivity {

    public static final String EXTRA_INTERVENTO_ID = "intervento_id";
    public static final String EXTRA_GROSSISTA_ID = "grossista_id";
    private static final long ID_NEW = -1;
    private static final int REQUEST_FIRMA = 1001;

    private ActivityInterventoDetailBinding binding;
    private InterventoViewModel interventoViewModel;
    private GrossistaViewModel grossistaViewModel;
    private MaterialeViewModel materialeViewModel;
    private LocaleViewModel localeViewModel;

    private long interventoId = ID_NEW;
    private long grossistaId;
    private InterventoEntity currentIntervento;
    private GrossistaEntity currentGrossista;

    private long selectedDate;
    private String selectedOra;
    private MaterialeUtilizzatoAdapter materialeAdapter;
    private List<MaterialeEntity> catalogoMateriali;
    private List<LocaleEntity> localiList = new java.util.ArrayList<>();
    private Long selectedLocaleId = null;

    public static Intent newIntent(Context context, long grossistaId) {
        Intent intent = new Intent(context, InterventoDetailActivity.class);
        intent.putExtra(EXTRA_GROSSISTA_ID, grossistaId);
        return intent;
    }

    public static Intent editIntent(Context context, long interventoId, long grossistaId) {
        Intent intent = new Intent(context, InterventoDetailActivity.class);
        intent.putExtra(EXTRA_INTERVENTO_ID, interventoId);
        intent.putExtra(EXTRA_GROSSISTA_ID, grossistaId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityInterventoDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        interventoId = getIntent().getLongExtra(EXTRA_INTERVENTO_ID, ID_NEW);
        grossistaId = getIntent().getLongExtra(EXTRA_GROSSISTA_ID, ID_NEW);

        interventoViewModel = new ViewModelProvider(this).get(InterventoViewModel.class);
        grossistaViewModel = new ViewModelProvider(this).get(GrossistaViewModel.class);
        materialeViewModel = new ViewModelProvider(this).get(MaterialeViewModel.class);
        localeViewModel = new ViewModelProvider(this).get(LocaleViewModel.class);

        setupRecyclerView();
        setupDateTimePickers();
        setupMaterialiButtons();
        setupStatoChip();
        setupFirmaButton();
        setupPdfButton();
        setupLocaleDropdown();

        // Inizializza data con oggi
        selectedDate = System.currentTimeMillis();
        updateDateDisplay();

        if (interventoId != ID_NEW) {
            getSupportActionBar().setTitle("Modifica Intervento");
            loadIntervento();
        } else {
            getSupportActionBar().setTitle("Nuovo Intervento");
        }

        // Carica dati grossista per riferimento
        grossistaViewModel.getGrossistaById(grossistaId).observe(this, g -> {
            currentGrossista = g;
            if (g != null) {
                binding.tvGrossistaName.setText(g.getNomeAttivita());
            }
        });

        // Osserva catalogo materiali
        materialeViewModel.materialiList.observe(this, materiali -> {
            catalogoMateriali = materiali;
            rebuildMaterialiButtons(materiali);
        });

        binding.fabSalva.setOnClickListener(v -> saveIntervento());
    }

    private void setupRecyclerView() {
        materialeAdapter = new MaterialeUtilizzatoAdapter(
                m -> showEditMaterialeDialog(m),
                m -> confirmDeleteMateriale(m)
        );
        binding.rvMaterialiUtilizzati.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMaterialiUtilizzati.setAdapter(materialeAdapter);
    }

    private void setupDateTimePickers() {
        binding.tvData.setOnClickListener(v -> {
            MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Seleziona data intervento")
                    .setSelection(selectedDate)
                    .build();
            datePicker.addOnPositiveButtonClickListener(selection -> {
                selectedDate = selection;
                updateDateDisplay();
            });
            datePicker.show(getSupportFragmentManager(), "DATE_PICKER");
        });

        binding.tvOra.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            MaterialTimePicker timePicker = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_24H)
                    .setHour(cal.get(Calendar.HOUR_OF_DAY))
                    .setMinute(cal.get(Calendar.MINUTE))
                    .setTitleText("Seleziona ora")
                    .build();
            timePicker.addOnPositiveButtonClickListener(v2 -> {
                selectedOra = String.format(Locale.getDefault(), "%02d:%02d",
                        timePicker.getHour(), timePicker.getMinute());
                binding.tvOra.setText(selectedOra);
            });
            timePicker.show(getSupportFragmentManager(), "TIME_PICKER");
        });
    }

    private void updateDateDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        binding.tvData.setText(sdf.format(new Date(selectedDate)));
    }

    private void setupStatoChip() {
        binding.chipStato.setOnCheckedChangeListener((chip, isChecked) -> {
            binding.chipStato.setText(isChecked ? "Completato" : "Da completare");
        });
    }

    private void setupMaterialiButtons() {
        // Il bottone per aggiungere materiale personalizzato
        binding.btnAggiungiMateriale.setOnClickListener(v -> showAddCustomMaterialeDialog());
    }

    /**
     * Crea dinamicamente i pulsanti per ogni materiale nel catalogo
     */
    private void rebuildMaterialiButtons(List<MaterialeEntity> materiali) {
        binding.chipGroupMateriali.removeAllViews();
        if (materiali == null) return;

        for (MaterialeEntity m : materiali) {
            Chip chip = new Chip(this);
            chip.setText(m.getNome());
            chip.setCheckable(false);
            chip.setClickable(true);
            chip.setChipIconResource(R.drawable.ic_add);
            chip.setChipBackgroundColorResource(R.color.chip_background);
            chip.setTextColor(getColorStateList(R.color.chip_text));
            chip.setTag(m);
            chip.setOnClickListener(vv -> showMaterialeQuantitaDialog((MaterialeEntity) vv.getTag()));
            binding.chipGroupMateriali.addView(chip);
        }
    }

    /**
     * Dialog per inserire quantità e misura di un materiale
     */
    private void showMaterialeQuantitaDialog(MaterialeEntity materiale) {
        DialogMaterialeBinding dialogBinding = DialogMaterialeBinding.inflate(getLayoutInflater());
        dialogBinding.tvNomeMateriale.setText(materiale.getNome());

        // Mostra campo misura solo se richiesto
        if (materiale.isRichiede_misura()) {
            dialogBinding.tilMisura.setVisibility(View.VISIBLE);
            dialogBinding.tilMisura.setHint("Misura (" + materiale.getUnitaMisura() + ")");
        } else {
            dialogBinding.tilMisura.setVisibility(View.GONE);
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Aggiungi " + materiale.getNome())
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Aggiungi", (d, w) -> {
                    String qtaStr = dialogBinding.etQuantita.getText().toString().trim();
                    int qta = TextUtils.isEmpty(qtaStr) ? 1 : Integer.parseInt(qtaStr);
                    String misura = dialogBinding.etMisura.getText().toString().trim();
                    String note = dialogBinding.etNote.getText().toString().trim();

                    if (interventoId != ID_NEW) {
                        saveMaterialeUtilizzato(materiale.getId(), materiale.getNome(), qta, misura, note, -1);
                    } else {
                        // Salva prima l'intervento, poi il materiale
                        Toast.makeText(this, "Salva prima l'intervento per aggiungere materiali", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    private void showEditMaterialeDialog(MaterialeUtilizzatoEntity m) {
        DialogMaterialeBinding dialogBinding = DialogMaterialeBinding.inflate(getLayoutInflater());
        dialogBinding.tvNomeMateriale.setText(m.getNomeMateriale());
        dialogBinding.etQuantita.setText(String.valueOf(m.getQuantita()));
        if (m.getMisura() != null) dialogBinding.etMisura.setText(m.getMisura());
        if (m.getNote() != null) dialogBinding.etNote.setText(m.getNote());

        new MaterialAlertDialogBuilder(this)
                .setTitle("Modifica " + m.getNomeMateriale())
                .setView(dialogBinding.getRoot())
                .setPositiveButton("Salva", (d, w) -> {
                    String qtaStr = dialogBinding.etQuantita.getText().toString().trim();
                    m.setQuantita(TextUtils.isEmpty(qtaStr) ? 1 : Integer.parseInt(qtaStr));
                    m.setMisura(dialogBinding.etMisura.getText().toString().trim());
                    m.setNote(dialogBinding.etNote.getText().toString().trim());
                    interventoViewModel.updateMaterialeUtilizzato(m);
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    private void confirmDeleteMateriale(MaterialeUtilizzatoEntity m) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Rimuovi materiale")
                .setMessage("Rimuovere " + m.getNomeMateriale() + " dall'intervento?")
                .setPositiveButton("Rimuovi", (d, w) ->
                        interventoViewModel.deleteMaterialeUtilizzato(m.getId())
                )
                .setNegativeButton("Annulla", null)
                .show();
    }

    private void saveMaterialeUtilizzato(long materialeId, String nome, int qta, String misura, String note, long existingId) {
        MaterialeUtilizzatoEntity m = new MaterialeUtilizzatoEntity();
        if (existingId > 0) m.setId(existingId);
        m.setInterventoId(interventoId);
        m.setMaterialeId(materialeId);
        m.setNomeMateriale(nome);
        m.setQuantita(qta);
        m.setMisura(misura);
        m.setNote(note);
        interventoViewModel.insertMaterialeUtilizzato(m);
        Snackbar.make(binding.getRoot(), nome + " aggiunto", Snackbar.LENGTH_SHORT).show();
    }

    private void showAddCustomMaterialeDialog() {
        // Apre la gestione materiali
        // In alternativa, dialog semplice per aggiungere al volo
        Toast.makeText(this, "Gestisci materiali dalla sezione Impostazioni", Toast.LENGTH_SHORT).show();
    }

    private void setupFirmaButton() {
        binding.btnFirma.setOnClickListener(v -> {
            if (interventoId == ID_NEW) {
                Toast.makeText(this, "Salva prima l'intervento", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = FirmaActivity.newIntent(this, interventoId);
            startActivityForResult(intent, REQUEST_FIRMA);
        });
    }

    private void setupPdfButton() {
        binding.btnGeneraPdf.setOnClickListener(v -> {
            if (interventoId == ID_NEW || currentGrossista == null) {
                Toast.makeText(this, "Salva prima l'intervento", Toast.LENGTH_SHORT).show();
                return;
            }
            generatePdf();
        });
    }

    private void setupLocaleDropdown() {
        localeViewModel.localiList.observe(this, locali -> {
            localiList = locali != null ? locali : new java.util.ArrayList<>();
            List<String> nomi = new java.util.ArrayList<>();
            nomi.add("— Nessuno —");
            for (LocaleEntity l : localiList) nomi.add(l.getNome());

            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_dropdown_item_1line, nomi);
            AutoCompleteTextView actv = binding.actvLocale;
            actv.setAdapter(adapter);

            // Ripristina selezione se stiamo modificando un intervento esistente
            if (currentIntervento != null && currentIntervento.getLocaleId() != null) {
                for (int i = 0; i < localiList.size(); i++) {
                    if (localiList.get(i).getId() == currentIntervento.getLocaleId()) {
                        actv.setText(localiList.get(i).getNome(), false);
                        selectedLocaleId = currentIntervento.getLocaleId();
                        break;
                    }
                }
            }

            actv.setOnItemClickListener((parent, view, position, id) -> {
                if (position == 0) {
                    selectedLocaleId = null;
                } else {
                    selectedLocaleId = localiList.get(position - 1).getId();
                }
            });
        });
    }

    private void generatePdf() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnGeneraPdf.setEnabled(false);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            InterventoEntity intervento = interventoViewModel.getInterventoByIdSync(interventoId);
            List<MaterialeUtilizzatoEntity> materiali = interventoViewModel.getMaterialiByInterventoSync(interventoId);

            PdfGenerator.generatePdf(this, currentGrossista, intervento, materiali, new PdfGenerator.PdfCallback() {
                @Override
                public void onSuccess(String filePath) {
                    runOnUiThread(() -> {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.btnGeneraPdf.setEnabled(true);
                        interventoViewModel.updatePdfPath(interventoId, filePath);
                        showPdfSuccessDialog(filePath);
                    });
                }

                @Override
                public void onError(String errorMessage) {
                    runOnUiThread(() -> {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.btnGeneraPdf.setEnabled(true);
                        Snackbar.make(binding.getRoot(), "Errore: " + errorMessage, Snackbar.LENGTH_LONG).show();
                    });
                }
            });
        });
    }

    private void showPdfSuccessDialog(String filePath) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("PDF Generato")
                .setMessage("PDF salvato in:\n" + filePath)
                .setPositiveButton("Apri", (d, w) -> openPdf(filePath))
                .setNeutralButton("Condividi", (d, w) -> sharePdf(filePath))
                .setNegativeButton("Chiudi", null)
                .show();
    }

    private void openPdf(String filePath) {
        try {
            File file = new File(filePath);
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Apri PDF"));
        } catch (Exception e) {
            Toast.makeText(this, "Nessuna app per aprire PDF", Toast.LENGTH_SHORT).show();
        }
    }

    private void sharePdf(String filePath) {
        try {
            File file = new File(filePath);
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/pdf");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Condividi PDF"));
        } catch (Exception e) {
            Toast.makeText(this, "Errore condivisione", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadIntervento() {
        binding.progressBar.setVisibility(View.VISIBLE);
        interventoViewModel.getInterventoById(interventoId).observe(this, intervento -> {
            if (intervento != null) {
                currentIntervento = intervento;
                populateForm(intervento);
            }
            binding.progressBar.setVisibility(View.GONE);
        });

        // Osserva materiali dell'intervento
        interventoViewModel.getMaterialiByIntervento(interventoId).observe(this, materiali -> {
            materialeAdapter.submitList(materiali);
            binding.tvMaterialiEmpty.setVisibility(materiali.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void populateForm(InterventoEntity i) {
        selectedDate = i.getDataIntervento();
        updateDateDisplay();
        if (i.getOraIntervento() != null) {
            selectedOra = i.getOraIntervento();
            binding.tvOra.setText(selectedOra);
        }
        if (i.getTecnico() != null) binding.etTecnico.setText(i.getTecnico());
        if (i.getDescrizione() != null) binding.etDescrizione.setText(i.getDescrizione());
        if (i.getProblemaRiscontrato() != null) binding.etProblema.setText(i.getProblemaRiscontrato());
        if (i.getSoluzioneApplicata() != null) binding.etSoluzione.setText(i.getSoluzioneApplicata());
        if (i.getNoteFinali() != null) binding.etNote.setText(i.getNoteFinali());
        binding.chipStato.setChecked(i.isCompletato());
        binding.chipStato.setText(i.isCompletato() ? "Completato" : "Da completare");

        // Mostra firma se presente
        if (i.getFirmaPath() != null && !i.getFirmaPath().isEmpty()) {
            binding.tvFirmaStatus.setText("Firma presente ✓");
            binding.tvFirmaStatus.setTextColor(getColor(R.color.color_success));
        }
    }

    private void saveIntervento() {
        String tecnico = binding.etTecnico.getText().toString().trim();
        String descrizione = binding.etDescrizione.getText().toString().trim();

        if (TextUtils.isEmpty(descrizione)) {
            binding.tilDescrizione.setError("Inserire una descrizione");
            return;
        }
        binding.tilDescrizione.setError(null);

        InterventoEntity i = currentIntervento != null ? currentIntervento : new InterventoEntity();
        i.setGrossistaId(grossistaId);
        i.setDataIntervento(selectedDate);
        i.setOraIntervento(selectedOra);
        i.setTecnico(tecnico);
        i.setDescrizione(descrizione);
        i.setProblemaRiscontrato(binding.etProblema.getText().toString().trim());
        i.setSoluzioneApplicata(binding.etSoluzione.getText().toString().trim());
        i.setNoteFinali(binding.etNote.getText().toString().trim());
        i.setLocaleId(selectedLocaleId);
        i.setStato(binding.chipStato.isChecked() ? "completato" : "da_completare");

        binding.progressBar.setVisibility(View.VISIBLE);

        if (interventoId == ID_NEW) {
            interventoViewModel.insert(i, id -> runOnUiThread(() -> {
                interventoId = id;
                currentIntervento = i;
                currentIntervento.setId(id);
                binding.progressBar.setVisibility(View.GONE);
                binding.btnFirma.setEnabled(true);
                binding.btnGeneraPdf.setEnabled(true);
                Snackbar.make(binding.getRoot(), "Intervento salvato!", Snackbar.LENGTH_SHORT).show();
                // Osserva materiali ora che abbiamo l'ID
                interventoViewModel.getMaterialiByIntervento(id).observe(this, materiali -> {
                    materialeAdapter.submitList(materiali);
                    binding.tvMaterialiEmpty.setVisibility(materiali.isEmpty() ? View.VISIBLE : View.GONE);
                });
            }));
        } else {
            interventoViewModel.update(i);
            binding.progressBar.setVisibility(View.GONE);
            Snackbar.make(binding.getRoot(), "Intervento aggiornato!", Snackbar.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_FIRMA && resultCode == RESULT_OK) {
            String firmaPath = data.getStringExtra(FirmaActivity.EXTRA_FIRMA_PATH);
            if (firmaPath != null) {
                interventoViewModel.updateFirmaPath(interventoId, firmaPath);
                binding.tvFirmaStatus.setText("Firma salvata ✓");
                binding.tvFirmaStatus.setTextColor(getColor(R.color.color_success));
                Snackbar.make(binding.getRoot(), "Firma cliente salvata", Snackbar.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (interventoId != ID_NEW) {
            getMenuInflater().inflate(R.menu.menu_detail, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Elimina Intervento")
                .setMessage("Eliminare questo intervento e tutti i suoi materiali?")
                .setPositiveButton("Elimina", (d, w) -> {
                    if (currentIntervento != null) {
                        interventoViewModel.delete(currentIntervento);
                    }
                    finish();
                })
                .setNegativeButton("Annulla", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}