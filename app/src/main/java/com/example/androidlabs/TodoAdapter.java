package com.example.androidlabs;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import java.util.List;

public class TodoAdapter extends BaseAdapter {

    private final Context context;
    private final List<TodoItem> todoList;

    public TodoAdapter(Context context, List<TodoItem> todoList) {
        this.context = context;
        this.todoList = todoList;
    }

    @Override
    public int getCount() {
        return todoList.size();
    }

    @Override
    public Object getItem(int position) {
        return todoList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View view = convertView;

        if (view == null) {
            view = LayoutInflater.from(context)
                    .inflate(R.layout.todo_item, parent, false);
        }

        TextView todoTextView = (TextView) view;
        TodoItem item = todoList.get(position);

        todoTextView.setText(item.getText());

        if (item.isUrgent()) {
            todoTextView.setBackgroundColor(Color.RED);
            todoTextView.setTextColor(Color.WHITE);
        } else {
            todoTextView.setBackgroundColor(Color.WHITE);
            todoTextView.setTextColor(Color.BLACK);
        }

        return view;
    }
}
