package com.example.magazine2;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class UserManagementActivity extends AppCompatActivity implements UserUpdater.OnUserActionListener {

    private RecyclerView rvUsers;
    private UserUpdater adapter;
    private DatabaseHelper dbHelper;
    private List<User> userList;
    private Button btnAddUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

        dbHelper = new DatabaseHelper(this);
        userList = new ArrayList<>();

        rvUsers = findViewById(R.id.rvUsers);
        btnAddUser = findViewById(R.id.btnAddUser);

        rvUsers.setLayoutManager(new LinearLayoutManager(this));

        loadUsers();

        btnAddUser.setOnClickListener(v -> showUserDialog(null, true));

        findViewById(R.id.btnLifts).setOnClickListener(v -> {
            Intent intent = new Intent(UserManagementActivity.this, LiftManagementActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            Intent intent = new Intent(UserManagementActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadUsers() {
        userList.clear();

        Cursor staffCursor = dbHelper.getAllUsers();
        if (staffCursor.moveToFirst()) {
            do {
                int id = staffCursor.getInt(staffCursor.getColumnIndexOrThrow("id"));
                String name = staffCursor.getString(staffCursor.getColumnIndexOrThrow("full_name"));
                String login = staffCursor.getString(staffCursor.getColumnIndexOrThrow("login"));
                String phone = staffCursor.getString(staffCursor.getColumnIndexOrThrow("phone"));
                String password = staffCursor.getString(staffCursor.getColumnIndexOrThrow("password"));
                String role = staffCursor.getString(staffCursor.getColumnIndexOrThrow("role_name"));

                userList.add(new User(id, name, login, phone, password, role));
            } while (staffCursor.moveToNext());
        }
        staffCursor.close();

        Cursor clientCursor = dbHelper.getAllClients();
        if (clientCursor.moveToFirst()) {
            do {
                int id = clientCursor.getInt(clientCursor.getColumnIndexOrThrow("id"));
                String name = clientCursor.getString(clientCursor.getColumnIndexOrThrow("name"));
                String login = clientCursor.getString(clientCursor.getColumnIndexOrThrow("login"));
                String phone = clientCursor.getString(clientCursor.getColumnIndexOrThrow("phone"));
                String password = clientCursor.getString(clientCursor.getColumnIndexOrThrow("password"));

                userList.add(new User(id, name, login, phone, password, false));
            } while (clientCursor.moveToNext());
        }
        clientCursor.close();

        if (adapter == null) {
            adapter = new UserUpdater(this, userList, this);
            rvUsers.setAdapter(adapter);
        } else {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onEdit(User user) {
        showUserDialog(user, user.isStaff());
    }

    @Override
    public void onDelete(User user) {
        if (!user.isStaff()) {

            new AlertDialog.Builder(this)
                    .setTitle("Удаление клиента")
                    .setMessage("Вы уверены, что хотите удалить клиента \"" + user.getName() + "\"?")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        dbHelper.deleteClient(user.getId());
                        loadUsers();
                        Toast.makeText(this, "Клиент удален", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        } else {

            if (!dbHelper.canDeleteUser(user.getId())) {
                new AlertDialog.Builder(this)
                        .setTitle("Ошибка")
                        .setMessage("Нельзя удалить единственного администратора в системе!")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }

            new AlertDialog.Builder(this)
                    .setTitle("Удаление сотрудника")
                    .setMessage("Вы уверены, что хотите удалить сотрудника \"" + user.getName() + "\"?")
                    .setPositiveButton("Удалить", (dialog, which) -> {
                        dbHelper.deleteUser(user.getId());
                        loadUsers();
                        Toast.makeText(this, "Сотрудник удален", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Отмена", null)
                    .show();
        }
    }

    private void showUserDialog(User user, boolean isStaff) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_user, null);
        builder.setView(dialogView);

        EditText etName = dialogView.findViewById(R.id.etUserName);
        EditText etLogin = dialogView.findViewById(R.id.etUserLogin);
        EditText etPhone = dialogView.findViewById(R.id.etUserPhone);
        EditText etPassword = dialogView.findViewById(R.id.etUserPassword);
        Spinner spinnerRole = dialogView.findViewById(R.id.spinnerRole);
        CheckBox cbIsLegalEntity = dialogView.findViewById(R.id.cbIsLegalEntity);

        Cursor rolesCursor = dbHelper.getAllRoles();
        List<String> rolesList = new ArrayList<>();
        if (rolesCursor.moveToFirst()) {
            do {
                rolesList.add(rolesCursor.getString(rolesCursor.getColumnIndexOrThrow("name")));
            } while (rolesCursor.moveToNext());
        }
        rolesCursor.close();

        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, rolesList);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        if (user != null) {
            etName.setText(user.getName());
            etLogin.setText(user.getLogin());
            etPhone.setText(user.getPhone());
            etPassword.setText(user.getPassword());

            if (user.isStaff()) {
                int rolePosition = rolesList.indexOf(user.getRole());
                if (rolePosition >= 0) {
                    spinnerRole.setSelection(rolePosition);
                }
                spinnerRole.setEnabled(true);
                cbIsLegalEntity.setVisibility(View.GONE);
            } else {
                spinnerRole.setEnabled(false);
                spinnerRole.setSelection(rolesList.indexOf("Клиент") >= 0 ? rolesList.indexOf("Клиент") : 0);
                cbIsLegalEntity.setVisibility(View.VISIBLE);
            }
        } else {
            cbIsLegalEntity.setVisibility(View.GONE);
        }

        String title = user == null ? (isStaff ? "Добавить сотрудника" : "Добавить клиента") :
                (user.isStaff() ? "Редактировать сотрудника" : "Редактировать клиента");

        builder.setTitle(title)
                .setPositiveButton("Сохранить", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String login = etLogin.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String password = etPassword.getText().toString().trim();

                    if (name.isEmpty() || login.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                        Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int excludeId = user != null ? user.getId() : -1;
                    if (!dbHelper.isLoginUnique(login, excludeId)) {
                        Toast.makeText(this, "Логин уже занят", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!dbHelper.isPhoneUnique(phone, excludeId)) {
                        Toast.makeText(this, "Телефон уже занят", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (user == null || user.isStaff()) {
                        String role = spinnerRole.getSelectedItem().toString();

                        if (user == null) {
                            long result = dbHelper.addUser(name, login, phone, password, role);
                            if (result != -1) {
                                Toast.makeText(this, "Сотрудник добавлен", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            int result = dbHelper.updateUser(user.getId(), name, login, phone, password, role);
                            if (result > 0) {
                                Toast.makeText(this, "Данные обновлены", Toast.LENGTH_SHORT).show();
                            }
                        }
                    } else {
                        boolean isLegalEntity = cbIsLegalEntity.isChecked();
                        String email = "";
                        String address = "";

                        if (user == null) {
                            Toast.makeText(this, "Добавление клиентов через интерфейс не реализовано", Toast.LENGTH_SHORT).show();
                        } else {
                            int result = dbHelper.updateClient(user.getId(), name, login, phone, password, email, address, isLegalEntity);
                            if (result > 0) {
                                Toast.makeText(this, "Данные клиента обновлены", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    loadUsers();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUsers();
    }

}