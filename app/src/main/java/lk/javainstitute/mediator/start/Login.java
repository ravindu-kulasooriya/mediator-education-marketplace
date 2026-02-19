package lk.javainstitute.mediator.start;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.nitish.typewriterview.TypeWriterView;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import lk.javainstitute.mediator.R;
import lk.javainstitute.mediator.home.MainActivity;
import lk.javainstitute.mediator.model.SQLiteHelper;
import okhttp3.OkHttpClient;
import okhttp3.Request;

public class Login extends Fragment {

    String student_id;
    FirebaseFirestore db;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View fragmentView = inflater.inflate(R.layout.fragment_login, container, false);

        TypeWriterView text = fragmentView.findViewById(R.id.textView2);
        text.animateText("Welcome to Mediator_");

        Button btn1 = fragmentView.findViewById(R.id.login_btn1);
        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                EditText nicText = fragmentView.findViewById(R.id.login_nic);
                String nic = nicText.getText().toString();

                EditText passwordText = fragmentView.findViewById(R.id.login_password);
                String password = passwordText.getText().toString();

                if (nic.isEmpty()) {
                    Toast.makeText(requireActivity(), "NIC cannot be empty", Toast.LENGTH_SHORT).show();
                } else if (password.isEmpty()) {
                    Toast.makeText(requireActivity(), "Password cannot be empty", Toast.LENGTH_SHORT).show();
                } else {

                    db = FirebaseFirestore.getInstance();

                    db.collection("student")
                            .whereEqualTo("nic", nic)
                            .whereEqualTo("password", password)
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                    if (task.isSuccessful() && !task.getResult().isEmpty()) {

                                        for (QueryDocumentSnapshot document : task.getResult()) {

                                            LoginActivity loginActivity = (LoginActivity) getActivity();

                                            SQLiteHelper helper = new SQLiteHelper(loginActivity, "mediator.db", null, 1);

                                            new Thread(new Runnable() {
                                                @Override
                                                public void run() {

                                                    SQLiteDatabase database = helper.getWritableDatabase();
                                                    ContentValues contentValues = new ContentValues();
                                                    contentValues.put("id", document.getId());
                                                    contentValues.put("nic", (String) document.get("nic"));
                                                    contentValues.put("email", (String) document.get("email"));
                                                    contentValues.put("fname", (String) document.get("fname"));
                                                    contentValues.put("lname", (String) document.get("lname"));

                                                    long id = database.insert("student", null, contentValues);
                                                    Log.i("sqliteDB", String.valueOf(id));
                                                    database.close();

                                                    SharedPreferences sharedPreferences = loginActivity.getSharedPreferences("lk.javainstitute.mediator.shared_prefs", Context.MODE_PRIVATE);
                                                    SharedPreferences.Editor editor = sharedPreferences.edit();
                                                    editor.putBoolean("newUser",false);
                                                    editor.apply();
                                                    Log.i("test-log",String.valueOf(sharedPreferences.getBoolean("newUser",true)));

                                                    Intent i = new Intent(loginActivity, MainActivity.class);
                                                    startActivity(i);
                                                }
                                            }).start();
                                        }


                                    } else {
                                        Toast.makeText(requireActivity(), "Invalid NIC or Password", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {

                                }
                            });
                }
            }
        });

//        Bundle bundle = new Bundle();
//        ForgotPassword forgotPassword = new ForgotPassword();
//        bundle.putString("from", "login");
//        forgotPassword.setArguments(bundle);

        Button btn2 = fragmentView.findViewById(R.id.login_btn2);
        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainerView, new SignUp())
                        .addToBackStack(null)
                        .commit();
            }
        });

        Button btn3 = fragmentView.findViewById(R.id.login_btn3);
        btn3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                requireActivity().getSupportFragmentManager().beginTransaction()
