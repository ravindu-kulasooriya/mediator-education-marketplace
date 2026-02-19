package lk.javainstitute.mediator.start;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.Manifest;


import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

//import lk.javainstitute.mediator.Manifest;
import java.util.ArrayList;
import java.util.List;

import lk.javainstitute.mediator.R;
import lk.javainstitute.mediator.home.MainActivity;
import lk.javainstitute.mediator.model.NetworkReceiver;
import lk.javainstitute.mediator.model.SQLiteHelper;
import lk.javainstitute.mediator.model.Student_DTO;

public class LoginActivity extends AppCompatActivity {


    //    private NetworkReceiver networkReceiver;
    private static final int REQUEST_PERMISSIONS = 100;

    public static String ngrok = "https://c82c-182-161-24-206.ngrok-free.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_start);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        List<String> permissionList = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissionList.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionList.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }

        if (!permissionList.isEmpty()) {
            requestPermissions(permissionList.toArray(new String[0]), REQUEST_PERMISSIONS);
        }

        Log.i("test-log", "reached login activity");

        SQLiteHelper helper = new SQLiteHelper(LoginActivity.this, "mediator.db", null, 1);

        new Thread(new Runnable() {
            @Override
            public void run() {

                SQLiteDatabase database = helper.getWritableDatabase();
                Cursor cursor = database.rawQuery("SELECT * FROM `student`", new String[]{});

                if (cursor.moveToNext()) {

                    Intent i = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(i);
                    database.close();
                    finish();

                } else {

                    SharedPreferences sharedPreferences = getSharedPreferences("lk.javainstitute.mediator.shared_prefs", Context.MODE_PRIVATE);
                    boolean newUser = sharedPreferences.getBoolean("newUser", true);

                    Log.i("test-log", String.valueOf(newUser));
                    if (newUser) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                LoginActivity.this.getSupportFragmentManager().beginTransaction()
                                        .replace(R.id.fragmentContainerView, new GetStarted())
                                        .addToBackStack(null)
                                        .commit();
                            }
                        });
                    } else {

                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                LoginActivity.this.getSupportFragmentManager().beginTransaction()
                                        .replace(R.id.fragmentContainerView, new Login())
                                        .addToBackStack(null)
                                        .commit();
                            }
                        });
                    }


                }
            }
        }).start();


    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults, int deviceId) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId);

        if (requestCode == REQUEST_PERMISSIONS) {
            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                    Log.i("test-log", permissions[i] + " Permission granted");
                } else {
                    Log.i("test-log", permissions[i] + " Permission denied");
                }
            }
        }
    }

    //    @Override
//    protected void onResume() {
//        super.onResume();
//        networkReceiver = new NetworkReceiver();
//        IntentFilter filter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
//        registerReceiver(networkReceiver, filter);
//    }
//
//    @Override
//    protected void onPause() {
//        super.onPause();
//        if (networkReceiver != null) {
//            unregisterReceiver(networkReceiver);
//        }
//    }
}