package com.gymconnect.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.gymconnect.R;
import com.gymconnect.models.Course;
import com.gymconnect.models.Reservation;
import com.gymconnect.utils.FirebaseUtils;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.text.DateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class CourseDetailFragment extends Fragment {

    private static final String ARG_COURSE_ID = "course_id";

    public static CourseDetailFragment newInstance(String courseId) {
        CourseDetailFragment f = new CourseDetailFragment();
        Bundle b = new Bundle();
        b.putString(ARG_COURSE_ID, courseId);
        f.setArguments(b);
        return f;
    }

    private String courseId;
    private Course course;

    private TextView textTitle, textCoach, textDateTime, textCapacity, textDescription;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_course_detail, container, false);

        textTitle = v.findViewById(R.id.textTitle);
        textCoach = v.findViewById(R.id.textCoach);
        textDateTime = v.findViewById(R.id.textDateTime);
        textCapacity = v.findViewById(R.id.textCapacity);
        textDescription = v.findViewById(R.id.textDescription);
        Button btnReserve = v.findViewById(R.id.btnReserve);
        Button btnCancel = v.findViewById(R.id.btnCancelReservation);

        btnReserve.setOnClickListener(view -> reserve());
        btnCancel.setOnClickListener(view -> cancelReservation());

        if (getArguments() != null) {
            courseId = getArguments().getString(ARG_COURSE_ID);
            loadCourse();
        }
        return v;
    }

    private void loadCourse() {
        FirebaseUtils.getDb().collection("classes")
                .document(courseId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        course = doc.toObject(Course.class);
                        if (course != null) {
                            course.setId(doc.getId());
                            bindCourse();
                        }
                    }
                });
    }

    private void bindCourse() {
        textTitle.setText(course.getTitle());
        textCoach.setText("Coach: " + course.getCoachId());
        String dateStr = DateFormat.getDateTimeInstance()
                .format(new Date(course.getDateTime()));
        textDateTime.setText(dateStr);
        textCapacity.setText("Places: " + course.getAttendeesCount() + "/" + course.getCapacity());
        textDescription.setText(course.getDescription());
    }

    private void reserve() {
        if (course == null) return;

        if (course.getAttendeesCount() >= course.getCapacity()) {
            Toast.makeText(getContext(), "No more places", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = FirebaseUtils.getCurrentUser().getUid();

        Map<String, Object> data = new HashMap<>();
        data.put("userId", userId);
        data.put("courseId", course.getId());
        data.put("status", "reserved");
        data.put("timestamp", System.currentTimeMillis());

        FirebaseUtils.getDb().collection("reservations")
                .add(data)                                              // add reservation [web:29][web:47]
                .addOnSuccessListener(ref -> {
                    FirebaseUtils.getDb().collection("classes")
                            .document(course.getId())
                            .update("attendeesCount", FieldValue.increment(1));  // atomic increment [web:46]
                    Toast.makeText(getContext(), "Reserved", Toast.LENGTH_SHORT).show();
                });
    }

    private void cancelReservation() {
        // simplified: user cancels all their reservations for this course
        String userId = FirebaseUtils.getCurrentUser().getUid();
        FirebaseUtils.getDb().collection("reservations")
                .whereEqualTo("userId", userId)
                .whereEqualTo("courseId", courseId)
                .whereEqualTo("status", "reserved")
                .get()
                .addOnSuccessListener(snaps -> {
                    if (snaps.isEmpty()) {
                        Toast.makeText(getContext(), "No active reservation", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    for (DocumentSnapshot doc : snaps) {
                        doc.getReference().update("status", "cancelled");
                    }
                    FirebaseUtils.getDb().collection("classes")
                            .document(courseId)
                            .update("attendeesCount", FieldValue.increment(-1));
                    Toast.makeText(getContext(), "Cancelled", Toast.LENGTH_SHORT).show();
                });
    }
}
