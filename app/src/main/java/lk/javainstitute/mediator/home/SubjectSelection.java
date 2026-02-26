package lk.javainstitute.mediator.home;

import static androidx.core.content.ContextCompat.getSystemService;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.nitish.typewriterview.TypeWriterView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import lk.javainstitute.mediator.R;
import lk.javainstitute.mediator.model.Institute_DTO;
import lk.javainstitute.mediator.model.SQLiteHelper;

public class SubjectSelection extends Fragment {

    FirebaseFirestore db;
    String subject_stream_id;
    String city_id;

    private final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private final int GPS_ENABLE_REQUEST_CODE = 2;

    private FusedLocationProviderClient fusedLocationClient;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(getActivity());

        checkAndRequestLocationPermission();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View fragmentView = inflater.inflate(R.layout.fragment_subject_selection, container, false);

        TypeWriterView text = fragmentView.findViewById(R.id.textView3);
        text.animateText("Welcome to Mediator - Your Trusted Partner in Academic Excellence_");

        SQLiteHelper helper = new SQLiteHelper(getActivity(), "mediator.db", null, 1);

        new Thread(() -> {
            SQLiteDatabase database = helper.getReadableDatabase();
            Cursor cursor = database.rawQuery("SELECT * FROM `student`", new String[]{});

            String city = null;
            if (cursor.moveToFirst()) {
                city = cursor.getString(5);
                cursor.close();
            }

            database.close();
//
            if(city != null){

                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        requireActivity().getSupportFragmentManager().beginTransaction()
                                .replace(R.id.fragmentContainerView2, new InstituteSelection())
                                .addToBackStack(null)
                                .commit();
                    }
                });

            }
        }).start();

        db = FirebaseFirestore.getInstance();

        Spinner cities = fragmentView.findViewById(R.id.city_spinner);

        ArrayList<String> cityList = new ArrayList<>();
        cityList.add("Select City");
        db.collection("city").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                List<DocumentSnapshot> documentSnapshotList = task.getResult().getDocuments();

                for (DocumentSnapshot document : documentSnapshotList) {
                    cityList.add(String.valueOf(document.get("name")));
                }
            }
        });

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(
                requireActivity(),
                R.layout.spinner_item,
                cityList
        );

        cities.setAdapter(cityAdapter);

        Spinner subjectStreams = fragmentView.findViewById(R.id.subject_spinner);

        ArrayList<String> subjectList = new ArrayList<>();
        subjectList.add("Select Subject Stream");
        db.collection("subject_stream").get().addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
            @Override
            public void onComplete(@NonNull Task<QuerySnapshot> task) {
                List<DocumentSnapshot> documentSnapshotList = task.getResult().getDocuments();

                for (DocumentSnapshot document : documentSnapshotList) {
                    subjectList.add(String.valueOf(document.get("name")));
                }
            }
        });

        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                requireActivity(),
                R.layout.spinner_item,
                subjectList
        );

        subjectStreams.setAdapter(subjectAdapter);

        Button button = fragmentView.findViewById(R.id.button7);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String subjectStream = subjectStreams.getSelectedItem().toString();
                String city = cities.getSelectedItem().toString();
                RadioGroup radioGroup = fragmentView.findViewById(R.id.grade_group);

                if (subjectStream.equals("Select Subject Stream")) {

                    Toast.makeText(getActivity(), "Please select your Subject Stream", Toast.LENGTH_SHORT).show();
                } else if (city.equals("Select City")) {

                    Toast.makeText(getActivity(), "Please select your city", Toast.LENGTH_SHORT).show();
                } else if (radioGroup.getCheckedRadioButtonId() == -1) {

                    Toast.makeText(getActivity(), "Please select your grade", Toast.LENGTH_SHORT).show();
                } else {

                    String grade;

                    int selectedId = radioGroup.getCheckedRadioButtonId();
                    RadioButton selectedRadioButton = fragmentView.findViewById(selectedId);

                    if (selectedRadioButton.getText().toString().equals("Grade 12")) {
                        grade = "12";
                    } else {
                        grade = "13";
                    }

                    db.collection("subject_stream")
                            .whereEqualTo("name", subjectStream)
                            .get()
                            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                @Override
                                public void onComplete(@NonNull Task<QuerySnapshot> task) {


                                    for (QueryDocumentSnapshot document : task.getResult()) {

                                        subject_stream_id = document.getId();

                                        db.collection("city")
                                                .whereEqualTo("name", city)
                                                .get()
                                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                                        for (QueryDocumentSnapshot document : task.getResult()) {

                                                            city_id = document.getId();

                                                            SQLiteHelper helper = new SQLiteHelper(getActivity(), "mediator.db", null, 1);

                                                            new Thread(new Runnable() {
                                                                @Override
                                                                public void run() {

                                                                    String email = "";
                                                                    SQLiteDatabase database = helper.getWritableDatabase();
                                                                    Cursor cursor = database.rawQuery("SELECT * FROM `student`", new String[]{});

                                                                    if (cursor.moveToNext()) {

                                                                        email = cursor.getString(2);
                                                                        cursor.close();
                                                                    }

                                                                    ContentValues values = new ContentValues();
                                                                    values.put("city", city_id);
                                                                    values.put("grade", grade);
                                                                    values.put("subject", subject_stream_id);

                                                                    int rowsUpdated = database.update(
                                                                            "student",
                                                                            values,
                                                                            "email = ?",
                                                                            new String[]{email} // WHERE arguments
                                                                    );

                                                                    if (rowsUpdated > 0) {
                                                                        Log.d("test-db", "Row updated successfully.");
                                                                    } else {
                                                                        Log.d("test-db", "Update failed.");
                                                                    }

                                                                    HashMap<String, Object> map = new HashMap<>();
                                                                    map.put("subject_stream", subject_stream_id);
                                                                    map.put("city_id", city_id);
                                                                    map.put("grade", grade);

                                                                    db.collection("student")
                                                                            .whereEqualTo("email", email)
                                                                            .get()
                                                                            .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                                                                                @Override
                                                                                public void onComplete(@NonNull Task<QuerySnapshot> task) {

                                                                                    for (QueryDocumentSnapshot document : task.getResult()) {

                                                                                        db.collection("student").document(document.getId())
                                                                                                .update(map)
                                                                                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                                                    @Override
                                                                                                    public void onComplete(@NonNull Task<Void> task) {

                                                                                                        requireActivity().getSupportFragmentManager().beginTransaction()
                                                                                                                .replace(R.id.fragmentContainerView2, new InstituteSelection())
                                                                                                                .addToBackStack(null)
                                                                                                                .commit();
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

                                                                }
                                                            }).start();

                                                        }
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
                }


            }
        });

        return fragmentView;
    }

    private void checkAndRequestLocationPermission() {
        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            String permissionArray[] = new String[1];
            permissionArray[0] = Manifest.permission.ACCESS_FINE_LOCATION;
            requestPermissions(permissionArray,100);
        } else {
            checkGPSEnabled();
        }
    }

    private void checkGPSEnabled() {
        LocationManager locationManager = (LocationManager) requireActivity().getSystemService(Context.LOCATION_SERVICE);
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            showEnableGPSDialog();
        } else {
            getCurrentLocation();
        }
    }

    private void showEnableGPSDialog() {
        new AlertDialog.Builder(getActivity())
                .setTitle("Enable GPS")
                .setMessage("GPS is required for this app. Please enable GPS in settings.")
                .setPositiveButton("Go to Settings", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
                        startActivityForResult(intent, GPS_ENABLE_REQUEST_CODE);
                    }
                })
                .setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(getActivity(), "GPS is required!", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(getActivity(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation()
                    .addOnSuccessListener(getActivity(), new OnSuccessListener<Location>() {
                        @Override
                        public void onSuccess(Location location) {
                            if (location != null) {
                                double latitude = location.getLatitude();
                                double longitude = location.getLongitude();
                                Log.i("current-location","Lat: " + latitude + ", Lng: " + longitude);
                                Toast.makeText(getActivity(), "Lat: " + latitude + ", Lng: " + longitude, Toast.LENGTH_SHORT).show();
//                                locationTextView.setText("Lat: " + latitude + ", Lng: " + longitude);
                            } else {
                                Toast.makeText(getActivity(), "Location not available", Toast.LENGTH_SHORT).show();
//                                locationTextView.setText("Location not available");
                            }
                        }
                    });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                checkGPSEnabled();
            } else {
                Toast.makeText(getActivity(), "Permission Denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == GPS_ENABLE_REQUEST_CODE) {
            checkGPSEnabled(); // Check again after user returns from settings
        }
    }

}

//class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.Holder> {
//
//    private final ArrayList<String> buttonTexts;
//    private final Activity context;
//
//    public SubjectAdapter(ArrayList<String> buttonTexts, Activity context) {
//        this.buttonTexts = buttonTexts;
//        this.context = context;
//    }
//
//    @NonNull
//    @Override
//    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
//        View view = LayoutInflater.from(parent.getContext())
//                .inflate(R.layout.subject_button, parent, false);
//        return new Holder(view);
//    }
//
//    @Override
//    public void onBindViewHolder(@NonNull Holder holder, int position) {
//
//        String text = buttonTexts.get(position);
//
//        holder.button.setText(text);
//        holder.button.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
////                SQLiteHelper helper = new SQLiteHelper(context, "mediator.db", null, 2);
////
////                ArrayList<Institute_DTO> institutes = new ArrayList<>();
//
//                InstituteSelection instituteSelection = new InstituteSelection();
//                Bundle bundle = new Bundle();
//                bundle.putString("stream", text);
//                Log.i("test-db",text);
//                instituteSelection.setArguments(bundle);
//
//
//                MainActivity mainActivity = (MainActivity) context;
//                mainActivity.getSupportFragmentManager().beginTransaction()
//                        .replace(R.id.fragmentContainerView2, instituteSelection)
//                        .addToBackStack(null)
//                        .commit();
//            }
//        });
//
//
//    }
//
//
//    @Override
//    public int getItemCount() {
//        return buttonTexts.size();
//    }
//
//    static class Holder extends RecyclerView.ViewHolder {
//
//        Button button;
//
//        public Holder(@NonNull View itemView) {
//            super(itemView);
//            button = itemView.findViewById(R.id.subject_btn);
//        }
//    }
//
//}
