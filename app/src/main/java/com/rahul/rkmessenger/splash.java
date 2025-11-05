package com.rahul.rkmessenger;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.airbnb.lottie.LottieAnimationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class splash extends AppCompatActivity {
    ImageView logo;
    TextView name, own1, own2;
    Animation topAnim, bottomAnim, scaleAnim;
    LottieAnimationView lottieAnimationView;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        lottieAnimationView = findViewById(R.id.lottieAnim);
        logo = findViewById(R.id.logoimg);
        name = findViewById(R.id.logonameimg);
        own1 = findViewById(R.id.ownone);
        own2 = findViewById(R.id.owntwo);

        topAnim = AnimationUtils.loadAnimation(this, R.anim.top_animation);
        bottomAnim = AnimationUtils.loadAnimation(this, R.anim.bottom_animation);
        scaleAnim = AnimationUtils.loadAnimation(this, R.anim.scale_animation);

        logo.setAnimation(topAnim);
        name.setAnimation(topAnim);
        lottieAnimationView.setAnimation(scaleAnim);
        own1.setAnimation(bottomAnim);
        own2.setAnimation(bottomAnim);

        lottieAnimationView.playAnimation();

        auth = FirebaseAuth.getInstance();

        // Delay splash for 4 seconds
        new Handler().postDelayed(() -> {
            FirebaseUser currentUser = auth.getCurrentUser();

            if (currentUser != null) {
                //  User already logged in go to MainActivity
                startActivity(new Intent(splash.this, MainActivity.class));
            } else {
                // Not logged in go to Login screen
                startActivity(new Intent(splash.this, login.class));
            }

            finish();
        }, 4000);
    }
}
