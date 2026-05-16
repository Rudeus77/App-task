package com.example.tareasapp;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class RegistroActivity extends AppCompatActivity {

    private EditText     txt_nombre, txt_usuario, txt_correo, txt_clave;
    private Button       btn_registrar, btn_ir_login;
    private RequestQueue requestQueue;

    private final String URL = "http://192.168.1.22:8080/tareas/registro.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        txt_nombre    = findViewById(R.id.txt_nombre);
        txt_usuario   = findViewById(R.id.txt_usuario);
        txt_correo    = findViewById(R.id.txt_correo);
        txt_clave     = findViewById(R.id.txt_clave);
        btn_registrar = findViewById(R.id.btn_registrar);
        btn_ir_login  = findViewById(R.id.btn_ir_login);

        requestQueue = Volley.newRequestQueue(this);

        btn_registrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nombre  = txt_nombre.getText().toString().trim();
                String usuario = txt_usuario.getText().toString().trim();
                String correo  = txt_correo.getText().toString().trim();
                String clave   = txt_clave.getText().toString().trim();

                if (!nombre.isEmpty() && !usuario.isEmpty()
                        && !correo.isEmpty() && !clave.isEmpty()) {
                    registrar(nombre, usuario, correo, clave);
                } else {
                    Toast.makeText(RegistroActivity.this,
                            getString(R.string.msg_registro_campos),
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        btn_ir_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void registrar(String nombre, String usuario,
                           String correo,  String clave) {
        btn_registrar.setEnabled(false);
        btn_registrar.setText(getString(R.string.btn_registrar_cargando));

        JSONObject json = new JSONObject();
        try {
            json.put("nombre",  nombre);
            json.put("usuario", usuario);
            json.put("correo",  correo);
            json.put("clave",   clave);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, URL, json,
                response -> {
                    try {
                        Toast.makeText(RegistroActivity.this,
                                response.getString("message"),
                                Toast.LENGTH_SHORT).show();

                        if (response.getInt("success") == 1) {
                            finish();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    btn_registrar.setEnabled(true);
                    btn_registrar.setText(getString(R.string.btn_registrar));
                },
                error -> {
                    Toast.makeText(RegistroActivity.this,
                            getString(R.string.msg_error_conexion),
                            Toast.LENGTH_SHORT).show();
                    btn_registrar.setEnabled(true);
                    btn_registrar.setText(getString(R.string.btn_registrar));
                }
        );

        requestQueue.add(request);
    }
}