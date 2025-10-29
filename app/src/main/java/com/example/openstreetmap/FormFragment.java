package com.example.openstreetmap;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import android.widget.TextView;

public class FormFragment extends Fragment {
    
    private TextInputEditText editTextName;
    private TextInputEditText editTextDescription;
    private TextView textViewCoordinates;
    private MaterialButton buttonSaveMarker;
    private MaterialButton buttonClearForm;
    private MaterialButton buttonCancelSelection;
    
    private double selectedLatitude = 0.0;
    private double selectedLongitude = 0.0;
    private boolean hasSelectedLocation = false;
    
    public interface OnFormInteractionListener {
        void onSaveMarker(String name, String description, double latitude, double longitude);
        void onClearForm();
    }
    
    private OnFormInteractionListener listener;
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                           @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_form, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        try {
            initializeViews(view);
            setupListeners();
            updateUI();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initializeViews(View view) {
        try {
            editTextName = view.findViewById(R.id.editTextName);
            editTextDescription = view.findViewById(R.id.editTextDescription);
            textViewCoordinates = view.findViewById(R.id.textViewCoordinates);
            buttonSaveMarker = view.findViewById(R.id.buttonSaveMarker);
            buttonClearForm = view.findViewById(R.id.buttonClearForm);
            buttonCancelSelection = view.findViewById(R.id.buttonCancelSelection);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void setupListeners() {
        try {
            if (buttonSaveMarker != null) {
                buttonSaveMarker.setOnClickListener(v -> {
                    try {
                        if (validateForm()) {
                            saveMarker();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
            
            if (buttonClearForm != null) {
                buttonClearForm.setOnClickListener(v -> {
                    try {
                        clearForm();
                        if (listener != null) {
                            listener.onClearForm();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
            
            if (buttonCancelSelection != null) {
                buttonCancelSelection.setOnClickListener(v -> {
                    try {
                        cancelSelection();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private boolean validateForm() {
        try {
            String name = editTextName.getText().toString().trim();
            String description = editTextDescription.getText().toString().trim();
            
            if (name.isEmpty()) {
                if (editTextName != null) {
                    editTextName.setError("El nombre es requerido");
                    editTextName.requestFocus();
                }
                return false;
            }
            
            if (!hasSelectedLocation) {
                Toast.makeText(getContext(), "Debes seleccionar una ubicación en el mapa", Toast.LENGTH_SHORT).show();
                return false;
            }
            
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void saveMarker() {
        try {
            String name = editTextName.getText().toString().trim();
            String description = editTextDescription.getText().toString().trim();
            
            if (listener != null) {
                listener.onSaveMarker(name, description, selectedLatitude, selectedLongitude);
            }
            
            clearForm();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void clearForm() {
        try {
            if (editTextName != null) {
                editTextName.setText("");
            }
            if (editTextDescription != null) {
                editTextDescription.setText("");
            }
            selectedLatitude = 0.0;
            selectedLongitude = 0.0;
            hasSelectedLocation = false;
            updateUI();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void setSelectedLocation(double latitude, double longitude) {
        try {
            this.selectedLatitude = latitude;
            this.selectedLongitude = longitude;
            this.hasSelectedLocation = true;
            updateUI();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void updateUI() {
        try {
            if (textViewCoordinates != null && buttonSaveMarker != null && buttonCancelSelection != null) {
                if (hasSelectedLocation) {
                    textViewCoordinates.setText(String.format("Ubicación seleccionada:\nLat: %.6f, Lng: %.6f", 
                        selectedLatitude, selectedLongitude));
                    buttonSaveMarker.setEnabled(true);
                    buttonCancelSelection.setVisibility(View.VISIBLE);
                } else {
                    textViewCoordinates.setText("Toca el mapa para seleccionar ubicación");
                    buttonSaveMarker.setEnabled(false);
                    buttonCancelSelection.setVisibility(View.GONE);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void cancelSelection() {
        try {
            selectedLatitude = 0.0;
            selectedLongitude = 0.0;
            hasSelectedLocation = false;
            updateUI();
            if (listener != null) {
                listener.onClearForm();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void setOnFormInteractionListener(OnFormInteractionListener listener) {
        this.listener = listener;
    }
    
    public void showSuccessMessage(String message) {
        try {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public void showErrorMessage(String message) {
        try {
            Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}