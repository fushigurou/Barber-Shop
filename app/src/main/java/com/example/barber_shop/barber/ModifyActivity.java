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
import com.example.barber_shop.model.Appointment;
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

public class ModifyActivity extends AppCompatActivity {
    private static final String SERVICES_URL = "http://10.0.2.2/barberA_api/get_services.php";
    private static final String EDIT_URL = "http://10.0.2.2/barberA_api/edit_appointment.php";

    private final Map<Integer, Service> servicesByViewId = new LinkedHashMap<>();
    private TextInputLayout tilClientName, tilClientPhone, tilDate, tilTime;
    private TextInputEditText etClientName, etClientPhone, etDate, etTime;
    private RadioGroup rgService, rgStatus;
    private TextView tvPrice, tvDuration;
    private Button btnSave;
    private Appointment appointment;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_modify);

        appointment = (Appointment) getIntent().getSerializableExtra("appointment");
        if (appointment == null) {
            finish();
            return;
        }
        userId = getSharedPreferences("barber_session", MODE_PRIVATE).getInt("user_id", 0);
        if (userId <= 0) {
            finish();
            return;
        }

        tilClientName = findViewById(R.id.tilClientName);
        tilClientPhone = findViewById(R.id.tilClientPhone);
        tilDate = findViewById(R.id.tilDate);
        tilTime = findViewById(R.id.tilTime);
        etClientName = findViewById(R.id.etClientName);
        etClientPhone = findViewById(R.id.etClientPhone);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        rgService = findViewById(R.id.rgService);
        rgStatus = findViewById(R.id.rgStatus);
        tvPrice = findViewById(R.id.tvPrice);
        tvDuration = findViewById(R.id.tvDuration);
        btnSave = findViewById(R.id.btnSave);

        etClientName.setText(appointment.getClientName());
        etClientPhone.setText(appointment.getClientPhone());
        etDate.setText(appointment.getAppointmentDate());
        etTime.setText(appointment.getAppointmentTime());
        rgStatus.check("done".equals(appointment.getStatus()) ? R.id.rbDone : R.id.rbScheduled);
        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        rgService.setOnCheckedChangeListener((group, checkedId) -> displaySelectedService(checkedId));
        btnSave.setOnClickListener(view -> updateAppointment());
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
            rgService.removeAllViews();
            JSONArray data = json.getJSONArray("data");
            for (int i = 0; i < data.length(); i++) {
                JSONObject item = data.getJSONObject(i);
                Service service = new Service(item.getInt("id"), item.getString("name"),
                        item.getDouble("price"), item.getInt("duration_min"));
                RadioButton button = new RadioButton(this);
                int viewId = View.generateViewId();
                button.setId(viewId);
                button.setText(service.getName());
                button.setTextColor(0xFF263445);
                button.setTextSize(14);
                button.setButtonTintList(android.content.res.ColorStateList.valueOf(0xFF1B2A40));
                button.setPadding(dpToPx(8), 0, 0, 0);
                rgService.addView(button, new RadioGroup.LayoutParams(RadioGroup.LayoutParams.MATCH_PARENT, dpToPx(44)));
                servicesByViewId.put(viewId, service);
                if (service.getName().equals(appointment.getService())) rgService.check(viewId);
            }
            btnSave.setEnabled(data.length() > 0);
        } catch (Exception ignored) {
            Toast.makeText(this, "Invalid service response", Toast.LENGTH_LONG).show();
        }
    }

    private void displaySelectedService(int checkedId) {
        Service service = servicesByViewId.get(checkedId);
        if (service == null) return;
        tvPrice.setText(String.format(Locale.US, "%.3f TND", service.getPrice()));
        tvDuration.setText(service.getDurationMin() + " min");
    }

    private void updateAppointment() {
        clearErrors();
        String name = valueOf(etClientName).trim();
        String phone = valueOf(etClientPhone).trim();
        String date = valueOf(etDate).trim();
        String time = valueOf(etTime).trim();
        Service service = servicesByViewId.get(rgService.getCheckedRadioButtonId());
        String status = rgStatus.getCheckedRadioButtonId() == R.id.rbDone ? "Done" : "Scheduled";

        if (name.length() < 2 || name.length() > 100) { tilClientName.setError("Client name must be 2 to 100 characters"); return; }
        if (!phone.matches("[0-9]{8}")) { tilClientPhone.setError("Client phone must be exactly 8 digits"); return; }
        if (service == null) { Toast.makeText(this, "Please select a service", Toast.LENGTH_SHORT).show(); return; }
        if (!isExactFormat(date, "yyyy-MM-dd")) { tilDate.setError("Use YYYY-MM-DD, for example 2026-12-05"); return; }
        if (!isExactFormat(time, "HH:mm")) { tilTime.setError("Use HH:mm, for example 15:30"); return; }

        btnSave.setEnabled(false);
        Map<String, String> body = new HashMap<>();
        body.put("user_id", String.valueOf(userId));
        body.put("id", String.valueOf(appointment.getId()));
        body.put("client_name", name);
        body.put("client_phone", phone);
        body.put("service_id", String.valueOf(service.getId()));
        body.put("appointment_date", date);
        body.put("appointment_time", time);
        body.put("status", status);
        new Thread(() -> {
            String response = new HttpHandler().makeJsonPostCall(EDIT_URL, body);
            runOnUiThread(() -> handleUpdateResponse(response));
        }).start();
    }

    private void handleUpdateResponse(String response) {
        btnSave.setEnabled(true);
        try {
            JSONObject json = response == null ? null : new JSONObject(response);
            if (json != null && json.optBoolean("success", false)) {
                Toast.makeText(this, json.optString("message", "Appointment updated"), Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
                return;
            }
            Toast.makeText(this, json == null ? "Could not reach the server" : json.optString("message", "Update failed"), Toast.LENGTH_LONG).show();
        } catch (Exception ignored) {
            Toast.makeText(this, "Invalid server response", Toast.LENGTH_LONG).show();
        }
    }

    private boolean isExactFormat(String value, String pattern) {
        SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
        format.setLenient(false);
        try { return format.format(format.parse(value)).equals(value); }
        catch (ParseException ignored) { return false; }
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
