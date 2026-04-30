package com.example.mynavigationapplication.ui.settings;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat; // Match your XML
import androidx.fragment.app.Fragment;
import com.example.mynavigationapplication.R;
import com.example.mynavigationapplication.databinding.FragmentSettingsBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private SharedPreferences prefs;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        saveProfileImage(result.getData().getData());
                    }
                }
        );
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefs = requireContext().getSharedPreferences("TaskFlowPrefs", Context.MODE_PRIVATE);

        if (binding != null) {
            loadUserData();
            setupDarkMode();

            binding.profileCard.setOnClickListener(v -> showEditProfileDialog());
            binding.profileIcon.setOnClickListener(v -> openGallery());
        }
    }

    private void showEditProfileDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_task, null);
        dialog.setContentView(dialogView);

        TextView dialogTitle = dialogView.findViewById(R.id.tv_dialog_title);
        EditText etName = dialogView.findViewById(R.id.et_task_title);
        Button btnSave = dialogView.findViewById(R.id.btn_save_task);

        if (etName == null || btnSave == null) {
            Toast.makeText(getContext(), "XML ID Mismatch", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dialogTitle != null) dialogTitle.setText("Edit Profile");
        etName.setHint("Enter your name");
        etName.setText(prefs.getString("user_name", "Guest User"));
        btnSave.setText("Save Changes");

        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            if (!newName.isEmpty()) {
                prefs.edit().putString("user_name", newName).apply();
                binding.userName.setText(newName);
                dialog.dismiss();
                Toast.makeText(getContext(), "Profile updated!", Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void saveProfileImage(Uri uri) {
        prefs.edit().putString("profile_image_uri", uri.toString()).apply();
        binding.profileIcon.setImageURI(uri);
        binding.profileIcon.setImageTintList(null);
    }

    private void loadUserData() {
        if (binding == null) return;
        binding.userName.setText(prefs.getString("user_name", "Guest User"));
        String uriString = prefs.getString("profile_image_uri", null);
        if (uriString != null) {
            try {
                binding.profileIcon.setImageURI(Uri.parse(uriString));
                binding.profileIcon.setImageTintList(null);
            } catch (Exception e) {
                binding.profileIcon.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }
    }

    private void setupDarkMode() {
        if (binding == null || binding.switchDarkMode == null) return;

        int mode = AppCompatDelegate.getDefaultNightMode();
        binding.switchDarkMode.setChecked(mode == AppCompatDelegate.MODE_NIGHT_YES);

        binding.switchDarkMode.setOnCheckedChangeListener((v, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}