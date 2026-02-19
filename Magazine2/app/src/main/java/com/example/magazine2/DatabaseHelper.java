package com.example.magazine2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MagazineStore.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_LIFTS = "Lifts";
    public static final String TABLE_STATUSES = "OrderStatuses";
    public static final String TABLE_ROLES = "Roles";
    public static final String TABLE_USERS = "Users";
    public static final String TABLE_CLIENTS = "Clients";
    public static final String TABLE_ORDERS = "Orders";
    public static final String TABLE_ORDER_ITEMS = "OrderItems";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_ROLES + " (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE " + TABLE_STATUSES + " (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE " + TABLE_LIFTS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, description TEXT, capacity REAL NOT NULL, is_active INTEGER NOT NULL DEFAULT 1)");

        db.execSQL("CREATE TABLE " + TABLE_USERS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, login TEXT NOT NULL UNIQUE, full_name TEXT NOT NULL, role_id INTEGER NOT NULL, phone TEXT NOT NULL UNIQUE, password TEXT NOT NULL, FOREIGN KEY(role_id) REFERENCES " + TABLE_ROLES + "(id))");

        db.execSQL("CREATE TABLE " + TABLE_CLIENTS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, phone TEXT NOT NULL UNIQUE, email TEXT, is_legal_entity INTEGER NOT NULL DEFAULT 0, address TEXT, login TEXT UNIQUE, password TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_ORDERS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, client_id INTEGER NOT NULL, create_date TEXT NOT NULL DEFAULT (datetime('now','localtime')), status_id INTEGER NOT NULL, user_id INTEGER, notes TEXT, created_by_client INTEGER NOT NULL DEFAULT 0, FOREIGN KEY(client_id) REFERENCES " + TABLE_CLIENTS + "(id), FOREIGN KEY(status_id) REFERENCES " + TABLE_STATUSES + "(id), FOREIGN KEY(user_id) REFERENCES " + TABLE_USERS + "(id))");

        db.execSQL("CREATE TABLE " + TABLE_ORDER_ITEMS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, order_id INTEGER NOT NULL, lift_id INTEGER NOT NULL, quantity INTEGER NOT NULL CHECK (quantity > 0), FOREIGN KEY(order_id) REFERENCES " + TABLE_ORDERS + "(id) ON DELETE CASCADE, FOREIGN KEY(lift_id) REFERENCES " + TABLE_LIFTS + "(id), UNIQUE(order_id, lift_id))");

        seedData(db);
    }

    private void seedData(SQLiteDatabase db) {
        db.execSQL("INSERT INTO " + TABLE_ROLES + " (name) VALUES ('Администратор'), ('Менеджер'), ('Оператор')");

        db.execSQL("INSERT INTO " + TABLE_STATUSES + " (name) VALUES ('Новый'), ('В производстве'), ('Готов'), ('Отгружен')");

        db.execSQL("INSERT INTO " + TABLE_LIFTS + " (name, capacity, description) VALUES " +
                "('Двухстоечный подъемник', 5.0, 'Мощный гидравлический'), " +
                "('Средний подъемник', 1.0, 'Складской ПГ-1000'), " +
                "('Малый подъемник', 0.3, 'ПГ-300 для грузов')");

        db.execSQL("INSERT INTO " + TABLE_USERS + " (login, full_name, role_id, phone, password) VALUES ('admin', 'Иванов И.И.', 1, '111', 'admin')");

        db.execSQL("INSERT INTO " + TABLE_CLIENTS + " (name, phone, login, password, address) VALUES ('ООО ТестБуд', '888', 'user', 'user', 'г. Москва, ул. Строителей, 10')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLIENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LIFTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STATUSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ROLES);
        onCreate(db);
    }

    //АУТЕНТИФИКАЦИЯ
    public Cursor checkStaff(String login, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT u.id, u.full_name, r.name as role_name " +
                "FROM " + TABLE_USERS + " u " +
                "JOIN " + TABLE_ROLES + " r ON u.role_id = r.id " +
                "WHERE u.login=? AND u.password=?";
        return db.rawQuery(query, new String[]{login, password});
    }

    public Cursor checkClient(String login, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id, name FROM " + TABLE_CLIENTS + " WHERE login=? AND password=?",
                new String[]{login, password});
    }

    //УПРАВЛЕНИЕ ПОЛЬЗОВАТЕЛЯМИ (СОТРУДНИКАМИ)
    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT u.id, u.full_name, u.phone, u.password, u.login, r.name as role_name " +
                "FROM " + TABLE_USERS + " u " +
                "JOIN " + TABLE_ROLES + " r ON u.role_id = r.id " +
                "ORDER BY u.full_name ASC";
        return db.rawQuery(query, null);
    }

    public long addUser(String name, String login, String phone, String password, String roleName) {
        SQLiteDatabase db = this.getWritableDatabase();
        int roleId = getRoleIdByName(roleName);

        ContentValues cv = new ContentValues();
        cv.put("full_name", name);
        cv.put("login", login);
        cv.put("phone", phone);
        cv.put("password", password);
        cv.put("role_id", roleId);

        return db.insert(TABLE_USERS, null, cv);
    }

    public int updateUser(int id, String name, String login, String phone, String password, String roleName) {
        SQLiteDatabase db = this.getWritableDatabase();
        int roleId = getRoleIdByName(roleName);

        ContentValues cv = new ContentValues();
        cv.put("full_name", name);
        cv.put("login", login);
        cv.put("phone", phone);
        cv.put("password", password);
        cv.put("role_id", roleId);

        return db.update(TABLE_USERS, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void deleteUser(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USERS, "id = ?", new String[]{String.valueOf(id)});
    }

    public Cursor getAllRoles() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT name FROM " + TABLE_ROLES + " ORDER BY name", null);
    }

    private int getRoleIdByName(String roleName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id FROM " + TABLE_ROLES + " WHERE name = ?", new String[]{roleName});
        int roleId = 1;
        if (cursor.moveToFirst()) {
            roleId = cursor.getInt(0);
        }
        cursor.close();
        return roleId;
    }

    public boolean canDeleteUser(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor userCursor = db.rawQuery("SELECT u.role_id FROM " + TABLE_USERS + " u WHERE u.id = ?",
                new String[]{String.valueOf(userId)});

        if (!userCursor.moveToFirst()) {
            userCursor.close();
            return false;
        }

        int roleId = userCursor.getInt(0);
        userCursor.close();

        if (roleId != 1) {
            return true;
        }

        Cursor adminCursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE role_id = 1", null);
        int adminCount = 0;
        if (adminCursor.moveToFirst()) {
            adminCount = adminCursor.getInt(0);
        }
        adminCursor.close();

        return adminCount > 1;
    }

    public int getAdminCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS + " WHERE role_id = 1", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    //УПРАВЛЕНИЕ КЛИЕНТАМИ
    public Cursor getAllClients() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT id, name, phone, email, address, login, password, is_legal_entity " +
                "FROM " + TABLE_CLIENTS + " ORDER BY name ASC";
        return db.rawQuery(query, null);
    }

    public int updateClient(int id, String name, String phone, String email, String address,
                            String login, String password, boolean isLegalEntity) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("phone", phone);
        cv.put("email", email);
        cv.put("address", address);
        cv.put("login", login);
        cv.put("password", password);
        cv.put("is_legal_entity", isLegalEntity ? 1 : 0);

        return db.update(TABLE_CLIENTS, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void deleteClient(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_CLIENTS, "id = ?", new String[]{String.valueOf(id)});
    }

    public Cursor getClientData(int clientId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_CLIENTS + " WHERE id=?", new String[]{String.valueOf(clientId)});
    }


    public boolean isLoginUnique(String login, int excludeUserId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS +
                        " WHERE login = ? AND id != ?",
                new String[]{login, String.valueOf(excludeUserId)});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();

        if (count > 0) return false;

        Cursor clientCursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CLIENTS +
                " WHERE login = ?", new String[]{login});
        int clientCount = 0;
        if (clientCursor.moveToFirst()) {
            clientCount = clientCursor.getInt(0);
        }
        clientCursor.close();

        return clientCount == 0;
    }

    public boolean isPhoneUnique(String phone, int excludeUserId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_USERS +
                        " WHERE phone = ? AND id != ?",
                new String[]{phone, String.valueOf(excludeUserId)});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();

        if (count > 0) return false;

        Cursor clientCursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CLIENTS +
                " WHERE phone = ?", new String[]{phone});
        int clientCount = 0;
        if (clientCursor.moveToFirst()) {
            clientCount = clientCursor.getInt(0);
        }
        clientCursor.close();

        return clientCount == 0;
    }

    //РАБОТА С ЗАКАЗАМИ

    public Cursor getClientOrders(int clientId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT o.id, o.create_date, s.name as status_name " +
                "FROM " + TABLE_ORDERS + " o " +
                "JOIN " + TABLE_STATUSES + " s ON o.status_id = s.id " +
                "WHERE o.client_id = ? " +
                "ORDER BY o.id DESC";
        return db.rawQuery(query, new String[]{String.valueOf(clientId)});
    }

    public long createOrder(int clientId, int liftId, int quantity, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues orderValues = new ContentValues();
        orderValues.put("client_id", clientId);
        orderValues.put("status_id", 1);
        orderValues.put("notes", notes);
        orderValues.put("created_by_client", 1);

        long orderId = db.insert(TABLE_ORDERS, null, orderValues);

        if (orderId != -1) {
            ContentValues itemValues = new ContentValues();
            itemValues.put("order_id", orderId);
            itemValues.put("lift_id", liftId);
            itemValues.put("quantity", quantity);
            db.insert(TABLE_ORDER_ITEMS, null, itemValues);
        }
        return orderId;
    }

    public void updateItemQuantity(int orderId, int liftId, int delta) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT quantity FROM " + TABLE_ORDER_ITEMS +
                " WHERE order_id=? AND lift_id=?", new String[]{String.valueOf(orderId), String.valueOf(liftId)});

        if (cursor.moveToFirst()) {
            int currentQty = cursor.getInt(0);
            int newQty = currentQty + delta;

            if (newQty <= 0) {
                deleteOrderItem(orderId, liftId);
            } else {
                ContentValues cv = new ContentValues();
                cv.put("quantity", newQty);
                db.update(TABLE_ORDER_ITEMS, cv, "order_id=? AND lift_id=?",
                        new String[]{String.valueOf(orderId), String.valueOf(liftId)});
            }
        }
        cursor.close();
    }

    public void deleteOrderItem(int orderId, int liftId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_ORDER_ITEMS, "order_id=? AND lift_id=?",
                new String[]{String.valueOf(orderId), String.valueOf(liftId)});
    }

    public void finalizeOrder(int orderId, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("notes", notes);
        cv.put("status_id", 1);
        db.update(TABLE_ORDERS, cv, "id=?", new String[]{String.valueOf(orderId)});
    }

    //ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ

    public Cursor getAllLifts() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id, name, capacity, description FROM " + TABLE_LIFTS +
                " WHERE is_active = 1 ORDER BY name", null);
    }

    public Cursor getActiveOrders() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT o.id, c.name, o.create_date, s.name " +
                "FROM " + TABLE_ORDERS + " o " +
                "JOIN " + TABLE_CLIENTS + " c ON o.client_id = c.id " +
                "JOIN " + TABLE_STATUSES + " s ON o.status_id = s.id " +
                "WHERE o.status_id = 1 " +
                "ORDER BY o.create_date DESC";
        return db.rawQuery(query, null);
    }

    public Cursor getAllLiftsAdmin() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id, name, capacity, description, is_active FROM " +
                TABLE_LIFTS + " ORDER BY name", null);
    }

    public boolean canDeleteLift(int liftId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_ORDER_ITEMS + " WHERE lift_id = ?",
                new String[]{String.valueOf(liftId)});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count == 0;
    }

    public long addLift(String name, double capacity, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("capacity", capacity);
        cv.put("description", description);
        cv.put("is_active", 1);
        return db.insert(TABLE_LIFTS, null, cv);
    }

    public int updateLift(int id, String name, double capacity, String description, boolean isActive) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("capacity", capacity);
        cv.put("description", description);
        cv.put("is_active", isActive ? 1 : 0);
        return db.update(TABLE_LIFTS, cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void deleteLift(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_LIFTS, "id = ?", new String[]{String.valueOf(id)});
    }

    public boolean isLiftNameUnique(String name, int excludeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = excludeId > 0 ?
                "SELECT COUNT(*) FROM " + TABLE_LIFTS + " WHERE name = ? AND id != ?" :
                "SELECT COUNT(*) FROM " + TABLE_LIFTS + " WHERE name = ?";
        String[] args = excludeId > 0 ?
                new String[]{name, String.valueOf(excludeId)} :
                new String[]{name};
        Cursor cursor = db.rawQuery(query, args);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count == 0;
    }
}