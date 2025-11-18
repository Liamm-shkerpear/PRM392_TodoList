package com.example.listtodo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Build;

import androidx.annotation.RequiresApi;

import java.util.ArrayList;

public class Database extends SQLiteOpenHelper {

    public Database(Context context) {
        super(context, "Database", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {}

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}

    private void createDayTable(String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        // Đổi kiểu dữ liệu cột Priority thành INTEGER
        String createTable = "CREATE TABLE IF NOT EXISTS `" + date + "` ( `ID` INTEGER PRIMARY KEY AUTOINCREMENT," +
                " `Task` TEXT, `Description` TEXT, `Priority` INTEGER, `DueDate` TEXT, `Status` TEXT);";
        db.execSQL(createTable);
        // Không đóng db ở đây vì các phương thức khác sẽ dùng nó ngay sau đó
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void insertTask(String date, Task task) {
        createDayTable(date);
        SQLiteDatabase db = this.getWritableDatabase();

        // Sử dụng ContentValues để chèn dữ liệu một cách an toàn
        ContentValues values = new ContentValues();
        values.put("Task", task.getTitle());
        values.put("Description", task.getDescription());
        // Chuyển đổi boolean thành INTEGER (1 cho true, 0 cho false)
        values.put("Priority", task.isPriority() ? 1 : 0);
        values.put("DueDate", task.getDueDateToString());
        values.put("Status", task.getStatus());

        // Phương thức insert sẽ tự động tạo câu lệnh SQL
        db.insert("`" + date + "`", null, values);
        db.close(); // Giải phóng tài nguyên
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public ArrayList<Task> getTasks(String date) {
        createDayTable(date);
        SQLiteDatabase db = this.getReadableDatabase();
        ArrayList<Task> tasks = new ArrayList<>();
        String select = "SELECT * FROM `" + date + "`;";
        Cursor cursor = db.rawQuery(select, null);
        if (cursor.moveToFirst()) {
            do {
                Task t = new Task();
                t.setId(cursor.getInt(0));
                t.setTitle(cursor.getString(1));
                t.setDescription(cursor.getString(2));
                // Đọc giá trị từ cột Priority (kiểu INTEGER) và chuyển đổi lại thành boolean
                t.setPriority(cursor.getInt(3) == 1);
                t.setDueDate(cursor.getString(4));
                t.setStatus(cursor.getString(5));
                tasks.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close(); // Giải phóng tài nguyên
        return tasks;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public Task readTask(String date, int ID) {
        createDayTable(date);
        SQLiteDatabase db = this.getReadableDatabase();
        String select = "SELECT * FROM `" + date + "` WHERE ID = " + ID + ";";
        Cursor cursor = db.rawQuery(select, null);
        Task t = new Task();
        if (cursor.moveToFirst()) {
            t.setId(cursor.getInt(0));
            t.setTitle(cursor.getString(1));
            t.setDescription(cursor.getString(2));
            t.setPriority(cursor.getInt(3) == 1); // Đọc INTEGER và chuyển thành boolean
            t.setDueDate(cursor.getString(4));
            t.setStatus(cursor.getString(5));
        }
        cursor.close();
        db.close(); // Giải phóng tài nguyên
        return t;
    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    public void updateTask(String date, Task t) {
        createDayTable(date);
        SQLiteDatabase db = this.getWritableDatabase();

        // Sử dụng ContentValues cho việc cập nhật
        ContentValues values = new ContentValues();
        values.put("Task", t.getTitle());
        values.put("Description", t.getDescription());
        values.put("Priority", t.isPriority() ? 1 : 0);
        values.put("DueDate", t.getDueDateToString());
        values.put("Status", t.getStatus());

        // Cập nhật dòng có ID tương ứng
        db.update("`" + date + "`", values, "ID = ?", new String[]{String.valueOf(t.getId())});
        db.close(); // Giải phóng tài nguyên
    }

    public void deleteTask(String date, int ID) {
        createDayTable(date);
        SQLiteDatabase db = this.getWritableDatabase();
        // Phương thức delete an toàn hơn
        db.delete("`" + date + "`", "ID = ?", new String[]{String.valueOf(ID)});
        db.close(); // Giải phóng tài nguyên
    }
}

