package com.example.openstreetmap;

import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import org.osmdroid.config.Configuration;
import java.util.List;

public class MainActivity extends AppCompatActivity implements 
        FormFragment.OnFormInteractionListener, 
        MapFragment.OnMapInteractionListener {

    private FormFragment formFragment;
    private MapFragment mapFragment;
    private MarkerDatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            Configuration.getInstance().load(this, getSharedPreferences("osmdroid", MODE_PRIVATE));
            
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_main);
            
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
            
            databaseHelper = new MarkerDatabaseHelper(this);
            setupFragments();
            loadExistingMarkers();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al inicializar la aplicación", Toast.LENGTH_LONG).show();
        }
    }
    
    private void setupFragments() {
        try {
            formFragment = (FormFragment) getSupportFragmentManager().findFragmentById(R.id.form_fragment_container);
            mapFragment = (MapFragment) getSupportFragmentManager().findFragmentById(R.id.map_fragment_container);
            
            if (formFragment == null) {
                formFragment = new FormFragment();
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.form_fragment_container, formFragment)
                        .commit();
            }
            
            if (mapFragment == null) {
                mapFragment = new MapFragment();
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.map_fragment_container, mapFragment)
                        .commit();
            }
            
            if (formFragment != null) {
                formFragment.setOnFormInteractionListener(this);
            }
            if (mapFragment != null) {
                mapFragment.setOnMapInteractionListener(this);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadExistingMarkers() {
        try {
            List<MarkerData> markers = databaseHelper.getAllMarkers();
            if (mapFragment != null) {
                mapFragment.loadMarkers(markers);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void onSaveMarker(String name, String description, double latitude, double longitude) {
        try {
            long markerId = databaseHelper.saveMarker(name, description, latitude, longitude);
            
            if (markerId > 0) {
                MarkerData markerData = new MarkerData(markerId, name, description, latitude, longitude);
                
                if (mapFragment != null) {
                    mapFragment.addMarker(markerData);
                }
                
                Toast.makeText(this, "Marcador guardado exitosamente", Toast.LENGTH_SHORT).show();
                
                if (formFragment != null) {
                    formFragment.showSuccessMessage("Marcador guardado: " + name);
                }
            } else {
                throw new Exception("Error al guardar en la base de datos");
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al guardar marcador: " + e.getMessage(), Toast.LENGTH_LONG).show();
            if (formFragment != null) {
                formFragment.showErrorMessage("Error al guardar marcador");
            }
        }
    }
    
    @Override
    public void onClearForm() {
        Toast.makeText(this, "Formulario limpiado", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    public void onLocationSelected(double latitude, double longitude) {
        try {
            if (formFragment != null) {
                formFragment.setSelectedLocation(latitude, longitude);
            }
            
            if (mapFragment != null) {
                mapFragment.centerMapOn(latitude, longitude);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void onMarkerClicked(MarkerData markerData) {
        try {
            String message = String.format("Marcador: %s\nDescripción: %s\nUbicación: %.6f, %.6f",
                    markerData.getName(),
                    markerData.getDescription(),
                    markerData.getLatitude(),
                    markerData.getLongitude());
            
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            
            if (mapFragment != null) {
                mapFragment.centerMapOn(markerData.getLatitude(), markerData.getLongitude());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (databaseHelper != null) {
                databaseHelper.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}