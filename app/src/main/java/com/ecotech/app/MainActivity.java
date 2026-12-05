
package com.ecotech.app;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ecotech.app.activities.EquipamentosActivity;
import com.ecotech.app.activities.FotografiasActivity;
import com.ecotech.app.activities.LocalizacaoActivity;
import com.ecotech.app.activities.MicrofoneActivity;
import com.ecotech.app.activities.GiroscopioActivity;
import com.ecotech.app.activities.InternetActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Acessar o gerenciamento de equipamentos
        findViewById(R.id.cardEquipamentos).setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    EquipamentosActivity.class
            );

            startActivity(intent);
        });

        findViewById(R.id.cardFotografias).setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    FotografiasActivity.class
            ));
        });

        findViewById(R.id.cardLocalizacao).setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    LocalizacaoActivity.class
            ));
        });

        findViewById(R.id.cardMicrofone).setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    MicrofoneActivity.class
            ));
        });

        findViewById(R.id.cardGiroscopio).setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    GiroscopioActivity.class
            ));
        });

        findViewById(R.id.cardInternet).setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    InternetActivity.class
            ));
        });
    }
}
