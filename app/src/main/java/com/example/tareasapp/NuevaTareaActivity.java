package com.example.tareasapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class NuevaTareaActivity extends AppCompatActivity {

    private EditText     txt_titulo, txt_descripcion;
    private Spinner      spinner_estado;
    private Button       btn_guardar, btn_cancelar;
    private RequestQueue requestQueue;

    private int idUsuario;

    // Array de valores reales que se envían al servidor
    private String[] estadosValores;

    private final String URL = "http://192.168.1.22:8080/tareas/tareas.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nueva_tarea);

        idUsuario = getIntent().getIntExtra("id_usuario", 0);

        txt_titulo      = findViewById(R.id.txt_titulo);
        txt_descripcion = findViewById(R.id.txt_descripcion);
        spinner_estado  = findViewById(R.id.spinner_estado);
        btn_guardar     = findViewById(R.id.btn_guardar);
        btn_cancelar    = findViewById(R.id.btn_cancelar);

        requestQueue = Volley.newRequestQueue(this);

        // Cargar el array de valores reales
        estadosValores = getResources().getStringArray(R.array.estados_tarea);

        btn_guardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String titulo      = txt_titulo.getText().toString().trim();
                String descripcion = txt_descripcion.getText().toString().trim();

                // Obtener el valor real según la posición del Spinner
                String estado = estadosValores[spinner_estado.getSelectedItemPosition()];

                if (!titulo.isEmpty()) {
                    guardarTarea(titulo, descripcion, estado);
                } else {
                    Toast.makeText(NuevaTareaActivity.this,
                            getString(R.string.msg_titulo_obligatorio),
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        btn_cancelar.setOnClickListener(v -> finish());
    }

    private void guardarTarea(String titulo, String descripcion, String estado) {
        btn_guardar.setEnabled(false);
        btn_guardar.setText(getString(R.string.btn_guardar_cargando));

        JSONObject json = new JSONObject();
        try {
            json.put("id_usuario",  idUsuario);
            json.put("titulo",      titulo);
            json.put("descripcion", descripcion);
            json.put("estado",      estado);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, URL, json,
                response -> {
                    try {
                        Toast.makeText(NuevaTareaActivity.this,
                                response.getString("message"),
                                Toast.LENGTH_SHORT).show();

                        if (response.getInt("success") == 1) {
                            finish();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    btn_guardar.setEnabled(true);
                    btn_guardar.setText(getString(R.string.btn_guardar));
                },
                error -> {
                    Toast.makeText(NuevaTareaActivity.this,
                            getString(R.string.msg_error_guardar),
                            Toast.LENGTH_SHORT).show();
                    btn_guardar.setEnabled(true);
                    btn_guardar.setText(getString(R.string.btn_guardar));
                }
        );

        requestQueue.add(request);
    }
}