package com.unimib.zerogradi.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.snackbar.Snackbar;
import com.unimib.zerogradi.R;
import com.unimib.zerogradi.database.entities.GrossistaEntity;
import com.unimib.zerogradi.databinding.ActivityGrossistaDetailBinding;
import com.unimib.zerogradi.viewmodels.GrossistaViewModel;

/**
 * Activity per la creazione e modifica di un Grossista
 */
public class GrossistaDetailActivity extends AppCompatActivity {

    public static final String EXTRA_GROSSISTA_ID = "grossista_id";
    private static final long ID_NEW = -1;

    private ActivityGrossistaDetailBinding binding;
    private GrossistaViewModel viewModel;
    private long grossistaId = ID_NEW;
    private GrossistaEntity currentGrossista;

    public static Intent newIntent(Context context) {
        return new Intent(context, GrossistaDetailActivity.class);
    }

    public static Intent editIntent(Context context, long grossistaId) {
        Intent intent = new Intent(context, GrossistaDetailActivity.class);
        intent.putExtra(EXTRA_GROSSISTA_ID, grossistaId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGrossistaDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Toolbar
        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // ViewModel
        viewModel = new ViewModelProvider(this).get(GrossistaViewModel.class);

        // Controlla se modifica o creazione
        grossistaId = getIntent().getLongExtra(EXTRA_GROSSISTA_ID, ID_NEW);
        boolean isEdit = grossistaId != ID_NEW;

        if (isEdit) {
            getSupportActionBar().setTitle("Modifica Grossista");
            loadGrossista();
        } else {
            getSupportActionBar().setTitle("Nuovo Grossista");
        }

        // FAB Salva
        binding.fabSalva.setOnClickListener(v -> saveGrossista());
    }

    private void loadGrossista() {
        binding.progressBar.setVisibility(View.VISIBLE);
        viewModel.getGrossistaById(grossistaId).observe(this, grossista -> {
            if (grossista != null) {
                currentGrossista = grossista;
                populateForm(grossista);
            }
            binding.progressBar.setVisibility(View.GONE);
        });
    }

    private void populateForm(GrossistaEntity g) {
        binding.etNomeAttivita.setText(g.getNomeAttivita());
        binding.etCitta.setText(g.getCitta());
    }

    private void saveGrossista() {
        String nome = binding.etNomeAttivita.getText().toString().trim();
        if (TextUtils.isEmpty(nome)) {
            binding.tilNomeAttivita.setError("Campo obbligatorio");
            binding.etNomeAttivita.requestFocus();
            return;
        }
        binding.tilNomeAttivita.setError(null);

        GrossistaEntity g = currentGrossista != null ? currentGrossista : new GrossistaEntity();
        g.setNomeAttivita(nome);
        g.setCitta(binding.etCitta.getText().toString().trim());

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.fabSalva.setEnabled(false);

        if (grossistaId == ID_NEW) {
            viewModel.insert(g, id -> runOnUiThread(() -> {
                binding.progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Grossista salvato!", Toast.LENGTH_SHORT).show();
                finish();
            }));
        } else {
            viewModel.update(g);
            binding.progressBar.setVisibility(View.GONE);
            Toast.makeText(this, "Grossista aggiornato!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (grossistaId != ID_NEW) {
            getMenuInflater().inflate(R.menu.menu_detail, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            showDeleteConfirmation();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Elimina Grossista")
                .setMessage("Eliminando questo grossista verranno eliminati anche tutti i suoi interventi. Continuare?")
                .setPositiveButton("Elimina", (d, w) -> {
                    viewModel.deleteById(grossistaId);
                    Snackbar.make(binding.getRoot(), "Grossista eliminato", Snackbar.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Annulla", null)
                .setIcon(R.drawable.ic_delete)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}