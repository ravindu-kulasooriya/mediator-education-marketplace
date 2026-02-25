package lk.javainstitute.mediator.home;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.nitish.typewriterview.TypeWriterView;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.TimeZone;

import lk.javainstitute.mediator.R;
import lk.javainstitute.mediator.model.History_DTO;
import lk.javainstitute.mediator.model.SQLiteHelper;
import lk.javainstitute.mediator.start.LoginActivity;
import okhttp3.OkHttpClient;
import okhttp3.Request;

public class Profile extends Fragment {

    private FirebaseFirestore db;
    private String student_id;
    private String subject_id;
    private String city_id;
    private String grade;
    private EditText email;
    private EditText fname;
    private EditText lname;
    private EditText password;
    private SQLiteHelper helper;
    private int cityPosition;
    private int subjectPosition;
    private boolean isCitySpinnerInitialized;
    private boolean isSubjectSpinnerInitialized;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        helper = new SQLiteHelper(getActivity(), "mediator.db", null, 1);

        new Thread(() -> {
            SQLiteDatabase database = helper.getReadableDatabase();
            Cursor cursor = database.rawQuery("SELECT * FROM `student`", new String[]{});

            if (cursor.moveToFirst()) {
                student_id = cursor.getString(0);
                subject_id = cursor.getString(6);
                city_id = cursor.getString(5);
                grade = cursor.getString(7);

                Log.i("test-log",subject_id);
                cursor.close();
            }


            database.close();
        }).start();


    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View fragment = inflater.inflate(R.layout.fragment_profile, container, false);

        email = fragment.findViewById(R.id.profile_email);
        fname = fragment.findViewById(R.id.profile_fname);
        lname = fragment.findViewById(R.id.profile_lname);
        password = fragment.findViewById(R.id.profile_password);

