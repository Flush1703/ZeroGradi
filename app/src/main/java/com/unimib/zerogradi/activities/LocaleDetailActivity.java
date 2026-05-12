package com.unimib.zerogradi.activities;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.unimib.zerogradi.R;
import com.unimib.zerogradi.database.entities.LocaleEntity;
import com.unimib.zerogradi.databinding.ActivityLocaleDetailBinding;
import com.unimib.zerogradi.viewmodels.LocaleViewModel;

public class LocaleDetailActivity extends AppCompatActivity {

    public static final String EXTRA_LOCALE_ID = "locale_id";
    private static final long ID_NEW = -1;

    private ActivityLocaleDetailBinding binding;
    private LocaleViewModel viewModel;
    private long localeId = ID_NEW;
    private LocaleEntity currentLocale;

    public static Intent newIntent(Context context) {
        return new Intent(context, LocaleDetailActivity.class);
    }

    public static Intent editIntent(Context context, long localeId) {
        Intent intent = new Intent(context, LocaleDetailActivity.class);
        intent.putExtra(EXTRA_LOCALE_ID, localeId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLocaleDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        viewModel = new ViewModelProvider(this).get(LocaleViewModel.class);

        localeId = getIntent().getLongExtra(EXTRA_LOCALE_ID, ID_NEW);

        if (localeId != ID_NEW) {
            getSupportActionBar().setTitle("Modifica Locale");
            loadLocale();
        } else {
            getSupportActionBar().setTitle("Nuovo Locale");
        }

        binding.fabSalva.setOnClickListener(v -> saveLocale());
    }

    private void loadLocale() {
        binding.progressBar.setVisibility(View.VISIBLE);
        viewModel.getLocaleById(localeId).observe(this, locale -> {
            if (locale != null) {
                currentLocale = locale;
                binding.etNome.setText(locale.getNome());
                if (locale.getIndirizzo() != null) binding.etIndirizzo.setText(locale.getIndirizzo());
                if (locale.getNote() != null) binding.etNote.setText(locale.getNote());
            }
            binding.progressBar.setVisibility(View.GONE);
        });
    }

    private void saveLocale() {
        String nome = binding.etNome.getText().toString().trim();
        if (TextUtils.isEmpty(nome)) {
            binding.tilNome.setError("Campo obbligatorio");
            binding.etNome.requestFocus();
            return;
        }
        binding.tilNome.setError(null);

        LocaleEntity locale = currentLocale != null ? currentLocale : new LocaleEntity();
        locale.setNome(nome);
        locale.setIndirizzo(binding.etIndirizzo.getText().toString().trim());
        locale.setNote(binding.etNote.getText().toString().trim());

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.fabSalva.setEnabled(false);

        if (localeId == ID_NEW) {
            viewModel.insert(locale, id -> runOnUiThread(() -> {
                Toast.makeText(this, "Locale salvato!", Toast.LENGTH_SHORT).show();
                finish();
            }));
        } else {
            viewModel.update(locale);
            Toast.makeText(this, "Locale aggiornato!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (localeId != ID_NEW) {
            getMenuInflater().inflate(R.menu.menu_detail, menu);
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Elimina Locale")
                    .setMessage("Eliminare questo locale?")
                    .setPositiveButton("Elimina", (d, w) -> {
                        viewModel.deleteById(localeId);
                        Snackbar.make(binding.getRoot(), "Locale eliminato", Snackbar.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Annulla", null)
                    .setIcon(R.drawable.ic_delete)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
