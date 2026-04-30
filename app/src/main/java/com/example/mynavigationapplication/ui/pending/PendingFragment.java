package com.example.mynavigationapplication.ui.pending;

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
import com.example.mynavigationapplication.databinding.FragmentPendingBinding;

public class PendingFragment extends Fragment {
    private FragmentPendingBinding binding;
    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPendingBinding.inflate(inflater, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize adapter with an empty cursor initially or the current data
        adapter = new TaskAdapter(requireContext(), dbHelper.getTasksByStatus(0), this::refresh);

        if (binding.rvPendingTasks != null) {
            binding.rvPendingTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
            binding.rvPendingTasks.setAdapter(adapter);
        }

        // Call refresh to set the initial visibility state
        refresh();
    }

    /**
     * Updated refresh method to handle the Empty State Visibility
     */
    private void refresh() {
        if (dbHelper != null && adapter != null && binding != null) {
            Cursor cursor = dbHelper.getTasksByStatus(0);

            // 1. Swap the cursor for the RecyclerView
            adapter.swapCursor(cursor);

            // 2. Check if the database is empty for 'Pending' tasks
            if (cursor != null && cursor.getCount() > 0) {
                // If there are tasks: Show List, Hide Empty State
                binding.rvPendingTasks.setVisibility(View.VISIBLE);
                binding.emptyStatePending.setVisibility(View.GONE);
            } else {
                // If no tasks: Hide List, Show Empty State
                binding.rvPendingTasks.setVisibility(View.GONE);
                binding.emptyStatePending.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}