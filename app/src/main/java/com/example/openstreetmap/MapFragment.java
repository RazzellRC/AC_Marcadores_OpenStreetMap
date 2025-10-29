package com.example.openstreetmap;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import org.osmdroid.api.IMapController;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Overlay;
import java.util.ArrayList;
import java.util.List;

public class MapFragment extends Fragment {
    
    private MapView mapView;
    private ProgressBar progressBar;
    private TextView textViewStatus;
    private MaterialButton buttonAddCenterMarker;
    private MaterialButton buttonDeleteAllMarkers;
    private IMapController mapController;
    private List<Marker> currentMarkers;
    private Marker temporaryMarker;
    
    private static final double DEFAULT_LATITUDE = 19.4326;
    private static final double DEFAULT_LONGITUDE = -99.1332;
    private static final int DEFAULT_ZOOM = 12;
    
    public interface OnMapInteractionListener {
        void onLocationSelected(double latitude, double longitude);
        void onMarkerClicked(MarkerData markerData);
    }
    
    private OnMapInteractionListener listener;
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        try {
            initializeViews(view);
            setupMap();
            setupMapListeners();
            setupButtonListeners();
            currentMarkers = new ArrayList<>();
            updateStatus("Toca el mapa para agregar un marcador");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initializeViews(View view) {
        try {
            mapView = view.findViewById(R.id.mapView);
            progressBar = view.findViewById(R.id.progressBar);
            textViewStatus = view.findViewById(R.id.textViewStatus);
            buttonAddCenterMarker = view.findViewById(R.id.buttonAddCenterMarker);
            buttonDeleteAllMarkers = view.findViewById(R.id.buttonDeleteAllMarkers);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void setupMap() {
        try {
            if (mapView != null) {
                mapView.setTileSource(TileSourceFactory.MAPNIK);
                mapView.setBuiltInZoomControls(true);
                mapView.setMultiTouchControls(true);
                mapController = mapView.getController();
                GeoPoint startPoint = new GeoPoint(DEFAULT_LATITUDE, DEFAULT_LONGITUDE);
                mapController.setCenter(startPoint);
                mapController.setZoom(DEFAULT_ZOOM);
                mapView.setMinZoomLevel(3.0);
                mapView.setMaxZoomLevel(19.0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void setupMapListeners() {
        try {
            if (mapView != null) {
                mapView.getOverlays().add(new Overlay() {
                    public boolean onSingleTapConfirmed(org.osmdroid.util.GeoPoint p, MapView mapView) {
                        try {
                            showTemporaryMarker(p.getLatitude(), p.getLongitude());
                            if (listener != null) {
                                listener.onLocationSelected(p.getLatitude(), p.getLongitude());
                            }
                            updateStatus(String.format("Ubicación seleccionada: %.6f, %.6f", 
                                p.getLatitude(), p.getLongitude()));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        return true;
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void setupButtonListeners() {
        try {
            if (buttonAddCenterMarker != null) {
                buttonAddCenterMarker.setOnClickListener(v -> {
                    try {
                        if (mapController != null) {
                            GeoPoint center = (GeoPoint) mapView.getMapCenter();
                            showTemporaryMarker(center.getLatitude(), center.getLongitude());
                            if (listener != null) {
                                listener.onLocationSelected(center.getLatitude(), center.getLongitude());
                            }
                            updateStatus(String.format("Ubicación del centro seleccionada: %.6f, %.6f", 
                                center.getLatitude(), center.getLongitude()));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
            
            if (buttonDeleteAllMarkers != null) {
                buttonDeleteAllMarkers.setOnClickListener(v -> {
                    try {
                        clearAllMarkers();
                        removeTemporaryMarker();
                        updateStatus("Todos los marcadores eliminados");
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void addMarker(MarkerData markerData) {
        try {
            removeTemporaryMarker();
            if (mapView != null) {
                Marker marker = new Marker(mapView);
                marker.setPosition(new GeoPoint(markerData.getLatitude(), markerData.getLongitude()));
                marker.setTitle(markerData.getName());
                marker.setSnippet(markerData.getDescription());
                
                Drawable markerIcon = ContextCompat.getDrawable(getContext(), android.R.drawable.ic_menu_mylocation);
                if (markerIcon != null) {
                    markerIcon.setTint(ContextCompat.getColor(getContext(), R.color.marker_color));
                    marker.setIcon(markerIcon);
                }
                
                marker.setOnMarkerClickListener((marker1, mapView) -> {
                    try {
                        if (listener != null) {
                            listener.onMarkerClicked(markerData);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    return true;
                });
                
                mapView.getOverlays().add(marker);
                if (currentMarkers != null) {
                    currentMarkers.add(marker);
                }
                mapView.invalidate();
                updateStatus("Marcador agregado: " + markerData.getName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void loadMarkers(List<MarkerData> markers) {
        try {
            clearAllMarkers();
            if (markers != null) {
                for (MarkerData markerData : markers) {
                    addMarker(markerData);
                }
                updateStatus("Cargados " + markers.size() + " marcadores");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void clearAllMarkers() {
        try {
            if (currentMarkers != null && mapView != null) {
                for (Marker marker : currentMarkers) {
                    mapView.getOverlays().remove(marker);
                }
                currentMarkers.clear();
                mapView.invalidate();
                updateStatus("Marcadores eliminados");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void updateStatus(String message) {
        try {
            if (textViewStatus != null) {
                textViewStatus.setText(message);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void setLoading(boolean loading) {
        try {
            if (progressBar != null) {
                progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void setOnMapInteractionListener(OnMapInteractionListener listener) {
        this.listener = listener;
    }
    
    public void centerMapOn(double latitude, double longitude) {
        try {
            if (mapController != null) {
                GeoPoint point = new GeoPoint(latitude, longitude);
                mapController.animateTo(point);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        try {
            if (mapView != null) {
                mapView.onResume();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void onPause() {
        super.onPause();
        try {
            if (mapView != null) {
                mapView.onPause();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        try {
            if (mapView != null) {
                mapView.onDetach();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void showTemporaryMarker(double latitude, double longitude) {
        try {
            removeTemporaryMarker();
            if (mapView != null) {
                temporaryMarker = new Marker(mapView);
                temporaryMarker.setPosition(new GeoPoint(latitude, longitude));
                temporaryMarker.setTitle("Ubicación Seleccionada");
                temporaryMarker.setSnippet("Completa el formulario para guardar");
                
                Drawable markerIcon = ContextCompat.getDrawable(getContext(), android.R.drawable.ic_menu_mylocation);
                if (markerIcon != null) {
                    markerIcon.setTint(ContextCompat.getColor(getContext(), R.color.secondary_color));
                    temporaryMarker.setIcon(markerIcon);
                }
                
                mapView.getOverlays().add(temporaryMarker);
                mapView.invalidate();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void removeTemporaryMarker() {
        try {
            if (temporaryMarker != null && mapView != null) {
                mapView.getOverlays().remove(temporaryMarker);
                mapView.invalidate();
                temporaryMarker = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}