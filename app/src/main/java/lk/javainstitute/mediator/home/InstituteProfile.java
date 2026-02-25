package lk.javainstitute.mediator.home;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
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
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.gson.Gson;
import com.nitish.typewriterview.TypeWriterView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import lk.javainstitute.mediator.R;
import lk.javainstitute.mediator.model.CircularBorderTransformation;
import lk.javainstitute.mediator.model.Feedback_DTO;
import lk.javainstitute.mediator.model.SQLiteHelper;
import lk.javainstitute.mediator.model.Teacher_DTO;
import lk.javainstitute.mediator.start.LoginActivity;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.StatusResponse;

public class InstituteProfile extends Fragment {

    private String institute_id;
    private String stream_id;
    private String student_id;
    private String grade;
    private FirebaseFirestore db;
    private LatLng latLng;
    private ImageView notfoundimg;
    private TypeWriterView notfoundtext;
    private int total;
    private int count;
    private ArrayList<Teacher_DTO> teachers;
    private RecyclerView recyclerView;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.institute_id = getArguments().getString("institute_id");

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        db = FirebaseFirestore.getInstance();
        SQLiteHelper helper = new SQLiteHelper(getActivity(), "mediator.db", null, 1);

        new Thread(() -> {
            SQLiteDatabase database = helper.getReadableDatabase();
            Cursor cursor = database.rawQuery("SELECT * FROM `student`", new String[]{});

            while (cursor.moveToNext()) {
                student_id = cursor.getString(0);
                stream_id = cursor.getString(6);
                grade = cursor.getString(7);
            }

            cursor.close();
        }).start();

        View fragment = inflater.inflate(R.layout.fragment_institute_profile, container, false);
        notfoundimg = fragment.findViewById(R.id.imageView13);
        notfoundtext = fragment.findViewById(R.id.textView29);
        notfoundimg.setVisibility(View.GONE);
        notfoundtext.setVisibility(View.GONE);
//        Toast.makeText(getActivity(), stream, Toast.LENGTH_SHORT).show();

        ImageView imageView = fragment.findViewById(R.id.imageView8);
        Glide.with(this)
                .load(LoginActivity.ngrok + "/Mediator/slides/" + institute_id + "/" + institute_id + ".jpg")
                .apply(RequestOptions.bitmapTransform(new RoundedCorners(30)))
                .into(imageView);

        ImageView logoImageView = fragment.findViewById(R.id.imageView7);
        Glide.with(this)
                .load(LoginActivity.ngrok + "/Mediator/pfp/" + institute_id + "/" + institute_id + ".jpg")
                .apply(RequestOptions.bitmapTransform(new CircularBorderTransformation(3, 0xFF2C2C2C)))
                .into(logoImageView);

        TextView name = fragment.findViewById(R.id.textView6);
        TextView tel = fragment.findViewById(R.id.textView8);
        TextView mobile = fragment.findViewById(R.id.textView9);


