package com.example.mynavigationapplication.ui.home;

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
import com.example.mynavigationapplication.databinding.FragmentAllTasksBinding;

public class AllTasksFragment extends Fragment {
    private FragmentAllTasksBinding binding;
    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Ensure this layout filename is exactly fragment_all_tasks.xml
        binding = FragmentAllTasksBinding.inflate(inflater, container, false);
        dbHelper = new DatabaseHelper(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Setup Adapter with the getAllTasks method from our DatabaseHelper
        adapter = new TaskAdapter(requireContext(), dbHelper.getAllTasks(), this::refresh);

        // SYNCED ID: Changed from recyclerView to rvAllTasksList to match your XML
        binding.rvAllTasksList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvAllTasksList.setAdapter(adapter);

        refresh();
    }

    private void refresh() {
        if (dbHelper != null && adapter != null) {
            Cursor cursor = dbHelper.getAllTasks();
            adapter.swapCursor(cursor);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        refresh(); // Refresh data whenever the user swipes back to this tab
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}