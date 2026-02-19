package lk.javainstitute.mediator.home;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.Serializable;

import lk.javainstitute.mediator.R;
import lk.javainstitute.mediator.model.SQLiteHelper;
import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.StatusResponse;


public class MainActivity extends AppCompatActivity {

    ImageButton institutes;
    ImageButton profile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        institutes = findViewById(R.id.institutes_list);
        profile = findViewById(R.id.profile_btn);

        SQLiteHelper helper = new SQLiteHelper(this, "mediator.db", null, 1);
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        new Thread(() -> {
            SQLiteDatabase database = helper.getWritableDatabase();
            Cursor cursor = database.rawQuery("SELECT * FROM `student`", new String[]{});

            if (cursor.moveToNext()) {

                String student_id = cursor.getString(0);

                db.collection("student").document(student_id)
                        .get()
                        .addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
                            @Override
                            public void onComplete(@NonNull Task<DocumentSnapshot> task) {

                                DocumentSnapshot document = task.getResult();

                                if(document.contains("subject_stream")){
                                    Log.i("log-test","1");

                                    String sql = "UPDATE student SET subject=?, city=?, grade=? WHERE id=?";
                                    database.execSQL(sql, new Object[]{document.getString("subject_stream"), document.getString("city_id"), document.getString("grade"), document.getId()});

                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            getSupportFragmentManager().beginTransaction()
                                                    .replace(R.id.fragmentContainerView2, new InstituteSelection())
                                                    .addToBackStack(null)
                                                    .commit();
                                        }
                                    });

                                    cursor.close();
                                    database.close();
                                }else{

                                    Log.i("log-test","2");
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            getSupportFragmentManager().beginTransaction()
                                                    .replace(R.id.fragmentContainerView2, new SubjectSelection())
                                                    .addToBackStack(null)
                                                    .commit();

                                            institutes.setVisibility(View.GONE);
                                            profile.setVisibility(View.GONE);
                                        }
                                    });

                                    cursor.close();
                                    database.close();

                                }

                            }
                        }).addOnFailureListener(new OnFailureListener() {
                            @Override
                            public void onFailure(@NonNull Exception e) {

                            }
                        });


            }else{

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        getSupportFragmentManager().beginTransaction()
                                .replace(R.id.fragmentContainerView2, new SubjectSelection())
                                .addToBackStack(null)
                                .commit();

                        institutes.setVisibility(View.GONE);
                        profile.setVisibility(View.GONE);
                    }
                });

                cursor.close();
                database.close();

            }

        }).start();

        profile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainerView2, new Profile())
                        .addToBackStack(null)
                        .commit();
            }
        });

        institutes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainerView2, new InstituteSelection())
                        .addToBackStack(null)
                        .commit();
            }
        });

        FragmentManager fragmentManager = getSupportFragmentManager();

        fragmentManager.registerFragmentLifecycleCallbacks(new FragmentManager.FragmentLifecycleCallbacks() {
            @Override
            public void onFragmentResumed(FragmentManager fm, Fragment fragment) {
                super.onFragmentResumed(fm, fragment);

//                ImageButton profileButton = findViewById(R.id.profile_btn);
//                ImageButton institutesButton = findViewById(R.id.institutes_list);

                if (fragment instanceof Profile) {
                    // Change src for FragmentA
                    profile.setImageResource(R.drawable.profile2);
                } else if (fragment instanceof InstituteSelection) {
                    // Change src for FragmentB
                    institutes.setImageResource(R.drawable.list2);
                }
            }

            @Override
            public void onFragmentStopped(FragmentManager fm, Fragment fragment) {
                super.onFragmentStopped(fm, fragment);

//                ImageButton profileButton = findViewById(R.id.profile_btn);
//                ImageButton institutesButton = findViewById(R.id.institutes_list);

                if (fragment instanceof Profile) {
                    // Revert src for FragmentA
                    profile.setImageResource(R.drawable.profile1);
                } else if (fragment instanceof InstituteSelection) {
                    // Revert src for FragmentB
                    institutes.setImageResource(R.drawable.list1);
                }
            }
        }, false);


    }

}