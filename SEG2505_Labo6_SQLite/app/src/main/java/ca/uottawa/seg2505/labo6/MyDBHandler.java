package ca.uottawa.seg2505.labo6;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public final class MyDBHandler extends SQLiteOpenHelper {
    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "productDB.db";
    public static final String TABLE_PRODUCTS = "products";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_PRODUCTNAME = "productname";
    public static final String COLUMN_SKU = "SKU";

    public MyDBHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY, "
                + COLUMN_PRODUCTNAME + " TEXT NOT NULL UNIQUE, "
                + COLUMN_SKU + " INTEGER NOT NULL CHECK (SKU >= 0))");
    }

    // Politique pédagogique du cours : une hausse de version recrée la table.
    // Elle détruit les anciennes données ; une application réelle migrerait le schéma.
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        onCreate(db);
    }

    public long addProduct(Product product) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_PRODUCTNAME, product.getName());
        values.put(COLUMN_SKU, product.getSKU());
        SQLiteDatabase db = getWritableDatabase();
        try {
            return db.insertOrThrow(TABLE_PRODUCTS, null, values);
        } finally { db.close(); }
    }

    public Product findProduct(String name) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(TABLE_PRODUCTS,
                new String[]{COLUMN_ID, COLUMN_PRODUCTNAME, COLUMN_SKU},
                COLUMN_PRODUCTNAME + " = ?", new String[]{name}, null, null, null)) {
            if (!cursor.moveToFirst()) return null;
            return new Product(cursor.getLong(0), cursor.getString(1), cursor.getInt(2));
        } finally { db.close(); }
    }

    public boolean deleteProduct(String name) {
        SQLiteDatabase db = getWritableDatabase();
        try {
            return db.delete(TABLE_PRODUCTS, COLUMN_PRODUCTNAME + " = ?",
                    new String[]{name}) > 0;
        } finally { db.close(); }
    }
}
