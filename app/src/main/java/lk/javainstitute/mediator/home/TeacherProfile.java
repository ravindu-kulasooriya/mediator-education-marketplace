package lk.javainstitute.mediator.home;

import static android.app.PendingIntent.getActivity;
import static android.content.ContentValues.TAG;

import static androidx.core.app.ActivityCompat.startActivityForResult;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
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
import com.google.gson.Gson;
import com.nitish.typewriterview.TypeWriterView;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Calendar;

import lk.javainstitute.mediator.R;
import lk.javainstitute.mediator.model.Class_DTO;
import lk.javainstitute.mediator.model.Feedback_DTO;
import lk.javainstitute.mediator.model.SQLiteHelper;
import lk.javainstitute.mediator.model.Teacher_DTO;
import lk.payhere.androidsdk.PHConfigs;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;

public class TeacherProfile extends Fragment {

    private Teacher_DTO teacher;
    private FirebaseFirestore db;
    private String student_id;
    private String email;
    private String fname;
    private String lname;
    private ActivityResultLauncher<Intent> payHereLauncher;
    static String class_id;
    private ImageView notfoundimg;
    private TypeWriterView notfoundtext;

    public ActivityResultLauncher<Intent> getPayHereLauncher() {
        return payHereLauncher;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        payHereLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        if (data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)) {
                            Serializable serializable = data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);
                            if (serializable instanceof PHResponse) {
                                PHResponse<StatusResponse> response = (PHResponse<StatusResponse>) serializable;
                                if (response.isSuccess()) {
                                    HashMap<String,Object> map = new HashMap<>();

                                    DocumentReference classRef = db.collection("class").document(class_id);
                                    DocumentReference studentRef = db.collection("student").document(student_id);
                                    Timestamp timestamp = Timestamp.now();

                                    map.put("class_id",classRef);
                                    map.put("student_id",studentRef);
                                    map.put("date_time",timestamp);

                                    db.collection("payments").add(map)
                                            .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                                @Override
                                                public void onSuccess(DocumentReference documentReference) {

                                                    Toast.makeText(requireActivity(), "Payment Successful", Toast.LENGTH_SHORT).show();
                                                }
                                            }).addOnFailureListener(new OnFailureListener() {
                                                @Override
                                                public void onFailure(@NonNull Exception e) {

                                                }
                                            });

