package com.gymconnect.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gymconnect.R;
import com.gymconnect.models.Course;
import com.gymconnect.utils.FirebaseUtils;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CourseListFragment extends Fragment {

    private RecyclerView recycler;
    private final List<Course> courses = new ArrayList<>();
    private CourseAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_course_list, container, false);
        recycler = v.findViewById(R.id.recyclerCourses);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new CourseAdapter(courses);
        recycler.setAdapter(adapter);
        loadCourses();
        return v;
    }

    private void loadCourses() {
        FirebaseUtils.getDb()
                .collection("classes")                               // Firestore collection for courses [web:29]
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    courses.clear();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Course c = doc.toObject(Course.class);
                        c.setId(doc.getId());
                        courses.add(c);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
