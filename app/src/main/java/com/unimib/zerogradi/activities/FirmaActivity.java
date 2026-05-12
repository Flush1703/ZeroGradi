package com.unimib.zerogradi.activities;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.snackbar.Snackbar;
import com.unimib.zerogradi.R;
import com.unimib.zerogradi.databinding.ActivityFirmaBinding;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Activity in landscape per la firma del cliente
 * Canvas touch ottimizzato per firma digitale
 */
public class FirmaActivity extends AppCompatActivity {

    public static final String EXTRA_INTERVENTO_ID = "intervento_id";
    public static final String EXTRA_FIRMA_PATH = "firma_path";
    private static final String FIRMA_FOLDER = "GestioneInterventi/firme";

    private ActivityFirmaBinding binding;
    private long interventoId;

    public static Intent newIntent(Context context, long interventoId) {
        Intent intent = new Intent(context, FirmaActivity.class);
        intent.putExtra(EXTRA_INTERVENTO_ID, interventoId);
        return intent;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFirmaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setTitle("Firma Cliente");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        interventoId = getIntent().getLongExtra(EXTRA_INTERVENTO_ID, -1);

        // Pulsante cancella firma
        binding.btnCancellaFirma.setOnClickListener(v -> {
            binding.firmaView.clearFirma();
            Snackbar.make(binding.getRoot(), "Firma cancellata", Snackbar.LENGTH_SHORT).show();
        });

        // Pulsante salva firma
        binding.btnSalvaFirma.setOnClickListener(v -> {
            if (!binding.firmaView.hasFirma()) {
                Snackbar.make(binding.getRoot(), "Disegna prima la firma", Snackbar.LENGTH_SHORT).show();
                return;
            }
            saveFirma();
        });
    }

    /**
     * Salva la firma come PNG nella cartella Download
     * (sopravvive alla disinstallazione dell'app)
     */
    private void saveFirma() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnSalvaFirma.setEnabled(false);

        new Thread(() -> {
            try {
                Bitmap bitmap = binding.firmaView.getFirmaBitmap();
                if (bitmap == null) {
                    runOnUiThread(() -> {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.btnSalvaFirma.setEnabled(true);
                        Toast.makeText(this, "Errore: firma non disponibile", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                // Salva nella cartella Download (pubblica, sopravvive disinstallazione)
                File firmaDir = new File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                        FIRMA_FOLDER
                );
                if (!firmaDir.exists()) firmaDir.mkdirs();

                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                        .format(new Date());
                String fileName = "firma_intervento_" + interventoId + "_" + timestamp + ".png";
                File firmaFile = new File(firmaDir, fileName);

                try (FileOutputStream fos = new FileOutputStream(firmaFile)) {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                    fos.flush();
                }

                String firmaPath = firmaFile.getAbsolutePath();

                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra(EXTRA_FIRMA_PATH, firmaPath);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                });

            } catch (IOException e) {
                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnSalvaFirma.setEnabled(true);
                    Snackbar.make(binding.getRoot(), "Errore salvataggio firma: " + e.getMessage(),
                            Snackbar.LENGTH_LONG).show();
                });
            }
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        setResult(RESULT_CANCELED);
        finish();
        return true;
    }
}