        db.collection("institute").document(institute_id)
                .get()
                .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                        if (task.isSuccessful()) {

                            DocumentSnapshot document = task.getResult();
                            if (document.exists()) {

                                name.setText(String.valueOf(document.get("name")));
                                tel.setText(String.valueOf(document.get("tel")));
                                mobile.setText(String.valueOf(document.get("mobile")));

                                latLng = new LatLng(Double.parseDouble((String) document.get("latitude")), Double.parseDouble((String) document.get("longitude")));
                            }
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                        Log.i("log-db", e.getMessage());
                    }
                });

        recyclerView = fragment.findViewById(R.id.teacher_list);

        teachers = new ArrayList<>();
        TeacherAdapter teacherAdapter = new TeacherAdapter(requireActivity(), teachers);
        recyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclerView.setAdapter(teacherAdapter);


        db.collection("institute_has_teacher")
                .whereEqualTo("institute", institute_id)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        List<DocumentSnapshot> documents = task.getResult().getDocuments();
                        int totalTasks = documents.size();
                        AtomicInteger completedTasks = new AtomicInteger(0);

                        for (DocumentSnapshot document : documents) {
                            db.collection("teacher").document(document.getString("teacher"))
                                    .get()
                                    .addOnCompleteListener(task1 -> {
                                        if (task1.isSuccessful()) {
                                            DocumentSnapshot teacherDoc = task1.getResult();
                                            if (stream_id.equals(teacherDoc.get("stream_id"))) {
                                                Teacher_DTO teacherDto = new Teacher_DTO();
                                                teacherDto.setId(teacherDoc.getId());
                                                teacherDto.setInstitute(institute_id);
                                                teacherDto.setGrade(grade);
                                                teacherDto.setName(teacherDoc.getString("honorifics") + " " +
                                                        teacherDoc.getString("fname") + " " +
                                                        teacherDoc.getString("lname"));
                                                teacherDto.setProfileImage(LoginActivity.ngrok + "/Mediator/pfp/" +
                                                        teacherDoc.getId() + "/" + teacherDoc.getId() + ".jpg");

                                                db.collection("subject")
                                                        .document(teacherDoc.getString("subject_id"))
                                                        .get()
                                                        .addOnCompleteListener(task2 -> {
                                                            if (task2.isSuccessful()) {
                                                                DocumentSnapshot subjectDoc = task2.getResult();
                                                                teacherDto.setSubject(subjectDoc.getString("name"));
                                                                teachers.add(teacherDto);

                                                                // Notify adapter
                                                                teacherAdapter.notifyDataSetChanged();
                                                            }
                                                            checkCompletion(completedTasks.incrementAndGet(), totalTasks);
                                                        });
                                            } else {
                                                checkCompletion(completedTasks.incrementAndGet(), totalTasks);
                                            }
                                        } else {
                                            checkCompletion(completedTasks.incrementAndGet(), totalTasks);
                                        }
                                    });
                        }
                    } else {
                        // If the initial query doesn't return any documents
                        showNoResultsMessage();
                    }
                });

        Button rate = fragment.findViewById(R.id.button2);
        rate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                showFeedbackDialog();

            }
        });

        Button location = fragment.findViewById(R.id.button);
        location.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                showMap();

            }
        });

        Button feedbacks = fragment.findViewById(R.id.button4);
        feedbacks.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                showFeedbacks();

            }
        });

        return fragment;
    }

    private void checkCompletion(int completed, int total) {
        if (completed == total) {
            if (teachers.isEmpty()) {
                showNoResultsMessage();
            }
        }
    }

    private void showNoResultsMessage() {
        notfoundimg.setVisibility(View.VISIBLE);
        notfoundtext.setVisibility(View.VISIBLE);
        notfoundtext.animateText("Sorry, we couldn't find anything_");
        recyclerView.setVisibility(View.GONE);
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

        db.collection("institute_rating")
                .whereEqualTo("institute_id", institute_id)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<DocumentSnapshot> ratingDocs = task.getResult().getDocuments();
                        AtomicInteger completedTasks = new AtomicInteger(0);
                        int totalTasks = ratingDocs.size();

                        for (DocumentSnapshot document : ratingDocs) {
                            Feedback_DTO feedback = new Feedback_DTO();
                            feedback.setDesc((String) document.get("desc"));
                            feedback.setRating((String) document.get("rating"));

                            db.collection("student").document(String.valueOf(document.get("student")))
                                    .get()
                                    .addOnCompleteListener(studentTask -> {
                                        if (studentTask.isSuccessful()) {
                                            DocumentSnapshot studentDoc = studentTask.getResult();
                                            if (studentDoc != null) {
                                                feedback.setName(studentDoc.get("fname") + " " + studentDoc.get("lname"));
                                                list.add(feedback); // Add to list
                                            }
                                        }
                                        // Check completion after each task
                                        if (completedTasks.incrementAndGet() == totalTasks) {
                                            adapter.notifyDataSetChanged(); // Notify adapter after all tasks are complete
                                        }
                                    }).addOnFailureListener(e -> {
                                        // Check completion even if there's a failure
                                        if (completedTasks.incrementAndGet() == totalTasks) {
                                            adapter.notifyDataSetChanged(); // Notify adapter
                                        }
                                    });
                        }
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
                    db.collection("institute_rating")
                            .whereEqualTo("student", student_id)
                            .whereEqualTo("institute_id", institute_id)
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

                                            db.collection("institute_rating").document(document.getId())
                                                    .update(map).addOnCompleteListener(new OnCompleteListener<Void>() {
                                                        @Override
                                                        public void onComplete(@NonNull Task<Void> task) {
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
                                        map.put("institute_id", institute_id);
                                        map.put("student", student_id);


                                        db.collection("institute_rating").add(map)
                                                .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<DocumentReference> task) {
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

    private void showMap() {

        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.location);

        MapView mapView = dialog.findViewById(R.id.mapView);

        // Initialize the MapView
        mapView.onCreate(null);
        mapView.onResume(); // Needed to display the map immediately

        mapView.getMapAsync(new OnMapReadyCallback() {
            @Override
            public void onMapReady(@NonNull GoogleMap googleMap) {
                googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 14f));
                googleMap.addMarker(new MarkerOptions().position(latLng).title("Institute Location"));
                googleMap.getUiSettings().setZoomControlsEnabled(true);
            }
        });

        dialog.show();
    }
}

