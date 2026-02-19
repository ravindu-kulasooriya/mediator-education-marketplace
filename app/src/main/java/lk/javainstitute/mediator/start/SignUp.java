package lk.javainstitute.mediator.start;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.io.IOException;
import java.util.HashMap;
import java.util.Random;

import lk.javainstitute.mediator.R;
import lk.javainstitute.mediator.model.Student_DTO;
import okhttp3.OkHttpClient;
import okhttp3.Request;

public class SignUp extends Fragment {

    private FirebaseFirestore db;
    private HashMap<String, Object> map;
    private String verification_code;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View fragmentView = inflater.inflate(R.layout.fragment_sign_up, container, false);

        db = FirebaseFirestore.getInstance();


//        Spinner cities = fragmentView.findViewById(R.id.signup_city);
//
//        ArrayList<String> cityList = new ArrayList<>();
//        cityList.add("Select City");
//        db.collection("city").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
//            @Override
//            public void onComplete(@NonNull Task<QuerySnapshot> task) {
//                List<DocumentSnapshot> documentSnapshotList = task.getResult().getDocuments();
//
//                for (DocumentSnapshot document : documentSnapshotList) {
//                    cityList.add(String.valueOf(document.get("name")));
//                }
//            }
//        });
//
//        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
//                requireActivity(),
//                R.layout.spinner_item,
//                cityList
//        );
//
//        cities.setAdapter(cityAdapter);

//        Spinner grades = fragmentView.findViewById(R.id.signup_grade);
//
//        ArrayList<String> gradeList = new ArrayList<>();
//        gradeList.add("Select Grade");
//        gradeList.add("12");
//        gradeList.add("13");
//
//        ArrayAdapter<String> gradeAdapter = new ArrayAdapter<>(
//                requireActivity(),
//                R.layout.spinner_item,
//                gradeList
//        );
//
//        grades.setAdapter(gradeAdapter);

        Button btn1 = fragmentView.findViewById(R.id.signup_btn1);
        Button btn2 = fragmentView.findViewById(R.id.signup_btn2);

        EditText editText5 = fragmentView.findViewById(R.id.signup_pw);

        ImageView showPassword = fragmentView.findViewById(R.id.show_password);
        showPassword.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        // When the user presses the image, show the password
                        editText5.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                        editText5.setSelection(editText5.getText().length()); // Set cursor position at the end
                        break;

                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        // When the user releases the image, hide the password
                        editText5.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                        editText5.setSelection(editText5.getText().length()); // Set cursor position at the end
                        break;
                }
                return true;
            }
        });

        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                EditText editText1 = fragmentView.findViewById(R.id.signup_nic);
                String nic = editText1.getText().toString();

                EditText editText2 = fragmentView.findViewById(R.id.signup_email);
                String email = editText2.getText().toString();

                EditText editText3 = fragmentView.findViewById(R.id.signup_fname);
                String fname = editText3.getText().toString();

                EditText editText4 = fragmentView.findViewById(R.id.signup_lname);
                String lname = editText4.getText().toString();

                String password = editText5.getText().toString();
                Log.i("password", password);
//                RadioGroup radioGroup = fragmentView.findViewById(R.id.radioGroup);

//                String city = cities.getSelectedItem().toString();
//                String grade = grades.getSelectedItem().toString();

                if (!nic.matches("^([0-9]{9}[x|X|v|V]|[0-9]{12})$")) {
                    Toast.makeText(requireActivity(), "Invalid NIC", Toast.LENGTH_SHORT).show();
                } else if (!email.matches("^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$")) {
                    Toast.makeText(requireActivity(), "Invalid Email address", Toast.LENGTH_SHORT).show();
                } else if (fname.isEmpty()) {
                    Toast.makeText(requireActivity(), "First name cannot be empty", Toast.LENGTH_SHORT).show();
                } else if (lname.isEmpty()) {
                    Toast.makeText(requireActivity(), "Last name cannot be empty", Toast.LENGTH_SHORT).show();
                } else