                                    if(getActivity().checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!= PackageManager.PERMISSION_GRANTED){

                                        String[] permissionArray = new String[1];
                                        permissionArray[0] = Manifest.permission.POST_NOTIFICATIONS;
                                        getActivity().requestPermissions(permissionArray,100);

                                    }else{

                                        NotificationManager notificationManager = getActivity().getSystemService(NotificationManager.class);

                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            NotificationChannel channel = new NotificationChannel(
                                                    "C1",
                                                    "Channel1",
                                                    NotificationManager.IMPORTANCE_DEFAULT
                                            );
                                            channel.setDescription("Test Notification Channel");
                                            notificationManager.createNotificationChannel(channel);

                                            Notification notification = new Notification.Builder(getActivity(), "C1")
                                                    .setContentTitle("Payment Successful")
                                                    .setContentText("Transaction complete. Please check your Payment history for further details")
                                                    .setSmallIcon(R.drawable.logo3)
                                                    .setAutoCancel(true)
                                                    .build();

                                            notificationManager.notify(1, notification);
                                        }
                                    }

                                } else {
                                    Log.e("test-log", "Payment Failed: " + response);
                                }
                            }
                        }
                    } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
                        Log.i("test-log", "Payment Cancelled");
                    }
                }
        );

        if (getArguments() != null) {

            Gson gson = new Gson();
            teacher = gson.fromJson(getArguments().getString("teacherJson"), Teacher_DTO.class);
        }

        SQLiteHelper helper = new SQLiteHelper(getActivity(), "mediator.db", null, 1);

        new Thread(() -> {
            SQLiteDatabase database = helper.getReadableDatabase();
            Cursor cursor = database.rawQuery("SELECT * FROM `student`", new String[]{});

            while (cursor.moveToNext()) {

                student_id = cursor.getString(0);
                email = cursor.getString(2);
                fname = cursor.getString(3);
                lname = cursor.getString(4);
                cursor.close();
            }

            database.close();
        }).start();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View fragment = inflater.inflate(R.layout.fragment_teacher_profile, container, false);

        notfoundimg = fragment.findViewById(R.id.imageView14);
        notfoundtext = fragment.findViewById(R.id.textView32);
        notfoundimg.setVisibility(View.GONE);
        notfoundtext.setVisibility(View.GONE);

        db = FirebaseFirestore.getInstance();

        ImageView pfp = fragment.findViewById(R.id.imageView9);
        TextView name = fragment.findViewById(R.id.textView11);
        TextView subject = fragment.findViewById(R.id.textView13);
        TextView qualifications = fragment.findViewById(R.id.textView14);
        TextView description = fragment.findViewById(R.id.textView15);

        Glide.with(requireActivity())
                .load(teacher.getProfileImage())
                .apply(RequestOptions.circleCropTransform())
                .into(pfp);
        name.setText(teacher.getName());
        subject.setText(teacher.getSubject());

        db.collection("teacher").document(teacher.getId())
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                        DocumentSnapshot document = task.getResult();
                        qualifications.setText(String.valueOf(document.get("qualifications")));
                        description.setText(String.valueOf(document.get("desc")));
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                    }
                });

        RecyclerView recyclerView = fragment.findViewById(R.id.class_list);
        ArrayList<Class_DTO> classes = new ArrayList<>();
        ClassAdapter classAdapter = new ClassAdapter(classes, getActivity(), getPayHereLauncher());
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.setAdapter(classAdapter);

        db.collection("class")
                .whereEqualTo("institute_id", teacher.getInstitute())
                .whereEqualTo("teacher_id", teacher.getId())
                .whereEqualTo("grade", teacher.getGrade())
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {

                        if (task.getResult().isEmpty()) {

                            notfoundimg.setVisibility(View.VISIBLE);
                            notfoundtext.setVisibility(View.VISIBLE);
                            notfoundtext.animateText("Sorry, we couldn't find anything_");
                            recyclerView.setVisibility(View.GONE);
                        } else {

                            for (QueryDocumentSnapshot document : task.getResult()) {

                                Class_DTO classDto = new Class_DTO();
                                classDto.setPrice(document.getString("fee"));
                                classDto.setTime(document.get("start_time") + " - " + document.get("end_time"));
                                classDto.setDay(document.getString("day"));
                                classDto.setClass_id(document.getId());

                                classDto.setStudent_id(student_id);
                                classDto.setTeacher_name(teacher.getName());
                                classDto.setSubject_name(teacher.getSubject());

                                db.collection("institute").document(teacher.getInstitute())
                                        .get()
                                        .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                            @Override
                                            public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                                                classDto.setInstitute_name(task.getResult().getString("name"));
                                                classDto.setEmail(email);
                                                classDto.setFname(fname);
                                                classDto.setLname(lname);

                                                classes.add(classDto);
                                                getActivity().runOnUiThread(() -> classAdapter.notifyItemInserted(classes.size() - 1));
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {

                                            }
                                        });


                            }
                        }


                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                    }
                });

        Button feedbacks = fragment.findViewById(R.id.button8);
        feedbacks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                showFeedbacks();
            }
        });


        Button rate = fragment.findViewById(R.id.button9);
        rate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                db.collection("teacher_rating")
                        .whereEqualTo("teacher_id",teacher.getId())
                        .whereEqualTo("student",student_id)
                        .get()
                        .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                            @Override
                            public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                    showFeedbackDialog();
                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {

                            }
                        });
            }
        });

        return fragment;
    }

    private void showFeedbacks() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.TransparentDialogTheme);
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.feedbacks_view, null);

        RecyclerView recyclerView = dialogView.findViewById(R.id.feedbacks_recyclerview);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));

        ArrayList<Feedback_DTO> list = new ArrayList<>();
        FeedbacksAdapter adapter = new FeedbacksAdapter(list);
        recyclerView.setAdapter(adapter);

        db.collection("teacher_rating")
                .whereEqualTo("teacher_id", teacher.getId())
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Feedback_DTO feedback = new Feedback_DTO();
                                Log.i("test-db", (String) document.get("desc"));
                                Log.i("test-db", (String) document.get("rating"));
                                feedback.setDesc((String) document.get("desc"));
                                feedback.setRating((String) document.get("rating"));

                                // Fetch student details
                                db.collection("student").document(String.valueOf(document.get("student")))
                                        .get()
                                        .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                                            @Override
                                            public void onComplete(@NonNull Task<DocumentSnapshot> studentTask) {
                                                if (studentTask.isSuccessful()) {
                                                    DocumentSnapshot studentDoc = studentTask.getResult();
                                                    if (studentDoc != null) {
                                                        Log.i("test-db", String.valueOf(studentDoc.get("fname")));
                                                        feedback.setName(studentDoc.get("fname") + " " + studentDoc.get("lname"));
                                                        list.add(feedback);
                                                        getActivity().runOnUiThread(new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                adapter.notifyDataSetChanged(); // Notify the adapter of data changes
                                                            }
                                                        });
                                                    }
                                                }
                                            }
                                        }).addOnFailureListener(new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                // Handle error
                                            }
                                        });
                            }
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Handle error
                    }
                });

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        dialog.show();
    }


    private void showFeedbackDialog() {

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.TransparentDialogTheme);
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.feedback, null);
        builder.setView(dialogView);

        Spinner spinner = dialogView.findViewById(R.id.rate_spinner);

        List<String> spinnerData = Arrays.asList("Select", "1", "2", "3", "4", "5");

        CustomSpinnerAdapter adapter = new CustomSpinnerAdapter(
                getActivity(),
                spinnerData
        );

        spinner.setAdapter(adapter);

        AlertDialog dialog = builder.create();
        dialog.show();

        Button submit = dialogView.findViewById(R.id.button3);
        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String rating = spinner.getSelectedItem().toString();
                EditText desc = dialogView.findViewById(R.id.rate_desc);

                if (rating.equals("Select")) {

                    Toast.makeText(getActivity(), "Please select a rating", Toast.LENGTH_SHORT).show();
                } else if (desc.getText().equals(null)) {
                    Toast.makeText(getActivity(), "Please enter a description", Toast.LENGTH_SHORT).show();
                } else {

                    Log.i("test-log", "1");
                    db.collection("teacher_rating")
                            .whereEqualTo("student", student_id)
                            .whereEqualTo("teacher_id", teacher.getId())
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {
                                    Log.i("test-log", "2");
                                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                                        Log.i("test-log", "3");
                                        for (QueryDocumentSnapshot document : task.getResult()) {

                                            HashMap<String, Object> map = new HashMap<>();
                                            map.put("rating", rating);
                                            map.put("desc", desc.getText().toString());

                                            db.collection("teacher_rating").document(document.getId())
                                                    .update(map).addOnSuccessListener(new OnSuccessListener<Void>() {
                                                        @Override
                                                        public void onSuccess(Void unused) {
                                                            Toast.makeText(getActivity(), "Updated Successfully", Toast.LENGTH_SHORT).show();
                                                            dialog.hide();
                                                        }
                                                    }).addOnFailureListener(new OnFailureListener() {
                                                        @Override
                                                        public void onFailure(@NonNull Exception e) {

                                                        }
                                                    });
                                        }
                                    } else {
                                        Log.i("test-log", "4");
                                        HashMap<String, Object> map = new HashMap<>();
                                        map.put("rating", rating);
                                        map.put("desc", desc.getText().toString());
                                        map.put("teacher_id", teacher.getId());
                                        map.put("student", student_id);


                                        db.collection("teacher_rating").add(map)
                                                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                                                    @Override
                                                    public void onSuccess(DocumentReference documentReference) {
                                                        Log.i("test-log", "6");
                                                        Toast.makeText(getActivity(), "Added Successfully", Toast.LENGTH_SHORT).show();
                                                        dialog.hide();
                                                    }
                                                }).addOnFailureListener(new OnFailureListener() {
                                                    @Override
                                                    public void onFailure(@NonNull Exception e) {

                                                        Log.i("test-log", e.getMessage());
                                                    }
                                                });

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
}


