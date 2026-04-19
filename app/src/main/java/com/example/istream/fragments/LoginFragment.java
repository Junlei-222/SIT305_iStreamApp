package com.example.istream.fragments;

import android.content.SharedPreferences;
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

public class LoginFragment extends Fragment {
    private EditText usernameInput, passwordInput;
    private AppDatabase db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);
        db = AppDatabase.getInstance(getContext());
        usernameInput = view.findViewById(R.id.username);
        passwordInput = view.findViewById(R.id.password);
        Button loginBtn = view.findViewById(R.id.login_btn);
        Button signupBtn = view.findViewById(R.id.signup_btn);

        loginBtn.setOnClickListener(v -> {
            String user = usernameInput.getText().toString().trim();
            String pass = passwordInput.getText().toString().trim();
            User loggedUser = db.userDao().login(user, pass);
            if (loggedUser != null) {
                SharedPreferences prefs = requireActivity().getSharedPreferences("app", 0);
                prefs.edit().putInt("userId", loggedUser.uid).apply();
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new HomeFragment())
                        .commit();
            } else {
                Toast.makeText(getContext(), "Invalid credentials", Toast.LENGTH_SHORT).show();
            }
        });

        signupBtn.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new SignUpFragment())
                    .addToBackStack(null).commit();
        });
        return view;
    }
}
