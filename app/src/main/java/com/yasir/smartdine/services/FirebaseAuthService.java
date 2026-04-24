package com.yasir.smartdine.services;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import com.yasir.smartdine.models.User;

public class FirebaseAuthService {
    private static FirebaseAuthService instance;
    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firestore;
    private SharedPreferences prefs;

    private FirebaseAuthService(Context context) {
        firebaseAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
    }

    public static synchronized FirebaseAuthService getInstance(Context context) {
        if (instance == null) {
            instance = new FirebaseAuthService(context);
        }
        return instance;
    }

    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    public boolean isLoggedIn() {
        return firebaseAuth.getCurrentUser() != null;
    }

    public void signUp(String email, String password, String name, String phone, AuthCallback callback) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            // Create user document in Firestore
                            User userModel = new User(user.getUid(), name, email, phone);
                            firestore.collection("users")
                                    .document(user.getUid())
                                    .set(userModel)
                                    .addOnSuccessListener(aVoid -> {
                                        saveUserToPrefs(user.getUid(), name, email);
                                        callback.onSuccess(user);
                                    })
                                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
                        }
                    } else {
                        callback.onError(task.getException() != null ? 
                                task.getException().getMessage() : "Sign up failed");
                    }
                });
    }

    public void signIn(String email, String password, AuthCallback callback) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            // Load user data from Firestore
                            firestore.collection("users")
                                    .document(user.getUid())
                                    .get()
                                    .addOnSuccessListener(documentSnapshot -> {
                                        if (documentSnapshot.exists()) {
                                            User userModel = documentSnapshot.toObject(User.class);
                                            if (userModel != null) {
                                                saveUserToPrefs(user.getUid(), 
                                                        userModel.getName(), 
                                                        userModel.getEmail());
                                            }
                                        }
                                        callback.onSuccess(user);
                                    })
                                    .addOnFailureListener(e -> callback.onError(e.getMessage()));
                        }
                    } else {
                        callback.onError(task.getException() != null ? 
                                task.getException().getMessage() : "Sign in failed");
                    }
                });
    }

    public void signOut() {
        firebaseAuth.signOut();
        SharedPreferences.Editor editor = prefs.edit();
        editor.clear();
        editor.apply();
    }

    private void saveUserToPrefs(String userId, String name, String email) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putBoolean("is_logged_in", true);
        editor.putString("user_id", userId);
        editor.putString("user_name", name);
        editor.putString("user_email", email);
        editor.apply();
    }

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onError(String error);
    }
}

