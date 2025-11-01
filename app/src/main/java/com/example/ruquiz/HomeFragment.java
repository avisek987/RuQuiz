package com.example.ruquiz;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.ruquiz.databinding.FragmentHomeBinding;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    FragmentHomeBinding binding;
    FirebaseFirestore database;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        database = FirebaseFirestore.getInstance();

        final ArrayList<CategoryModel> categories = new ArrayList<>();
        final CategoryAdapter adapter = new CategoryAdapter(getContext(), categories);

        database.collection("categories")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value, @Nullable FirebaseFirestoreException error) {
                        categories.clear();
                        if (value != null) {
                            for (DocumentSnapshot snapshot : value.getDocuments()) {
                                CategoryModel model = snapshot.toObject(CategoryModel.class);
                                if (model != null) {
                                    model.setCategoryId(snapshot.getId());
                                    categories.add(model);
                                }
                            }
                            adapter.notifyDataSetChanged();
                        }
                    }
                });

        binding.categoryList.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.categoryList.setAdapter(adapter);
        binding.categoryList.addItemDecoration(new SpaceItemDecoration(2));

        // 🌀 Spin Wheel button click
        binding.spinwheel.setOnClickListener(v ->
                startActivity(new Intent(getContext(), SpinnerActivity.class))
        );

        // 📨 Invite Friends button click
        binding.invite.setOnClickListener(v -> {
            String message = "🎯 Hey! I'm playing RU Quiz and earning coins 💰.\n" +
                    "Download the app and join me in the fun! 🎮";

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, message);
            startActivity(Intent.createChooser(shareIntent, "Invite via"));
        });

        return binding.getRoot();
    }
}
