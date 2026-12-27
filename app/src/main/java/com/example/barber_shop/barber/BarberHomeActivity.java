package com.example.barber_shop.barber;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.barber_shop.AppointmentAdapter;
import com.example.barber_shop.R;
import com.example.barber_shop.model.Appointment;
import com.example.barber_shop.network.HttpHandler;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class
BarberHomeActivity extends AppCompatActivity {
    private static final String APPOINTMENTS_URL = "http://10.0.2.2/barberA_api/get_appointments.php";

    private ListView appointmentsList;
    private final ArrayList<Appointment> appointments = new ArrayList<>();
    private AppointmentAdapter appointmentAdapter;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_barber_home);

        appointmentsList = findViewById(R.id.appointmentsList);
        appointmentAdapter = new AppointmentAdapter(this, appointments);
        appointmentsList.setAdapter(appointmentAdapter);
        appointmentsList.setEmptyView(findViewById(R.id.tvEmptyAppointments));
        appointmentsList.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("appointment", appointments.get(position));
            startActivity(intent);
        });
        SharedPreferences preferences = getSharedPreferences("barber_session", MODE_PRIVATE);
        userId = preferences.getInt("user_id", 0);

        findViewById(R.id.btnNewAppointment).setOnClickListener(view ->
                startActivity(new Intent(this, NewAppoitmentActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAppointments();
    }

    private void loadAppointments() {
        if (userId <= 0) {
            showEmpty("Please log in again");
            return;
        }

        Map<String, String> body = new HashMap<>();
        body.put("user_id", String.valueOf(userId));
        new Thread(() -> {
            String response = new HttpHandler().makeJsonPostCall(APPOINTMENTS_URL, body);
            runOnUiThread(() -> displayAppointments(response));
        }).start();
    }

    private void displayAppointments(String response) {
        appointments.clear();
        if (response == null) {
            showEmpty("Could not load appointments");
            return;
        }

        try {
            JSONObject json = new JSONObject(response);
            if (!json.optBoolean("success", false)) {
                showEmpty(json.optString("message", "Could not load appointments"));
                return;
            }

            JSONArray data = json.getJSONArray("data");
            if (data.length() == 0) {
                showEmpty("No appointments yet");
                return;
            }
            for (int i = 0; i < data.length(); i++) {
                JSONObject item = data.getJSONObject(i);
                appointments.add(new Appointment(
                        item.getInt("id"),
                        item.getString("client_name"),
                        item.getString("client_phone"),
                        item.getString("service"),
                        item.getDouble("price"),
                        item.getInt("duration_min"),
                        item.getString("appointment_date"),
                        item.getString("appointment_time"),
                        item.getString("status")
                ));
            }
            appointmentAdapter.notifyDataSetChanged();
        } catch (Exception ignored) {
            showEmpty("Invalid server response");
        }
    }

    private void showEmpty(String message) {
        ((TextView) findViewById(R.id.tvEmptyAppointments)).setText(message);
        appointmentAdapter.notifyDataSetChanged();
    }
}