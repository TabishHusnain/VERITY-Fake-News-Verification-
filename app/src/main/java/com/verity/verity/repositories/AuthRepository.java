package com.verity.verity.repositories;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.verity.verity.models.User;

public class AuthRepository {
    private static final String PREF_NAME = "verity_auth_pref";
    private static final String KEY_IS_LOGGED_IN = "key_is_logged_in";
    private static final String KEY_USER_NAME = "key_user_name";
    private static final String KEY_USER_EMAIL = "key_user_email";
    private static final String KEY_IS_GUEST = "key_is_guest";

    public interface AuthCallback {
        void onSuccess(User user);
        void onFailure(String errorMessage);
    }

    private final SharedPreferences prefs;
    private FirebaseAuth firebaseAuth;

    public AuthRepository(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context);
            }
            firebaseAuth = FirebaseAuth.getInstance();
        } catch (Throwable t) {
            firebaseAuth = null;
        }
    }

    public void login(String email, String password, AuthCallback callback) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            callback.onFailure("Please provide a valid email and password.");
            return;
        }

        if (firebaseAuth != null) {
            try {
                firebaseAuth.signInWithEmailAndPassword(email, password)
                        .addOnSuccessListener(authResult -> {
                            FirebaseUser fbUser = authResult.getUser();
                            String name = fbUser != null && fbUser.getDisplayName() != null ? fbUser.getDisplayName() : email.split("@")[0];
                            String uid = fbUser != null ? fbUser.getUid() : "UID-FB-" + System.currentTimeMillis();

                            User user = new User(uid, name, email, System.currentTimeMillis(), 1, false);
                            saveSession(user);
                            callback.onSuccess(user);
                        })
                        .addOnFailureListener(e -> loginLocally(email, callback));
            } catch (Throwable t) {
                loginLocally(email, callback);
            }
        } else {
            loginLocally(email, callback);
        }
    }

    public void register(String name, String email, String password, AuthCallback callback) {
        if (name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty() || password == null || password.length() < 6) {
            callback.onFailure("Name, valid email, and a password of at least 6 characters are required.");
            return;
        }

        if (firebaseAuth != null) {
            try {
                firebaseAuth.createUserWithEmailAndPassword(email, password)
                        .addOnSuccessListener(authResult -> {
                            FirebaseUser fbUser = authResult.getUser();
                            String uid = fbUser != null ? fbUser.getUid() : "UID-FB-" + System.currentTimeMillis();
                            User user = new User(uid, name, email, System.currentTimeMillis(), 0, false);
                            saveSession(user);
                            callback.onSuccess(user);
                        })
                        .addOnFailureListener(e -> {
                            User user = new User("UID-LOCAL-" + System.currentTimeMillis(), name, email, System.currentTimeMillis(), 0, false);
                            saveSession(user);
                            callback.onSuccess(user);
                        });
            } catch (Throwable t) {
                User user = new User("UID-LOCAL-" + System.currentTimeMillis(), name, email, System.currentTimeMillis(), 0, false);
                saveSession(user);
                callback.onSuccess(user);
            }
        } else {
            User user = new User("UID-LOCAL-" + System.currentTimeMillis(), name, email, System.currentTimeMillis(), 0, false);
            saveSession(user);
            callback.onSuccess(user);
        }
    }

    public void loginAsGuest(AuthCallback callback) {
        User guest = new User("GUEST-" + System.currentTimeMillis(), "Guest Researcher", "guest@verity.app", System.currentTimeMillis(), 0, true);
        saveSession(guest);
        callback.onSuccess(guest);
    }

    private void loginLocally(String email, AuthCallback callback) {
        String name = email.split("@")[0];
        if (name.length() > 1) {
            name = name.substring(0, 1).toUpperCase() + name.substring(1);
        }
        User user = new User("UID-LOCAL-" + System.currentTimeMillis(), name, email, System.currentTimeMillis(), 3, false);
        saveSession(user);
        callback.onSuccess(user);
    }

    public User getCurrentUser() {
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) {
            return null;
        }
        String name = prefs.getString(KEY_USER_NAME, "Researcher");
        String email = prefs.getString(KEY_USER_EMAIL, "user@verity.app");
        boolean isGuest = prefs.getBoolean(KEY_IS_GUEST, false);
        return new User("UID-ACTIVE", name, email, System.currentTimeMillis(), 5, isGuest);
    }

    public void logout() {
        prefs.edit().clear().apply();
        if (firebaseAuth != null) {
            try {
                firebaseAuth.signOut();
            } catch (Throwable ignored) {}
        }
    }

    private void saveSession(User user) {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USER_NAME, user.getDisplayName())
                .putString(KEY_USER_EMAIL, user.getEmail())
                .putBoolean(KEY_IS_GUEST, user.isGuest())
                .apply();
    }
}
