package com.example.mynavigationapplication.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.mynavigationapplication.R;
import com.example.mynavigationapplication.adapter.TaskPagerAdapter;
import com.example.mynavigationapplication.data.DatabaseHelper;
import com.example.mynavigationapplication.databinding.FragmentHomeBinding;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.android.material.textfield.TextInputEditText;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private TaskPagerAdapter adapter;
    private DatabaseHelper dbHelper;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new TaskPagerAdapter(this);
        binding.viewPager.setAdapter(adapter);

        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("All"); break;
                case 1: tab.setText("Pending"); break;
                case 2: tab.setText("Completed"); break;
            }
        }).attach();

        // FAB triggers the upgraded Dialog
        binding.fabAddTask.setOnClickListener(v -> showAddTaskDialog());
    }

    private void showAddTaskDialog() {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_task, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        TextInputEditText etTitle = dialogView.findViewById(R.id.et_task_title);
        MaterialButton btnSave = dialogView.findViewById(R.id.btn_save_task);

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();

            if (!title.isEmpty()) {
                // Call the new method we added to DatabaseHelper
                long id = dbHelper.insertTask(title, "", 0);

                if (id != -1) {
                    Toast.makeText(getContext(), "Task created!", Toast.LENGTH_SHORT).show();
                    refreshAllPages();
                    dialog.dismiss();
                }
            } else {
                etTitle.setError("Title is required");
            }
        });

        dialog.show();
    }

    public void refreshAllPages() {
        if (binding != null && binding.viewPager != null) {
            adapter = new TaskPagerAdapter(this);
            binding.viewPager.setAdapter(adapter);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}