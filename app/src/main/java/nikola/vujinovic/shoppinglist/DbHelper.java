package nikola.vujinovic.shoppinglist;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;

public class DbHelper extends SQLiteOpenHelper{

    private static final String TABLE1_NAME = "USERS";
    public static final String COLUMN_USERNAME = "Username";
    public static final String COLUMN_EMAIL = "Email";
    public static final String COLUMN_PASSWORD = "Password";

    private static final String TABLE2_NAME = "LISTS";
    public static final String COLUMN_NAME = "Name";
    public static final String COLUMN_CREATOR = "Username";
    public static final String COLUMN_SHARED = "Shared";

    private static final String TABLE3_NAME = "ITEMS";
    public static final String COLUMN_ITEM_NAME = "Name";
    public static final String COLUMN_LIST_NAME = "ListName"; // promijenjeno ime stupca
    public static final String COLUMN_CHECKED = "Checked"; // promijenjeno ime stupca
    public static final String COLUMN_ID = "ID";


    public DbHelper(@Nullable Context context, @Nullable String name, @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, name, factory, version + 2);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL("CREATE TABLE " + TABLE1_NAME +
                " (" + COLUMN_USERNAME + " TEXT, " +
                COLUMN_EMAIL + " TEXT, " +
                COLUMN_PASSWORD + " TEXT);");

        sqLiteDatabase.execSQL("CREATE TABLE " + TABLE2_NAME +
                " (" + COLUMN_NAME + " TEXT, " +
                COLUMN_CREATOR + " TEXT, " +
                COLUMN_SHARED + " TEXT);");


    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        //Log.d("MyApp", "Creating table " + TABLE2_NAME);
      /*  sqLiteDatabase.execSQL("CREATE TABLE " + TABLE2_NAME +
                " (" + COLUMN_NAME + " TEXT, " +
                COLUMN_CREATOR + " TEXT, " +
                COLUMN_SHARED + " TEXT);");*/

