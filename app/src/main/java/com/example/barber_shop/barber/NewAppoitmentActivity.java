package com.example.barber_shop.barber;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.barber_shop.R;
import com.example.barber_shop.model.Service;
import com.example.barber_shop.network.HttpHandler;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class NewAppoitmentActivity extends AppCompatActivity {
    private static final String SERVICES_URL = "http://10.0.2.2/barberA_api/get_services.php";
    private static final String ADD_APPOINTMENT_URL = "http://10.0.2.2/barberA_api/add_appointment.php";

    private final Map<Integer, Service> servicesByViewId = new LinkedHashMap<>();
    private TextInputLayout tilClientName, tilClientPhone, tilDate, tilTime;
    private TextInputEditText etClientName, etClientPhone, etDate, etTime;
    private RadioGroup rgService;
    private TextView tvPrice, tvDuration;
    private Button btnSave;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_new_appoitment);

        tilClientName = findViewById(R.id.tilClientName);
        tilClientPhone = findViewById(R.id.tilClientPhone);
        tilDate = findViewById(R.id.tilDate);
        tilTime = findViewById(R.id.tilTime);
        etClientName = findViewById(R.id.etClientName);
        etClientPhone = findViewById(R.id.etClientPhone);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        rgService = findViewById(R.id.rgService);
        tvPrice = findViewById(R.id.tvPrice);
        tvDuration = findViewById(R.id.tvDuration);
        btnSave = findViewById(R.id.btnSave);

        SharedPreferences preferences = getSharedPreferences("barber_session", MODE_PRIVATE);
        userId = preferences.getInt("user_id", 0);
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        rgService.setOnCheckedChangeListener((group, checkedId) -> showSelectedService(checkedId));
        btnSave.setOnClickListener(view -> saveAppointment());

        if (userId <= 0) {
            Toast.makeText(this, "Please log in again", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        loadServices();
    }

    private void loadServices() {
        btnSave.setEnabled(false);
        Map<String, String> body = new HashMap<>();
        body.put("user_id", String.valueOf(userId));
        new Thread(() -> {
            String response = new HttpHandler().makeJsonPostCall(SERVICES_URL, body);
            runOnUiThread(() -> displayServices(response));
        }).start();
    }

    private void displayServices(String response) {
        if (response == null) {
            Toast.makeText(this, "Could not load services", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            JSONObject json = new JSONObject(response);
            if (!json.optBoolean("success", false)) {
                Toast.makeText(this, json.optString("message", "Could not load services"), Toast.LENGTH_LONG).show();
                return;
            }
            JSONArray data = json.getJSONArray("data");
            for (int i = 0; i < data.length(); i++) {
                JSONObject item = data.getJSONObject(i);
                Service service = new Service(item.getInt("id"), item.getString("name"),
                        item.getDouble("price"), item.getInt("duration_min"));
                RadioButton button = new RadioButton(this);
                int viewId = View.generateViewId();
                button.setId(viewId);
                button.setText(service.getName());
                button.setTextColor(0xFF26364B);
                button.setTextSize(14);
                button.setButtonTintList(android.content.res.ColorStateList.valueOf(0xFF858585));
                button.setGravity(android.view.Gravity.CENTER_VERTICAL);
                button.setPadding(8, 0, 8, 0);
                rgService.addView(button, new RadioGroup.LayoutParams(RadioGroup.LayoutParams.MATCH_PARENT, dpToPx(43)));
                servicesByViewId.put(viewId, service);
            }
            btnSave.setEnabled(data.length() > 0);
            if (data.length() == 0) {
                Toast.makeText(this, "No services are available", Toast.LENGTH_LONG).show();
            }
        } catch (Exception ignored) {
            Toast.makeText(this, "Invalid service response", Toast.LENGTH_LONG).show();
        }
    }

    private void showSelectedService(int checkedId) {
        Service service = servicesByViewId.get(checkedId);
        if (service == null) return;
        tvPrice.setText(String.format(Locale.US, "%.3f TND", service.getPrice()));
        tvDuration.setText(service.getDurationMin() + " min");
    }

    private void saveAppointment() {
        clearErrors();
        String clientName = valueOf(etClientName).trim();
        String clientPhone = valueOf(etClientPhone).trim();
        String date = valueOf(etDate).trim();
        String time = valueOf(etTime).trim();
        Service service = servicesByViewId.get(rgService.getCheckedRadioButtonId());

        if (clientName.length() < 2 || clientName.length() > 100) {
            tilClientName.setError("Client name must be 2 to 100 characters");
            return;
        }
        if (!clientPhone.matches("[0-9]{8}")) {
            tilClientPhone.setError("Client phone must be exactly 8 digits");
            return;
        }
        if (service == null) {
            Toast.makeText(this, "Please select a service", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!isExactFormat(date, "yyyy-MM-dd")) {
            tilDate.setError("Use YYYY-MM-DD, for example 2026-12-05");
            return;
        }
        if (!isExactFormat(time, "HH:mm")) {
            tilTime.setError("Use HH:mm, for example 15:30");
            return;
        }

        btnSave.setEnabled(false);
        Map<String, String> body = new HashMap<>();
        body.put("user_id", String.valueOf(userId));
        body.put("client_name", clientName);
        body.put("client_phone", clientPhone);
        body.put("service_id", String.valueOf(service.getId()));
        body.put("appointment_date", date);
        body.put("appointment_time", time);
        new Thread(() -> {
            String response = new HttpHandler().makeJsonPostCall(ADD_APPOINTMENT_URL, body);
            runOnUiThread(() -> handleSaveResponse(response));
        }).start();
    }

    private void handleSaveResponse(String response) {
        btnSave.setEnabled(true);
        if (response == null) {
            Toast.makeText(this, "Could not reach the server", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            JSONObject json = new JSONObject(response);
            String message = json.optString("message", "Could not save appointment");
            if (json.optBoolean("success", false)) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        } catch (Exception ignored) {
            Toast.makeText(this, "Invalid server response", Toast.LENGTH_LONG).show();
        }
    }

    private boolean isExactFormat(String value, String pattern) {
        SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
        format.setLenient(false);
        try {
            return format.format(format.parse(value)).equals(value);
        } catch (ParseException ignored) {
            return false;
        }
    }

    private void clearErrors() {
        tilClientName.setError(null);
        tilClientPhone.setError(null);
        tilDate.setError(null);
        tilTime.setError(null);
    }

    private String valueOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
