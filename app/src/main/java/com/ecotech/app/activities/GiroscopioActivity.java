package com.ecotech.app.activities;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ecotech.app.R;

import java.util.Locale;

public class GiroscopioActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor giroscopio;
    private TextView txtStatus;
    private TextView txtEixoX;
    private TextView txtEixoY;
    private TextView txtEixoZ;
    private boolean sensorDisponivel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_giroscopio);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootGiroscopio), (view, insets) -> {
            Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            int padding = (int) (16 * getResources().getDisplayMetrics().density + 0.5f);
            view.setPadding(padding + barras.left, padding + barras.top,
                    padding + barras.right, padding + barras.bottom);
            return insets;
        });

        txtStatus = findViewById(R.id.txtStatusGiroscopio);
        txtEixoX = findViewById(R.id.txtEixoX);
        txtEixoY = findViewById(R.id.txtEixoY);
        txtEixoZ = findViewById(R.id.txtEixoZ);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        giroscopio = sensorManager == null
                ? null
                : sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        sensorDisponivel = giroscopio != null;

        if (sensorDisponivel) {
            txtStatus.setText("Giroscópio disponível. Os valores serão atualizados em tempo real.");
        } else {
            txtStatus.setText("Este dispositivo não possui um giroscópio disponível.");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorDisponivel && sensorManager != null) {
            boolean registrado = sensorManager.registerListener(
                    this,
                    giroscopio,
                    SensorManager.SENSOR_DELAY_UI
            );
            if (!registrado) {
                txtStatus.setText("Não foi possível iniciar a leitura do giroscópio.");
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent evento) {
        if (evento.sensor.getType() != Sensor.TYPE_GYROSCOPE || evento.values.length < 3) {
            return;
        }
        txtEixoX.setText(String.format(Locale.getDefault(), "Eixo X: %.3f rad/s", evento.values[0]));
        txtEixoY.setText(String.format(Locale.getDefault(), "Eixo Y: %.3f rad/s", evento.values[1]));
        txtEixoZ.setText(String.format(Locale.getDefault(), "Eixo Z: %.3f rad/s", evento.values[2]));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        if (sensor.getType() == Sensor.TYPE_GYROSCOPE && sensorDisponivel) {
            txtStatus.setText("Leitura do giroscópio em tempo real (rad/s).");
        }
    }

    @Override
    protected void onPause() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        super.onPause();
    }
}
