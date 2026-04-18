package com.example.mynavigationapplication.ui.home;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.mynavigationapplication.R;
import com.example.mynavigationapplication.adapter.TaskAdapter;
import com.example.mynavigationapplication.data.DatabaseHelper;
import com.example.mynavigationapplication.databinding.FragmentHomeBinding;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private DatabaseHelper dbHelper;
    private TaskAdapter adapter;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        // 1. Initialize SQLite Helper
        dbHelper = new DatabaseHelper(getContext());

        // 2. Setup RecyclerView
        binding.recyclerViewTasks.setLayoutManager(new LinearLayoutManager(getContext()));

        // 3. Load initial data
        refreshTaskList();

        // 4. Setup Floating Action Button (FAB) to add tasks
        // Ensure you have a FAB in your layout with id: fab_add_task
        binding.fabAddTask.setOnClickListener(v -> showAddTaskDialog());

        return root;
    }

    /**
     * Fetches fresh data from SQLite and updates the RecyclerView
     */
    private void refreshTaskList() {
        Cursor cursor = dbHelper.getAllTasks();
        if (adapter == null) {
            adapter = new TaskAdapter(getContext(), cursor);
            binding.recyclerViewTasks.setAdapter(adapter);
        } else {
            adapter.swapCursor(cursor);
        }
    }

    /**
     * Shows the Dark Blue themed dialog to input a new task
     */
    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        LayoutInflater inflater = getLayoutInflater();

        // Ensure you created res/layout/dialog_add_task.xml
        View dialogView = inflater.inflate(R.layout.dialog_add_task, null);
        builder.setView(dialogView);

        EditText etTitle = dialogView.findViewById(R.id.et_task_title);
        Button btnSave = dialogView.findViewById(R.id.btn_save_task);

        AlertDialog dialog = builder.create();

        // Make dialog background transparent to show rounded corners of the card
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            if (!title.isEmpty()) {
                long result = dbHelper.addTask(title, "No description");
                if (result != -1) {
                    Toast.makeText(getContext(), "Task Added!", Toast.LENGTH_SHORT).show();
                    refreshTaskList(); // Refresh the list immediately
                    dialog.dismiss();
                } else {
                    Toast.makeText(getContext(), "Failed to save task", Toast.LENGTH_SHORT).show();
                }
            } else {
                etTitle.setError("Title required");
            }
        });

        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}