//                    if(radioGroup.getCheckedRadioButtonId() == -1){
//                    Toast.makeText(getActivity(), "Please select your grade", Toast.LENGTH_SHORT).show();
//                    if (city.equals("Select City")) {
//                    Toast.makeText(requireActivity(), "Please select a valid city", Toast.LENGTH_SHORT).show();
//                } else if (grade.equals("Select Grade")) {
//                    Toast.makeText(requireActivity(), "Please select a valid grade", Toast.LENGTH_SHORT).show();
//                } else
                    if (password.length() < 5) {

                        Toast.makeText(getActivity(), "Password should contain at least 5 characters", Toast.LENGTH_SHORT).show();
                    } else {

                        map = new HashMap<>();

//                    String grade;
//
//                    int selectedId = radioGroup.getCheckedRadioButtonId();
//                    RadioButton selectedRadioButton = fragmentView.findViewById(selectedId);
//
//                    if(selectedRadioButton.getText().toString().equals("Grade 12")) {
//                        grade = "12";
//                    }else {
//                        grade = "13";
//                    }


                        db.collection("student")
                                .whereEqualTo("nic", nic)
                                .get()
                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                                            Toast.makeText(requireActivity(), "User with the same NIC already registered!", Toast.LENGTH_SHORT).show();
                                        } else {

                                            db.collection("student")
                                                    .whereEqualTo("email", email)
                                                    .get()
                                                    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                                        @Override
                                                        public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                                            if (task.isSuccessful() && !task.getResult().isEmpty()) {
                                                                Toast.makeText(requireActivity(), "User with the same mobile number already registered!", Toast.LENGTH_SHORT).show();
                                                            } else {

//                                                            db.collection("city")
//                                                                    .whereEqualTo("name", city)
//                                                                    .get()
//                                                                    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
//                                                                        @Override
//                                                                        public void onComplete(@NonNull Task<QuerySnapshot> task) {
//
//                                                                            for (DocumentSnapshot document : task.getResult()) {

                                                                new Thread(new Runnable() {
                                                                    @Override
                                                                    public void run() {

                                                                        Random random = new Random();
                                                                        int code = 10000 + random.nextInt(90000);

                                                                        boolean success = true;
                                                                        OkHttpClient client = new OkHttpClient();
                                                                        Request request = new Request.Builder()
                                                                                .url(LoginActivity.ngrok + "/Mediator/SendMail?email=" + email + "&code=" + String.valueOf(code))
                                                                                .build();

                                                                        try {
                                                                            client.newCall(request).execute();
                                                                        } catch (IOException e) {
                                                                            success = false;
                                                                            Log.i("emailsend", e.getMessage());
                                                                        }

                                                                        if (success) {

                                                                            verification_code = String.valueOf(code);
                                                                            Log.i("test-db", verification_code);

                                                                            requireActivity().runOnUiThread(new Runnable() {
                                                                                @Override
                                                                                public void run() {
                                                                                    Toast.makeText(requireActivity(), "We sent a Verification Code to your Email", Toast.LENGTH_SHORT).show();

                                                                                    map.put("nic", nic);
                                                                                    map.put("email", email);
                                                                                    map.put("fname", fname);
                                                                                    map.put("lname", lname);
                                                                                    map.put("password", password);

                                                                                    verification();

//                                                                                                    Bundle bundle = new Bundle();
//                                                                                                    bundle.putString("from", "signup");
//                                                                                                    ForgotPassword forgotPassword = new ForgotPassword();
//                                                                                                    forgotPassword.setArguments(bundle);
//
//                                                                                                    requireActivity().getSupportFragmentManager().beginTransaction()
//                                                                                                            .replace(R.id.fragmentContainerView, forgotPassword)
//                                                                                                            .addToBackStack(null)
//                                                                                                            .commit();
                                                                                }
                                                                            });

                                                                        } else {
                                                                            Toast.makeText(requireActivity(), "Email sending Unsuccessful", Toast.LENGTH_SHORT).show();
                                                                        }

                                                                    }
                                                                }).start();


                                                            }

                                                        }
                                                    }).addOnFailureListener(new OnFailureListener() {
                                                        @Override
                                                        public void onFailure(@NonNull Exception e) {
                                                            Toast.makeText(requireActivity(), "Please try again later", Toast.LENGTH_SHORT).show();
                                                            Log.i("mediator-log", e.getMessage());
                                                        }
                                                    });


                                        }

//                                                    }
//                                                }).addOnFailureListener(new OnFailureListener() {
//                                                    @Override
//                                                    public void onFailure(@NonNull Exception e) {
//
//                                                        Toast.makeText(requireActivity(), "Please try again later", Toast.LENGTH_SHORT).show();
//                                                        Log.i("mediator-log", e.getMessage());
//                                                    }
//                                                });
                                    }

                                }).addOnFailureListener(new OnFailureListener() {
                                    @Override
                                    public void onFailure(@NonNull Exception e) {

                                        Toast.makeText(requireActivity(), "Please try again later", Toast.LENGTH_SHORT).show();
                                        Log.i("mediator-log", e.getMessage());
                                    }
                                });
                    }


            }
        });

        btn2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainerView, new Login())
                        .addToBackStack(null)
                        .commit();
            }
        });

        return fragmentView;
    }

    private void verification() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.TransparentDialogTheme);
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.verification, null);

        TextView textView = dialogView.findViewById(R.id.verification_text);
        textView.setText(R.string.verfication_code);
        EditText editText = dialogView.findViewById(R.id.verfication_input);
        editText.setHint(R.string.vc);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        Button button = dialogView.findViewById(R.id.button5);
        button.setText(R.string.signup_btn1);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Log.i("test-db", "1");
                String input = editText.getText().toString();
                if (input.equals(verification_code)) {

                    Log.i("test-db", "2");

                    db.collection("student").add(map)
                            .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                @Override
                                public void onSuccess(DocumentReference documentReference) {
                                    Toast.makeText(requireActivity(), "Account created. Please login", Toast.LENGTH_SHORT).show();
                                    dialog.hide();
                                    requireActivity().getSupportFragmentManager().beginTransaction()
                                            .replace(R.id.fragmentContainerView, new Login())
                                            .addToBackStack(null)
                                            .commit();
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {

                                    Log.i("test-db",e.getMessage());
//                                    Toast.makeText(requireActivity(), "Failed"+ e.getMessage(), Toast.LENGTH_SHORT).show();
                                }
                            });

                } else {
                    Toast.makeText(requireActivity(), "Invalid Verification Code", Toast.LENGTH_SHORT).show();
                }

            }
        });

        dialog.show();
    }
}