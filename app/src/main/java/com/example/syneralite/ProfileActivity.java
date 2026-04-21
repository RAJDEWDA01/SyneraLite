package com.example.syneralite;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private TextView nameText;
    private TextView handleText;
    private TextView emailText;
    private TextView idText;
    private Call<User> userCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        ImageButton backButton = findViewById(R.id.btnBackProfile);
        ImageButton logoutButton = findViewById(R.id.btnLogoutProfile);
        nameText = findViewById(R.id.textProfileName);
        handleText = findViewById(R.id.textProfileHandle);
        emailText = findViewById(R.id.textProfileEmail);
        idText = findViewById(R.id.textProfileId);

        long userId = getIntent().getLongExtra(AppConstants.EXTRA_USER_ID, -1L);
        if (userId <= 0) {
            AppSession.clear(this);
            Toast.makeText(this, R.string.error_invalid_user_session, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        idText.setText(getString(R.string.profile_id_dynamic, userId));
        handleText.setText(getString(R.string.profile_handle_dynamic, userId));

        backButton.setOnClickListener(v -> finish());
        logoutButton.setOnClickListener(v -> logout());
        loadUser(userId);
    }

    private void loadUser(long userId) {
        userCall = RetrofitClient.getApi().getUserById(userId);
        userCall.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(ProfileActivity.this, R.string.error_profile_load_failed, Toast.LENGTH_SHORT).show();
                    return;
                }
                renderUser(response.body());
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                Toast.makeText(ProfileActivity.this, R.string.error_server_unreachable, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderUser(User user) {
        String username = user.getUsername() == null ? getString(R.string.profile_name) : user.getUsername();
        nameText.setText(username);
        handleText.setText("@" + username);
        String email = user.getEmail() == null || user.getEmail().trim().isEmpty()
                ? getString(R.string.profile_email_missing)
                : user.getEmail();
        emailText.setText(getString(R.string.profile_email_dynamic, email));
        if (user.getId() != null) {
            idText.setText(getString(R.string.profile_id_dynamic, user.getId()));
        }
    }

    private void logout() {
        AppSession.clear(this);
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        if (userCall != null) {
            userCall.cancel();
        }
        super.onDestroy();
    }
}
