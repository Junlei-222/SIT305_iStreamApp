package com.example.istream.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import com.example.istream.R;
import com.example.istream.data.AppDatabase;
import com.example.istream.data.User;

public class SignUpFragment extends Fragment {
    private EditText fullNameInput, usernameInput, passwordInput, confirmInput;
    private AppDatabase db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signup, container, false);
        db = AppDatabase.getInstance(getContext());
        fullNameInput = view.findViewById(R.id.fullname);
        usernameInput = view.findViewById(R.id.username);
        passwordInput = view.findViewById(R.id.password);
        confirmInput = view.findViewById(R.id.confirm_password);
        Button registerBtn = view.findViewById(R.id.register_btn);

        registerBtn.setOnClickListener(v -> {
            String fullName = fullNameInput.getText().toString().trim();
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();
            String confirm = confirmInput.getText().toString().trim();

            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!password.equals(confirm)) {
                Toast.makeText(getContext(), "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }
            if (db.userDao().getUserByUsername(username) != null) {
                Toast.makeText(getContext(), "Username already exists", Toast.LENGTH_SHORT).show();
                return;
            }
            User newUser = new User(fullName, username, password);
            db.userDao().insert(newUser);
            Toast.makeText(getContext(), "Registration successful! Please login.", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        });
        return view;
    }
}
