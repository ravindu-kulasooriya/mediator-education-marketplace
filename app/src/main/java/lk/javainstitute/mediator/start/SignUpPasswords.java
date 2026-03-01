//package lk.javainstitute.mediator.start;
//
//import android.os.Bundle;
//
//import androidx.annotation.NonNull;
//import androidx.fragment.app.Fragment;
//
//import android.util.Log;
//import android.view.LayoutInflater;
//import android.view.View;
//import android.view.ViewGroup;
//import android.widget.Button;
//import android.widget.EditText;
//import android.widget.Toast;
//
//import com.google.android.gms.tasks.OnCompleteListener;
//import com.google.android.gms.tasks.OnFailureListener;
//import com.google.android.gms.tasks.OnSuccessListener;
//import com.google.android.gms.tasks.Task;
//import com.google.firebase.firestore.DocumentReference;
//import com.google.firebase.firestore.FirebaseFirestore;
//import com.google.firebase.firestore.QueryDocumentSnapshot;
//import com.google.firebase.firestore.QuerySnapshot;
//
//import java.util.HashMap;
//
//import lk.javainstitute.mediator.R;
//import lk.javainstitute.mediator.model.Student_DTO;
//
//
//public class SignUpPasswords extends Fragment {
//
//    private String param;
//
//    @Override
//    public void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        param = getArguments().getString("from");
//    }
//
//    @Override
//    public View onCreateView(LayoutInflater inflater, ViewGroup container,
//                             Bundle savedInstanceState) {
//
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//
//        View fragmentView = inflater.inflate(R.layout.fragment_sign_up_passwords, container, false);
//
//        EditText password1 = fragmentView.findViewById(R.id.signup_pw);
//        EditText password2 = fragmentView.findViewById(R.id.signup_cpw);
//        Button btn = fragmentView.findViewById(R.id.sign_up_pw_btn);
//        if (param.equals("signup")) {
//
//            password1.setHint(R.string.signup_pw);
//            btn.setText(R.string.signup_btn1);
//
//        } else if (param.equals("resetPassword")) {
//
//            password1.setHint(R.string.newPassword);
//            btn.setText(R.string.resetPassword);
//
//        }
//
//        password2.setHint(R.string.signup_cpw);
//
//
//        btn.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View view) {
//
//                String password = password1.getText().toString();
//                String confirmPassword = password2.getText().toString();
//
//                if (password.length() < 5) {
//                    Toast.makeText(requireActivity(), "Password must contain at least 5 characters", Toast.LENGTH_SHORT).show();
//                } else if (!password.equals(confirmPassword)) {
//                    Toast.makeText(requireActivity(), "Password and Confirm Password should be equal", Toast.LENGTH_SHORT).show();
//                } else {
//
////                    LoginActivity start = (LoginActivity) requireActivity();
////                    Student_DTO studentDTO = start.getStudent();
//
//
//                    if (param.equals("signup")) {
//
////                        studentDTO.setPassword(password);
//
////                        HashMap<String, Object> data = new HashMap<>();
////                        data.put("nic", student.getNic());
////                        data.put("email", student.getEmail());
////                        data.put("first_name", student.getFname());
////                        data.put("last_name", student.getLname());
////                        data.put("password", student.getPassword());
////                        data.put("city_id", student.getCity());
////                        data.put("grade", student.getGrade());
//
//                        db.collection("student")
//                                .add(studentDTO)
//                                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
//                                    @Override
//                                    public void onSuccess(DocumentReference documentReference) {
//                                        Toast.makeText(requireActivity(), "Sign up Success", Toast.LENGTH_SHORT).show();
//
//                                    }
//                                })
//                                .addOnFailureListener(new OnFailureListener() {
//                                    @Override
//                                    public void onFailure(@NonNull Exception e) {
//                                        Toast.makeText(requireActivity(), "Please try again later", Toast.LENGTH_SHORT).show();
//                                        Log.i("mediator-log", e.getMessage());
//                                    }
//                                });
//
//                    } else if (param.equals("resetPassword")) {
//
//                        HashMap<String, Object> data = new HashMap<>();
//                        data.put("password", password);
//
//                        db.collection("student")
//                                .whereEqualTo("email", studentDTO.getEmail())
//                                .get()
//                                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
//                                    @Override
//                                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
//
//                                        for(QueryDocumentSnapshot document : task.getResult()){
//
//                                            db.collection("student").document(document.getId())
//                                                    .update(data)
//                                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
//                                                        @Override
//                                                        public void onComplete(@NonNull Task<Void> task) {
//                                                            requireActivity().getSupportFragmentManager().beginTransaction()
//                                                                    .replace(R.id.fragmentContainerView,new Login())
//                                                                    .addToBackStack(null)
//                                                                    .commit();
//                                                        }
//                                                    }).addOnFailureListener(new OnFailureListener() {
//                                                        @Override
//                                                        public void onFailure(@NonNull Exception e) {
//                                                            Toast.makeText(requireActivity(), "Failed", Toast.LENGTH_SHORT).show();
//                                                            Log.i("mediator-log", e.getMessage());
//                                                        }
//                                                    });
//                                        }
//                                    }
//                                }).addOnFailureListener(new OnFailureListener() {
//                                    @Override
//                                    public void onFailure(@NonNull Exception e) {
//                                        Toast.makeText(requireActivity(), "Failed", Toast.LENGTH_SHORT).show();
//                                        Log.i("mediator-log", e.getMessage());
//                                    }
//                                });
//
//                    }
//
//
//                }
//
//            }
//        });
//
//        return fragmentView;
//    }
//}