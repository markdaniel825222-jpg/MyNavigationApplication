package com.example.mynavigationapplication.ui.completed;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.mynavigationapplication.adapter.TaskAdapter;
import com.example.mynavigationapplication.data.DatabaseHelper;
import com.example.mynavigationapplication.databinding.FragmentCompletedBinding;

public class CompletedFragment extends Fragment {
    private FragmentCompletedBinding binding;
    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCompletedBinding.inflate(inflater, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize adapter with status 1 (Completed)
        adapter = new TaskAdapter(requireContext(), dbHelper.getTasksByStatus(1), this::refresh);

        if (binding.rvCompletedTasks != null) {
            binding.rvCompletedTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
            binding.rvCompletedTasks.setAdapter(adapter);
        }

        // Initial check for data
        refresh();
    }

    /**
     * Logic to handle showing the list or the empty state card
     */
    private void refresh() {
        if (dbHelper != null && adapter != null && binding != null) {
            Cursor cursor = dbHelper.getTasksByStatus(1);
            adapter.swapCursor(cursor);

            // --- ADDED VISIBILITY LOGIC ---
            if (cursor != null && cursor.getCount() > 0) {
                // If there are completed tasks, show list and hide "Great Work!" card
                binding.rvCompletedTasks.setVisibility(View.VISIBLE);
                binding.emptyStateCompleted.setVisibility(View.GONE);
            } else {
                // If no completed tasks, hide list and show "Great Work!" card
                binding.rvCompletedTasks.setVisibility(View.GONE);
                binding.emptyStateCompleted.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}