        email.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                showEditDialog("email");
                v.performClick();
            }
            return false;
        });

        fname.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                showEditDialog("fname");
                v.performClick();
            }
            return false;
        });

        lname.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                showEditDialog("lname");
                v.performClick();
            }
            return false;
        });

        password.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                changePassword("1");
                v.performClick();
            }
            return false;
        });

        db = FirebaseFirestore.getInstance();
        db.collection("student").document(student_id)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                        email.setText(String.valueOf(task.getResult().get("email")));
                        fname.setText(String.valueOf(task.getResult().get("fname")));
                        lname.setText(String.valueOf(task.getResult().get("lname")));
                        password.setText(R.string.signup_pw);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                    }
                });

        Spinner cities = fragment.findViewById(R.id.spinner);

        ArrayList<String> cityList = new ArrayList<>();
        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                requireActivity(),
                R.layout.spinner_item,
                cityList
        );

        cities.setAdapter(cityAdapter);
        cities.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isCitySpinnerInitialized) {
                    String selectedItem = parent.getItemAtPosition(position).toString();
                    updateDatabase("city",selectedItem);
                } else {
                    isCitySpinnerInitialized = true;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        db.collection("city").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    List<DocumentSnapshot> documentSnapshotList = task.getResult().getDocuments();

                    for (DocumentSnapshot document : documentSnapshotList) {
                        cityList.add(String.valueOf(document.get("name")));

                        if (String.valueOf(document.getId()).equals(city_id)) {
                            cityPosition = cityList.indexOf(String.valueOf(document.get("name")));
                        }
                    }

                    cityAdapter.notifyDataSetChanged();

                    if (cityPosition >= 0) {
                        cities.setSelection(cityPosition);
                    }
                } else {
                    Log.e("Firestore", "Error fetching cities", task.getException());
                }
            }
        });


        Spinner subjectStreams = fragment.findViewById(R.id.spinner2);

        ArrayList<String> subjectList = new ArrayList<>();
        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                requireActivity(),
                R.layout.spinner_item,
                subjectList
        );

        subjectStreams.setAdapter(subjectAdapter);
        subjectStreams.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isSubjectSpinnerInitialized) {
                    String selectedItem = parent.getItemAtPosition(position).toString();
                    updateDatabase("subject",selectedItem);
                } else {
                    isSubjectSpinnerInitialized = true;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        db.collection("subject_stream").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                if (task.isSuccessful()) {
                    List<DocumentSnapshot> documentSnapshotList = task.getResult().getDocuments();

                    for (DocumentSnapshot document : documentSnapshotList) {
                        subjectList.add(String.valueOf(document.get("name")));

                        if (String.valueOf(document.getId()).equals(subject_id)) {
                            subjectPosition = subjectList.indexOf(String.valueOf(document.get("name")));
                        }
                    }

                    subjectAdapter.notifyDataSetChanged();

                    if (subjectPosition >= 0) {
                        subjectStreams.setSelection(subjectPosition);
                    }
                } else {
                    Log.e("Firestore", "Error fetching subjects", task.getException());
                }
            }
        });

        RadioGroup gradeGroup = fragment.findViewById(R.id.radioGroup);
        RadioButton grade12Button = fragment.findViewById(R.id.radioButton3);
        RadioButton grade13Button = fragment.findViewById(R.id.radioButton4);

        if (grade.equals("12")) {
            gradeGroup.check(grade12Button.getId());
        } else if (grade.equals("13")) {
            gradeGroup.check(grade13Button.getId());
        }

        gradeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if(checkedId==R.id.radioButton3){

                updateDatabase("grade","12");

            }else if(checkedId==R.id.radioButton4){

                updateDatabase("grade","13");
            }
        });

        RecyclerView recyclerView = fragment.findViewById(R.id.payment_history);
        ArrayList<History_DTO> payments = new ArrayList<>();
        PaymentsAdapter paymentsAdapter = new PaymentsAdapter(payments,requireActivity());
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.setAdapter(paymentsAdapter);

        DocumentReference studentReference = db.collection("student").document(student_id);

        db.collection("payments").whereEqualTo("student_id",studentReference)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {

                        for(QueryDocumentSnapshot document : task.getResult()){

                            History_DTO paymentsDto = new History_DTO();

                            Timestamp timestamp = document.getTimestamp("date_time");
                            Date date = timestamp.toDate();
                            SimpleDateFormat dateFormat = new SimpleDateFormat("MMMM d, yyyy 'at' h:mm:ss a z", Locale.getDefault());
                            dateFormat.setTimeZone(TimeZone.getTimeZone("UTC+5:30"));
                            String formattedDate = dateFormat.format(date);

                            paymentsDto.setTransaction_datetime(formattedDate);

                            DocumentReference classReference = (DocumentReference) document.get("class_id");

                            classReference.get()
                                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                        @Override
                                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                                            DocumentSnapshot document = task.getResult();
                                            String institute_id = document.getString("institute_id");
                                            String teacher_id = document.getString("teacher_id");
                                            String time = document.getString("start_time")+" to "+document.getString("end_time");
                                            paymentsDto.setFee("LKR "+document.getString("fee"));
                                            paymentsDto.setTime(time);
                                            paymentsDto.setDay(document.getString("day"));

                                            db.collection("teacher").document(teacher_id)
                                                    .get()
                                                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                                        @Override
                                                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                                                            DocumentSnapshot teacherDoc = task.getResult();

                                                            paymentsDto.setTeacher(teacherDoc.getString("honorifics")+" "+teacherDoc.getString("fname")+" "+teacherDoc.getString("lname"));

                                                            db.collection("institute").document(institute_id)
                                                                    .get()
                                                                    .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                                                        @Override
                                                                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                                                                            paymentsDto.setInstitute(task.getResult().getString("name"));
                                                                            payments.add(paymentsDto);
                                                                            getActivity().runOnUiThread(() -> paymentsAdapter.notifyItemInserted(payments.size() - 1));
                                                                        }
                                                                    }).addOnFailureListener(new OnFailureListener() {
                                                                        @Override
                                                                        public void onFailure(@NonNull Exception e) {

                                                                        }
                                                                    });
                                                        }
                                                    }).addOnFailureListener(new OnFailureListener() {
                                                        @Override
                                                        public void onFailure(@NonNull Exception e) {

                                                        }
                                                    });

                                        }
                                    }).addOnFailureListener(new OnFailureListener() {
                                        @Override
                                        public void onFailure(@NonNull Exception e) {

                                        }
                                    });
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                    }
                });

        Button logout = fragment.findViewById(R.id.button12);
        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                new Thread(new Runnable() {
                    @Override
                    public void run() {

                        SQLiteDatabase database = helper.getWritableDatabase();
                        try {

                            database.execSQL("DELETE FROM student");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                            getActivity().runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Intent i = new Intent(getActivity(), LoginActivity.class);
                                    startActivity(i);
                                    getActivity().finish();
                                }
                            });

                        }

                }).start();
            }
        });

        return fragment;
    }

    private void updateDatabase(String field, String value){

        HashMap<String,Object> map = new HashMap<>();

        if(field.equals("city")){

            db.collection("city")
                    .whereEqualTo("name",value)
                    .get()
                    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {

                            for(QueryDocumentSnapshot document : task.getResult()){

                                map.put("city_id",document.getId());

                                db.collection("student").document(student_id)
                                        .update(map)
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void unused) {

                                                new Thread(new Runnable() {
                                                    @Override
                                                    public void run() {

                                                        SQLiteDatabase database = helper.getWritableDatabase();

                                                        String query = "UPDATE student SET city=? WHERE id=?";
                                                        database.execSQL(query, new String[]{document.getId(), student_id});

                                                        database.close();
                                                    }
                                                }).start();

                                                city_id = document.getId();

                                                Toast.makeText(requireActivity(), "City Updated", Toast.LENGTH_SHORT).show();
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {

                                            }
                                        });
                            }
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {

                        }
                    });


        }else if(field.equals("subject")){

            db.collection("subject_stream")
                    .whereEqualTo("name",value)
                    .get()
                    .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                        @Override
                        public void onComplete(@NonNull Task<QuerySnapshot> task) {

                            for(QueryDocumentSnapshot document : task.getResult()){

                                map.put("subject_stream",document.getId());

                                db.collection("student").document(student_id)
                                        .update(map)
                                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                                            @Override
                                            public void onSuccess(Void unused) {

                                                new Thread(new Runnable() {
                                                    @Override
                                                    public void run() {

                                                        SQLiteDatabase database = helper.getWritableDatabase();

                                                        String query = "UPDATE student SET subject=? WHERE id=?";
                                                        database.execSQL(query, new String[]{document.getId(), student_id});

                                                        database.close();
                                                    }
                                                }).start();

                                                subject_id = document.getId();

                                                Toast.makeText(requireActivity(), "Subject Stream Updated", Toast.LENGTH_SHORT).show();
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {

                                            }
                                        });
                            }
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {

                        }
                    });

        }else if(field.equals("grade")){

            map.put("grade",value);

            db.collection("student").document(student_id)
                    .update(map)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void unused) {

                            new Thread(new Runnable() {
                                @Override
                                public void run() {

                                    SQLiteDatabase database = helper.getWritableDatabase();

                                    String query = "UPDATE student SET grade=? WHERE id=?";
                                    database.execSQL(query, new String[]{value, student_id});

                                    database.close();
                                }
                            }).start();

                            grade = value;

                            Toast.makeText(requireActivity(), "Grade Updated", Toast.LENGTH_SHORT).show();
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {

                        }
                    });
        }
    }

    private void showEditDialog(String param) {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.TransparentDialogTheme);
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.verification, null);
        EditText editText = dialogView.findViewById(R.id.verfication_input);
        Button button = dialogView.findViewById(R.id.button5);

        button.setText(R.string.save);
        HashMap<String, Object> map = new HashMap<>();

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();

        if (param.equals("email")) {

            button.setText(R.string.next);

            editText.setHint("New Email");
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    String newEmail = editText.getText().toString();

                    if (!newEmail.matches("^[a-zA-Z0-9_!#$%&'*+/=?`{|}~^.-]+@[a-zA-Z0-9.-]+$")) {
                        Toast.makeText(requireActivity(), "Invalid Email address", Toast.LENGTH_SHORT).show();
                    } else {

                        db.collection("student")
                                .whereEqualTo("email", newEmail)
                                .get()
                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                    @Override
                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                        if (task.getResult().isEmpty()) {

                                            dialog.hide();
                                            emailPassword(newEmail);

                                        } else {
                                            Toast.makeText(requireActivity(), "Email already registered", Toast.LENGTH_SHORT).show();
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

        } else if (param.equals("fname")) {

            Log.i("test-log", "1");
            editText.setHint(R.string.signup_fname);

            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.i("test-log", "2");
                    String newFname = editText.getText().toString();

                    Log.i("test-log", newFname);
                    if (newFname.isEmpty()) {
                        Toast.makeText(requireActivity(), "Invalid First Name", Toast.LENGTH_SHORT).show();
                    } else {

                        map.put("fname", newFname);

                        db.collection("student").document(student_id)
                                .update(map)
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {

                                        new Thread(new Runnable() {
                                            @Override
                                            public void run() {

                                                SQLiteDatabase database = helper.getWritableDatabase();

                                                String query = "UPDATE student SET fname=? WHERE id=?";
                                                database.execSQL(query, new String[]{newFname, student_id});

                                                database.close();
                                            }
                                        }).start();

                                        fname.setText(newFname);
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
        } else if (param.equals("lname")) {

            editText.setHint(R.string.signup_lname);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    String newLname = editText.getText().toString();

                    if (newLname.isEmpty()) {
                        Toast.makeText(requireActivity(), "Invalid Last Name", Toast.LENGTH_SHORT).show();
                    } else {

                        map.put("lname", newLname);

                        db.collection("student").document(student_id)
                                .update(map)
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {

                                        new Thread(new Runnable() {
                                            @Override
                                            public void run() {

                                                SQLiteDatabase database = helper.getWritableDatabase();

                                                String query = "UPDATE student SET lname=? WHERE id=?";
                                                database.execSQL(query, new String[]{newLname, student_id});

                                                database.close();
                                            }
                                        }).start();

                                        lname.setText(newLname);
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
        }
    }

    private void emailPassword(String newEmail) {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.TransparentDialogTheme);
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.verification, null);
        EditText editText = dialogView.findViewById(R.id.verfication_input);
        TypeWriterView textView = dialogView.findViewById(R.id.verification_text);
        textView.animateText("Enter your password to continue_");
        Button button = dialogView.findViewById(R.id.button5);

        editText.setHint(R.string.signup_pw);
        button.setText(R.string.save);
        HashMap<String, Object> map = new HashMap<>();
        map.put("email", newEmail);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (editText.getText().toString().isEmpty()) {

                    Toast.makeText(requireActivity(), "Invalid Password", Toast.LENGTH_SHORT).show();
                } else {

                    db.collection("student").document(student_id)
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                                    if (editText.getText().toString().equals(task.getResult().get("password"))) {

                                        db.collection("student").document(student_id)
                                                .update(map)
                                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                    @Override
                                                    public void onSuccess(Void unused) {

                                                        new Thread(new Runnable() {
                                                            @Override
                                                            public void run() {

                                                                SQLiteDatabase database = helper.getWritableDatabase();

                                                                String query = "UPDATE student SET email=? WHERE id=?";
                                                                database.execSQL(query, new String[]{newEmail, student_id});

                                                                database.close();
                                                            }
                                                        }).start();

                                                        email.setText(newEmail);
                                                        dialog.hide();

                                                    }
                                                }).addOnFailureListener(new OnFailureListener() {
                                                    @Override
                                                    public void onFailure(@NonNull Exception e) {

                                                    }
                                                });
                                    } else {

                                        Toast.makeText(requireActivity(), "Wrong Password", Toast.LENGTH_SHORT).show();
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


    }

    private void changePassword(String param) {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.TransparentDialogTheme);
        LayoutInflater inflater = requireActivity().getLayoutInflater();

        if (param.equals("1")) {

            View dialogView = inflater.inflate(R.layout.profile_password, null);

            EditText editText = dialogView.findViewById(R.id.current_pw);
            EditText editText1 = dialogView.findViewById(R.id.new_pw);
            Button button = dialogView.findViewById(R.id.button10);
            Button button1 = dialogView.findViewById(R.id.button11);

            AlertDialog dialog = builder.setView(dialogView).create();
            dialog.show();

            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    db.collection("student").document(student_id)
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                                    Log.i("test-db", editText.getText().toString());
                                    Log.i("test-db", String.valueOf(task.getResult().get("password")));

                                    if (editText.getText().toString().equals(String.valueOf(task.getResult().get("password")))) {

                                        String newPassword = editText1.getText().toString();

                                        if (newPassword.length() < 5) {

                                            Toast.makeText(requireActivity(), "Password must be at least 5 characters long", Toast.LENGTH_SHORT).show();
                                        } else {

                                            HashMap<String, Object> map = new HashMap<>();
                                            map.put("password", newPassword);

                                            Log.i("test-db", newPassword);
                                            Log.i("test-db", student_id);

                                            db.collection("student").document(student_id)
                                                    .update(map)
                                                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                                                        @Override
                                                        public void onSuccess(Void unused) {
                                                            Toast.makeText(requireActivity(), "Password Changed", Toast.LENGTH_SHORT).show();
                                                            dialog.hide();
                                                        }
                                                    }).addOnFailureListener(new OnFailureListener() {
                                                        @Override
                                                        public void onFailure(@NonNull Exception e) {

                                                        }
                                                    });
                                        }

                                    } else {
                                        Toast.makeText(requireActivity(), "Wrong Password", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {

                                }
                            });
                }
            });

            button1.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {


                    changePassword("2");
                    dialog.hide();

                }
            });

        } else if (param.equals("2")) {

            Random random = new Random();
            int code = 10000 + random.nextInt(90000);

            HashMap<String, Object> updateVC = new HashMap<>();
            updateVC.put("verification_code", code);

            db.collection("student")
                    .document(student_id)
                    .update(updateVC)
                    .addOnSuccessListener(new OnSuccessListener<Void>() {
                        @Override
                        public void onSuccess(Void aVoid) {
                            Log.i("test-db", "Field added successfully");
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Log.i("test-db", "Error adding field", e);
                        }
                    });


            new Thread(new Runnable() {
                @Override
                public void run() {

                    boolean success = true;
                    OkHttpClient client = new OkHttpClient();
//                                                        Log.i("email-send", LoginActivity.ngrok+"SendMail?email=" + email + "&code=" + String.valueOf(code));
                    Request request = new Request.Builder()
                            .url(LoginActivity.ngrok + "/Mediator/SendMail?email=" + email.getText().toString() + "&code=" + String.valueOf(code))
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
                                Toast.makeText(requireActivity(), "We sent a verification code to your Email", Toast.LENGTH_SHORT).show();

                                View dialogView = inflater.inflate(R.layout.verification, null);

                                TextView text = dialogView.findViewById(R.id.verification_text);
                                EditText editText = dialogView.findViewById(R.id.verfication_input);
                                Button button = dialogView.findViewById(R.id.button5);

                                text.setText(R.string.verfication_code);

                                AlertDialog dialog = builder.setView(dialogView).create();
                                dialog.show();

                                button.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {

                                        Log.i("test-db", editText.getText().toString());
                                        db.collection("student").document(student_id)
                                                .get()
                                                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                                                        if (editText.getText().toString().equals(String.valueOf(task.getResult().get("verification_code")))) {

                                                            dialog.hide();
                                                            changePassword("3");

                                                        } else {
                                                            Log.i("test-db", String.valueOf(task.getResult().get("verification_code")));
                                                            Toast.makeText(requireActivity(), "Invalid Verification Code", Toast.LENGTH_SHORT).show();
                                                        }
                                                    }
                                                }).addOnFailureListener(new OnFailureListener() {
                                                    @Override
                                                    public void onFailure(@NonNull Exception e) {

                                                    }
                                                });
                                    }
                                });


                            }
                        });

                    } else {

                        Toast.makeText(requireActivity(), "Unsuccessful", Toast.LENGTH_SHORT).show();
                    }

                }
            }).start();

        } else if (param.equals("3")) {


            View dialogView = inflater.inflate(R.layout.reset_password, null);

            EditText editText = dialogView.findViewById(R.id.reset_password1);
            EditText editText1 = dialogView.findViewById(R.id.reset_password2);
            Button button = dialogView.findViewById(R.id.button6);

            AlertDialog dialog = builder.setView(dialogView).create();
            dialog.show();

            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    String newPassword = editText.getText().toString();
                    String confirm_password = editText1.getText().toString();

                    if (newPassword.length() < 5) {

                        Toast.makeText(requireActivity(), "Password must have at least 5 characters", Toast.LENGTH_SHORT).show();
                    } else if (!newPassword.equals(confirm_password)) {

                        Toast.makeText(requireActivity(), "Passwords should match", Toast.LENGTH_SHORT).show();
                    } else {

                        HashMap<String, Object> map = new HashMap<>();
                        map.put("password", newPassword);


                        db.collection("student").document(student_id)
                                .update(map)
                                .addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {

                                        Toast.makeText(requireActivity(), "Password Changed", Toast.LENGTH_SHORT).show();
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
        }
    }
}

