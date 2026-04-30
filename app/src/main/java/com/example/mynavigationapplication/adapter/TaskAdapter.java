package com.example.mynavigationapplication.adapter;

import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mynavigationapplication.R;
import com.example.mynavigationapplication.data.DatabaseHelper;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private Context context;
    private Cursor cursor;
    private DatabaseHelper dbHelper;
    private OnRefreshListener listener;

    public interface OnRefreshListener {
        void onRefresh();
    }

    public TaskAdapter(Context context, Cursor cursor, OnRefreshListener listener) {
        this.context = context;
        this.cursor = cursor;
        this.dbHelper = new DatabaseHelper(context);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        if (cursor == null || !cursor.moveToPosition(position)) return;

        int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
        String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TITLE));
        int status = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_STATUS));

        holder.tvTitle.setText(title);

        // Reset UI states to ensure clean look
        holder.tvTitle.setPaintFlags(holder.tvTitle.getPaintFlags() & (~android.graphics.Paint.STRIKE_THRU_TEXT_FLAG));
        holder.tvTitle.setAlpha(1.0f);

        // Prevent checkbox flickering
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(status == 1);

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            dbHelper.updateTaskStatus(id, isChecked ? 1 : 0);
            if (listener != null) listener.onRefresh();
        });

        holder.btnEdit.setOnClickListener(v -> showEditDialog(id, title));

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Archive Task")
                    .setMessage("Remove this item from your list?")
                    .setPositiveButton("Remove", (dialog, which) -> {
                        dbHelper.deleteTask(id);
                        if (listener != null) listener.onRefresh();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void showEditDialog(int id, String currentTitle) {
        // Ensure you have BottomSheetDialogTheme defined in styles.xml
        BottomSheetDialog dialog = new BottomSheetDialog(context);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_task, null);
        dialog.setContentView(view);

        EditText etTask = view.findViewById(R.id.et_task_title);
        Button btnSave = view.findViewById(R.id.btn_save_task);

        etTask.setText(currentTitle);
        btnSave.setText("Update Task");

        btnSave.setOnClickListener(v -> {
            String newTitle = etTask.getText().toString().trim();
            if (!newTitle.isEmpty()) {
                dbHelper.updateTaskTitle(id, newTitle); // This will now work!
                if (listener != null) listener.onRefresh();
                dialog.dismiss();
            }
        });
        dialog.show();
    }

    @Override
    public int getItemCount() {
        return (cursor != null) ? cursor.getCount() : 0;
    }

    public void swapCursor(Cursor newCursor) {
        if (cursor != null) cursor.close();
        this.cursor = newCursor;
        notifyDataSetChanged();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        CheckBox checkBox;
        ImageView btnDelete, btnEdit;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTaskTitle);
            checkBox = itemView.findViewById(R.id.cbTaskStatus);
            btnDelete = itemView.findViewById(R.id.btnDeleteTask);
            btnEdit = itemView.findViewById(R.id.btnEditTask);
        }
    }
}