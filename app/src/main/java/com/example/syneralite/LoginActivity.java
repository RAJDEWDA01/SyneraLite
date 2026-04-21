package com.example.syneralite;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private static final int REGISTER_ROUTE_COUNT = 3;

    private EditText usernameInput;
    private Button loginButton;
    private Button registerButton;
    private Call<User> authCall;

    private enum AuthAction {
        LOGIN,
        REGISTER
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameInput = findViewById(R.id.usernameInput);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);

        loginButton.setOnClickListener(v -> submitLogin());
        registerButton.setOnClickListener(v -> submitRegister());
    }

    private void submitLogin() {
        submitAuth(AuthAction.LOGIN);
    }

    private void submitRegister() {
        submitAuth(AuthAction.REGISTER);
    }

    private void submitAuth(AuthAction action) {
        String rawUsername = usernameInput.getText().toString();
        UsernameValidator.ValidationError validationError = UsernameValidator.validate(rawUsername);

        if (validationError != UsernameValidator.ValidationError.NONE) {
            showValidationError(validationError);
            return;
        }

        String username = rawUsername.trim();
        if (action == AuthAction.REGISTER) {
            attemptRegister(username);
            return;
        }
        attemptLogin(username);
    }

    private void showValidationError(UsernameValidator.ValidationError validationError) {
        int messageRes;
        switch (validationError) {
            case EMPTY:
                messageRes = R.string.error_username_empty;
                break;
            case TOO_SHORT:
                messageRes = R.string.error_username_short;
                break;
            case TOO_LONG:
                messageRes = R.string.error_username_long;
                break;
            case INVALID_CHARACTERS:
                messageRes = R.string.error_username_invalid_characters;
                break;
            case NONE:
            default:
                return;
        }

        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
    }

    private void attemptLogin(String username) {
        setLoadingState(true, AuthAction.LOGIN);

        SyneraApi api = RetrofitClient.getApi();
        authCall = api.loginUser(username);
        authCall.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                setLoadingState(false, null);

                if (response.isSuccessful() && response.body() != null) {
                    Long userId = response.body().getId();
                    if (userId == null || userId <= 0) {
                        Toast.makeText(LoginActivity.this, R.string.error_unexpected_server_response, Toast.LENGTH_SHORT).show();
                        return;
                    }

                    navigateToChat(userId);
                    return;
                }

                if (response.code() == 404) {
                    Toast.makeText(LoginActivity.this, R.string.error_user_not_found, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(LoginActivity.this, R.string.error_login_failed, Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Login failed with code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                setLoadingState(false, null);
                Log.e(TAG, "Login network error", t);
                Toast.makeText(LoginActivity.this, R.string.error_server_unreachable, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void attemptRegister(String username) {
        setLoadingState(true, AuthAction.REGISTER);
        attemptRegisterWithFallback(username, 0);
    }

    private void attemptRegisterWithFallback(String username, int routeIndex) {
        SyneraApi api = RetrofitClient.getApi();
        authCall = createRegisterCall(api, username, routeIndex);
        if (authCall == null) {
            setLoadingState(false, null);
            Toast.makeText(this, R.string.error_register_not_supported, Toast.LENGTH_SHORT).show();
            return;
        }

        authCall.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    setLoadingState(false, null);
                    Long userId = response.body().getId();
                    if (userId == null || userId <= 0) {
                        Toast.makeText(LoginActivity.this, R.string.error_unexpected_server_response, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    navigateToChat(userId);
                    return;
                }

                if (shouldTryNextRegisterRoute(routeIndex, response.code())) {
                    attemptRegisterWithFallback(username, routeIndex + 1);
                    return;
                }

                setLoadingState(false, null);
                if (isRouteMismatchCode(response.code())) {
                    Toast.makeText(LoginActivity.this, R.string.error_register_not_supported, Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(LoginActivity.this, R.string.error_register_failed, Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Register failed with code: " + response.code());
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                setLoadingState(false, null);
                Log.e(TAG, "Register network error", t);
                Toast.makeText(LoginActivity.this, R.string.error_server_unreachable, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private Call<User> createRegisterCall(SyneraApi api, String username, int routeIndex) {
        switch (routeIndex) {
            case 0:
                return api.registerUser(username);
            case 1:
                return api.signupUser(username);
            case 2:
                return api.createUser(username);
            default:
                return null;
        }
    }

    private boolean shouldTryNextRegisterRoute(int routeIndex, int responseCode) {
        return routeIndex + 1 < REGISTER_ROUTE_COUNT && isRouteMismatchCode(responseCode);
    }

    private boolean isRouteMismatchCode(int responseCode) {
        return responseCode == 404 || responseCode == 405;
    }

    private void navigateToChat(long userId) {
        AppSession.saveUser(this, userId);
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra(AppConstants.EXTRA_USER_ID, userId);
        startActivity(intent);
        finish();
    }

    private void setLoadingState(boolean isLoading, AuthAction action) {
        loginButton.setEnabled(!isLoading);
        registerButton.setEnabled(!isLoading);
        usernameInput.setEnabled(!isLoading);

        if (!isLoading) {
            loginButton.setText(R.string.login_button);
            registerButton.setText(R.string.register_button);
            return;
        }

        if (action == AuthAction.REGISTER) {
            loginButton.setText(R.string.login_button);
            registerButton.setText(R.string.register_in_progress);
            return;
        }

        loginButton.setText(R.string.login_in_progress);
        registerButton.setText(R.string.register_button);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (authCall != null) {
            authCall.cancel();
        }
    }
}
