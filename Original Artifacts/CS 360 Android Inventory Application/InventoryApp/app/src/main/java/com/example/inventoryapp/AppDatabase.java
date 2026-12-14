package com.example.inventoryapp;

import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.telephony.SmsManager;

import java.text.SimpleDateFormat;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;


public class AppDatabase extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "inventoryApp.db";
    private static final int VERSION = 1;

    public AppDatabase(Context context) {
        super(context, DATABASE_NAME, null, VERSION);
    }

    // UsersTable includes columns for a unique primary id key, username,
    // password, Full Name, email, phone number, and notification preference
    private static final class UserTable {
        private static final String TABLE = "users";
        private static final String COL_ID = "_id";
        private static final String COL_USERNAME = "username";
        private static final String COL_PASSWORD = "password";
        private static final String COL_NAME = "name";
        private static final String COL_EMAIL = "email";
        private static final String COL_PHONE = "phone";
        private static final String COL_NOTIF = "notifications";
    }

    // InventoriesTable includes columns for a unique primary id key, name, location, description,
    // and a timestamp of the last event as well as the associated UserID as a foreign key
    private static final class InventoriesTable {
        private static final String TABLE = "inventories";
        private static final String COL_ID = "_id";
        private static final String COL_USERID = "userid";
        private static final String COL_NAME = "name";
        private static final String COL_LOCATION = "location";
        private static final String COL_DESCRIPTION = "description";
        private static final String COL_LASTEVENT = "lastevent";
    }

    // ItemsTable includes columns for a unique primary id key, item name, quantity, description,
    // price, and a timestamp of the last event as well as the associated Inventory ID as a foreign key.
    // Additionally, it includes an imagePath which has not been implemented yet
    private static final class ItemsTable {
        private static final String TABLE = "items";
        private static final String COL_ID = "_id";
        private static final String COL_INVENID = "inventoryid";
        private static final String COL_ITEMNAME = "itemname";
        private static final String COL_QUANTITY = "quantity";
        private static final String COL_DESCRIPTION = "description";
        private static final String COL_PRICE = "price";
        private static final String COL_IMAGEPATH = "imagepath";
    }

    // EventsTable includes columns for a unique primary id key, event, and a timestamp
    // of the last event as well as the associated User ID, Inventory ID, and Item ID as foreign keys.
    private static final class EventsTable {
        private static final String TABLE = "events";
        private static final String COL_ID = "_id";
        private static final String COL_INVENID = "inventoryid";
        private static final String COL_ITEMID = "itemid";
        private static final String COL_USERID = "userid";
        private static final String COL_EVENT = "event";
        private static final String COL_TIMESTAMP = "timestamp";
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        db.execSQL("PRAGMA foreign_keys=ON;");
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + UserTable.TABLE + " (" +
                UserTable.COL_ID + " integer PRIMARY KEY AUTOINCREMENT, " +
                UserTable.COL_USERNAME + " text, " +
                UserTable.COL_PASSWORD + " text, " +
                UserTable.COL_NAME + " text, " +
                UserTable.COL_EMAIL + " text, " +
                UserTable.COL_PHONE + " text, " +
                UserTable.COL_NOTIF + " integer)");

        db.execSQL("CREATE TABLE " + InventoriesTable.TABLE + " (" +
                InventoriesTable.COL_ID + " integer PRIMARY KEY AUTOINCREMENT, " +
                InventoriesTable.COL_USERID + " INTEGER, " +
                InventoriesTable.COL_NAME + " text, " +
                InventoriesTable.COL_LOCATION + " text, " +
                InventoriesTable.COL_DESCRIPTION + " text, " +
                InventoriesTable.COL_LASTEVENT + " text, " +
                "FOREIGN KEY(" + InventoriesTable.COL_USERID + ") REFERENCES " + UserTable.TABLE + "(" + UserTable.COL_ID + ") ON DELETE CASCADE" + ")");

        db.execSQL("CREATE TABLE " + ItemsTable.TABLE + " (" +
                ItemsTable.COL_ID + " integer PRIMARY KEY AUTOINCREMENT, " +
                ItemsTable.COL_INVENID + " INTEGER, " +
                ItemsTable.COL_ITEMNAME + " text, " +
                ItemsTable.COL_QUANTITY + " text, " +
                ItemsTable.COL_DESCRIPTION + " text, " +
                ItemsTable.COL_PRICE + " text, " +
                ItemsTable.COL_IMAGEPATH + " text, " +
                "FOREIGN KEY(" + ItemsTable.COL_INVENID + ") REFERENCES " + InventoriesTable.TABLE + "(" + InventoriesTable.COL_ID + ") ON DELETE CASCADE" + ")");

        db.execSQL("CREATE TABLE " + EventsTable.TABLE + " (" +
                EventsTable.COL_ID + " integer PRIMARY KEY AUTOINCREMENT, " +
                EventsTable.COL_USERID + " INTEGER, " +
                EventsTable.COL_INVENID + " INTEGER, " +
                EventsTable.COL_ITEMID + " INTEGER, " +
                EventsTable.COL_EVENT + " text, " +
                EventsTable.COL_TIMESTAMP + " text, " +
                "FOREIGN KEY(" + EventsTable.COL_USERID + ") REFERENCES " + UserTable.TABLE + "(" + UserTable.COL_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + EventsTable.COL_INVENID + ") REFERENCES " + InventoriesTable.TABLE + "(" + InventoriesTable.COL_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + EventsTable.COL_ITEMID + ") REFERENCES " + ItemsTable.TABLE + "(" + ItemsTable.COL_ID + ") ON DELETE CASCADE" + ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + UserTable.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + InventoriesTable.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + ItemsTable.TABLE);
        db.execSQL("DROP TABLE IF EXISTS " + EventsTable.TABLE);
        onCreate(db);
    }

    // updateInventoryLastEvent Method sets the LastEvent column value in the InventoriesTable for a specified inventory id
    private void updateInventoryLastEvent(long id){
        //Replaced LocalDateTime to ensure functionality with Android 24
        String timestamp = new SimpleDateFormat("yyy-MM-dd HH:mm", Locale.getDefault()).format(new Date()); //LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(InventoriesTable.COL_LASTEVENT, timestamp);
        db.update(InventoriesTable.TABLE, values, "_id = ?",
                new String[] { Long.toString(id) });
    }

    /*
     *
     * User Related Methods
     *
     */
    // addUser Method adds an entry to the UserTable and returns the User ID, working as the create portion of CRUD
    // Currently doesn't utilize any validation for string arguments at ui level or within method
    public long addUser(String user, String pass, String name, String email, String phone){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(UserTable.COL_USERNAME, user);
        values.put(UserTable.COL_PASSWORD, pass);
        values.put(UserTable.COL_NAME, name);
        values.put(UserTable.COL_EMAIL, email);
        values.put(UserTable.COL_PHONE, phone);
        values.put(UserTable.COL_NOTIF, false);

        return db.insert(UserTable.TABLE, null, values);
    }

    // removeUser Method deletes an entry with a specified user ID from the UserTable and returns a boolean value, working as the delete portion of CRUD
    public boolean removeUser(long id){
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(UserTable.TABLE, UserTable.COL_ID + " = ?",
                new String[] { Long.toString(id) });

        return rowsDeleted > 0;
    }

    // getUserFullName Method returns the FullName value for a specific user ID from the UsersTable
    public String getUserFullName(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT " + UserTable.COL_NAME + " FROM " + UserTable.TABLE + " WHERE " +UserTable.COL_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        String name = "Unavailable";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();

        return name;
    }

    // validateUser Method retrieves the user id of a login attempt (username and password), if no match is found -1 is returned
    public long validateUser(String user, String pass){
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT " + UserTable.COL_ID + " FROM " + UserTable.TABLE + " WHERE " + UserTable.COL_USERNAME + " = ? AND " + UserTable.COL_PASSWORD + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {user, pass});
        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(0);
        }
        cursor.close();

        return userId;
    }

    // setNotifications Method sets user notification preference as a binary integer to represent a boolean value for a specified user ID in the UsersTable
    public boolean setNotifications(long id, boolean value){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(UserTable.COL_NOTIF, value ? 1 : 0);
        int rowsUpdated = db.update(UserTable.TABLE, values, "_id = ?",
                new String[] { Long.toString(id) });

        return rowsUpdated > 0;
    }

    // getNotifications Method retrieves the notifications preference for a specified user ID in the UsersTable
    public boolean getNotifications(long id){
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT " + UserTable.COL_NOTIF + " FROM " + UserTable.TABLE + " WHERE " + UserTable.COL_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        int value = 0;
        if (cursor.moveToFirst()) {
            value = cursor.getInt(0);
        }
        cursor.close();
        if (value == 1){return true;}

        return false;
    }

    // Method to find and return the phone number, as a string, associated with a User ID
    public String getPhoneNumber(long id){
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT " + UserTable.COL_PHONE + " FROM " + UserTable.TABLE + " WHERE " + UserTable.COL_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        String value = null;
        if (cursor.moveToFirst()) {
            value = cursor.getString(0);
        }
        cursor.close();

        return value;
    }

    // Placeholder method to return count of friends an account has - currently used to fill UI elements
    public String getFriendCount(long id){
        return "0";
    }


    /*
     *
     * Inventory Related Methods
     *
     */
    // addInventory Method adds an entry to the InventoriesTable and returns the inventory ID, working as the create portion of CRUD
    // Currently doesn't utilize any validation for string arguments at ui level or within method
    public long addInventory(String name,String location, String description, long id){
        String timestamp = new SimpleDateFormat("yyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(InventoriesTable.COL_NAME, name);
        values.put(InventoriesTable.COL_LASTEVENT, timestamp);
        values.put(InventoriesTable.COL_LOCATION, location);
        values.put(InventoriesTable.COL_DESCRIPTION, description);
        values.put(InventoriesTable.COL_USERID, id);
        long invenID = db.insert(InventoriesTable.TABLE, null, values);
        addEvent(id, invenID, null, "New Inventory");

        return invenID;
    }

    // removeInventory Method deletes an entry with a specified inventory ID from the InventoriesTable and returns a boolean value, working as the delete portion of CRUD
    public boolean removeInventory(long id){
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(InventoriesTable.TABLE, InventoriesTable.COL_ID + " = ?",
                new String[] { Long.toString(id) });

        return rowsDeleted > 0;
    }

    // getUserFromInventory Method retrieves the User ID of an entry in the InventoriesTable using a specified inventory ID
    public long getUserFromInventory(long id){
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT " + InventoriesTable.COL_USERID + " FROM " + InventoriesTable.TABLE + " WHERE " +InventoriesTable.COL_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        long userID = -1;
        if (cursor.moveToFirst()) {
            userID = cursor.getLong(0);
        }
        cursor.close();

        return userID;
    }

    // getUserInventoryIDs Method returns list of all inventory IDs for a specified user ID, used to set initial inventory displayed in ui
    public List<Long> getUserInventoryIDs(long id){
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT " + InventoriesTable.COL_ID + " FROM " + InventoriesTable.TABLE + " WHERE " + InventoriesTable.COL_USERID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        List<Long> idList = new ArrayList<>();
        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()){
            idList.add(cursor.getLong(0));
        }
        cursor.close();

        return idList;
    }

    // getUserInventories Method constructs and returns a list of InventoryModel objects representing inventories owned by a specified user ID, used to create the RecyclerView for the ProfileFragment
    public List<InventoryModel> getUserInventories(long id){
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM " + InventoriesTable.TABLE + " WHERE " + InventoriesTable.COL_USERID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        List<InventoryModel> items = new ArrayList<>();
        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()){
            long inventoryID = cursor.getLong(0);
            String name = cursor.getString(2);
            String location = cursor.getString(3);
            String desc = cursor.getString(4);
            String lastEvent = cursor.getString(5);
            String totalItems = getItemCount(inventoryID);

            items.add(new InventoryModel(name, totalItems, location, lastEvent, desc, inventoryID));
        }
        cursor.close();

        return items;
    }

    // getInventoryName Method retrieves the inventory name for a specified inventory ID from the InventoriesTable
    public String getInventoryName(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT " + InventoriesTable.COL_NAME + " FROM " + InventoriesTable.TABLE + " WHERE " +InventoriesTable.COL_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        String name = "Unavailable";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();

        return name;
    }

    // getItemCount Method retrieves a count of the items associated with a specified inventory ID from the ItemsTable
    public String getItemCount(long id){
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT COUNT(*) FROM " + ItemsTable.TABLE + " WHERE " +ItemsTable.COL_INVENID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        String count = "Unavailable";
        if (cursor.moveToFirst()) {
            count = cursor.getString(0);
        }
        cursor.close();

        return count;
    }

    // getLastEvent Method retrieves the last event(timestamp) for a specified inventory ID from the InventoriesTable
    public String getLastEvent(long id){
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT " + InventoriesTable.COL_LASTEVENT + " FROM " + InventoriesTable.TABLE + " WHERE " + InventoriesTable.COL_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        String timestamp = "YYYY-MM-DD";
        if (cursor.moveToFirst()) {
            timestamp = cursor.getString(0);
        }
        cursor.close();

        return timestamp;
    }

    // getAllItems Method constructs and returns a list of InventoryItemModel objects for a specified inventory ID, used to create GridView for the InventoryFragment
    public List<InventoryItemModel> getAllItems(long id){
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM " + ItemsTable.TABLE + " WHERE " + ItemsTable.COL_INVENID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        List<InventoryItemModel> items = new ArrayList<>();
        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()){
            long itemID = cursor.getLong(0);
            String name = cursor.getString(2);
            String quantity = cursor.getString(3);

            items.add(new InventoryItemModel(name, quantity, itemID));
        }
        cursor.close();

        return items;
    }


    /*
    *
    * Item Related Methods
    *
    */
    // addItem Method adds an entry to the ItemsTable and returns the item ID, working as the create portion of CRUD
    // Currently doesn't utilize any validation for string arguments at ui level or within method
    public long addItem(String name, String quantity, String description, String price, long id){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(ItemsTable.COL_ITEMNAME, name);
        values.put(ItemsTable.COL_QUANTITY, quantity);
        values.put(ItemsTable.COL_DESCRIPTION, description);
        values.put(ItemsTable.COL_PRICE, price);
        values.put(ItemsTable.COL_INVENID, id);

        long itemID = db.insert(ItemsTable.TABLE, null, values);
        updateInventoryLastEvent(id);
        addEvent(getUserFromInventory(id), id, itemID, "New Item");

        return itemID;
    }


    // removeItem Method deletes an entry with a specified item ID from the ItemsTable and returns a boolean value, working as the delete portion of CRUD
    public boolean removeItem(long id){
        SQLiteDatabase db = this.getWritableDatabase();
        updateInventoryLastEvent(getInventoryFromItem(id));
        int rowsDeleted = db.delete(ItemsTable.TABLE, ItemsTable.COL_ID + " = ?",
                new String[] { Long.toString(id) });

        return rowsDeleted > 0;
    }

    // getItemName Method returns the ItemName value for a specific item ID from the ItemsTable
    public String getItemName(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT " + ItemsTable.COL_ITEMNAME + " FROM " + ItemsTable.TABLE + " WHERE " +ItemsTable.COL_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        String name = "Unavailable";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();

        return name;
    }

    // setItemQuantity Method sets the quantity of an entry specified by an item ID and returns a boolean to represent completion
    // Method also identifies low quantity and creates and event to trigger an SMS Notification
    public boolean setItemQuantity(long id, String quantity){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(ItemsTable.COL_QUANTITY, quantity);
        int rowsUpdated = db.update(ItemsTable.TABLE, values, "_id = ?",
                new String[] { Long.toString(id) });

        updateInventoryLastEvent(getInventoryFromItem(id));
        if (Integer.parseInt(quantity) == 0){
            long invenID = getInventoryFromItem(id);
            addEvent(getUserFromInventory(invenID), invenID, id, "Quantity At Zero");
        }

        return rowsUpdated > 0;
    }

    // getInventoryFromItem Method retrieves the inventory name for a specified item ID
    public long getInventoryFromItem(long id){
        SQLiteDatabase db = getReadableDatabase();
        String sql = "SELECT " + ItemsTable.COL_INVENID + " FROM " + ItemsTable.TABLE + " WHERE " +ItemsTable.COL_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        long invenID = -1;
        if (cursor.moveToFirst()) {
            invenID = cursor.getLong(0);
        }
        cursor.close();

        return invenID;
    }


    /*
     *
     * Event Related Methods
     *
     */
    // addEvent Method adds an entry to the EventsTable and returns the event ID, working as the create portion of CRUD
    // Method uses Long for itemID to allow for null values when an event is related to an inventory rather than an item, needed for EventsFragment RecyclerView
    public long addEvent(long userID, long invenID, Long itemID, String event){
        String timestamp = new SimpleDateFormat("yyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(EventsTable.COL_USERID, userID);
        values.put(EventsTable.COL_INVENID, invenID);
        values.put(EventsTable.COL_EVENT, event);
        values.put(EventsTable.COL_TIMESTAMP, timestamp);
        if (itemID == null){
            values.putNull(EventsTable.COL_ITEMID);
        }else{
            values.put(EventsTable.COL_ITEMID, itemID);
        }
        if ("Quantity At Zero".equals(event)){
            String message = String.format("Item: %s is out of stock.", getItemName(itemID));
            sendSMSNotif(userID, message);
        }

        return db.insert(EventsTable.TABLE, null, values);
    }

    //removeEvent Method deletes an entry with a specified event ID from the EventsTable and returns a boolean value, working as the delete portion of CRUD
    public boolean removeEvent(long id){
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(EventsTable.TABLE, EventsTable.COL_ID + " = ?",
                new String[] { Long.toString(id) });

        return rowsDeleted > 0;
    }

    // getUserEvents Method retrieves a list of EventsModel objects representing events associated by a specified user ID, used to create the RecyclerView for the EventsFragment
    public List<EventsModel> getUserEvents(long id){
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM " + EventsTable.TABLE + " WHERE " + EventsTable.COL_USERID + " = ? ORDER BY " + EventsTable.COL_ID + " DESC";
        Cursor cursor = db.rawQuery(sql, new String[] {Long.toString(id)});
        List<EventsModel> items = new ArrayList<>();
        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext()){
            long eventID = cursor.getLong(0);
            long invenID = cursor.getLong(2);
            Long itemID;
            if (cursor.isNull(3)){
                itemID = null;
            }else{
                itemID = cursor.getLong(3);
            }
            String event = cursor.getString(4);
            String timestamp = cursor.getString(5);

            if (itemID == null){
                items.add(new EventsModel(eventID,
                        getInventoryName(invenID),
                        "",
                        event,
                        timestamp));
            }
            else{
                items.add(new EventsModel(eventID,
                        getInventoryName(invenID),
                        getItemName(itemID),
                        event,
                        timestamp));
            }
        }
        cursor.close();

        return items;
    }

    // sendSMSNotif Method checks notification preference of user ID and sends SMS message phone number saved for a user ID
    private void sendSMSNotif(long id, String message){
        boolean notifPref = getNotifications(id);
        // Ensure SMS messaging isn't attempted if user hasn't or didn't grant permission
        if (notifPref){
            SmsManager smsManager = SmsManager.getDefault();
            // Use phone number given during account creation
            String phoneNumber = getPhoneNumber(id);
            smsManager.sendTextMessage(phoneNumber,null, message, null, null);
        }
    }
}
