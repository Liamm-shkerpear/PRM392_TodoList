package com.example.listtodo;

import android.annotation.SuppressLint;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences; // THÊM IMPORT
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button; // THÊM IMPORT
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // --- CÁC BIẾN CŨ CỦA BẠN ---
    private TextView date;
    private ListView task_list;
    private Switch done_tasks;
    private LocalDate liveDate;
    private DateTimeFormatter shortDate;
    private DateTimeFormatter longDate;
    private Database database;
    private boolean oldTasksGenerated = false;

    // --- THÊM CÁC BIẾN MỚI CHO VIỆC LOGIN ---
    private SharedPreferences sharedPreferences;
    private TextView tvWelcome;
    private Button btnLogout;


    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // LUÔN KHỞI TẠO SharedPreferences TRƯỚC TIÊN
        sharedPreferences = getSharedPreferences("MyLogin", MODE_PRIVATE);

        // KIỂM TRA TRẠNG THÁI ĐĂNG NHẬP
        // Lấy cờ từ Intent để biết có phải vừa đăng nhập không
        boolean isNewLogin = getIntent().getBooleanExtra("LOGIN_SUCCESS", false);

        // Nếu KHÔNG phải vừa đăng nhập VÀ cũng KHÔNG có thông tin "Remember Me"
        if (!isNewLogin && !isLoggedIn()) {
            navigateToLogin(); // Chuyển về trang Login
            return;            // Và dừng thực thi onCreate tại đây
        }

        // --- BƯỚC 2: NẾU ĐÃ LOGIN, TIẾP TỤC HIỂN THỊ GIAO DIỆN TODO LIST ---
        setContentView(R.layout.activity_main);

        // --- ÁNH XẠ CÁC VIEW CỦA TODO LIST (CŨ) ---
        date = findViewById(R.id.date);
        task_list = findViewById(R.id.tasks_list);
        done_tasks = findViewById(R.id.done_tasks);
        LinearLayout add = findViewById(R.id.add);

        // --- ÁNH XẠ CÁC VIEW MỚI ---
        tvWelcome = findViewById(R.id.tvWelcome);
        btnLogout = findViewById(R.id.btnLogout);

        // --- LOGIC CŨ CỦA BẠN ---
        shortDate = DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.UK);
        longDate = DateTimeFormatter.ofPattern("E dd, LLL, yyyy", Locale.UK);
        liveDate = LocalDate.now();
        database = new Database(this);

        // --- BƯỚC 3: HIỂN THỊ LỜI CHÀO VÀ XỬ LÝ LOGOUT ---
        String username = sharedPreferences.getString("USERNAME", "User");
        tvWelcome.setText("Welcome, " + username + "!");

        btnLogout.setOnClickListener(v -> handleLogout());


        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (datePicker, year, month, day) -> {
            liveDate = LocalDate.of(year, month + 1, day);
            oldTasksGenerated = false;
            refreshList();
        }, liveDate.getYear(), liveDate.getMonthValue() - 1, liveDate.getDayOfMonth());

        date.setOnClickListener(v -> datePickerDialog.show());

        add.setOnClickListener(v -> {
            Intent editorIntent = new Intent(MainActivity.this, TaskEditor.class);
            editorIntent.putExtra("Date", shortDate.format(liveDate));
            startActivity(editorIntent);
        });

        done_tasks.setOnCheckedChangeListener((compoundButton, Checked) -> refreshList());

        refreshList();
    }

    // --- CÁC HÀM MỚI ĐỂ XỬ LÝ LOGIN ---
    private boolean isLoggedIn() {
        return sharedPreferences.getBoolean("IS_LOGGED_IN", false);
    }

    private void handleLogout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        navigateToLogin();
    }

    private void navigateToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish(); // Đóng MainActivity
    }

    // --- CÁC HÀM CŨ CỦA BẠN VẪN GIỮ NGUYÊN ---
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onResume() {
        super.onResume();

        Intent intent = getIntent();
        boolean isNewLogin = intent.getBooleanExtra("LOGIN_SUCCESS", false);
        // Chỉ refresh list nếu người dùng đã đăng nhập (tránh lỗi khi đang chuyển hướng)
        if (isNewLogin || isLoggedIn()) {
            refreshList();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void refreshList() {
        date.setText(liveDate.format(longDate));
        ArrayList<Task> tasks = database.getTasks(shortDate.format(liveDate));
        if (tasks.size() == 0 && !oldTasksGenerated) generateDayTask();
        if (!done_tasks.isChecked()) {
            ArrayList<Task> tempList = new ArrayList<>();
            for (Task t : tasks) {
                if (!t.getStatus().equals("Done")) tempList.add(t);
            }
            task_list.setAdapter(new ListAdapter(tempList));
        } else {
            task_list.setAdapter(new ListAdapter(tasks));
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    private void generateDayTask() {
        oldTasksGenerated = true;
        ArrayList<Task> prevDayTask = database.getTasks(shortDate.format(liveDate.minusDays(1)));
        ArrayList<Task> tasks = new ArrayList<>();
        for (Task t : prevDayTask) {
            if (!t.getStatus().equals("Done")) {
                if (t.getDueDate().isBefore(liveDate)) t.setStatus("Delayed");
                database.insertTask(shortDate.format(liveDate), t);
                tasks.add(t);
            }
        }
        if (!done_tasks.isChecked()) {
            ArrayList<Task> tempList = new ArrayList<>();
            for (Task t : tasks) {
                if (!t.getStatus().equals("Done")) tempList.add(t);
            }
            task_list.setAdapter(new ListAdapter(tempList));
        } else {
            task_list.setAdapter(new ListAdapter(tasks));
        }
    }

    public class ListAdapter extends BaseAdapter {
        // ... Nội dung lớp ListAdapter của bạn giữ nguyên ...
        private final ArrayList<Task> tasks;

        public ListAdapter(ArrayList<Task> tasks) {
            this.tasks = tasks;
        }

        @Override
        public int getCount() {
            return tasks.size();
        }

        @Override
        public Task getItem(int i) {
            return tasks.get(i);
        }

        @Override
        public long getItemId(int i) {
            return i;
        }

        @RequiresApi(api = Build.VERSION_CODES.O)
        @Override
        public View getView(int i, View view, ViewGroup viewGroup) {
            @SuppressLint("InflateParams")
            View v = getLayoutInflater().inflate(R.layout.task_listitem, null);

            LinearLayout parent_layout = v.findViewById(R.id.parent_layout);
            ImageView circle = v.findViewById(R.id.circle);
            TextView task_title = v.findViewById(R.id.task_title);
            TextView task_description = v.findViewById(R.id.task_description);
            TextView status = v.findViewById(R.id.status);
            TextView date = v.findViewById(R.id.date);

            Task task = tasks.get(i);

            if(task.getStatus()!=null && !task.getStatus().equals("") && !task.getStatus().equals("null")) {
                switch (task.getStatus()) {
                    case "Active":
                        circle.setImageResource(R.drawable.green_circle);
                        status.setBackgroundResource(R.drawable.green_box);
                        status.setText("Active");
                        status.setTextColor(getResources().getColor(R.color.green_dark));
                        break;

                    case "Done":
                        circle.setImageResource(R.drawable.blue_circle);
                        status.setBackgroundResource(R.drawable.blue_box);
                        status.setText("Done");
                        status.setTextColor(getResources().getColor(R.color.blue_dark));
                        break;

                    case "Delayed":
                        circle.setImageResource(R.drawable.red_circle);
                        status.setBackgroundResource(R.drawable.red_box);
                        status.setText("Delayed");
                        status.setTextColor(getResources().getColor(R.color.red_dark));
                        break;
                }
            } else {
                status.setVisibility(View.GONE);

            }

            task_title.setText(task.getTitle());
            // LỖI LOGIC NHỎ: Đoạn này sẽ làm description không bao giờ hiện. Sửa lại.
            if (task.getDescription() != null && !task.getDescription().isEmpty()) {
                task_description.setVisibility(View.VISIBLE); // Sửa thành VISIBLE
                task_description.setText(task.getDescription());
            } else {
                task_description.setVisibility(View.GONE);
            }

            if (task.isPriority()) parent_layout.setBackgroundResource(R.drawable.priority_box);

            date.setText(task.getDueDateToString());

            v.setOnLongClickListener(v1 -> {
                Intent intent = new Intent(MainActivity.this, TaskEditor.class);
                intent.putExtra("ID", task.getId());
                intent.putExtra("Date", shortDate.format(liveDate));
                startActivity(intent);
                return true;
            });

            return v;
        }
    }
}
