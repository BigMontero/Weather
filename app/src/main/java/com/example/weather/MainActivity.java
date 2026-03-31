package com.example.weather;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class MainActivity extends AppCompatActivity {

    EditText cityInput;
    Button getWeatherBtn;
    TextView resultText;

    String apiKey = "4282191f5cdd70462ce54d8690d4d3df";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        cityInput = findViewById(R.id.cityInput);
        getWeatherBtn = findViewById(R.id.getWeatherBtn);
        resultText = findViewById(R.id.resultText);

        getWeatherBtn.setOnClickListener( v -> getWeather());
    }

    public void getWeather(){
        String city = cityInput.getText().toString().trim();

        if (city.isEmpty()) {
            resultText.setText("Please enter a city name");
            return;
        }

        // Added &units=metric to get Celsius as indicated by the UI text
        String url = "https://api.openweathermap.org/data/2.5/weather?q="
                + city + "&appid=" + apiKey + "&units=metric";

        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder()
                .url(url)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                runOnUiThread(() -> 
                    resultText.setText("Error: " + e.getMessage())
                );
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                if (!response.isSuccessful()) {
                    runOnUiThread(() ->
                            resultText.setText("City not found"));
                    return;
                }

                try (ResponseBody responseBody = response.body()) {
                    if (responseBody == null) {
                        runOnUiThread(() -> resultText.setText("Empty response"));
                        return;
                    }
                    
                    String data = responseBody.string();
                    JSONObject json = new JSONObject(data);
                    
                    JSONObject main = json.getJSONObject("main");
                    double temp = main.getDouble("temp");
                    
                    String cityName = json.getString("name");
                    
                    String description = json.getJSONArray("weather")
                            .getJSONObject(0)
                            .getString("description");
                    
                    runOnUiThread(() ->
                            resultText.setText(
                                    "City: " + cityName +
                                            "\nTemperature: " + temp + "°C" +
                                            "\nCondition: " + description
                            ));
                } catch (Exception e) {
                    runOnUiThread(() ->
                            resultText.setText("Parsing error"));
                }
            }
        });
    }
}
