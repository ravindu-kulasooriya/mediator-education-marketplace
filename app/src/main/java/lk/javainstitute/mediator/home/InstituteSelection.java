package lk.javainstitute.mediator.home;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.nitish.typewriterview.TypeWriterView;

import java.util.ArrayList;

import lk.javainstitute.mediator.R;
import lk.javainstitute.mediator.model.Institute_DTO;
import lk.javainstitute.mediator.model.SQLiteHelper;
import lk.javainstitute.mediator.start.LoginActivity;

public class InstituteSelection extends Fragment {

    private String city;
    private InstituteAdapter adapter;
    private ArrayList<Institute_DTO> institutes;
    private View fragment;
    private ImageView notfoundimg;
    private TypeWriterView notfoundtext;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Restore data if available
//        if (savedInstanceState != null) {
//            institutes = savedInstanceState.getParcelableArrayList("institutes");
//        } else {
//            institutes = new ArrayList<>();
//        }

        SQLiteHelper helper = new SQLiteHelper(getActivity(), "mediator.db", null, 1);

        new Thread(() -> {
            SQLiteDatabase database = helper.getReadableDatabase();
            Cursor cursor = database.rawQuery("SELECT * FROM `student`", new String[]{});

            while (cursor.moveToNext()) {

                city = cursor.getString(5);
                Log.i("test-log", city);
                cursor.close();
            }

            database.close();
        }).start();

//        stream = getArguments().getString("stream");
//        Log.i("subject-log", this.stream);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        fragment = inflater.inflate(R.layout.fragment_institute_selection, container, false);

        notfoundimg = fragment.findViewById(R.id.imageView12);
        notfoundtext = fragment.findViewById(R.id.textView27);
        notfoundimg.setVisibility(View.GONE);
        notfoundtext.setVisibility(View.GONE);

        TypeWriterView title = fragment.findViewById(R.id.textView5);
        title.animateText("Here are the institutes in your city_");

        ImageButton institutes = getActivity().findViewById(R.id.institutes_list);
        ImageButton profile = getActivity().findViewById(R.id.profile_btn);

        institutes.setVisibility(View.VISIBLE);
        profile.setVisibility(View.VISIBLE);

        EditText editText = fragment.findViewById(R.id.institute_search);

        editText.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE ||
                        actionId == EditorInfo.IME_ACTION_SEARCH ||
                        (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {

//                    institutes.clear();
                    loadData(editText.getText().toString().toLowerCase());
                    return true;
                }
                return false;
            }
        });

        loadData("");

        return fragment;
    }

    private void loadData(String search) {

        RecyclerView recyclerView = fragment.findViewById(R.id.recyclerView2);
        institutes = new ArrayList<>();
        adapter = new InstituteAdapter(institutes, (AppCompatActivity) getActivity());
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        recyclerView.setAdapter(adapter);

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("institute")
                .whereEqualTo("city_id", city)
                .get()
                .addOnCompleteListener(task -> {

                    if (task.getResult().isEmpty()) {

                        notfoundimg.setVisibility(View.VISIBLE);
                        notfoundtext.setVisibility(View.VISIBLE);
                        notfoundtext.animateText("Sorry, We couldn't find anything_");
                        recyclerView.setVisibility(View.GONE);
                    } else {

                        for (QueryDocumentSnapshot document : task.getResult()) {

                            String name = String.valueOf(document.get("name")).toLowerCase();
                            if (name.contains(search)) {

                                Institute_DTO institute_dto = new Institute_DTO();
                                institute_dto.setId(document.getId());
                                institute_dto.setName(document.getString("name"));

                                db.collection("institute_rating")
                                        .whereEqualTo("institute_id", document.getId())
                                        .get()
                                        .addOnCompleteListener(ratingTask -> {
                                            double count = 0.0;

                                            if (ratingTask.getResult().isEmpty()) {

                                                institute_dto.setRating(count);
                                            } else {

                                                for (QueryDocumentSnapshot ratingDoc : ratingTask.getResult()) {
                                                    count += Double.parseDouble(ratingDoc.getString("rating"));
                                                }
                                                institute_dto.setRating(count / ratingTask.getResult().size());
                                            }


                                            institutes.add(institute_dto);

                                            getActivity().runOnUiThread(() -> adapter.notifyItemInserted(institutes.size() - 1));
                                        });
                            }
                        }
                    }
                });
    }

//    @Override
//    public void onSaveInstanceState(@NonNull Bundle outState) {
//        super.onSaveInstanceState(outState);
//        outState.putParcelableArrayList("institutes", institutes);
//    }
}


class InstituteAdapter extends RecyclerView.Adapter<InstituteAdapter.ViewHolder> {

    private final ArrayList<Institute_DTO> instituteList;

    private AppCompatActivity context;

    public InstituteAdapter(ArrayList<Institute_DTO> instituteList, AppCompatActivity context) {
        this.instituteList = instituteList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.institute_btn_view, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Institute_DTO institute = instituteList.get(position);


        Glide.with(holder.profileImage.getContext())
                .load(LoginActivity.ngrok + "/Mediator/pfp/" + institute.getId() + "/" + institute.getId() + ".jpg")
                .apply(RequestOptions.circleCropTransform())
                .into(holder.profileImage);
        holder.name.setText(institute.getName());

        if (institute.getRating() == 0.0) {

            holder.rating.setText("N/A");
        } else {
            holder.rating.setText(String.valueOf(institute.getRating()));
        }

        InstituteProfile instituteProfile = new InstituteProfile();
        Bundle bundle = new Bundle();
        bundle.putString("institute_id", institute.getId());
        instituteProfile.setArguments(bundle);

        holder.itemView.setOnClickListener(v -> {

            context.getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainerView2, instituteProfile)
                    .addToBackStack(null)
                    .commit();

        });
    }

    @Override
    public int getItemCount() {
        return instituteList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView profileImage;
        TextView name, rating;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.imageView5);
            name = itemView.findViewById(R.id.textView4);
            rating = itemView.findViewById(R.id.institute_btn_rating);
        }
    }
}
