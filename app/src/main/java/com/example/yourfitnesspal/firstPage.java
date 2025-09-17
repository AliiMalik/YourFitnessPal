package com.example.yourfitnesspal;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageSwitcher;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class firstPage extends AppCompatActivity {

    private ImageView userIcon;
    private Button TakeCtrlBtn;

    private ImageView facebook;
    private ImageView instagram;
    private ImageView youtube;
    private ImageView github;
    private ImageView discord;

    private Button SignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //check if session is already active
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            // User is already logged in, go to dashboard
            startActivity(new Intent(this, dashboard.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_firstpage);  // Inflate layout

        userIcon = findViewById(R.id.user);
        TakeCtrlBtn = findViewById(R.id.take_control_btn);
        SignUp = findViewById(R.id.signup_firstpage);
        facebook = findViewById(R.id.ic_facebook);
        instagram = findViewById(R.id.ic_instagram);
        youtube = findViewById(R.id.ic_youtube);
        github = findViewById(R.id.ic_github);
        discord = findViewById(R.id.ic_discord);

        // Set click listeners for social media icons
        facebook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("https://www.facebook.com"));
                startActivity(intent);

            }
        });

        instagram.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("https://www.instagram.com"));
                startActivity(intent);

            }
        });

        youtube.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("https://www.youtube.com"));

                startActivity(intent);

            }
        });

        github.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("https://www.github.com"));

                startActivity(intent);
            }
        });

        discord.setOnClickListener(new View.OnClickListener() {
                                       @Override
                                       public void onClick(View v) {

                                           Intent intent = new Intent(Intent.ACTION_VIEW);
                                           intent.setData(Uri.parse("https://www.discord.com"));
                                           startActivity(intent);
                                       }
                                   });

        TakeCtrlBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(firstPage.this, SignUP.class);
                startActivity(intent);
            }
        });

        SignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(firstPage.this, SignUP.class);
                startActivity(intent);
            }
        });

        // Set click listener to open SignIn activity
        userIcon.setOnClickListener(v -> {
            Intent intent = new Intent(firstPage.this, SignIn.class);
            startActivity(intent);
        });

        ImageSwitcher imageSwitcher = findViewById(R.id.image_switcher);
        TextView reviewText = findViewById(R.id.review_text);
        Button btnPrev = findViewById(R.id.btn_prev);
        Button btnNext = findViewById(R.id.btn_next);

        // Review images and text
        int[] images = {R.drawable.model1, R.drawable.model2, R.drawable.model3};
        String[] reviews = {
                "“This app completely changed my lifestyle. Highly recommended!”",
                "“Lost 20kg in 6 months using YourFitnessPal! \n I literally love this app”",
                "“Perfect blend of design and utility. A must-have for fitness lovers.”"
        };

        final int[] currentIndex = {0};

        // Image view factory setup
        imageSwitcher.setFactory(() -> {
            ImageView imageView = new ImageView(this);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setLayoutParams(new ImageSwitcher.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));
            return imageView;
        });

        // Initial image and review
        imageSwitcher.setImageResource(images[currentIndex[0]]);
        reviewText.setText(reviews[currentIndex[0]]);

        // Button Listeners
        btnPrev.setOnClickListener(v -> {
            currentIndex[0] = (currentIndex[0] - 1 + images.length) % images.length;
            imageSwitcher.setImageResource(images[currentIndex[0]]);
            reviewText.setText(reviews[currentIndex[0]]);
        });

        btnNext.setOnClickListener(v -> {
            currentIndex[0] = (currentIndex[0] + 1) % images.length;
            imageSwitcher.setImageResource(images[currentIndex[0]]);
            reviewText.setText(reviews[currentIndex[0]]);
        });
    }
}
