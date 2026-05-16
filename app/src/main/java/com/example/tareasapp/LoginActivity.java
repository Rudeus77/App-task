package com.example.tareasapp;

import android.content.Intent;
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

public class LoginActivity extends AppCompatActivity {

    private EditText     txt_usuario, txt_clave;
    private Button       btn_login, btn_ir_registro;
    private RequestQueue requestQueue;

    private final String URL = "http://192.168.0.20:8080/tareas/login.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        txt_usuario    = findViewById(R.id.txt_usuario);
        txt_clave      = findViewById(R.id.txt_clave);
        btn_login      = findViewById(R.id.btn_login);
        btn_ir_registro = findViewById(R.id.btn_ir_registro);

        requestQueue = Volley.newRequestQueue(this);

        btn_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String usuario = txt_usuario.getText().toString().trim();
                String clave   = txt_clave.getText().toString().trim();

                if (!usuario.isEmpty() && !clave.isEmpty()) {
                    login(usuario, clave);
                } else {
                    Toast.makeText(LoginActivity.this,
                            getString(R.string.msg_login_campos),
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        btn_ir_registro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(
                        LoginActivity.this, RegistroActivity.class));
            }
        });
    }

    private void login(String usuario, String clave) {
        btn_login.setEnabled(false);
        btn_login.setText(getString(R.string.msg_login_cargando));

        JSONObject json = new JSONObject();
        try {
            json.put("usuario", usuario);
            json.put("clave",   clave);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST, URL, json,
                response -> {
                    try {
                        int success = response.getInt("success");

                        if (success == 1) {
                            JSONObject data  = response.getJSONObject("data");
                            int    idUsuario = data.getInt("id");
                            String nombre    = data.getString("nombre");

                            Intent intent = new Intent(
                                    LoginActivity.this, TareasActivity.class);
                            intent.putExtra("id_usuario", idUsuario);
                            intent.putExtra("nombre",     nombre);
                            startActivity(intent);
                            finish();

                        } else {
                            Toast.makeText(LoginActivity.this,
                                    response.getString("message"),
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    btn_login.setEnabled(true);
                    btn_login.setText(getString(R.string.btn_ingresar));
                },
                error -> {
                    Toast.makeText(LoginActivity.this,
                            getString(R.string.msg_error_conexion),
                            Toast.LENGTH_SHORT).show();
                    btn_login.setEnabled(true);
                    btn_login.setText(getString(R.string.btn_ingresar));
                }
        );

        requestQueue.add(request);
    }
}