class FeedbacksAdapter extends RecyclerView.Adapter<FeedbacksAdapter.ViewHolder> {

    private ArrayList<Feedback_DTO> list;

    public FeedbacksAdapter(ArrayList<Feedback_DTO> list) {
        this.list = list;
        Log.i("test-log", getItemCount() + "");
    }

    @NonNull
    @Override
    public FeedbacksAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.feedback_item, parent, false);
        return new FeedbacksAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbacksAdapter.ViewHolder holder, int position) {

        Feedback_DTO feedback = list.get(position);
        holder.name.setText(feedback.getName());
        holder.rating.setText(feedback.getRating());
        holder.desc.setText(feedback.getDesc());
        Log.i("test-log", getItemCount() + "");
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, rating, desc;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textView16);
            rating = itemView.findViewById(R.id.textView17);
            desc = itemView.findViewById(R.id.textView18);
        }
    }

}

class TeacherAdapter extends RecyclerView.Adapter<TeacherAdapter.TeacherViewHolder> {
    private List<Teacher_DTO> teacherList;
    private FragmentActivity context;

    public TeacherAdapter(FragmentActivity context, List<Teacher_DTO> teacherList) {
        this.context = context;
        this.teacherList = teacherList;
    }

    @NonNull
    @Override
    public TeacherViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.teacher_view, parent, false);
        return new TeacherViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TeacherViewHolder holder, int position) {
        Teacher_DTO teacher = teacherList.get(position);
        holder.teacherName.setText(teacher.getName());
        holder.teacherSubject.setText(teacher.getSubject());

        Glide.with(context)
                .load(teacher.getProfileImage())
                .apply(RequestOptions.circleCropTransform())
                .into(holder.teacherPfp);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Gson gson = new Gson();
                String teacherJson = gson.toJson(teacher);

                TeacherProfile teacherProfile = new TeacherProfile();
                Bundle bundle = new Bundle();
                bundle.putString("teacherJson", teacherJson);
                teacherProfile.setArguments(bundle);

                context.getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainerView2, teacherProfile)
                        .addToBackStack(null)
                        .commit();
            }
        });

    }

    @Override
    public int getItemCount() {
        return teacherList.size();
    }

    public static class TeacherViewHolder extends RecyclerView.ViewHolder {
        ImageView teacherPfp;
        TextView teacherName, teacherSubject;

        String id;

        public TeacherViewHolder(@NonNull View itemView) {
            super(itemView);
            teacherPfp = itemView.findViewById(R.id.teacher_pfp);
            teacherName = itemView.findViewById(R.id.teacher_name);
            teacherSubject = itemView.findViewById(R.id.teacher_subject);
        }
    }
}

class CustomSpinnerAdapter extends BaseAdapter {

    private Context context;
    private List<String> dataList;

    public CustomSpinnerAdapter(Context context, List<String> dataList) {
        this.context = context;
        this.dataList = dataList;
    }

    @Override
    public int getCount() {
        return dataList.size();
    }

    @Override
    public Object getItem(int position) {
        return dataList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.rate_spinner_item, parent, false);
            holder = new ViewHolder();
            holder.textView = convertView.findViewById(R.id.textView12);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        holder.textView.setText(dataList.get(position));
        return convertView;
    }

    static class ViewHolder {
        TextView textView;
    }
}