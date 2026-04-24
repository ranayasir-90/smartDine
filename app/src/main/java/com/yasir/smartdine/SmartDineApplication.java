package com.yasir.smartdine;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class SmartDineApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize Firebase
        FirebaseApp.initializeApp(this);
    }
}

