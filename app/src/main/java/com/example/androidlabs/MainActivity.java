package com.example.androidlabs;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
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

    private static final String TAG = "Lab5_Cursor";

    private ArrayList<TodoItem> todoList;
    private TodoAdapter adapter;
    private SQLiteDatabase db;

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

        // Open the database and load saved todos
        MyOpener opener = new MyOpener(this);
        db = opener.getWritableDatabase();
        loadDataFromDatabase();

        // Add button: save to database and add to the list
        addButton.setOnClickListener(view -> {

            String text = todoEditText.getText().toString().trim();
            boolean urgent = urgentSwitch.isChecked();

            if (!text.isEmpty()) {
                ContentValues newRow = new ContentValues();
                newRow.put(MyOpener.COL_ITEM, text);
                newRow.put(MyOpener.COL_URGENT, urgent ? 1 : 0);
                long newId = db.insert(MyOpener.TABLE_NAME, null, newRow);

                TodoItem item = new TodoItem(newId, text, urgent);
                todoList.add(item);

                adapter.notifyDataSetChanged();

                todoEditText.setText("");
                urgentSwitch.setChecked(false);
            }
        });

        // Long click: delete from database and from the list
        todoListView.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    TodoItem selectedItem = todoList.get(position);

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(R.string.delete_title)
                            .setMessage(getString(
                                    R.string.delete_message, position))
                            .setPositiveButton(R.string.yes,
                                    (dialog, which) -> {
                                        db.delete(MyOpener.TABLE_NAME,
                                                MyOpener.COL_ID + " = ?",
                                                new String[]{Long.toString(selectedItem.getId())});
                                        todoList.remove(position);
                                        adapter.notifyDataSetChanged();
                                    })
                            .setNegativeButton(R.string.no,
                                    (dialog, which) -> dialog.dismiss())
                            .show();

                    return true;
                });
    }

    // Reads all rows from the database into the list
    private void loadDataFromDatabase() {
        String[] columns = {MyOpener.COL_ID, MyOpener.COL_ITEM, MyOpener.COL_URGENT};
        Cursor results = db.query(false, MyOpener.TABLE_NAME, columns,
                null, null, null, null, null, null);

        printCursor(results);

        int idIndex = results.getColumnIndex(MyOpener.COL_ID);
        int itemIndex = results.getColumnIndex(MyOpener.COL_ITEM);
        int urgentIndex = results.getColumnIndex(MyOpener.COL_URGENT);

        while (results.moveToNext()) {
            long id = results.getLong(idIndex);
            String text = results.getString(itemIndex);
            boolean urgent = results.getInt(urgentIndex) == 1;
            todoList.add(new TodoItem(id, text, urgent));
        }

        results.close();
        adapter.notifyDataSetChanged();
    }

    // Prints debug information about the cursor to Logcat
    private void printCursor(Cursor c) {
        Log.d(TAG, "Database version: " + db.getVersion());
        Log.d(TAG, "Number of columns: " + c.getColumnCount());

        StringBuilder names = new StringBuilder();
        for (String name : c.getColumnNames()) {
            names.append(name).append(" ");
        }
        Log.d(TAG, "Column names: " + names.toString().trim());
        Log.d(TAG, "Number of results: " + c.getCount());

        c.moveToPosition(-1);
        while (c.moveToNext()) {
            StringBuilder row = new StringBuilder("Row " + c.getPosition() + ": ");
            for (int i = 0; i < c.getColumnCount(); i++) {
                row.append(c.getColumnName(i)).append("=")
                        .append(c.getString(i)).append("  ");
            }
            Log.d(TAG, row.toString().trim());
        }
        c.moveToPosition(-1);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }
}