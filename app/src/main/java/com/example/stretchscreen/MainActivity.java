package com.example.stretchscreen;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;

public class MainActivity extends AppCompatActivity {

    private static final String STRETCH_SIZE = "1080x1800";
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnStretch = findViewById(R.id.btnStretch);
        Button btnReset = findViewById(R.id.btnReset);
        tvStatus = findViewById(R.id.tvStatus);

        updateStatus();

        btnStretch.setOnClickListener(v -> {
            String output = runShellWithOutput("wm size " + STRETCH_SIZE);
            if (output != null && !output.toLowerCase().contains("error") && !output.toLowerCase().contains("security")) {
                Toast.makeText(this, "Layar gepeng aktif (" + STRETCH_SIZE + ")", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Gagal ubah layar. Cek izin WRITE_SECURE_SETTINGS via ADB/Shizuku.", Toast.LENGTH_LONG).show();
            }
            updateStatus();
        });

        btnReset.setOnClickListener(v -> {
            String output = runShellWithOutput("wm size reset");
            if (output != null && !output.toLowerCase().contains("error")) {
                Toast.makeText(this, "Layar kembali normal", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Gagal reset layar", Toast.LENGTH_SHORT).show();
            }
            updateStatus();
        });
    }

    private void updateStatus() {
        if (tvStatus == null) return;
        String sizeInfo = runShellWithOutput("wm size");
        if (sizeInfo != null && !sizeInfo.trim().isEmpty()) {
            tvStatus.setText("Status layar:\n" + sizeInfo.trim());
        } else {
            tvStatus.setText("Status layar: tidak terbaca");
        }
    }

    private String runShellWithOutput(String command) {
        try {
            Process process = Runtime.getRuntime().exec("sh");
            DataOutputStream os = new DataOutputStream(process.getOutputStream());
            os.writeBytes(command + "\n");
            os.writeBytes("exit\n");
            os.flush();

            BufferedReader stdOut = new BufferedReader(new InputStreamReader(process.getInputStream()));
            BufferedReader stdErr = new BufferedReader(new InputStreamReader(process.getErrorStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = stdOut.readLine()) != null) {
                sb.append(line).append("\n");
            }
            while ((line = stdErr.readLine()) != null) {
                sb.append(line).append("\n");
            }

            process.waitFor();
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
