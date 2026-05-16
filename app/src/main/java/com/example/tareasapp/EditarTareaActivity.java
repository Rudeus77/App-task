package com.example.tareasapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class EditarTareaActivity extends AppCompatActivity {

    private EditText     txt_titulo, txt_descripcion;
    private Spinner      spinner_estado;
    private Button       btn_actualizar, btn_eliminar, btn_cancelar;
    private RequestQueue requestQueue;

    private int idTarea;

    private final String URL = "http://192.168.0.20:8080/tareas/tareas.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_tarea);

        idTarea            = getIntent().getIntExtra("id", 0);
        String titulo      = getIntent().getStringExtra("titulo");
        String descripcion = getIntent().getStringExtra("descripcion");
        String estado      = getIntent().getStringExtra("estado");

        txt_titulo      = findViewById(R.id.txt_titulo);
        txt_descripcion = findViewById(R.id.txt_descripcion);
        spinner_estado  = findViewById(R.id.spinner_estado);
        btn_actualizar  = findViewById(R.id.btn_actualizar);
        btn_eliminar    = findViewById(R.id.btn_eliminar);
        btn_cancelar    = findViewById(R.id.btn_cancelar);

        requestQueue = Volley.newRequestQueue(this);

        // Cargar datos existentes en los campos
        txt_titulo.setText(titulo);
        txt_descripcion.setText(descripcion);

        // Preseleccionar el estado actual en el Spinner
        String[] estados = getResources().getStringArray(R.array.estados_tarea);
        for (int i = 0; i < estados.length; i++) {
            if (estados[i].equals(estado)) {
                spinner_estado.setSelection(i);
                break;
            }
        }

        btn_actualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nuevoTitulo  = txt_titulo.getText().toString().trim();
                String nuevaDesc    = txt_descripcion.getText().toString().trim();
                String nuevoEstado  = spinner_estado.getSelectedItem().toString();

                if (!nuevoTitulo.isEmpty()) {
                    actualizarTarea(nuevoTitulo, nuevaDesc, nuevoEstado);
                } else {
                    Toast.makeText(EditarTareaActivity.this,
                            getString(R.string.msg_titulo_obligatorio),
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        btn_eliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new AlertDialog.Builder(EditarTareaActivity.this)
                        .setTitle(getString(R.string.dialogo_titulo_eliminar))
                        .setMessage(getString(R.string.dialogo_mensaje_eliminar))
                        .setPositiveButton(
                                getString(R.string.dialogo_confirmar),
                                (dialog, which) -> eliminarTarea())
                        .setNegativeButton(
                                getString(R.string.dialogo_cancelar), null)
                        .show();
            }
        });

        btn_cancelar.setOnClickListener(v -> finish());
    }

    private void actualizarTarea(String titulo,
                                 String descripcion, String estado) {
        btn_actualizar.setEnabled(false);
        btn_actualizar.setText(getString(R.string.btn_actualizar_cargando));

        JSONObject json = new JSONObject();
        try {
            json.put("id",          idTarea);
            json.put("titulo",      titulo);
            json.put("descripcion", descripcion);
            json.put("estado",      estado);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT, URL, json,
                response -> {
                    try {
                        Toast.makeText(EditarTareaActivity.this,
                                response.getString("message"),
                                Toast.LENGTH_SHORT).show();

                        if (response.getInt("success") == 1) {
                            finish();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    btn_actualizar.setEnabled(true);
                    btn_actualizar.setText(getString(R.string.btn_actualizar));
                },
                error -> {
                    Toast.makeText(EditarTareaActivity.this,
                            getString(R.string.msg_error_actualizar),
                            Toast.LENGTH_SHORT).show();
                    btn_actualizar.setEnabled(true);
                    btn_actualizar.setText(getString(R.string.btn_actualizar));
                }
        );

        requestQueue.add(request);
    }

    private void eliminarTarea() {
        btn_eliminar.setEnabled(false);
        btn_eliminar.setText(getString(R.string.btn_eliminar_cargando));

        JSONObject json = new JSONObject();
        try {
            json.put("id", idTarea);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE, URL, json,
                response -> {
                    try {
                        Toast.makeText(EditarTareaActivity.this,
                                response.getString("message"),
                                Toast.LENGTH_SHORT).show();

                        if (response.getInt("success") == 1) {
                            finish();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    btn_eliminar.setEnabled(true);
                    btn_eliminar.setText(getString(R.string.btn_eliminar));
                },
                error -> {
                    Toast.makeText(EditarTareaActivity.this,
                            getString(R.string.msg_error_eliminar),
                            Toast.LENGTH_SHORT).show();
                    btn_eliminar.setEnabled(true);
                    btn_eliminar.setText(getString(R.string.btn_eliminar));
                }
        );

        requestQueue.add(request);
    }
}