package com.example.barber_shop;

import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.barber_shop.network.HttpHandler;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class registryActivity extends AppCompatActivity {

    private static final String REGISTER_URL = "http://10.0.2.2/barberA_api/register.php";

    private TextInputLayout tilFullName, tilPhone, tilPassword, tilConfirmPassword;
    private TextInputEditText etFullName, etPhone, etPassword, etConfirmPassword;
    private MaterialButton btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registry);

        tilFullName = findViewById(R.id.tilFullName);
        tilPhone = findViewById(R.id.tilPhone);
        tilPassword = findViewById(R.id.tilPassword);
        tilConfirmPassword = findViewById(R.id.tilConfirmPassword);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);

        findViewById(R.id.btnBack).setOnClickListener(view -> finish());
        findViewById(R.id.tvBackToLogin).setOnClickListener(view -> finish());
        btnRegister.setOnClickListener(view -> register());
    }

    private void register() {
        clearErrors();
        String fullName = valueOf(etFullName).trim();
        String phone = valueOf(etPhone).trim();
        String password = valueOf(etPassword);
        String confirmPassword = valueOf(etConfirmPassword);

        if (fullName.length() < 2 || fullName.length() > 100) {
            tilFullName.setError("Full name must be 2 to 100 characters");
            return;
        }
        if (!phone.matches("[0-9]{8}")) {
            tilPhone.setError("Phone number must be exactly 8 digits");
            return;
        }
        if (password.length() < 6 || password.length() > 72) {
            tilPassword.setError("Password must be 6 to 72 characters");
            return;
        }
        if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match");
            return;
        }

        btnRegister.setEnabled(false);
        Map<String, String> body = new HashMap<>();
        body.put("full_name", fullName);
        body.put("phone", phone);
        body.put("password", password);

        new Thread(() -> {
            String response = new HttpHandler().makeJsonPostCall(REGISTER_URL, body);
            runOnUiThread(() -> handleRegistrationResponse(response));
        }).start();
    }

    private void handleRegistrationResponse(String response) {
        btnRegister.setEnabled(true);
        if (response == null) {
            Toast.makeText(this, "Could not reach the server", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            JSONObject json = new JSONObject(response);
            String message = json.optString("message", "Registration failed");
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

    private void clearErrors() {
        tilFullName.setError(null);
        tilPhone.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
    }

    private String valueOf(TextInputEditText field) {
        return field.getText() == null ? "" : field.getText().toString();
    }
}
