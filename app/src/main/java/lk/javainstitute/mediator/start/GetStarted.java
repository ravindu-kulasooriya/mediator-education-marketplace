package lk.javainstitute.mediator.start;

import android.animation.ValueAnimator;
import android.os.Bundle;

import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import com.nitish.typewriterview.TypeWriterView;

import lk.javainstitute.mediator.R;


public class GetStarted extends Fragment {

    View fragmentView;
    SpringAnimation springAnimation;
    ValueAnimator loopAnimator;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        fragmentView = inflater.inflate(R.layout.fragment_get_started, container, false);

        TypeWriterView text = fragmentView.findViewById(R.id.textView);
        text.animateText("Your gateway to top tuition institutes and expert teachers_");

        Button btn = fragmentView.findViewById(R.id.start_btn);
        btn.setOnClickListener(new View.OnClickListener() {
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

    @Override
    public void onResume() {
        super.onResume();

        ImageView imageView = fragmentView.findViewById(R.id.imageView3);

        springAnimation = new SpringAnimation(imageView, DynamicAnimation.TRANSLATION_Y);
        SpringForce springForce = new SpringForce();
        springForce.setStiffness(SpringForce.STIFFNESS_LOW);
        springForce.setDampingRatio(SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY);
        springForce.setFinalPosition(-100f);

        springAnimation.setSpring(springForce);

        // Create a loop animator to repeat the spring animation
        loopAnimator = ValueAnimator.ofFloat(0, 1);
        loopAnimator.setDuration(900);
        loopAnimator.setRepeatMode(ValueAnimator.REVERSE);
        loopAnimator.setRepeatCount(ValueAnimator.INFINITE);
        loopAnimator.addUpdateListener(animation -> {
            float value = (float) animation.getAnimatedValue();
            imageView.setTranslationY(value * 100f - 50f); // Adjust the value as needed
        });

        // Start the loop animator
        loopAnimator.start();
    }

    @Override
    public void onPause() {
        super.onPause();
        // Cancel the animations when the activity is paused to avoid memory leaks
        if (loopAnimator != null) {
            loopAnimator.cancel();
        }
        if (springAnimation != null) {
            springAnimation.cancel();
        }
    }
}
