package com.example.ruquiz;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.ruquiz.databinding.FragmentWalletBinding;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class WalletFragment extends Fragment {

    private FragmentWalletBinding binding;
    private FirebaseFirestore database;
    private User user;

    public WalletFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        binding = FragmentWalletBinding.inflate(inflater, container, false);
        database = FirebaseFirestore.getInstance();

        // Load user data
        database.collection("users")
                .document(FirebaseAuth.getInstance().getUid())
                .get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot documentSnapshot) {
                        user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            binding.currentCoins.setText(String.valueOf(user.getCoins()));
                        }
                    }
                });

        // Handle send request
        binding.sendRequest.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String payPal = binding.emailBox.getText().toString().trim();

                // ✅ First check if email is empty
                if (payPal.isEmpty()) {
                    Toast.makeText(getContext(), "Please provide your Email ID", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (user == null) {
                    Toast.makeText(getContext(), "User data not loaded yet. Try again.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // ✅ Then check coins
                if (user.getCoins() < 50000) {
                    Toast.makeText(getContext(), "You need 50,000 coins to send a withdrawal request.", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Proceed to send request
                String uid = FirebaseAuth.getInstance().getUid();
                WithdrawRequest request = new WithdrawRequest(uid, payPal, user.getName());

                database.collection("withdraws")
                        .document(uid)
                        .set(request)
                        .addOnSuccessListener(unused ->
                                Toast.makeText(getContext(), "Request sent successfully", Toast.LENGTH_SHORT).show()
                        )
                        .addOnFailureListener(e ->
                                Toast.makeText(getContext(), "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show()
                        );
            }
        });

        return binding.getRoot();
    }
}
