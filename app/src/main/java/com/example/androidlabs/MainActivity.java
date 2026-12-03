package com.example.androidlabs;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ArrayList<TodoItem> todoList;
    private TodoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View rootView = findViewById(android.R.id.content);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            view.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
            );

            return windowInsets;
        });

        ListView todoListView = findViewById(R.id.todoListView);
        EditText todoEditText = findViewById(R.id.todoEditText);
        SwitchCompat urgentSwitch = findViewById(R.id.urgentSwitch);
        Button addButton = findViewById(R.id.addButton);

        todoList = new ArrayList<>();
        adapter = new TodoAdapter(this, todoList);
        todoListView.setAdapter(adapter);

        addButton.setOnClickListener(view -> {

            String text = todoEditText.getText().toString().trim();
            boolean urgent = urgentSwitch.isChecked();

            if (!text.isEmpty()) {
                TodoItem item = new TodoItem(text, urgent);
                todoList.add(item);

                adapter.notifyDataSetChanged();

                todoEditText.setText("");
                urgentSwitch.setChecked(false);
            }
        });

        todoListView.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(R.string.delete_title)
                            .setMessage(getString(
                                    R.string.delete_message, position))
                            .setPositiveButton(R.string.yes,
                                    (dialog, which) -> {
                                        todoList.remove(position);
                                        adapter.notifyDataSetChanged();
                                    })
                            .setNegativeButton(R.string.no,
                                    (dialog, which) -> dialog.dismiss())
                            .show();

                    return true;
                });
    }
}
