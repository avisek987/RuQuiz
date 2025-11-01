package com.example.ruquiz;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    EditText emailBox, nameBox, passBox;
    Button updateBtn;
    FirebaseFirestore database;

    public ProfileFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Bind views
        emailBox = view.findViewById(R.id.emailBox);
        nameBox = view.findViewById(R.id.nameBox);
        passBox = view.findViewById(R.id.passBox);
        updateBtn = view.findViewById(R.id.updateBtn);

        database = FirebaseFirestore.getInstance();

        // Load existing profile data
        loadProfile();

        // Update profile on button click
        updateBtn.setOnClickListener(v -> updateProfile());

        return view;
    }

    private void loadProfile() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            DocumentReference ref = database.collection("users").document(uid);
            ref.get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    emailBox.setText(documentSnapshot.getString("email"));
                    nameBox.setText(documentSnapshot.getString("name"));
                }
            });
        }
    }

    private void updateProfile() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        String name = nameBox.getText().toString().trim();
        String email = emailBox.getText().toString().trim();
        String password = passBox.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty()) {
            Toast.makeText(getContext(), "Name and Email cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("email", email);
        if (!password.isEmpty()) map.put("password", password);

        database.collection("users").document(uid)
                .update(map)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(getContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}
