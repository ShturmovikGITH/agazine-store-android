package com.example.magazine2;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class LiftManagementActivity extends AppCompatActivity implements LiftAdminAdapter.OnLiftActionListener {

    private RecyclerView rvLifts;
    private LiftAdminAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<Lift> liftList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lift_management);

        dbHelper = new DatabaseHelper(this);
        liftList = new ArrayList<>();

        rvLifts = findViewById(R.id.rvLifts);
        rvLifts.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnAddLift).setOnClickListener(v -> showLiftDialog(null));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        loadLifts();
    }

    private void loadLifts() {
        liftList.clear();
        Cursor cursor = dbHelper.getAllLiftsAdmin();
        if (cursor.moveToFirst()) {
            do {
                liftList.add(new Lift(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getDouble(2),
                        cursor.getString(3)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();

        if (adapter == null) {
            adapter = new LiftAdminAdapter(this, liftList, this);
            rvLifts.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onEdit(Lift lift) {
        showLiftDialog(lift);
    }

    @Override
    public void onDelete(Lift lift) {
        if (!dbHelper.canDeleteLift(lift.getId())) {
            new AlertDialog.Builder(this)
                    .setTitle("Нельзя удалить")
                    .setMessage("Этот подъемник используется в заказах и не может быть удалён.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Удаление подъемника")
                .setMessage("Удалить \"" + lift.getName() + "\"?")
                .setPositiveButton("Удалить", (d, w) -> {
                    dbHelper.deleteLift(lift.getId());
                    loadLifts();
                    Toast.makeText(this, "Подъемник удалён", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showLiftDialog(Lift lift) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_lift, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etLiftName);
        EditText etCapacity = dialogView.findViewById(R.id.etLiftCapacity);
        EditText etDescription = dialogView.findViewById(R.id.etLiftDescription);
        CheckBox cbActive = dialogView.findViewById(R.id.cbLiftActive);

        if (lift != null) {
            etName.setText(lift.getName());
            etCapacity.setText(String.valueOf(lift.getCapacity()));
            etDescription.setText(lift.getDescription());
            cbActive.setChecked(true);
        }

        builder.setTitle(lift == null ? "Добавить подъемник" : "Редактировать подъемник")
                .setPositiveButton("Сохранить", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    String capStr = etCapacity.getText().toString().trim();
                    String desc = etDescription.getText().toString().trim();

                    if (name.isEmpty() || capStr.isEmpty()) {
                        Toast.makeText(this, "Заполните название и грузоподъемность", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double capacity;
                    try {
                        capacity = Double.parseDouble(capStr);
                        if (capacity <= 0) throw new NumberFormatException();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Некорректная грузоподъемность", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int excludeId = lift != null ? lift.getId() : 0;
                    if (!dbHelper.isLiftNameUnique(name, excludeId)) {
                        Toast.makeText(this, "Подъемник с таким именем уже существует", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (lift == null) {
                        long res = dbHelper.addLift(name, capacity, desc);
                        if (res != -1) Toast.makeText(this, "Добавлен", Toast.LENGTH_SHORT).show();
                    } else {
                        int res = dbHelper.updateLift(lift.getId(), name, capacity, desc, cbActive.isChecked());
                        if (res > 0) Toast.makeText(this, "Обновлено", Toast.LENGTH_SHORT).show();
                    }
                    loadLifts();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadLifts();
    }

}