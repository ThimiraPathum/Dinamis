package com.example.dinamis;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

public class ProfileFragment extends Fragment {

    // ── UI elements ──
    private ImageButton btnBack;
    private TextView tvUsername, tvEmail;
    private LinearLayout layoutViewMode, layoutEditMode;
    private LinearLayout cardEditProfile;
    
    private EditText etEditUsername, etEditEmail;
    private TextView btnOk, btnCancel;
    
    private MaterialButton btnSignOut;

    // ── Data ──
    private DatabaseHelper dbHelper;
    private int currentUserId;
    private String currentUsername, currentEmail;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_profile, container, false);

        // Get the logged-in user's ID
        SharedPreferences prefs = requireActivity().getSharedPreferences("dinamis_prefs", Context.MODE_PRIVATE);
        currentUserId = prefs.getInt("user_id", -1);

        // Initialize database
        dbHelper = new DatabaseHelper(requireContext());

        // ── Find views ──
        btnBack = view.findViewById(R.id.btnBack);
        
        layoutViewMode = view.findViewById(R.id.layoutViewMode);
        tvUsername = view.findViewById(R.id.tvProfileUsername);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        cardEditProfile = view.findViewById(R.id.cardEditProfile);
        
        layoutEditMode = view.findViewById(R.id.layoutEditMode);
        etEditUsername = view.findViewById(R.id.etEditUsername);
        etEditEmail = view.findViewById(R.id.etEditEmail);
        btnOk = view.findViewById(R.id.btnOk);
        btnCancel = view.findViewById(R.id.btnCancel);
        
        btnSignOut = view.findViewById(R.id.btnSignOut);

        // ── Load user data from database ──
        loadUserData();

        // ── Back button click ──
        btnBack.setOnClickListener(v -> {
            if (requireActivity() instanceof MainActivity) {
                ((MainActivity) requireActivity()).switchToHomeTab();
            }
        });

        // ── Edit profile button click (show edit mode) ──
        cardEditProfile.setOnClickListener(v -> {
            layoutViewMode.setVisibility(View.GONE);
            layoutEditMode.setVisibility(View.VISIBLE);
            // Pre-fill fields
            etEditUsername.setText(currentUsername);
            etEditEmail.setText(currentEmail);
        });

        // ── OK button click (save changes) ──
        btnOk.setOnClickListener(v -> {
            String newUsername = etEditUsername.getText().toString().trim();
            String newEmail = etEditEmail.getText().toString().trim();

            if (newUsername.isEmpty()) {
                etEditUsername.setError("Username cannot be empty");
                return;
            }
            if (newEmail.isEmpty()) {
                etEditEmail.setError("Email cannot be empty");
                return;
            }

            boolean success = dbHelper.updateUser(currentUserId, newUsername, newEmail);
            if (success) {
                Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                loadUserData(); // Reload updated data
                
                // Return to view mode
                layoutEditMode.setVisibility(View.GONE);
                layoutViewMode.setVisibility(View.VISIBLE);
            } else {
                Toast.makeText(requireContext(), "Update failed", Toast.LENGTH_SHORT).show();
            }
        });

        // ── Cancel button click (return to view mode) ──
        btnCancel.setOnClickListener(v -> {
            layoutEditMode.setVisibility(View.GONE);
            layoutViewMode.setVisibility(View.VISIBLE);
        });

        // ── Sign Out button click ──
        btnSignOut.setOnClickListener(v -> {
            // Clear the saved user ID from SharedPreferences
            SharedPreferences.Editor editor = prefs.edit();
            editor.remove("user_id");
            editor.apply();

            Toast.makeText(requireContext(), "Signed out", Toast.LENGTH_SHORT).show();

            // Go to Sign In screen and clear the back stack
            Intent intent = new Intent(requireActivity(), SignInActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });

        return view;
    }

    private void loadUserData() {
        if (dbHelper == null) return;
        currentUsername = dbHelper.getUsername(currentUserId);
        currentEmail = dbHelper.getEmail(currentUserId);
        
        tvUsername.setText(currentUsername);
        tvEmail.setText(currentEmail);
    }
}
