package com.fone.fusionfit;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "fusionfit.db";
    private static final int DATABASE_VERSION = 6;

    // Table names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_ADMINS = "admins";
    private static final String TABLE_MODERATORS = "moderators";
    private static final String TABLE_EMPLOYEES = "employees";
    private static final String TABLE_PRODUCTS = "products";
    private static final String TABLE_CATEGORIES = "categories";
    private static final String TABLE_SUBCATEGORIES = "subcategories";
    private static final String TABLE_ORDERS = "orders";
    private static final String TABLE_ORDER_ITEMS = "order_items";
    private static final String TABLE_PAYMENTS = "payments";
    private static final String TABLE_PAYMENT_COMPANIES = "payment_companies";
    private static final String TABLE_COURIERS = "couriers";
    private static final String TABLE_ANNOUNCEMENTS = "announcements";
    private static final String TABLE_TRANSACTIONS = "transactions";
    private static final String TABLE_CART = "cart";

    // Common column names
    private static final String COL_ID = "id";
    private static final String COL_FIRST_NAME = "first_name";
    private static final String COL_LAST_NAME = "last_name";
    private static final String COL_EMAIL = "email";
    private static final String COL_PASSWORD = "password";
    private static final String COL_SALT = "salt";
    private static final String COL_GENDER = "gender";
    private static final String COL_ADDRESS = "address";
    private static final String COL_CONTACT_NO = "contact_no";
    private static final String COL_DATE_REGISTERED = "date_registered";
    private static final String COL_CREATED_AT = "created_at";
    private static final String COL_UPDATED_AT = "updated_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createTables(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop all tables and recreate
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ANNOUNCEMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COURIERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PAYMENT_COMPANIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PAYMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDER_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUBCATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CATEGORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EMPLOYEES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MODERATORS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADMINS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void createTables(SQLiteDatabase db) {
        // Users table
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FIRST_NAME + " TEXT NOT NULL, " +
                COL_LAST_NAME + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL, " +
                COL_SALT + " TEXT NOT NULL, " +
                COL_GENDER + " TEXT, " +
                COL_ADDRESS + " TEXT, " +
                COL_CONTACT_NO + " TEXT, " +
                "profile_photo_uri TEXT, " +
                COL_DATE_REGISTERED + " TEXT, " +
                COL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                COL_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createUsersTable);

        // Admins table
        String createAdminsTable = "CREATE TABLE " + TABLE_ADMINS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FIRST_NAME + " TEXT NOT NULL, " +
                COL_LAST_NAME + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL, " +
                COL_SALT + " TEXT NOT NULL, " +
                COL_GENDER + " TEXT, " +
                COL_ADDRESS + " TEXT, " +
                COL_CONTACT_NO + " TEXT, " +
                COL_DATE_REGISTERED + " TEXT, " +
                COL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                COL_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createAdminsTable);

        // Moderators table
        String createModeratorsTable = "CREATE TABLE " + TABLE_MODERATORS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FIRST_NAME + " TEXT NOT NULL, " +
                COL_LAST_NAME + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL, " +
                COL_SALT + " TEXT NOT NULL, " +
                COL_GENDER + " TEXT, " +
                "domain TEXT, " +
                COL_ADDRESS + " TEXT, " +
                COL_CONTACT_NO + " TEXT, " +
                "profile_photo_uri TEXT, " +
                COL_DATE_REGISTERED + " TEXT, " +
                COL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                COL_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createModeratorsTable);

        // Employees table
        String createEmployeesTable = "CREATE TABLE " + TABLE_EMPLOYEES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_FIRST_NAME + " TEXT NOT NULL, " +
                COL_LAST_NAME + " TEXT NOT NULL, " +
                COL_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL, " +
                COL_GENDER + " TEXT, " +
                COL_ADDRESS + " TEXT, " +
                COL_CONTACT_NO + " TEXT, " +
                "position TEXT, " +
                COL_DATE_REGISTERED + " TEXT, " +
                COL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                COL_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createEmployeesTable);

        // Categories table
        String createCategoriesTable = "CREATE TABLE " + TABLE_CATEGORIES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                COL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createCategoriesTable);

        // Subcategories table
        String createSubcategoriesTable = "CREATE TABLE " + TABLE_SUBCATEGORIES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "category_id INTEGER, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                COL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (category_id) REFERENCES " + TABLE_CATEGORIES + "(" + COL_ID + "))";
        db.execSQL(createSubcategoriesTable);

        // Products table
        String createProductsTable = "CREATE TABLE " + TABLE_PRODUCTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                "price REAL NOT NULL, " +
                "category_id INTEGER, " +
                "subcategory_id INTEGER, " +
                "moderator_id INTEGER, " +
                "stock_quantity INTEGER DEFAULT 0, " +
                "image_url TEXT, " +
                "is_approved INTEGER DEFAULT 0, " +
                "approved_by INTEGER, " +
                "approved_at DATETIME, " +
                COL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                COL_UPDATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (category_id) REFERENCES " + TABLE_CATEGORIES + "(" + COL_ID + "), " +
                "FOREIGN KEY (subcategory_id) REFERENCES " + TABLE_SUBCATEGORIES + "(" + COL_ID + "), " +
                "FOREIGN KEY (moderator_id) REFERENCES " + TABLE_MODERATORS + "(" + COL_ID + "), " +
                "FOREIGN KEY (approved_by) REFERENCES " + TABLE_MODERATORS + "(" + COL_ID + ")" +
                ")";
        db.execSQL(createProductsTable);

        // Orders table
        String createOrdersTable = "CREATE TABLE " + TABLE_ORDERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "order_number TEXT UNIQUE NOT NULL, " +
                "total_amount REAL NOT NULL, " +
                "status TEXT DEFAULT 'pending', " +
                "payment_method TEXT, " +
                "courier_id INTEGER, " +
                "delivery_address TEXT, " +
                "order_date DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "delivery_date DATETIME, " +
                "FOREIGN KEY (user_id) REFERENCES " + TABLE_USERS + "(" + COL_ID + "), " +
                "FOREIGN KEY (courier_id) REFERENCES " + TABLE_COURIERS + "(" + COL_ID + "))";
        db.execSQL(createOrdersTable);

        // Order Items table
        String createOrderItemsTable = "CREATE TABLE " + TABLE_ORDER_ITEMS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER NOT NULL, " +
                "product_id INTEGER NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "price REAL NOT NULL, " +
                "FOREIGN KEY (order_id) REFERENCES " + TABLE_ORDERS + "(" + COL_ID + "), " +
                "FOREIGN KEY (product_id) REFERENCES " + TABLE_PRODUCTS + "(" + COL_ID + "))";
        db.execSQL(createOrderItemsTable);

        // Payment Companies table
        String createPaymentCompaniesTable = "CREATE TABLE " + TABLE_PAYMENT_COMPANIES + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "description TEXT, " +
                "contact_info TEXT, " +
                "is_active INTEGER DEFAULT 1, " +
                COL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createPaymentCompaniesTable);

        // Couriers table
        String createCouriersTable = "CREATE TABLE " + TABLE_COURIERS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "contact_info TEXT, " +
                "delivery_areas TEXT, " +
                "is_active INTEGER DEFAULT 1, " +
                COL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createCouriersTable);

        // Payments table
        String createPaymentsTable = "CREATE TABLE " + TABLE_PAYMENTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "order_id INTEGER NOT NULL, " +
                "payment_company_id INTEGER, " +
                "amount REAL NOT NULL, " +
                "payment_method TEXT, " +
                "status TEXT DEFAULT 'pending', " +
                "transaction_id TEXT, " +
                "payment_date DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (order_id) REFERENCES " + TABLE_ORDERS + "(" + COL_ID + "), " +
                "FOREIGN KEY (payment_company_id) REFERENCES " + TABLE_PAYMENT_COMPANIES + "(" + COL_ID + "))";
        db.execSQL(createPaymentsTable);

        // Announcements table
        String createAnnouncementsTable = "CREATE TABLE " + TABLE_ANNOUNCEMENTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT NOT NULL, " +
                "content TEXT NOT NULL, " +
                "type TEXT, " +
                "announcement_date TEXT, " +
                "is_active INTEGER DEFAULT 1, " +
                COL_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createAnnouncementsTable);

        // Transactions table
        String createTransactionsTable = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER, " +
                "order_id INTEGER, " +
                "amount REAL NOT NULL, " +
                "transaction_type TEXT, " +
                "status TEXT, " +
                "transaction_date DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (user_id) REFERENCES " + TABLE_USERS + "(" + COL_ID + "), " +
                "FOREIGN KEY (order_id) REFERENCES " + TABLE_ORDERS + "(" + COL_ID + "))";
        db.execSQL(createTransactionsTable);

        // Cart table
        String createCartTable = "CREATE TABLE " + TABLE_CART + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_id INTEGER NOT NULL, " +
                "product_id INTEGER NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "price REAL NOT NULL, " +
                "added_at DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (user_id) REFERENCES " + TABLE_USERS + "(" + COL_ID + "), " +
                "FOREIGN KEY (product_id) REFERENCES " + TABLE_PRODUCTS + "(" + COL_ID + "))";
        db.execSQL(createCartTable);
    }

    private void insertSampleData(SQLiteDatabase db) {
        // No default seed data in production mode
    }

    // User Management Methods
    public boolean insertUser(String firstName, String lastName, String email, String password, 
                             String gender, String address, String contactNo, String dateRegistered) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FIRST_NAME, firstName);
        values.put(COL_LAST_NAME, lastName);
        values.put(COL_EMAIL, email);
        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        values.put(COL_PASSWORD, hash);
        values.put(COL_SALT, salt);
        values.put(COL_GENDER, gender);
        values.put(COL_ADDRESS, address);
        values.put(COL_CONTACT_NO, contactNo);
        values.put(COL_DATE_REGISTERED, dateRegistered);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    // Returns new user rowId or -1
    public long insertUserReturningId(String firstName, String lastName, String email, String password,
                                      String gender, String address, String contactNo, String dateRegistered, String profilePhotoUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FIRST_NAME, firstName);
        values.put(COL_LAST_NAME, lastName);
        values.put(COL_EMAIL, email);
        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        values.put(COL_PASSWORD, hash);
        values.put(COL_SALT, salt);
        values.put(COL_GENDER, gender);
        values.put(COL_ADDRESS, address);
        values.put(COL_CONTACT_NO, contactNo);
        values.put("profile_photo_uri", profilePhotoUri);
        values.put(COL_DATE_REGISTERED, dateRegistered);
        return db.insert(TABLE_USERS, null, values);
    }

    public boolean isEmailExists(String email, String table) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_ID + " FROM " + table + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return exists;
    }

    public Cursor getUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
        if (c != null && c.moveToFirst()) {
            String salt = c.getString(c.getColumnIndexOrThrow(COL_SALT));
            String stored = c.getString(c.getColumnIndexOrThrow(COL_PASSWORD));
            String calc = hashPassword(password, salt);
            if (stored.equals(calc)) {
                c.moveToFirst();
                return c;
            }
            c.close();
        }
        if (c != null) c.close();
        return null;
    }

    public Cursor getAdmin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_ADMINS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
        if (c != null && c.moveToFirst()) {
            String salt = c.getString(c.getColumnIndexOrThrow(COL_SALT));
            String stored = c.getString(c.getColumnIndexOrThrow(COL_PASSWORD));
            String calc = hashPassword(password, salt);
            if (stored.equals(calc)) {
                c.moveToFirst();
                return c;
            }
            c.close();
        }
        if (c != null) c.close();
        return null;
    }

    public Cursor getModerator(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TABLE_MODERATORS + " WHERE " + COL_EMAIL + " = ?", new String[]{email});
        if (c != null && c.moveToFirst()) {
            String salt = c.getString(c.getColumnIndexOrThrow(COL_SALT));
            String stored = c.getString(c.getColumnIndexOrThrow(COL_PASSWORD));
            String calc = hashPassword(password, salt);
            if (stored.equals(calc)) {
                c.moveToFirst();
                return c;
            }
            c.close();
        }
        if (c != null) c.close();
        return null;
    }

    // Product Management Methods
    public boolean insertProduct(String name, String description, double price, int categoryId, 
                                int subcategoryId, int moderatorId, int stockQuantity, String imageUrl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        values.put("price", price);
        values.put("category_id", categoryId);
        values.put("subcategory_id", subcategoryId);
        values.put("moderator_id", moderatorId);
        values.put("stock_quantity", stockQuantity);
        values.put("image_url", imageUrl);

        long result = db.insert(TABLE_PRODUCTS, null, values);
        return result != -1;
    }

    public Cursor getAllProducts() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p.*, c.name as category_name, sc.name as subcategory_name " +
                      "FROM " + TABLE_PRODUCTS + " p " +
                      "LEFT JOIN " + TABLE_CATEGORIES + " c ON p.category_id = c.id " +
                      "LEFT JOIN " + TABLE_SUBCATEGORIES + " sc ON p.subcategory_id = sc.id";
        return db.rawQuery(query, null);
    }

    // Cart methods
    public long addToCart(int userId, int productId, int quantity, double price) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("product_id", productId);
        v.put("quantity", quantity);
        v.put("price", price);
        return db.insert(TABLE_CART, null, v);
    }

    public Cursor getCartItems(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String q = "SELECT c." + COL_ID + ", c.product_id, c.quantity, c.price, p.name " +
                "FROM " + TABLE_CART + " c " +
                "LEFT JOIN " + TABLE_PRODUCTS + " p ON c.product_id = p." + COL_ID + " " +
                "WHERE c.user_id = ? ORDER BY c.added_at DESC";
        return db.rawQuery(q, new String[]{String.valueOf(userId)});
    }

    public boolean clearCart(int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_CART, "user_id=?", new String[]{String.valueOf(userId)});
        return rows >= 0;
    }

    public boolean removeCartItem(int cartRowId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_CART, COL_ID + "=?", new String[]{String.valueOf(cartRowId)});
        return rows > 0;
    }

    public boolean updateProduct(int id, String name, String description, double price, int categoryId,
                                 Integer subcategoryId, int moderatorId, int stockQuantity, String imageUrl) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("description", description);
        v.put("price", price);
        v.put("category_id", categoryId);
        if (subcategoryId != null) v.put("subcategory_id", subcategoryId);
        v.put("moderator_id", moderatorId);
        v.put("stock_quantity", stockQuantity);
        v.put("image_url", imageUrl);
        int rows = db.update(TABLE_PRODUCTS, v, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteProduct(int id) { return deleteById(TABLE_PRODUCTS, id); }

    public Cursor getPendingProductsForModerator(int moderatorId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String q = "SELECT id, name, price FROM " + TABLE_PRODUCTS + " WHERE moderator_id=? AND is_approved=0 ORDER BY " + COL_CREATED_AT + " DESC";
        return db.rawQuery(q, new String[]{String.valueOf(moderatorId)});
    }

    public boolean approveProduct(int productId, int moderatorId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("is_approved", 1);
        v.put("approved_by", moderatorId);
        v.put("approved_at", "" + System.currentTimeMillis());
        int rows = db.update(TABLE_PRODUCTS, v, COL_ID + "=?", new String[]{String.valueOf(productId)});
        return rows > 0;
    }

    public Cursor getOrdersToTrack() {
        SQLiteDatabase db = this.getReadableDatabase();
        String q = "SELECT id, order_number, total_amount, status FROM " + TABLE_ORDERS + " ORDER BY order_date DESC";
        return db.rawQuery(q, null);
    }

    public boolean updateOrderStatus(int orderId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("status", status);
        int rows = db.update(TABLE_ORDERS, v, COL_ID + "=?", new String[]{String.valueOf(orderId)});
        return rows > 0;
    }

    public boolean updateCourier(int id, String name, String contactInfo, String deliveryAreas, boolean isActive) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("contact_info", contactInfo);
        v.put("delivery_areas", deliveryAreas);
        v.put("is_active", isActive ? 1 : 0);
        int rows = db.update(TABLE_COURIERS, v, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteCourier(int id) { return deleteById(TABLE_COURIERS, id); }

    public Cursor searchProducts(String searchTerm) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p.*, c.name as category_name, sc.name as subcategory_name " +
                      "FROM " + TABLE_PRODUCTS + " p " +
                      "LEFT JOIN " + TABLE_CATEGORIES + " c ON p.category_id = c.id " +
                      "LEFT JOIN " + TABLE_SUBCATEGORIES + " sc ON p.subcategory_id = sc.id " +
                      "WHERE p.name LIKE ? OR p.description LIKE ? OR c.name LIKE ?";
        return db.rawQuery(query, new String[]{"%" + searchTerm + "%", "%" + searchTerm + "%", "%" + searchTerm + "%"});
    }

    // Extended product search with optional filters
    public Cursor searchProducts(String searchTerm, Integer categoryId, Integer subcategoryId, String fromDate, String toDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder sb = new StringBuilder();
        ArrayList<String> args = new ArrayList<>();
        sb.append("SELECT p.*, c.name as category_name, sc.name as subcategory_name ")
          .append("FROM ").append(TABLE_PRODUCTS).append(" p ")
          .append("LEFT JOIN ").append(TABLE_CATEGORIES).append(" c ON p.category_id = c.id ")
          .append("LEFT JOIN ").append(TABLE_SUBCATEGORIES).append(" sc ON p.subcategory_id = sc.id ")
          .append("WHERE 1=1 ");
        if (searchTerm != null && searchTerm.length() > 0) {
            sb.append("AND (p.name LIKE ? OR p.description LIKE ? OR c.name LIKE ? OR sc.name LIKE ?) ");
            args.add("%" + searchTerm + "%");
            args.add("%" + searchTerm + "%");
            args.add("%" + searchTerm + "%");
            args.add("%" + searchTerm + "%");
        }
        if (categoryId != null) { sb.append("AND p.category_id = ? "); args.add(String.valueOf(categoryId)); }
        if (subcategoryId != null) { sb.append("AND p.subcategory_id = ? "); args.add(String.valueOf(subcategoryId)); }
        if (fromDate != null && fromDate.length() > 0) { sb.append("AND p.").append(COL_CREATED_AT).append(" >= ? "); args.add(fromDate); }
        if (toDate != null && toDate.length() > 0) { sb.append("AND p.").append(COL_UPDATED_AT).append(" <= ? "); args.add(toDate); }
        sb.append("ORDER BY p.").append(COL_CREATED_AT).append(" DESC");
        return db.rawQuery(sb.toString(), args.toArray(new String[0]));
    }

    // Order Management Methods
    public boolean insertOrder(int userId, String orderNumber, double totalAmount, String paymentMethod, 
                              int courierId, String deliveryAddress) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("order_number", orderNumber);
        values.put("total_amount", totalAmount);
        values.put("payment_method", paymentMethod);
        values.put("courier_id", courierId);
        values.put("delivery_address", deliveryAddress);

        long result = db.insert(TABLE_ORDERS, null, values);
        return result != -1;
    }

    public Cursor getUserOrders(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT o.*, c.name as courier_name " +
                      "FROM " + TABLE_ORDERS + " o " +
                      "LEFT JOIN " + TABLE_COURIERS + " c ON o.courier_id = c.id " +
                      "WHERE o.user_id = ? ORDER BY o.order_date DESC";
        return db.rawQuery(query, new String[]{String.valueOf(userId)});
    }

    // Announcement Management Methods
    public boolean insertAnnouncement(String title, String content, String type, String announcementDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", title);
        values.put("content", content);
        values.put("type", type);
        values.put("announcement_date", announcementDate);

        long result = db.insert(TABLE_ANNOUNCEMENTS, null, values);
        return result != -1;
    }

    public Cursor getAllAnnouncements() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_ANNOUNCEMENTS + " WHERE is_active = 1 ORDER BY announcement_date DESC";
        return db.rawQuery(query, null);
    }

    public Cursor searchAnnouncements(String searchTerm) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_ANNOUNCEMENTS + 
                      " WHERE (title LIKE ? OR content LIKE ? OR type LIKE ?) AND is_active = 1";
        return db.rawQuery(query, new String[]{"%" + searchTerm + "%", "%" + searchTerm + "%", "%" + searchTerm + "%"});
    }

    public boolean updateAnnouncement(int id, String title, String content, String type, String announcementDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("title", title);
        v.put("content", content);
        v.put("type", type);
        v.put("announcement_date", announcementDate);
        int rows = db.update(TABLE_ANNOUNCEMENTS, v, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteAnnouncement(int id) { return deleteById(TABLE_ANNOUNCEMENTS, id); }

    // Moderator Management Methods
    public boolean insertModerator(String firstName, String lastName, String email, String password, 
                                  String gender, String address, String contactNo, String domain, String dateRegistered) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FIRST_NAME, firstName);
        values.put(COL_LAST_NAME, lastName);
        values.put(COL_EMAIL, email);
        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        values.put(COL_PASSWORD, hash);
        values.put(COL_SALT, salt);
        values.put(COL_GENDER, gender);
        values.put("domain", domain);
        values.put(COL_ADDRESS, address);
        values.put(COL_CONTACT_NO, contactNo);
        values.put(COL_DATE_REGISTERED, dateRegistered);

        long result = db.insert(TABLE_MODERATORS, null, values);
        return result != -1;
    }

    // Returns new moderator rowId or -1
    public long insertModeratorReturningId(String firstName, String lastName, String email, String password,
                                           String gender, String address, String contactNo, String domain, String dateRegistered, String profilePhotoUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FIRST_NAME, firstName);
        values.put(COL_LAST_NAME, lastName);
        values.put(COL_EMAIL, email);
        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        values.put(COL_PASSWORD, hash);
        values.put(COL_SALT, salt);
        values.put(COL_GENDER, gender);
        values.put("domain", domain);
        values.put(COL_ADDRESS, address);
        values.put(COL_CONTACT_NO, contactNo);
        values.put("profile_photo_uri", profilePhotoUri);
        values.put(COL_DATE_REGISTERED, dateRegistered);
        return db.insert(TABLE_MODERATORS, null, values);
    }

    public Cursor getAllModerators() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_MODERATORS + " ORDER BY " + COL_DATE_REGISTERED + " DESC";
        return db.rawQuery(query, null);
    }

    public Cursor searchModerators(String searchTerm) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_MODERATORS + 
                      " WHERE " + COL_FIRST_NAME + " LIKE ? OR " + COL_LAST_NAME + " LIKE ? OR domain LIKE ?";
        return db.rawQuery(query, new String[]{"%" + searchTerm + "%", "%" + searchTerm + "%", "%" + searchTerm + "%"});
    }

    // Admin Management Methods
    public boolean insertAdmin(String firstName, String lastName, String email, String password, 
                              String gender, String address, String contactNo, String dateRegistered) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FIRST_NAME, firstName);
        values.put(COL_LAST_NAME, lastName);
        values.put(COL_EMAIL, email);
        String salt = generateSalt();
        String hash = hashPassword(password, salt);
        values.put(COL_PASSWORD, hash);
        values.put(COL_SALT, salt);
        values.put(COL_GENDER, gender);
        values.put(COL_ADDRESS, address);
        values.put(COL_CONTACT_NO, contactNo);
        values.put(COL_DATE_REGISTERED, dateRegistered);

        long result = db.insert(TABLE_ADMINS, null, values);
        return result != -1;
    }

    // Employee Management Methods
    public boolean insertEmployee(String firstName, String lastName, String email, String password, 
                                String gender, String address, String contactNo, String position, String dateRegistered) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FIRST_NAME, firstName);
        values.put(COL_LAST_NAME, lastName);
        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD, password);
        values.put(COL_GENDER, gender);
        values.put(COL_ADDRESS, address);
        values.put(COL_CONTACT_NO, contactNo);
        values.put("position", position);
        values.put(COL_DATE_REGISTERED, dateRegistered);

        long result = db.insert(TABLE_EMPLOYEES, null, values);
        return result != -1;
    }

    public Cursor getAllEmployees() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_EMPLOYEES + " ORDER BY " + COL_FIRST_NAME + " ASC";
        return db.rawQuery(query, null);
    }

    public Cursor searchEmployees(String searchTerm) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_EMPLOYEES + 
                      " WHERE " + COL_FIRST_NAME + " LIKE ? OR " + COL_LAST_NAME + " LIKE ? OR position LIKE ?";
        return db.rawQuery(query, new String[]{"%" + searchTerm + "%", "%" + searchTerm + "%", "%" + searchTerm + "%"});
    }

    public boolean updateEmployee(int id, String firstName, String lastName, String email,
                                  String gender, String address, String contactNo, String position, String dateRegistered) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_FIRST_NAME, firstName);
        v.put(COL_LAST_NAME, lastName);
        v.put(COL_EMAIL, email);
        v.put(COL_GENDER, gender);
        v.put(COL_ADDRESS, address);
        v.put(COL_CONTACT_NO, contactNo);
        v.put("position", position);
        v.put(COL_DATE_REGISTERED, dateRegistered);
        int rows = db.update(TABLE_EMPLOYEES, v, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deleteEmployee(int id) { return deleteById(TABLE_EMPLOYEES, id); }

    // Category Management Methods
    public boolean insertCategory(String name, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);

        long result = db.insert(TABLE_CATEGORIES, null, values);
        return result != -1;
    }

    public Cursor getAllCategories() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_CATEGORIES + " ORDER BY name ASC";
        return db.rawQuery(query, null);
    }

    // Subcategory Management Methods
    public boolean insertSubcategory(int categoryId, String name, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("category_id", categoryId);
        values.put("name", name);
        values.put("description", description);

        long result = db.insert(TABLE_SUBCATEGORIES, null, values);
        return result != -1;
    }

    public Cursor getSubcategoriesByCategory(int categoryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_SUBCATEGORIES + " WHERE category_id = ? ORDER BY name ASC";
        return db.rawQuery(query, new String[]{String.valueOf(categoryId)});
    }

    // Payment Company Management Methods
    public boolean insertPaymentCompany(String name, String description, String contactInfo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("description", description);
        values.put("contact_info", contactInfo);

        long result = db.insert(TABLE_PAYMENT_COMPANIES, null, values);
        return result != -1;
    }

    public Cursor getAllPaymentCompanies() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_PAYMENT_COMPANIES + " WHERE is_active = 1 ORDER BY name ASC";
        return db.rawQuery(query, null);
    }

    public boolean updatePaymentCompany(int id, String name, String description, String contactInfo, boolean isActive) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("description", description);
        v.put("contact_info", contactInfo);
        v.put("is_active", isActive ? 1 : 0);
        int rows = db.update(TABLE_PAYMENT_COMPANIES, v, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean deletePaymentCompany(int id) { return deleteById(TABLE_PAYMENT_COMPANIES, id); }

    // Courier Management Methods
    public boolean insertCourier(String name, String contactInfo, String deliveryAreas) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("contact_info", contactInfo);
        values.put("delivery_areas", deliveryAreas);

        long result = db.insert(TABLE_COURIERS, null, values);
        return result != -1;
    }

    public Cursor getAllCouriers() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_COURIERS + " WHERE is_active = 1 ORDER BY name ASC";
        return db.rawQuery(query, null);
    }

    // Transaction Management Methods
    public boolean insertTransaction(int userId, int orderId, double amount, String transactionType, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("order_id", orderId);
        values.put("amount", amount);
        values.put("transaction_type", transactionType);
        values.put("status", status);

        long result = db.insert(TABLE_TRANSACTIONS, null, values);
        return result != -1;
    }

    public Cursor getUserTransactions(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT t.*, o.order_number " +
                      "FROM " + TABLE_TRANSACTIONS + " t " +
                      "LEFT JOIN " + TABLE_ORDERS + " o ON t.order_id = o.id " +
                      "WHERE t.user_id = ? ORDER BY t.transaction_date DESC";
        return db.rawQuery(query, new String[]{String.valueOf(userId)});
    }

    public Cursor getAllTransactions() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT t.*, u.first_name, u.last_name, o.order_number " +
                      "FROM " + TABLE_TRANSACTIONS + " t " +
                      "LEFT JOIN " + TABLE_USERS + " u ON t.user_id = u.id " +
                      "LEFT JOIN " + TABLE_ORDERS + " o ON t.order_id = o.id " +
                      "ORDER BY t.transaction_date DESC";
        return db.rawQuery(query, null);
    }

    public boolean updateTransactionStatus(int transactionId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("status", status);
        int rows = db.update(TABLE_TRANSACTIONS, v, COL_ID + "=?", new String[]{String.valueOf(transactionId)});
        return rows > 0;
    }

    // Payments helpers
    public boolean updatePaymentStatus(int paymentId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("status", status);
        int rows = db.update(TABLE_PAYMENTS, v, COL_ID + "=?", new String[]{String.valueOf(paymentId)});
        return rows > 0;
    }

    public boolean deletePayment(int paymentId) { return deleteById(TABLE_PAYMENTS, paymentId); }

    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USERS + " ORDER BY " + COL_FIRST_NAME + " ASC";
        return db.rawQuery(query, null);
    }

    // Profile update helpers
    public boolean updateUserProfile(int userId, String firstName, String lastName, String gender,
                                     String address, String contactNo, String profilePhotoUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_FIRST_NAME, firstName);
        v.put(COL_LAST_NAME, lastName);
        v.put(COL_GENDER, gender);
        v.put(COL_ADDRESS, address);
        v.put(COL_CONTACT_NO, contactNo);
        v.put("profile_photo_uri", profilePhotoUri);
        int rows = db.update(TABLE_USERS, v, COL_ID + "=?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean updateModeratorProfile(int moderatorId, String firstName, String lastName, String gender,
                                          String address, String contactNo, String domain, String profilePhotoUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_FIRST_NAME, firstName);
        v.put(COL_LAST_NAME, lastName);
        v.put(COL_GENDER, gender);
        v.put(COL_ADDRESS, address);
        v.put(COL_CONTACT_NO, contactNo);
        v.put("domain", domain);
        v.put("profile_photo_uri", profilePhotoUri);
        int rows = db.update(TABLE_MODERATORS, v, COL_ID + "=?", new String[]{String.valueOf(moderatorId)});
        return rows > 0;
    }

    public int getUserIdByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_ID + " FROM " + TABLE_USERS + " WHERE " + COL_EMAIL + "=?", new String[]{email});
        try {
            if (c != null && c.moveToFirst()) {
                return c.getInt(c.getColumnIndexOrThrow(COL_ID));
            }
        } finally {
            if (c != null) c.close();
        }
        return -1;
    }

    public int getModeratorIdByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_ID + " FROM " + TABLE_MODERATORS + " WHERE " + COL_EMAIL + "=?", new String[]{email});
        try {
            if (c != null && c.moveToFirst()) {
                return c.getInt(c.getColumnIndexOrThrow(COL_ID));
            }
        } finally {
            if (c != null) c.close();
        }
        return -1;
    }

    // Generic search/filter by name or date on provided table
    public Cursor searchByNameOrDate(String table, String nameColumn, String dateColumn, String queryText, String fromDate, String toDate) {
        SQLiteDatabase db = this.getReadableDatabase();
        StringBuilder sb = new StringBuilder();
        ArrayList<String> args = new ArrayList<>();
        sb.append("SELECT * FROM ").append(table).append(" WHERE 1=1");
        if (queryText != null && queryText.length() > 0) {
            sb.append(" AND (").append(nameColumn).append(" LIKE ? OR ").append(nameColumn).append(" LIKE ?)");
            args.add("%" + queryText + "%");
            args.add(queryText + "%");
        }
        if (fromDate != null && fromDate.length() > 0) {
            sb.append(" AND ").append(dateColumn).append(" >= ?");
            args.add(fromDate);
        }
        if (toDate != null && toDate.length() > 0) {
            sb.append(" AND ").append(dateColumn).append(" <= ?");
            args.add(toDate);
        }
        sb.append(" ORDER BY ").append(dateColumn).append(" DESC");
        return db.rawQuery(sb.toString(), args.toArray(new String[0]));
    }

    // Delete helpers
    public boolean deleteModerator(int moderatorId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_MODERATORS, COL_ID + "=?", new String[]{String.valueOf(moderatorId)});
        return rows > 0;
    }

    public boolean deleteById(String table, int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(table, COL_ID + "=?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public boolean hasAnyAdmin() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_ID + " FROM " + TABLE_ADMINS + " LIMIT 1", null);
        boolean exists = c != null && c.moveToFirst();
        if (c != null) c.close();
        return exists;
    }

    // Crypto helpers
    private String generateSalt() {
        java.security.SecureRandom sr = new java.security.SecureRandom();
        byte[] salt = new byte[16];
        sr.nextBytes(salt);
        return android.util.Base64.encodeToString(salt, android.util.Base64.NO_WRAP);
    }

    private String hashPassword(String password, String saltB64) {
        try {
            byte[] salt = android.util.Base64.decode(saltB64, android.util.Base64.NO_WRAP);
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return android.util.Base64.encodeToString(hash, android.util.Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }

    private void insertSampleProducts(SQLiteDatabase db) {
        // Sample fashion products
        String[][] products = {
            // Men's Fashion
            {"Classic White T-Shirt", "Premium cotton t-shirt, perfect for casual wear", "24.99", "1", "0", "1", "50", "https://example.com/tshirt.jpg"},
            {"Denim Jeans", "Comfortable blue denim jeans with modern fit", "59.99", "1", "0", "1", "30", "https://example.com/jeans.jpg"},
            {"Leather Jacket", "Genuine leather jacket for stylish look", "149.99", "1", "0", "1", "15", "https://example.com/jacket.jpg"},
            {"Polo Shirt", "Classic polo shirt in various colors", "39.99", "1", "0", "1", "40", "https://example.com/polo.jpg"},

            // Women's Fashion
            {"Summer Dress", "Elegant summer dress with floral pattern", "79.99", "2", "0", "1", "25", "https://example.com/dress.jpg"},
            {"High Heels", "Stylish black high heels for formal occasions", "89.99", "2", "0", "1", "20", "https://example.com/heels.jpg"},
            {"Handbag", "Designer handbag with multiple compartments", "129.99", "2", "0", "1", "18", "https://example.com/handbag.jpg"},
            {"Blouse", "Professional blouse for office wear", "49.99", "2", "0", "1", "35", "https://example.com/blouse.jpg"},

            // Accessories
            {"Sunglasses", "UV protection sunglasses with trendy frame", "29.99", "3", "0", "1", "60", "https://example.com/sunglasses.jpg"},
            {"Watch", "Elegant wristwatch with leather strap", "199.99", "3", "0", "1", "12", "https://example.com/watch.jpg"},
            {"Scarf", "Soft cashmere scarf in various colors", "39.99", "3", "0", "1", "45", "https://example.com/scarf.jpg"},
            {"Belt", "Genuine leather belt with silver buckle", "34.99", "3", "0", "1", "30", "https://example.com/belt.jpg"},

            // Footwear
            {"Running Shoes", "Comfortable athletic shoes for sports", "89.99", "4", "0", "1", "40", "https://example.com/sneakers.jpg"},
            {"Boots", "Winter boots with waterproof material", "119.99", "4", "0", "1", "22", "https://example.com/boots.jpg"},
            {"Sandals", "Summer sandals with comfortable sole", "34.99", "4", "0", "1", "50", "https://example.com/sandals.jpg"},
            {"Formal Shoes", "Classic black formal shoes", "79.99", "4", "0", "1", "28", "https://example.com/formal.jpg"}
        };

        for (String[] product : products) {
            ContentValues values = new ContentValues();
            values.put("name", product[0]);
            values.put("description", product[1]);
            values.put("price", Double.parseDouble(product[2]));
            values.put("category_id", Integer.parseInt(product[3]));
            values.put("subcategory_id", Integer.parseInt(product[4]));
            values.put("moderator_id", Integer.parseInt(product[5]));
            values.put("stock_quantity", Integer.parseInt(product[6]));
            values.put("image_url", product[7]);
            values.put("is_approved", 1); // Pre-approved for demo
            db.insert(TABLE_PRODUCTS, null, values);
        }
    }
}
