package com.example.barber_shop.barber;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.barber_shop.R;
import com.example.barber_shop.model.Appointment;
import com.example.barber_shop.network.HttpHandler;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DetailActivity extends AppCompatActivity {
    private static final int EDIT_REQUEST = 1001;
    private static final String DELETE_URL = "http://10.0.2.2/barberA_api/delete_appointment.php";

    private Appointment appointment;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);

        appointment = (Appointment) getIntent().getSerializableExtra("appointment");
        userId = getSharedPreferences("barber_session", MODE_PRIVATE).getInt("user_id", 0);
        if (appointment == null || userId <= 0) {
            finish();
            return;
        }
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnEdit).setOnClickListener(view -> openEdit());
        findViewById(R.id.btnDelete).setOnClickListener(view -> confirmDelete());
        showAppointment();
    }

    private void showAppointment() {
        ((TextView) findViewById(R.id.tvStatus)).setText("● " + appointment.getStatus());
        ((TextView) findViewById(R.id.tvClientName)).setText(appointment.getClientName());
        ((TextView) findViewById(R.id.tvPhone)).setText(appointment.getClientPhone());
        ((TextView) findViewById(R.id.tvService)).setText(appointment.getService());
        ((TextView) findViewById(R.id.tvDateTime)).setText(
                appointment.getAppointmentDate() + "  " + appointment.getAppointmentTime());
        ((TextView) findViewById(R.id.tvPriceDuration)).setText(String.format(Locale.US,
                "%.3f TND • %d min", appointment.getPrice(), appointment.getDurationMin()));
    }

    private void openEdit() {
        Intent intent = new Intent(this, ModifyActivity.class);
        intent.putExtra("appointment", appointment);
        startActivityForResult(intent, EDIT_REQUEST);
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete appointment")
                .setMessage("Delete this appointment permanently?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> deleteAppointment())
                .show();
    }

    private void deleteAppointment() {
        Map<String, String> body = new HashMap<>();
        body.put("user_id", String.valueOf(userId));
        body.put("id", String.valueOf(appointment.getId()));
        new Thread(() -> {
            String response = new HttpHandler().makeJsonPostCall(DELETE_URL, body);
            runOnUiThread(() -> handleDeleteResponse(response));
        }).start();
    }

    private void handleDeleteResponse(String response) {
        try {
            JSONObject json = response == null ? null : new JSONObject(response);
            if (json != null && json.optBoolean("success", false)) {
                Toast.makeText(this, json.optString("message", "Appointment deleted"), Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
                return;
            }
            Toast.makeText(this, json == null ? "Could not reach the server" : json.optString("message", "Delete failed"), Toast.LENGTH_LONG).show();
        } catch (Exception ignored) {
            Toast.makeText(this, "Invalid server response", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDIT_REQUEST && resultCode == RESULT_OK) {
            setResult(RESULT_OK);
            finish();
        }
    }
}
