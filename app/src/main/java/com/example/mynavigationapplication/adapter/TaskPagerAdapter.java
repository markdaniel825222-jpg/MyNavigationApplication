package com.example.mynavigationapplication.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

// Updated imports to match your new fragment locations
import com.example.mynavigationapplication.ui.home.AllTasksFragment;
import com.example.mynavigationapplication.ui.completed.CompletedFragment;
import com.example.mynavigationapplication.ui.pending.PendingFragment;

public class TaskPagerAdapter extends FragmentStateAdapter {

    public TaskPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // Tab indexing starts at 0
        switch (position) {
            case 0:
                return new AllTasksFragment();     // First Tab: All Tasks
            case 1:
                return new PendingFragment();      // Second Tab: To-Do (Status 0)
            case 2:
                return new CompletedFragment();    // Third Tab: Done (Status 1)
            default:
                return new AllTasksFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 3; // Total number of tabs
    }
}