class PaymentsAdapter extends RecyclerView.Adapter<PaymentsAdapter.ViewHolder>{

    private ArrayList<History_DTO> list;
    private FragmentActivity context;

    public PaymentsAdapter(ArrayList<History_DTO> list, FragmentActivity context) {
        this.list = list;
        this.context = context;
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentsAdapter.ViewHolder holder, int position) {

        History_DTO paymentsDto = list.get(position);

        holder.teacher.setText(paymentsDto.getTeacher());
        holder.institute.setText(paymentsDto.getInstitute());
        holder.day.setText(paymentsDto.getDay());
        holder.time.setText(paymentsDto.getTime());
        holder.fee.setText(paymentsDto.getFee());
        holder.transaction_datetime.setText(paymentsDto.getTransaction_datetime());
    }

    @NonNull
    @Override
    public PaymentsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.payment_item, parent, false);
        return new PaymentsAdapter.ViewHolder(view);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
//        TextView day, time, fee;
        TextView teacher, institute, day, time, fee, transaction_datetime;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            teacher = itemView.findViewById(R.id.textView26);
            institute = itemView.findViewById(R.id.textView24);
            day = itemView.findViewById(R.id.textView28);
            time = itemView.findViewById(R.id.textView30);
            transaction_datetime = itemView.findViewById(R.id.textView31);
            fee = itemView.findViewById(R.id.textView34);
        }
    }
}