class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.ClassViewHolder> {

    private ArrayList<Class_DTO> list;
    private FragmentActivity context;
    private ActivityResultLauncher<Intent> payHereLauncher;
    public ClassAdapter(ArrayList<Class_DTO> list, FragmentActivity context, ActivityResultLauncher<Intent> payHereLauncher) {
        this.list = list;
        this.context = context;
        this.payHereLauncher = payHereLauncher;
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    @Override
    public void onBindViewHolder(@NonNull ClassAdapter.ClassViewHolder holder, int position) {

        Class_DTO classDto = list.get(position);

        holder.day.setText(classDto.getDay());
        holder.time.setText(classDto.getTime());
        holder.fee.setText("LKR " + classDto.getPrice());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                FirebaseFirestore db = FirebaseFirestore.getInstance();
                DocumentReference classRef = db.collection("class").document(classDto.getClass_id());
                DocumentReference studentRef = db.collection("student").document(classDto.getStudent_id());

                db.collection("payments")
                        .whereEqualTo("class_id",classRef)
                        .whereEqualTo("student_id",studentRef)
                        .get()
                        .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                            @Override
                            public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                QuerySnapshot documentSnapshots = task.getResult();

                                boolean found = false;

                                if(!documentSnapshots.isEmpty()){

                                    for(DocumentSnapshot document : documentSnapshots.getDocuments()){

                                        Timestamp timestamp = document.getTimestamp("date_time");
                                        Date timestampDate = timestamp.toDate();
                                        Calendar calendarFromTimestamp = Calendar.getInstance();
                                        calendarFromTimestamp.setTime(timestampDate);
                                        Calendar currentCalendar = Calendar.getInstance();
                                        int timestampMonth = calendarFromTimestamp.get(Calendar.MONTH);
                                        int currentMonth = currentCalendar.get(Calendar.MONTH);

                                        if(timestampMonth == currentMonth){

                                            found = true;
                                            Toast.makeText(context, "You have already paid for this month", Toast.LENGTH_SHORT).show();
                                            break;
                                        }
                                    }

                                }

                                if(!found){

                                    Random random = new Random();
                                    int orderId = 100000 + random.nextInt(900000);

                                    InitRequest req = new InitRequest();
                                    req.setMerchantId("1228954");       // Merchant ID
                                    req.setCurrency("LKR");             // Currency code LKR/USD/GBP/EUR/AUD
                                    req.setAmount(Double.parseDouble(classDto.getPrice()));             // Final Amount to be charged
                                    req.setOrderId(String.valueOf(orderId));        // Unique Reference ID
                                    req.setItemsDescription(classDto.getTeacher_name() + " " + classDto.getInstitute_name() + " " + classDto.getSubject_name() + " " + classDto.getDay());  // Item description title
                                    req.setCustom1("This is the custom message 1");
                                    req.setCustom2("This is the custom message 2");
                                    req.getCustomer().setFirstName(classDto.getFname());
                                    req.getCustomer().setLastName(classDto.getLname());
                                    req.getCustomer().setEmail(classDto.getEmail());
                                    req.getCustomer().setPhone("+94771234567");
                                    req.getCustomer().getAddress().setAddress("No.1, Galle Road");
                                    req.getCustomer().getAddress().setCity("Colombo");
                                    req.getCustomer().getAddress().setCountry("Sri Lanka");

                                    Intent intent = new Intent(context, PHMainActivity.class);
                                    intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);
                                    intent.putExtra("class_id", classDto.getClass_id());
                                    PHConfigs.setBaseUrl(PHConfigs.SANDBOX_URL);

                                    TeacherProfile.class_id = classDto.getClass_id();
                                    payHereLauncher.launch(intent);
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

    @NonNull
    @Override
    public ClassAdapter.ClassViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.class_view, parent, false);
        return new ClassAdapter.ClassViewHolder(view);
    }

    public static class ClassViewHolder extends RecyclerView.ViewHolder {
        TextView day, time, fee;

        public ClassViewHolder(@NonNull View itemView) {
            super(itemView);
            day = itemView.findViewById(R.id.class_day);
            time = itemView.findViewById(R.id.class_time);
            fee = itemView.findViewById(R.id.class_price);
        }
    }
}