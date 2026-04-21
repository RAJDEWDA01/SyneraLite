package com.example.syneralite;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import io.reactivex.android.schedulers.AndroidSchedulers;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import ua.naiksoftware.stomp.Stomp;
import ua.naiksoftware.stomp.StompClient;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private RecyclerView chatRecyclerView;
    private EditText messageInput;
    private Button sendButton;
    private ImageButton openProfileButton;
    private ImageButton logoutButton;
    private TextView typingIndicator;
    private TextView chatStatusTextView;
    private Spinner contactSpinner;
    private ImageButton applyPeerButton;

    private final List<Message> messageList = new ArrayList<>();
    private final List<User> contacts = new ArrayList<>();
    private MessageAdapter messageAdapter;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private final Handler typingHandler = new Handler(Looper.getMainLooper());
    private boolean hasSentTypingEvent;

    private StompClient stompClient;
    private long myUserId;
    private long targetUserId;
    private Call<List<NetworkMessage>> historyCall;
    private Call<User> peerCall;
    private Call<List<User>> usersCall;
    private final Runnable typingStopRunnable = this::stopTypingIfNeeded;
    private final TextWatcher typingTextWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            // No-op.
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            handleLocalTypingInput(s);
        }

        @Override
        public void afterTextChanged(Editable s) {
            // No-op.
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        chatRecyclerView = findViewById(R.id.chatRecyclerView);
        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);
        openProfileButton = findViewById(R.id.btnOpenProfile);
        logoutButton = findViewById(R.id.btnLogout);
        typingIndicator = findViewById(R.id.textTypingIndicator);
        chatStatusTextView = findViewById(R.id.textChatStatus);
        contactSpinner = findViewById(R.id.contactSpinner);
        applyPeerButton = findViewById(R.id.btnApplyPeer);
        sendButton.setEnabled(false);
        messageInput.addTextChangedListener(typingTextWatcher);

        messageAdapter = new MessageAdapter(messageList);
        chatRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        chatRecyclerView.setAdapter(messageAdapter);

        myUserId = getIntent().getLongExtra(AppConstants.EXTRA_USER_ID, -1L);
        if (myUserId <= 0) {
            AppSession.clear(this);
            Toast.makeText(this, R.string.error_invalid_user_session, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        targetUserId = (myUserId == AppConstants.PRIMARY_USER_ID)
                ? AppConstants.SECONDARY_USER_ID
                : AppConstants.PRIMARY_USER_ID;
        chatStatusTextView.setText(R.string.chat_contact_loading);
        setContactLabels(Collections.singletonList(getString(R.string.chat_contact_loading)));

        sendButton.setOnClickListener(v -> onSendClicked());
        openProfileButton.setOnClickListener(v -> openProfile());
        logoutButton.setOnClickListener(v -> logout());
        applyPeerButton.setOnClickListener(v -> loadContacts());

        connectWebSocket();
        loadContacts();
    }

    private void openProfile() {
        Intent intent = new Intent(this, ProfileActivity.class);
        intent.putExtra(AppConstants.EXTRA_USER_ID, myUserId);
        startActivity(intent);
    }

    private void logout() {
        AppSession.clear(this);
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    private void onSendClicked() {
        String messageText = messageInput.getText().toString().trim();
        if (messageText.isEmpty()) {
            return;
        }

        if (messageText.length() > AppConstants.MESSAGE_MAX_LENGTH) {
            Toast.makeText(this, R.string.error_message_too_long, Toast.LENGTH_SHORT).show();
            return;
        }

        if (stompClient == null || !stompClient.isConnected()) {
            Toast.makeText(this, R.string.error_connecting_server, Toast.LENGTH_SHORT).show();
            return;
        }

        final String jsonPayload;
        try {
            jsonPayload = ChatPayloadFactory.create(myUserId, targetUserId, messageText);
        } catch (IllegalArgumentException ex) {
            Log.e(TAG, "Invalid outgoing payload", ex);
            Toast.makeText(this, R.string.error_send_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        appendMessage(messageText, true);
        stopTypingIfNeeded();

        Disposable sendDisposable = stompClient.send(
                RealtimeRouteResolver.chatDestination(),
                jsonPayload
        ).subscribe(
                () -> Log.d(TAG, "Message sent"),
                throwable -> {
                    Log.e(TAG, "Failed to send message", throwable);
                    Toast.makeText(MainActivity.this, R.string.error_send_failed, Toast.LENGTH_SHORT).show();
                }
        );
        disposables.add(sendDisposable);

        messageInput.setText("");
    }

    private void loadContacts() {
        long preferredContactId = getSelectedContactId();
        if (preferredContactId <= 0) {
            preferredContactId = targetUserId;
        }

        if (usersCall != null) {
            usersCall.cancel();
        }

        long finalPreferredContactId = preferredContactId;
        usersCall = RetrofitClient.getApi().getUsers();
        usersCall.enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    loadPeerAndHistory(targetUserId);
                    return;
                }

                contacts.clear();
                for (User user : response.body()) {
                    if (user.getId() == null || user.getId() <= 0 || user.getId() == myUserId) {
                        continue;
                    }
                    contacts.add(user);
                }

                if (contacts.isEmpty()) {
                    setContactLabels(Collections.singletonList(getString(R.string.chat_contact_empty)));
                    Toast.makeText(MainActivity.this, R.string.error_peer_not_found, Toast.LENGTH_SHORT).show();
                    return;
                }

                setContactLabels(buildContactLabels());
                int selectedIndex = findContactIndex(finalPreferredContactId);
                if (selectedIndex < 0) {
                    selectedIndex = 0;
                }
                contactSpinner.setSelection(selectedIndex);
                applyPeer(contacts.get(selectedIndex));
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                Log.e(TAG, "Contact lookup failed", t);
                Toast.makeText(MainActivity.this, R.string.error_server_unreachable, Toast.LENGTH_SHORT).show();
                loadPeerAndHistory(targetUserId);
            }
        });
    }

    private long getSelectedContactId() {
        int selectedPosition = contactSpinner.getSelectedItemPosition();
        if (selectedPosition < 0 || selectedPosition >= contacts.size()) {
            return -1L;
        }

        Long selectedId = contacts.get(selectedPosition).getId();
        return selectedId == null ? -1L : selectedId;
    }

    private List<String> buildContactLabels() {
        List<String> labels = new ArrayList<>();
        for (User user : contacts) {
            labels.add(user.getUsername() + "  #" + user.getId());
        }
        return labels;
    }

    private int findContactIndex(long contactId) {
        for (int i = 0; i < contacts.size(); i++) {
            Long userId = contacts.get(i).getId();
            if (userId != null && userId == contactId) {
                return i;
            }
        }
        return -1;
    }

    private void setContactLabels(List<String> labels) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                labels
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        contactSpinner.setAdapter(adapter);
    }

    private void loadPeerAndHistory(long nextTargetUserId) {
        if (nextTargetUserId <= 0 || nextTargetUserId == myUserId) {
            Toast.makeText(this, R.string.error_peer_invalid, Toast.LENGTH_SHORT).show();
            return;
        }

        if (peerCall != null) {
            peerCall.cancel();
        }

        peerCall = RetrofitClient.getApi().getUserById(nextTargetUserId);
        peerCall.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(MainActivity.this, R.string.error_peer_not_found, Toast.LENGTH_SHORT).show();
                    return;
                }

                applyPeer(response.body());
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                Log.e(TAG, "Peer lookup failed", t);
                Toast.makeText(MainActivity.this, R.string.error_server_unreachable, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyPeer(User peer) {
        if (peer == null || peer.getId() == null || peer.getId() <= 0 || peer.getId() == myUserId) {
            Toast.makeText(this, R.string.error_peer_invalid, Toast.LENGTH_SHORT).show();
            return;
        }
        targetUserId = peer.getId();
        chatStatusTextView.setText(getString(R.string.chat_peer_status, peer.getUsername(), peer.getId()));
        stopTypingIfNeeded();
        messageAdapter.replaceMessages(new ArrayList<>());
        fetchChatHistory();
    }

    private void connectWebSocket() {
        stompClient = Stomp.over(Stomp.ConnectionProvider.OKHTTP, BuildConfig.WS_BASE_URL);

        Disposable lifecycleDisposable = stompClient.lifecycle()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(lifecycleEvent -> {
                    switch (lifecycleEvent.getType()) {
                        case OPENED:
                            sendButton.setEnabled(true);
                            Toast.makeText(this, R.string.connected_backend, Toast.LENGTH_SHORT).show();
                            break;
                        case ERROR:
                            sendButton.setEnabled(false);
                            Log.e(TAG, "Connection error", lifecycleEvent.getException());
                            break;
                        case CLOSED:
                            sendButton.setEnabled(false);
                            Log.d(TAG, "Connection closed");
                            break;
                    }
                }, throwable -> Log.e(TAG, "Lifecycle stream crashed", throwable));
        disposables.add(lifecycleDisposable);

        subscribeToIncomingMessageTopics();
        subscribeToTypingTopics();

        stompClient.connect();
    }

    private void subscribeToIncomingMessageTopics() {
        List<String> routes = RealtimeRouteResolver.messageTopicRoutes(myUserId);
        for (String route : routes) {
            Disposable topicDisposable = stompClient.topic(route)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(topicMessage -> {
                        try {
                            JSONObject jsonObject = new JSONObject(topicMessage.getPayload());
                            long senderId = extractNestedUserId(jsonObject, "sender");
                            if (senderId > 0 && senderId != targetUserId) {
                                return;
                            }
                            String content = jsonObject.optString("content", "");
                            if (!content.isEmpty()) {
                                appendMessage(content, false);
                            }
                        } catch (Exception e) {
                            Log.e(TAG, "Error reading incoming message", e);
                        }
                    }, throwable -> Log.e(TAG, "Inbox listener crashed for route: " + route, throwable));
            disposables.add(topicDisposable);
        }
        Log.d(TAG, "Subscribed to message routes: " + routes);
    }

    private void subscribeToTypingTopics() {
        List<String> routes = RealtimeRouteResolver.typingTopicRoutes(myUserId);
        for (String route : routes) {
            Disposable typingTopicDisposable = stompClient.topic(route)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(topicMessage -> {
                        try {
                            JSONObject typingJson = new JSONObject(topicMessage.getPayload());
                            handleIncomingTypingEvent(typingJson);
                        } catch (Exception e) {
                            Log.e(TAG, "Error reading typing event", e);
                        }
                    }, throwable -> Log.e(TAG, "Typing topic crashed for route: " + route, throwable));
            disposables.add(typingTopicDisposable);
        }
        Log.d(TAG, "Subscribed to typing routes: " + routes);
    }

    private void fetchChatHistory() {
        SyneraApi api = RetrofitClient.getApi();
        historyCall = api.getChatHistory(myUserId, targetUserId);

        historyCall.enqueue(new Callback<List<NetworkMessage>>() {
            @Override
            public void onResponse(Call<List<NetworkMessage>> call, Response<List<NetworkMessage>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Log.e(TAG, "History fetch failed with code: " + response.code());
                    return;
                }

                List<NetworkMessage> pastMessages = response.body();
                List<Message> hydratedMessages = new ArrayList<>();
                for (NetworkMessage netMsg : pastMessages) {
                    boolean isMe = netMsg.getSender() != null
                            && netMsg.getSender().getId() != null
                            && netMsg.getSender().getId().equals(myUserId);
                    hydratedMessages.add(new Message(netMsg.getContent(), isMe));
                }
                messageAdapter.replaceMessages(hydratedMessages);
                if (!messageList.isEmpty()) {
                    chatRecyclerView.scrollToPosition(messageList.size() - 1);
                }
                Log.d(TAG, "Loaded " + pastMessages.size() + " messages");
            }

            @Override
            public void onFailure(Call<List<NetworkMessage>> call, Throwable t) {
                if (call.isCanceled()) {
                    return;
                }
                Log.e(TAG, "History network failure", t);
            }
        });
    }

    private void appendMessage(String content, boolean sentByMe) {
        messageList.add(new Message(content, sentByMe));
        messageAdapter.notifyItemInserted(messageList.size() - 1);
        chatRecyclerView.scrollToPosition(messageList.size() - 1);
    }

    private void handleLocalTypingInput(CharSequence text) {
        if (stompClient == null || !stompClient.isConnected()) {
            return;
        }

        String trimmed = text == null ? "" : text.toString().trim();
        if (trimmed.isEmpty()) {
            stopTypingIfNeeded();
            return;
        }

        if (!hasSentTypingEvent) {
            sendTypingEvent(true);
            hasSentTypingEvent = true;
        }
        typingHandler.removeCallbacks(typingStopRunnable);
        typingHandler.postDelayed(typingStopRunnable, AppConstants.TYPING_STOP_DELAY_MS);
    }

    private void stopTypingIfNeeded() {
        typingHandler.removeCallbacks(typingStopRunnable);
        if (!hasSentTypingEvent) {
            return;
        }
        sendTypingEvent(false);
        hasSentTypingEvent = false;
    }

    private void sendTypingEvent(boolean isTyping) {
        if (stompClient == null || !stompClient.isConnected()) {
            return;
        }

        String payload;
        try {
            payload = RealtimeEventPayloadFactory.createTypingPayload(myUserId, targetUserId, isTyping);
        } catch (IllegalArgumentException ex) {
            Log.e(TAG, "Invalid typing payload", ex);
            return;
        }

        Disposable typingDisposable = stompClient.send(
                RealtimeRouteResolver.typingDestination(),
                payload
        ).subscribe(
                () -> Log.d(TAG, "Typing event sent"),
                throwable -> Log.e(TAG, "Failed to send typing event", throwable)
        );
        disposables.add(typingDisposable);
    }

    private void handleIncomingTypingEvent(JSONObject typingJson) {
        long senderId = extractNestedUserId(typingJson, "sender");
        if (senderId > 0 && senderId != targetUserId) {
            return;
        }

        boolean isTyping = typingJson.optBoolean("typing", false);
        typingIndicator.setVisibility(isTyping ? View.VISIBLE : View.GONE);
    }

    private long extractNestedUserId(JSONObject root, String key) {
        JSONObject nested = root.optJSONObject(key);
        if (nested == null) {
            return -1L;
        }
        return nested.optLong("id", -1L);
    }

    @Override
    protected void onStart() {
        super.onStart();
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopTypingIfNeeded();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        messageInput.removeTextChangedListener(typingTextWatcher);
        typingHandler.removeCallbacks(typingStopRunnable);

        if (historyCall != null) {
            historyCall.cancel();
        }

        if (peerCall != null) {
            peerCall.cancel();
        }

        if (usersCall != null) {
            usersCall.cancel();
        }

        if (stompClient != null && stompClient.isConnected()) {
            Disposable disconnectDisposable = stompClient.disconnectCompletable().subscribe(
                    () -> Log.d(TAG, "Disconnected safely"),
                    throwable -> Log.e(TAG, "Disconnect error", throwable)
            );
            disposables.add(disconnectDisposable);
        }

        disposables.clear();
    }
}
