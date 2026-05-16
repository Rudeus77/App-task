package com.example.tareasapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.ArrayList;

public class TareasActivity extends AppCompatActivity {

    private ListView      lista_tareas;
    private TareaAdapter  adapter;
    private ArrayList<Tarea> lista;
    private Button        btn_nueva_tarea, btn_cerrar_sesion;
    private TextView      txt_bienvenida;
    private RequestQueue  requestQueue;

    private int    idUsuario;
    private String nombreUsuario;

    private final String URL = "http://192.168.0.20:8080/tareas/tareas.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tareas);

        idUsuario     = getIntent().getIntExtra("id_usuario", 0);
        nombreUsuario = getIntent().getStringExtra("nombre");

        lista_tareas      = findViewById(R.id.lista_tareas);
        btn_nueva_tarea   = findViewById(R.id.btn_nueva_tarea);
        btn_cerrar_sesion = findViewById(R.id.btn_cerrar_sesion);
        txt_bienvenida    = findViewById(R.id.txt_bienvenida);

        txt_bienvenida.setText(
                getString(R.string.bienvenida) + nombreUsuario);

        requestQueue = Volley.newRequestQueue(this);

        lista   = new ArrayList<Tarea>();
        adapter = new TareaAdapter(this, lista);
        lista_tareas.setAdapter(adapter);

        lista_tareas.setOnItemClickListener((parent, view, position, id) -> {
            Tarea tarea = lista.get(position);

            Intent intent = new Intent(
                    TareasActivity.this, EditarTareaActivity.class);
            intent.putExtra("id",          tarea.getId());
            intent.putExtra("titulo",      tarea.getTitulo());
            intent.putExtra("descripcion", tarea.getDescripcion());
            intent.putExtra("estado",      tarea.getEstado());
            startActivity(intent);
        });

        btn_nueva_tarea.setOnClickListener(v -> {
            Intent intent = new Intent(
                    TareasActivity.this, NuevaTareaActivity.class);
            intent.putExtra("id_usuario", idUsuario);
            startActivity(intent);
        });

        btn_cerrar_sesion.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        getTareas();
    }

    private void getTareas() {
        lista.clear();
        String url = URL + "?id_usuario=" + idUsuario;

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        for (int i = 0; i < response.length(); i++) {
                            JSONObject obj = response.getJSONObject(i);

                            Tarea t = new Tarea();
                            t.setId(obj.getInt("id"));
                            t.setIdUsuario(obj.getInt("id_usuario"));
                            t.setTitulo(obj.getString("titulo"));
                            t.setDescripcion(obj.getString("descripcion"));
                            t.setEstado(obj.getString("estado"));
                            lista.add(t);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    adapter.notifyDataSetChanged();
                },
                error -> Toast.makeText(TareasActivity.this,
                        getString(R.string.msg_error_cargar),
                        Toast.LENGTH_SHORT).show()
        );

        requestQueue.add(request);
    }
}