//                        .replace(R.id.fragmentContainerView, forgotPassword)
//                        .addToBackStack(null)
//                        .commit();

                verfication();
            }
        });


        return fragmentView;
    }

    private void verfication() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.TransparentDialogTheme);
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.verification, null);

        TypeWriterView textView = dialogView.findViewById(R.id.verification_text);
        textView.animateText("Please tell us your Email_");
        EditText editText = dialogView.findViewById(R.id.verfication_input);
        editText.setHint(R.string.email);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        Button button = dialogView.findViewById(R.id.button5);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                db = FirebaseFirestore.getInstance();

                if (textView.getText().toString().equals("Please tell us your Email_")) {

                    String email = editText.getText().toString();

                    if (!email.matches("^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$")) {
                        Toast.makeText(requireActivity(), "Invalid Email address", Toast.LENGTH_SHORT).show();
                    } else {

                        db.collection("student")
                                .whereEqualTo("email", email)
                                .get()
                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                        if (task.isSuccessful() && !task.getResult().isEmpty()) {

                                            for (QueryDocumentSnapshot document : task.getResult()) {

                                                student_id = document.getId();

                                                Random random = new Random();
                                                int code = 10000 + random.nextInt(90000);

                                                HashMap<String, Object> updateVC = new HashMap<>();
                                                updateVC.put("verification_code", code);

                                                db.collection("student")
                                                        .document(document.getId())
                                                        .update(updateVC)
                                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                            @Override
                                                            public void onSuccess(Void aVoid) {
                                                                Log.i("update vs", "Field added successfully");
                                                            }
                                                        })
                                                        .addOnFailureListener(new OnFailureListener() {
                                                            @Override
                                                            public void onFailure(@NonNull Exception e) {
                                                                Log.i("update vc", "Error adding field", e);
                                                            }
                                                        });


                                                new Thread(new Runnable() {
                                                    @Override
                                                    public void run() {

                                                        boolean success = true;
                                                        OkHttpClient client = new OkHttpClient();
//                                                        Log.i("email-send", LoginActivity.ngrok+"SendMail?email=" + email + "&code=" + String.valueOf(code));
                                                        Request request = new Request.Builder()
                                                                .url(LoginActivity.ngrok + "/Mediator/SendMail?email=" + email + "&code=" + String.valueOf(code))
                                                                .build();

                                                        try {
                                                            client.newCall(request).execute();
                                                        } catch (IOException e) {
                                                            success = false;
                                                            Log.i("email-send", e.getMessage());
                                                        }

                                                        if (success) {

                                                            getActivity().runOnUiThread(new Runnable() {
                                                                @Override
                                                                public void run() {
                                                                    textView.animateText("Enter the Verification Code we sent to your Email_");
                                                                    editText.setHint(R.string.vc);
                                                                    editText.setText("");
                                                                }
                                                            });

                                                        } else {

                                                            Toast.makeText(requireActivity(), "Unsuccessful", Toast.LENGTH_SHORT).show();
                                                        }

                                                    }
                                                }).start();

                                            }

                                        } else {

                                            Toast.makeText(requireActivity(), "Email not found", Toast.LENGTH_SHORT).show();

                                        }
                                    }
                                });


                    }
                } else {

                    String verification_code = editText.getText().toString();

                    db.collection("student").document(student_id)
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                                    DocumentSnapshot document = task.getResult();

                                    if (String.valueOf(document.get("verification_code")).equals(verification_code)) {

                                        dialog.hide();
                                        resetPassword();

                                    } else {
                                        Toast.makeText(requireActivity(), "Invalid Verification Code", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {

                                }
                            });

                }
            }
        });

        dialog.show();

    }

    private void resetPassword() {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.TransparentDialogTheme);
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.reset_password, null);

        EditText editText = dialogView.findViewById(R.id.reset_password1);
        EditText editText1 = dialogView.findViewById(R.id.reset_password2);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        Button button = dialogView.findViewById(R.id.button6);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String password = editText.getText().toString();
                String confirm_password = editText1.getText().toString();

                if (password.length() < 5) {

                    Toast.makeText(requireActivity(), "Password must have at least 5 characters" , Toast.LENGTH_SHORT).show();
                } else if (!password.equals(confirm_password)) {

                    Toast.makeText(requireActivity(), "Passwords should match", Toast.LENGTH_SHORT).show();
                } else {

                    HashMap<String, Object> map = new HashMap<>();
                    map.put("password",password);

                    db.collection("student").document(student_id)
                            .update(map)
                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {

                                    Toast.makeText(requireActivity(), "Password changed", Toast.LENGTH_SHORT).show();
                                    dialog.hide();
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {

                                }
                            });
                }
            }
        });


        dialog.show();
    }

}