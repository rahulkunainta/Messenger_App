package com.rahul.rkmessenger;

import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.auth.AuthResult;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.File;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

public class registration extends AppCompatActivity {

    TextView loginbut;
    EditText rg_username, rg_email, rg_password, rg_repassword;
    Button rg_signup;
    CircleImageView rg_profileImg;

    FirebaseAuth auth;
    FirebaseDatabase database;

    Uri imageURI;
    String imageuri;

    //  Default Cloudinary image
    String defaultImage = "https://res.cloudinary.com/drb1nfshd/image/upload/v1761929368/man_x2ptwb.png";

    String emailPattern = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+";
    ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_registration);


        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Establishing Your Account...");
        progressDialog.setCancelable(false);

        loginbut = findViewById(R.id.loginbutton);
        rg_username = findViewById(R.id.rgusername);
        rg_email = findViewById(R.id.rgEmail);
        rg_password = findViewById(R.id.rgPassword);
        rg_repassword = findViewById(R.id.rgrepassword);
        rg_profileImg = findViewById(R.id.profilerg0);
        rg_signup = findViewById(R.id.signupbutton);


        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();

        loginbut.setOnClickListener(v -> {
            Intent intent = new Intent(registration.this, login.class);
            startActivity(intent);
            finish();
        });

        //  Select image from gallery
        rg_profileImg.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent, "Select Picture"), 10);
        });

        // Signup button click
        rg_signup.setOnClickListener(v -> {
            String namee = rg_username.getText().toString();
            String emaill = rg_email.getText().toString();
            String Password = rg_password.getText().toString();
            String CPassword = rg_repassword.getText().toString();

            if (TextUtils.isEmpty(namee) || TextUtils.isEmpty(emaill)
                    || TextUtils.isEmpty(Password) || TextUtils.isEmpty(CPassword)) {
                progressDialog.dismiss();
                Toast.makeText(registration.this, "Please enter valid information", Toast.LENGTH_SHORT).show();
            } else if (!emaill.matches(emailPattern)) {
                progressDialog.dismiss();
                rg_email.setError("Type a valid Email here");
            } else if (Password.length() < 6) {
                progressDialog.dismiss();
                rg_password.setError("Password must be 6 characters or more");
            } else if (!Password.equals(CPassword)) {
                progressDialog.dismiss();
                rg_password.setError("Passwords do not match");
            } else {
                auth.createUserWithEmailAndPassword(emaill, Password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            String id = task.getResult().getUser().getUid();
                            DatabaseReference reference = database.getReference().child("user").child(id);

                            if (imageURI != null) {
                                // Upload to Cloudinary
                                new Thread(() -> {
                                    try {
                                        Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                                                "cloud_name", "drb1nfshd",
                                                "api_key", "686959567462339",
                                                "api_secret", "51oJsT8XaKpLS2sHD-a6OsLKDr4"
                                        ));

                                        File file = new File(getPath(registration.this, imageURI));
                                        Map uploadResult = cloudinary.uploader().upload(file, ObjectUtils.emptyMap());
                                        imageuri = uploadResult.get("secure_url").toString();

                                    } catch (Exception e) {
                                        e.printStackTrace();
                                        imageuri = defaultImage;
                                    }

                                    runOnUiThread(() -> {
                                        Users users = new Users(id, namee, emaill, Password, CPassword, imageuri);
                                        reference.setValue(users).addOnCompleteListener(task1 -> {
                                            if (task1.isSuccessful()) {
                                                progressDialog.show();
                                                startActivity(new Intent(registration.this, MainActivity.class));
                                                finish();
                                            } else {
                                                Toast.makeText(registration.this, "Error saving user", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                                    });
                                }).start();

                            } else {
                                // No image selected use default
                                imageuri = defaultImage;
                                Users users = new Users(id, namee, emaill, Password, CPassword, imageuri);
                                reference.setValue(users).addOnCompleteListener(task12 -> {
                                    if (task12.isSuccessful()) {
                                        progressDialog.show();
                                        startActivity(new Intent(registration.this, MainActivity.class));
                                        finish();
                                    } else {
                                        Toast.makeText(registration.this, "Error saving user", Toast.LENGTH_SHORT).show();
                                    }
                                });
                            }

                        } else {
                            Toast.makeText(registration.this, task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
    }

    //  Get selected image URI result
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 10 && data != null) {
            imageURI = data.getData();
            rg_profileImg.setImageURI(imageURI);
        }
    }

    //  FileUtils logic (merged inside registration.java)
    public static String getPath(android.content.Context context, Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = context.getContentResolver().query(uri, projection, null, null, null);
        if (cursor == null) return null;
        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        String path = cursor.getString(column_index);
        cursor.close();
        return path;
    }
}