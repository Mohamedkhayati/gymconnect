package com.gymconnect.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.gymconnect.R;
import com.gymconnect.auth.LoginActivity;
import com.gymconnect.models.User;
import com.gymconnect.utils.FirebaseUtils;
import com.google.firebase.firestore.DocumentSnapshot;

public class ProfileFragment extends Fragment {

    private TextView textEmail, textSubscription;
    private EditText editName;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        textEmail = v.findViewById(R.id.textEmail);
        textSubscription = v.findViewById(R.id.textSubscription);
        editName = v.findViewById(R.id.editName);
        Button btnSave = v.findViewById(R.id.btnSave);
        Button btnLogout = v.findViewById(R.id.btnLogout);

        btnSave.setOnClickListener(view -> saveProfile());
        btnLogout.setOnClickListener(view -> logout());

        loadProfile();
        return v;
    }

    private void loadProfile() {
        if (!FirebaseUtils.isLoggedIn()) return;

        String uid = FirebaseUtils.getCurrentUser().getUid();
        textEmail.setText(FirebaseUtils.getCurrentUser().getEmail());

        FirebaseUtils.getDb().collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.exists()) {
                        User u = snapshot.toObject(User.class);
                        if (u != null) {
                            editName.setText(u.getName());
                            String sub = u.getSubscriptionType() == null ?
                                    "No subscription" : u.getSubscriptionType();
                            textSubscription.setText(sub);
                        }
                    }
                });
    }

    private void saveProfile() {
        String uid = FirebaseUtils.getCurrentUser().getUid();
        String name = editName.getText().toString().trim();

        FirebaseUtils.getDb().collection("users")
                .document(uid)
                .update("name", name)
                .addOnSuccessListener(aVoid ->
                        Toast.makeText(getContext(), "Saved", Toast.LENGTH_SHORT).show());
    }

    private void logout() {
        FirebaseUtils.getAuth().signOut();
        startActivity(new Intent(getActivity(), LoginActivity.class));
        if (getActivity() != null) getActivity().finish();
    }
}
