package com.example.tareasapp;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class TareaAdapter extends ArrayAdapter<Tarea> {

    private Context          context;
    private ArrayList<Tarea> lista;

    public TareaAdapter(Context context, ArrayList<Tarea> lista) {
        super(context, R.layout.item_tarea, lista);
        this.context = context;
        this.lista   = lista;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_tarea, parent, false);
        }

        Tarea t = lista.get(position);

        TextView tvTitulo      = convertView.findViewById(R.id.item_titulo);
        TextView tvDescripcion = convertView.findViewById(R.id.item_descripcion);
        TextView tvEstado      = convertView.findViewById(R.id.item_estado);

        tvTitulo.setText(t.getTitulo());

        tvDescripcion.setText(
                t.getDescripcion() != null && !t.getDescripcion().isEmpty()
                        ? t.getDescripcion()
                        : context.getString(R.string.sin_descripcion)
        );

        switch (t.getEstado()) {
            case "pendiente":
                tvEstado.setText(context.getString(R.string.estado_pendiente));
                tvEstado.setTextColor(Color.parseColor("#F57C00"));
                break;
            case "en_proceso":
                tvEstado.setText(context.getString(R.string.estado_en_proceso));
                tvEstado.setTextColor(Color.parseColor("#1976D2"));
                break;
            case "completada":
                tvEstado.setText(context.getString(R.string.estado_completada));
                tvEstado.setTextColor(Color.parseColor("#388E3C"));
                break;
            default:
                tvEstado.setText(context.getString(R.string.estado_desconocido));
                tvEstado.setTextColor(Color.GRAY);
                break;
        }

        return convertView;
    }
}