        sqLiteDatabase.execSQL("CREATE TABLE " + TABLE3_NAME +
                " (" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_ITEM_NAME + " TEXT UNIQUE, " +
                COLUMN_LIST_NAME + " TEXT, " +
                COLUMN_CHECKED + " TEXT);");
    }

    public void insertUser(String username, String email, String password){
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_PASSWORD, password);

        db.insert(TABLE1_NAME, null, values);
        close();
    }

    public boolean isValidUser(String username){
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("USERS", new String[] {"USERNAME"}, "USERNAME=?", new String[] {username}, null, null, null);
        if(cursor.moveToFirst()){
            close();
            return true;
        }
        close();
        return false;
    }

    public String readPassword(String username){
        SQLiteDatabase db = getReadableDatabase();
        String password;
        Cursor cursor = db.query(TABLE1_NAME, null, COLUMN_USERNAME + " =?", new String[] {username}, null, null, null);

        if (cursor.getCount() <= 0) {
            return null;
        }
        cursor.moveToFirst();

        password = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASSWORD));

        close();
        return password;
    }


    public void insertList(Character list){
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put(COLUMN_NAME, list.getmName());
        values.put(COLUMN_CREATOR, list.getmCreator());
        values.put(COLUMN_SHARED, list.getmShare());

        db.insert(TABLE2_NAME, null, values);
        close();
    }

    public boolean isValidList(String listName){
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE2_NAME, null, COLUMN_NAME + " =?", new String[] {listName}, null, null, null);
        if(cursor.moveToFirst()){
            close();
            return true;
        }
        close();
        return false;
    }

    public Character[] readListsCreator(String creator){
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE2_NAME, null, COLUMN_CREATOR + " =?" , new String[] {creator}, null, null, null, null);

        if (cursor.getCount() <= 0) {
            return null;
        }
        Character[] lists = new Character[cursor.getCount()];
        int i = 0;
        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()) {
            lists[i++] = createList(cursor);
        }

        close();
        return lists;
    }

   /* public Character[] readLists(String creator){
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE2_NAME, null, COLUMN_CREATOR + " = ? OR " + COLUMN_SHARED + " = ?", new String[] {creator, "true"}, null, null, null);

        if (cursor.getCount() <= 0) {
            return null;
        }
        Character[] lists = new Character[cursor.getCount()];
        int i = 0;
        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()) {
            lists[i++] = createList(cursor);
        }

        close();
        return lists;
    }*/

    public ArrayList<Character> readLists() {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_NAME, COLUMN_CREATOR, COLUMN_SHARED};
        Cursor cursor = db.query(TABLE2_NAME, columns, null, null, null, null, null);

        ArrayList<Character> items = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                Character listItem = new Character();
                int nameColumnIndex = cursor.getColumnIndex(COLUMN_NAME);
                if (nameColumnIndex >= 0) {
                    listItem.setmName(cursor.getString(nameColumnIndex));
                }
                int creatorColumnIndex = cursor.getColumnIndex(COLUMN_CREATOR);
                if (creatorColumnIndex >= 0) {
                    listItem.setmCreator(cursor.getString(creatorColumnIndex));
                }
                int sharedColumnIndex = cursor.getColumnIndex(COLUMN_SHARED);
                if (sharedColumnIndex >= 0) {
                    listItem.setmShare(cursor.getInt(sharedColumnIndex));
                }
                items.add(listItem);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return items;
    }


    public ArrayList<Character> listPersonal(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_NAME, COLUMN_CREATOR, COLUMN_SHARED};
        String selection = COLUMN_CREATOR + "=?";
        String[] selectionArgs = {username};
        Cursor cursor = db.query(TABLE2_NAME, columns, selection, selectionArgs, null, null, null);

        ArrayList<Character> items = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                Character listItem = new Character();
                int nameColumnIndex = cursor.getColumnIndex(COLUMN_NAME);
                if (nameColumnIndex >= 0) {
                    listItem.setmName(cursor.getString(nameColumnIndex));
                }
                int creatorColumnIndex = cursor.getColumnIndex(COLUMN_CREATOR);
                if (creatorColumnIndex >= 0) {
                    listItem.setmCreator(cursor.getString(creatorColumnIndex));
                }
                int sharedColumnIndex = cursor.getColumnIndex(COLUMN_SHARED);
                if (sharedColumnIndex >= 0) {
                    listItem.setmShare(cursor.getInt(sharedColumnIndex));

                }
                items.add(listItem);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return items;
    }

    public void delete(String name) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE2_NAME, COLUMN_NAME + " =?", new String[] {name});
        close();
    }

    public void deleteAllLists() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE2_NAME, null, null);
        db.close();
    }

    private Character createList(Cursor cursor){
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
        String creator = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CREATOR));
        int shared = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_SHARED));
        return new Character(name, creator, shared);
    }


    public void insertItem(Task task){
        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_ID, task.getmTaskID());
        values.put(COLUMN_ITEM_NAME, task.getmName());
        values.put(COLUMN_LIST_NAME, task.getmList());
        values.put(COLUMN_CHECKED, task.isTaskChecked());

        db.insert(TABLE3_NAME, null, values);
        close();
    }

    public boolean isValidID(int id){
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE3_NAME, null, COLUMN_ID + " =?", new String[] {String.valueOf(id)}, null, null, null);
        if(cursor.moveToFirst()){
            close();
            return false;
        }
        close();
        return true;
    }

    public boolean itemExists(String itemName) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ITEM_NAME};
        String selection = COLUMN_ITEM_NAME + "=?";
        String[] selectionArgs = {itemName};
        Cursor cursor = db.query(TABLE3_NAME, columns, selection, selectionArgs, null, null, null);

        boolean count = cursor.getCount() > 0;
        cursor.close();
        db.close();

        return count;
    }

    public long itemChangeId(Task item) {
        SQLiteDatabase db = getWritableDatabase();
        String[] columns = {COLUMN_ITEM_NAME};
        String selection = COLUMN_ITEM_NAME + "=?";
        long newId = 0;
        String[] selectionArgs = { item.getmName() };
        Cursor cursor = db.query(TABLE3_NAME, columns, selection, selectionArgs, null, null, null);
        if (cursor != null && cursor.moveToFirst()) {
            int itemCheckedIndex = cursor.getColumnIndex(COLUMN_ID);
            if (itemCheckedIndex >= 0) {
                newId = cursor.getLong(itemCheckedIndex);
                item.setmTaskID(newId); // update the item's ID to the new value
            }
        }
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return newId;
    }

    public ArrayList<Task> readItems(String listName) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID, COLUMN_ITEM_NAME, COLUMN_LIST_NAME, COLUMN_CHECKED};
        String selection = COLUMN_LIST_NAME + "=?";
        String[] selectionArgs = {listName};
        Cursor cursor = db.query(TABLE3_NAME, columns, selection, selectionArgs, null, null, null);
        ArrayList<Task> items = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task();
                int itemIdIndex = cursor.getColumnIndex(COLUMN_ID);
                if (itemIdIndex >= 0) {
                    task.setmTaskID(cursor.getLong(itemIdIndex));
                }
                int itemNameIndex = cursor.getColumnIndex(COLUMN_ITEM_NAME);
                if (itemNameIndex >= 0) {
                    task.setmName(cursor.getString(itemNameIndex));
                }
                int itemListIndex = cursor.getColumnIndex(COLUMN_LIST_NAME);
                if (itemListIndex >= 0) {
                    task.setmList(cursor.getString(itemListIndex));
                }
                int itemCheckedIndex = cursor.getColumnIndex(COLUMN_CHECKED);
                if (itemCheckedIndex >= 0) {
                    task.setTaskChecked(cursor.getInt(itemCheckedIndex));
                }
                items.add(task);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return items;
    }

    public ArrayList<Task> readAllItems() {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID, COLUMN_ITEM_NAME, COLUMN_LIST_NAME, COLUMN_CHECKED};
        Cursor cursor = db.query(TABLE3_NAME, columns, null, null, null, null, null);
        ArrayList<Task> items = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                Task task = new Task();
                int itemIdIndex = cursor.getColumnIndex(COLUMN_ID);
                if (itemIdIndex >= 0) {
                    task.setmTaskID(cursor.getLong(itemIdIndex));
                }
                int itemNameIndex = cursor.getColumnIndex(COLUMN_ITEM_NAME);
                if (itemNameIndex >= 0) {
                    task.setmName(cursor.getString(itemNameIndex));
                }
                int itemListIndex = cursor.getColumnIndex(COLUMN_LIST_NAME);
                if (itemListIndex >= 0) {
                    task.setmList(cursor.getString(itemListIndex));
                }
                int itemCheckedIndex = cursor.getColumnIndex(COLUMN_CHECKED);
                if (itemCheckedIndex >= 0) {
                    task.setTaskChecked(cursor.getInt(itemCheckedIndex));
                }
                items.add(task);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        return items;
    }

    public void deleteItem(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE3_NAME, COLUMN_ID + " = " + id, null);
        close();
    }

    public void deleteAllTasks() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE3_NAME, null, null);
        db.close();
    }

    public int getItemID(){
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE3_NAME, null, null, null, null, null, null);
        return cursor.getCount();
    }

}
