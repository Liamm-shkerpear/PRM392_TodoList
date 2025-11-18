package com.example.listtodo;

import android.os.Build;
import androidx.annotation.RequiresApi;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@RequiresApi(api = Build.VERSION_CODES.O)
public class Task {
    private int id;
    private String title;
    private String description;
    private boolean priority;
    private LocalDate dueDate;
    private String status;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("E dd, LLL, yyyy", Locale.UK);



    public Task() {}


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public boolean isPriority() { return priority; }
    public void setPriority(boolean priority) { this.priority = priority; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDueDateToString() {
        return (dueDate == null) ? "" : dateFormatter.format(dueDate);
    }

    public void setDueDate(String dueDate) {
        this.dueDate = LocalDate.parse(dueDate, dateFormatter);
    }
}
