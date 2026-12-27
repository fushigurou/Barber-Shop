package com.example.barber_shop;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.barber_shop.model.Appointment;

import java.util.List;

public class AppointmentAdapter extends ArrayAdapter<Appointment> {

    private final Context context;
    private final List<Appointment> appointments;

    public AppointmentAdapter(@NonNull Context context, @NonNull List<Appointment> appointments) {
        super(context, 0, appointments);
        this.context = context;
        this.appointments = appointments;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_appointment, parent, false);
        }

        Appointment appointment = appointments.get(position);
        ((TextView) convertView.findViewById(R.id.tvServiceName))
                .setText(appointment.getService());
        ((TextView) convertView.findViewById(R.id.tvClientName))
                .setText(appointment.getClientName());
        ((TextView) convertView.findViewById(R.id.tvStatus))
                .setText("● " + appointment.getStatus());


        return convertView;
    }
}
