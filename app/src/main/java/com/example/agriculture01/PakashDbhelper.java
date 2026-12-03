package com.example.agriculture01;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class PakashDbhelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "UserDB.db";

    public static final String TABLE_NAME = "users";
    public static final String COL_EMAIL = "email";
    public static final String COL_PHONE = "phone";
    public static final String COL_PASSWORD = "password";
    public static final String COL_PROFILE = "profile_image";

    public static final String VIDEO_TABLE = "videos";
    public static final String V_ID = "id";
    public static final String V_USERNAME = "username";
    public static final String V_URI = "videoUri";
    public static final String V_TITLE = "title";
    public static final String V_SONG = "songName";
    public static final String V_ARTIST = "artistName";
    public static final String V_TYPE = "type";
    public static final String V_CATEGORY = "category";
    public static final String V_STICKER_X = "stickerX";
    public static final String V_STICKER_Y = "stickerY";
    public static final String V_MUSIC_ID = "musicId";
    public static final String V_MUSIC_COVER = "musicCover";
    public static final String V_MUSIC_START = "musicStartTime";
    public static final String V_MUSIC_DURATION = "musicDuration";
    public static final String V_STICKER_SCALE = "stickerScale";

    public static final String MUSIC_TABLE = "music";
    public static final String M_ID = "id";
    public static final String M_TITLE = "title";
    public static final String M_ARTIST = "artist";
    public static final String M_ALBUM = "album";
    public static final String M_COVER = "coverImageUri";
    public static final String M_AUDIO = "audioUri";
    public static final String M_DURATION = "duration";
    public static final String M_GENRE = "genre";
    public static final String M_TRENDING = "isTrending";
    public static final String M_CREATED = "createdAt";

    public static final String FAVORITE_TABLE = "favorite_music";
    public static final String USAGE_TABLE = "music_usage";

    public static final String LIKE_TABLE = "likes";
    public static final String PRODUCT_TABLE = "products";
    public static final String LOCATION_TABLE = "locations";

    public PakashDbhelper(Context context) {
        super(context, DATABASE_NAME, null, 17);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT, phone TEXT, password TEXT, profile_image TEXT)");
        db.execSQL("CREATE TABLE videos (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT, videoUri TEXT, title TEXT, songName TEXT, artistName TEXT, type TEXT, category TEXT, stickerX REAL, stickerY REAL, musicId INTEGER, musicCover TEXT, musicStartTime INTEGER, musicDuration INTEGER, stickerScale REAL)");
        db.execSQL("CREATE TABLE likes (id INTEGER PRIMARY KEY AUTOINCREMENT, video_id INTEGER, username TEXT)");
        db.execSQL("CREATE TABLE comments (id INTEGER PRIMARY KEY AUTOINCREMENT, video_id INTEGER, username TEXT, comment TEXT, createdAt TEXT)");
        db.execSQL("CREATE TABLE shares (id INTEGER PRIMARY KEY AUTOINCREMENT, video_id INTEGER, createdAt TEXT)");
        db.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, price TEXT, category TEXT, imageUrl TEXT, sellerEmail TEXT, description TEXT, location TEXT)");
        db.execSQL("CREATE TABLE locations (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, type TEXT, latitude REAL, longitude REAL, description TEXT)");
        db.execSQL("CREATE TABLE music (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, artist TEXT, album TEXT, coverImageUri TEXT, audioUri TEXT, duration INTEGER, genre TEXT, isTrending INTEGER, createdAt TEXT)");
        db.execSQL("CREATE TABLE favorite_music (id INTEGER PRIMARY KEY AUTOINCREMENT, userEmail TEXT, musicId INTEGER, createdAt TEXT)");
        db.execSQL("CREATE TABLE music_usage (id INTEGER PRIMARY KEY AUTOINCREMENT, musicId INTEGER, videoId INTEGER, userEmail TEXT, createdAt TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS status (id INTEGER PRIMARY KEY AUTOINCREMENT, userEmail TEXT, filePath TEXT, type TEXT, createdAt TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS follows (id INTEGER PRIMARY KEY AUTOINCREMENT, follower TEXT, followed_user TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 9) {
            db.execSQL("CREATE TABLE IF NOT EXISTS products (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, price TEXT, category TEXT, imageUrl TEXT, sellerEmail TEXT, description TEXT, location TEXT)");
        }
        if (oldVersion < 10) {
            try {
                db.execSQL("ALTER TABLE products ADD COLUMN description TEXT");
                db.execSQL("ALTER TABLE products ADD COLUMN location TEXT");
            } catch (Exception e) {}
        }
        if (oldVersion < 11) {
            db.execSQL("CREATE TABLE IF NOT EXISTS locations (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, type TEXT, latitude REAL, longitude REAL, description TEXT)");
        }
        if (oldVersion < 12) {
            try {
                db.execSQL("ALTER TABLE videos ADD COLUMN songName TEXT");
                db.execSQL("ALTER TABLE videos ADD COLUMN artistName TEXT");
                db.execSQL("ALTER TABLE videos ADD COLUMN stickerX REAL DEFAULT 0");
                db.execSQL("ALTER TABLE videos ADD COLUMN stickerY REAL DEFAULT 0");
            } catch (Exception e) {}
        }
        if (oldVersion < 13) {
            try {
                db.execSQL("CREATE TABLE IF NOT EXISTS music (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, artist TEXT, album TEXT, coverImageUri TEXT, audioUri TEXT, duration INTEGER, genre TEXT, isTrending INTEGER, createdAt TEXT)");
                db.execSQL("CREATE TABLE IF NOT EXISTS favorite_music (id INTEGER PRIMARY KEY AUTOINCREMENT, userEmail TEXT, musicId INTEGER, createdAt TEXT)");
                db.execSQL("CREATE TABLE IF NOT EXISTS music_usage (id INTEGER PRIMARY KEY AUTOINCREMENT, musicId INTEGER, videoId INTEGER, userEmail TEXT, createdAt TEXT)");
                
                db.execSQL("ALTER TABLE videos ADD COLUMN musicId INTEGER DEFAULT -1");
                db.execSQL("ALTER TABLE videos ADD COLUMN musicCover TEXT");
                db.execSQL("ALTER TABLE videos ADD COLUMN musicStartTime INTEGER DEFAULT 0");
                db.execSQL("ALTER TABLE videos ADD COLUMN musicDuration INTEGER DEFAULT 0");
                db.execSQL("ALTER TABLE videos ADD COLUMN stickerScale REAL DEFAULT 1.0");
            } catch (Exception e) {}
        }
        if (oldVersion < 14) {
            try {
                db.execSQL("CREATE TABLE IF NOT EXISTS comments (id INTEGER PRIMARY KEY AUTOINCREMENT, video_id INTEGER, username TEXT, comment TEXT, createdAt TEXT)");
            } catch (Exception e) {}
        }
        if (oldVersion < 15) {
            try {
                db.execSQL("CREATE TABLE IF NOT EXISTS status (id INTEGER PRIMARY KEY AUTOINCREMENT, userEmail TEXT, filePath TEXT, type TEXT, createdAt TEXT)");
            } catch (Exception e) {}
        }
        if (oldVersion < 16) {
            try {
                db.execSQL("CREATE TABLE IF NOT EXISTS follows (id INTEGER PRIMARY KEY AUTOINCREMENT, follower TEXT, followed_user TEXT)");
            } catch (Exception e) {}
        }
        if (oldVersion < 17) {
            try {
                db.execSQL("CREATE TABLE IF NOT EXISTS shares (id INTEGER PRIMARY KEY AUTOINCREMENT, video_id INTEGER, createdAt TEXT)");
            } catch (Exception e) {}
        }
    }

    // --- Status Methods ---
    public boolean insertStatus(String userEmail, String filePath, String type) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("userEmail", userEmail);
        cv.put("filePath", filePath);
        cv.put("type", type);
        cv.put("createdAt", String.valueOf(System.currentTimeMillis()));
        return db.insert("status", null, cv) != -1;
    }

    public Cursor getStatus() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM status ORDER BY id DESC", null);
    }

    public Cursor getUserStatus(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        if (email == null || email.isEmpty()) {
            return db.rawQuery("SELECT * FROM status ORDER BY id DESC", null);
        }
        return db.rawQuery("SELECT * FROM status WHERE userEmail=? ORDER BY id DESC", new String[]{email});
    }

    public boolean deleteStatus(int statusId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("status", "id=?", new String[]{String.valueOf(statusId)}) > 0;
    }

    // --- Profile Image Methods ---
    public boolean updateProfileImage(String email, String imageUri) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_PROFILE, imageUri);
        return db.update(TABLE_NAME, cv, "email=?", new String[]{email}) > 0;
    }

    public String getProfileImage(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT profile_image FROM users WHERE email=?", new String[]{email});
        String uri = null;
        if (cursor.moveToFirst()) {
            uri = cursor.getString(0);
        }
        cursor.close();
        return uri;
    }

    // --- Video Methods ---
    public int insertVideo(String username, String uri, String title, String type, String category, int musicId, String songName, String artistName, String musicCover) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(V_USERNAME, username);
        cv.put(V_URI, uri);
        cv.put(V_TITLE, title);
        cv.put(V_TYPE, type);
        cv.put(V_CATEGORY, category);
        cv.put(V_SONG, songName != null ? songName : "Original Sound");
        cv.put(V_ARTIST, artistName != null ? artistName : username);
        cv.put(V_STICKER_X, 100f);
        cv.put(V_STICKER_Y, 100f);
        cv.put(V_MUSIC_ID, musicId);
        cv.put(V_MUSIC_COVER, musicCover);
        cv.put(V_STICKER_SCALE, 1.0f);
        long id = db.insert(VIDEO_TABLE, null, cv);
        return (int) id;
    }

    public void insertVideo(String username, String uri, String title, String type, String category) {
        insertVideo(username, uri, title, type, category, -1, null, null, null);
    }

    public List<VideoModel> getAllVideos() {
        List<VideoModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM videos", null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String username = cursor.getString(1);
                String videoUri = cursor.getString(2);
                String title = cursor.getString(3);
                String song = cursor.getString(4);
                String artist = cursor.getString(5);
                String type = cursor.getString(6);
                String category = cursor.getString(7);
                float sx = cursor.getFloat(8);
                float sy = cursor.getFloat(9);
                int mid = cursor.getInt(10);
                String mCover = cursor.getString(11);
                int mStart = cursor.getInt(12);
                int mDur = cursor.getInt(13);
                float scale = cursor.getFloat(14);
                
                list.add(new VideoModel(id, username, title, song, artist, type, videoUri, 0, 0, category, sx, sy, mid, mCover, mStart, mDur, scale));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public List<VideoModel> getVideosByCategory(String categoryName) {
        List<VideoModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM videos WHERE category=?", new String[]{categoryName});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String username = cursor.getString(1);
                String videoUri = cursor.getString(2);
                String title = cursor.getString(3);
                String song = cursor.getString(4);
                String artist = cursor.getString(5);
                String type = cursor.getString(6);
                String category = cursor.getString(7);
                float sx = cursor.getFloat(8);
                float sy = cursor.getFloat(9);
                int mid = cursor.getInt(10);
                String mCover = cursor.getString(11);
                int mStart = cursor.getInt(12);
                int mDur = cursor.getInt(13);
                float scale = cursor.getFloat(14);
                
                list.add(new VideoModel(id, username, title, song, artist, type, videoUri, 0, 0, category, sx, sy, mid, mCover, mStart, mDur, scale));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public List<VideoModel> getVideosByMusicId(int musicId) {
        List<VideoModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM videos WHERE musicId=?", new String[]{String.valueOf(musicId)});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String username = cursor.getString(1);
                String videoUri = cursor.getString(2);
                String title = cursor.getString(3);
                String song = cursor.getString(4);
                String artist = cursor.getString(5);
                String type = cursor.getString(6);
                String category = cursor.getString(7);
                float sx = cursor.getFloat(8);
                float sy = cursor.getFloat(9);
                int mid = cursor.getInt(10);
                String mCover = cursor.getString(11);
                int mStart = cursor.getInt(12);
                int mDur = cursor.getInt(13);
                float scale = cursor.getFloat(14);
                list.add(new VideoModel(id, username, title, song, artist, type, videoUri, 0, 0, category, sx, sy, mid, mCover, mStart, mDur, scale));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public void updateVideoMusic(int id, int musicId, String song, String artist, String cover) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(V_MUSIC_ID, musicId);
        cv.put(V_SONG, song);
        cv.put(V_ARTIST, artist);
        cv.put(V_MUSIC_COVER, cover);
        db.update(VIDEO_TABLE, cv, V_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void updateStickerPosition(int id, float x, float y, float scale) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(V_STICKER_X, x);
        cv.put(V_STICKER_Y, y);
        cv.put(V_STICKER_SCALE, scale);
        db.update(VIDEO_TABLE, cv, V_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void deleteVideo(String uri) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(VIDEO_TABLE, V_URI + "=?", new String[]{uri});
    }

    public void deleteVideoById(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(VIDEO_TABLE, V_ID + "=?", new String[]{String.valueOf(id)});
    }

    public void deleteAllVideos() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(VIDEO_TABLE, null, null);
    }

    // --- Comment Methods ---
    public boolean addComment(int videoId, String username, String commentText) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("video_id", videoId);
        cv.put("username", username);
        cv.put("comment", commentText);
        cv.put("createdAt", String.valueOf(System.currentTimeMillis()));
        return db.insert("comments", null, cv) != -1;
    }

    public List<CommentModel> getCommentsForVideo(int videoId) {
        List<CommentModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, video_id, username, comment, createdAt FROM comments WHERE video_id=? ORDER BY id DESC", new String[]{String.valueOf(videoId)});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                int vId = cursor.getInt(1);
                String uName = cursor.getString(2);
                String cText = cursor.getString(3);
                String time = cursor.getString(4);
                list.add(new CommentModel(id, vId, uName, cText, time));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public int getCommentCount(int videoId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM comments WHERE video_id=?", new String[]{String.valueOf(videoId)});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public boolean deleteComment(int commentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("comments", "id=?", new String[]{String.valueOf(commentId)}) > 0;
    }

    // --- Share Methods ---
    public boolean addShare(int videoId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("video_id", videoId);
        cv.put("createdAt", String.valueOf(System.currentTimeMillis()));
        return db.insert("shares", null, cv) != -1;
    }

    public int getShareCount(int videoId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM shares WHERE video_id=?", new String[]{String.valueOf(videoId)});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    // --- Like Methods ---
    public boolean addLike(int videoId, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("video_id", videoId);
        cv.put("username", username);
        return db.insert(LIKE_TABLE, null, cv) != -1;
    }

    public void removeLike(int videoId, String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(LIKE_TABLE, "video_id=? AND username=?", new String[]{String.valueOf(videoId), username});
    }

    public boolean isLiked(int videoId, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM likes WHERE video_id=? AND username=?", new String[]{String.valueOf(videoId), username});
        boolean liked = cursor.getCount() > 0;
        cursor.close();
        return liked;
    }

    public int getLikesCount(int videoId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM likes WHERE video_id=?", new String[]{String.valueOf(videoId)});
        int count = 0;
        if (cursor.moveToFirst()) count = cursor.getInt(0);
        cursor.close();
        return count;
    }

    // --- Music Methods ---
    public void insertMusic(MusicModel m) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(M_TITLE, m.getTitle());
        cv.put(M_ARTIST, m.getArtist());
        cv.put(M_ALBUM, m.getAlbum());
        cv.put(M_COVER, m.getCoverUri());
        cv.put(M_AUDIO, m.getMusicUri());
        cv.put(M_DURATION, m.getDuration());
        cv.put(M_GENRE, m.getGenre());
        cv.put(M_TRENDING, m.getIsTrending());
        cv.put(M_CREATED, String.valueOf(System.currentTimeMillis()));
        db.insert(MUSIC_TABLE, null, cv);
    }

    public List<MusicModel> getAllMusic() {
        List<MusicModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM music", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new MusicModel(
                        cursor.getInt(0), cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4), cursor.getString(5),
                        "All", cursor.getString(7), cursor.getInt(6), cursor.getInt(8)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<MusicModel> searchMusic(String query) {
        List<MusicModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT * FROM music WHERE title LIKE ? OR artist LIKE ? OR album LIKE ?";
        String[] args = new String[]{"%" + query + "%", "%" + query + "%", "%" + query + "%"};
        Cursor cursor = db.rawQuery(sql, args);
        if (cursor.moveToFirst()) {
            do {
                list.add(new MusicModel(
                        cursor.getInt(0), cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4), cursor.getString(5),
                        "All", cursor.getString(7), cursor.getInt(6), cursor.getInt(8)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<MusicModel> getTrendingMusic() {
        List<MusicModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT m.*, COUNT(u.id) as usage_count " +
                     "FROM music m " +
                     "LEFT JOIN music_usage u ON m.id = u.musicId " +
                     "GROUP BY m.id " +
                     "ORDER BY usage_count DESC, m.isTrending DESC " +
                     "LIMIT 20";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new MusicModel(
                        cursor.getInt(0), cursor.getString(1), cursor.getString(2),
                        cursor.getString(3), cursor.getString(4), cursor.getString(5),
                        "Trending", cursor.getString(7), cursor.getInt(6), cursor.getInt(8)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void recordMusicUsage(int musicId, int videoId, String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("musicId", musicId);
        cv.put("videoId", videoId);
        cv.put("userEmail", email);
        cv.put("createdAt", String.valueOf(System.currentTimeMillis()));
        db.insert(USAGE_TABLE, null, cv);
    }

    public void toggleFavorite(String email, int musicId) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (isMusicFavorite(email, musicId)) {
            db.delete(FAVORITE_TABLE, "userEmail=? AND musicId=?", new String[]{email, String.valueOf(musicId)});
        } else {
            ContentValues cv = new ContentValues();
            cv.put("userEmail", email);
            cv.put("musicId", musicId);
            cv.put("createdAt", String.valueOf(System.currentTimeMillis()));
            db.insert(FAVORITE_TABLE, null, cv);
        }
    }

    public boolean isMusicFavorite(String email, int musicId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM favorite_music WHERE userEmail=? AND musicId=?", new String[]{email, String.valueOf(musicId)});
        boolean fav = cursor.getCount() > 0;
        cursor.close();
        return fav;
    }

    // --- User Methods ---
    public String getUserPhone(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT phone FROM users WHERE email=?", new String[]{email});
        String phone = null;
        if (cursor.moveToFirst()) {
            phone = cursor.getString(0);
        }
        cursor.close();
        return phone;
    }

    public boolean checkuser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE email=? AND password=?", new String[]{email, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE email=?", new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean registerUser(String email, String phone, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EMAIL, email);
        values.put(COL_PHONE, phone);
        values.put(COL_PASSWORD, password);
        return db.insert(TABLE_NAME, null, values) != -1;
    }

    // --- Marketplace Methods ---
    public void insertProduct(String name, String price, String category, String imageUrl, String sellerEmail, String description, String location) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("price", price);
        cv.put("category", category);
        cv.put("imageUrl", imageUrl);
        cv.put("sellerEmail", sellerEmail);
        cv.put("description", description);
        cv.put("location", location);
        db.insert("products", null, cv);
    }

    public List<ProductModel> getAllProducts() {
        List<ProductModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM products", null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(new ProductModel(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getString(6),
                    cursor.getString(7)
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    // --- Location Methods ---
    public void insertLocation(String name, String type, double lat, double lon, String desc) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("type", type);
        cv.put("latitude", lat);
        cv.put("longitude", lon);
        cv.put("description", desc);
        db.insert("locations", null, cv);
    }

    public List<LocationModel> getAllLocations() {
        List<LocationModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM locations", null);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(new LocationModel(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getDouble(3),
                    cursor.getDouble(4),
                    cursor.getString(5)
                ));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    // --- Follow Methods ---
    public boolean addFollow(String follower, String followedUser) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("follower", follower);
        cv.put("followed_user", followedUser);
        return db.insert("follows", null, cv) != -1;
    }

    public void removeFollow(String follower, String followedUser) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("follows", "(follower=? OR follower=?) AND (followed_user=? OR followed_user=?)",
                new String[]{follower, follower.contains("@") ? follower.split("@")[0] : follower,
                        followedUser, followedUser.contains("@") ? followedUser.split("@")[0] : followedUser});
    }

    public boolean isFollowing(String follower, String followedUser) {
        SQLiteDatabase db = this.getReadableDatabase();
        String f1 = follower;
        String f2 = follower.contains("@") ? follower.split("@")[0] : follower;
        String u1 = followedUser;
        String u2 = followedUser.contains("@") ? followedUser.split("@")[0] : followedUser;
        Cursor cursor = db.rawQuery("SELECT * FROM follows WHERE (follower=? OR follower=?) AND (followed_user=? OR followed_user=?)",
                new String[]{f1, f2, u1, u2});
        boolean followingStatus = cursor.getCount() > 0;
        cursor.close();
        return followingStatus;
    }

    public int getFollowersCount(String email) {
        if (email == null || email.isEmpty()) return 0;
        String usernameOnly = email.contains("@") ? email.split("@")[0] : email;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(DISTINCT follower) FROM follows WHERE followed_user=? OR followed_user=? OR followed_user=?",
                new String[]{email, usernameOnly, "@" + usernameOnly});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getFollowingCount(String email) {
        if (email == null || email.isEmpty()) return 0;
        String usernameOnly = email.contains("@") ? email.split("@")[0] : email;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(DISTINCT followed_user) FROM follows WHERE follower=? OR follower=? OR follower=?",
                new String[]{email, usernameOnly, "@" + usernameOnly});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public List<String> getFollowersList(String email) {
        List<String> list = new ArrayList<>();
        if (email == null || email.isEmpty()) return list;
        String usernameOnly = email.contains("@") ? email.split("@")[0] : email;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT follower FROM follows WHERE followed_user=? OR followed_user=? OR followed_user=?",
                new String[]{email, usernameOnly, "@" + usernameOnly});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(cursor.getString(0));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public List<String> getFollowingList(String email) {
        List<String> list = new ArrayList<>();
        if (email == null || email.isEmpty()) return list;
        String usernameOnly = email.contains("@") ? email.split("@")[0] : email;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT followed_user FROM follows WHERE follower=? OR follower=? OR follower=?",
                new String[]{email, usernameOnly, "@" + usernameOnly});
        if (cursor != null && cursor.moveToFirst()) {
            do {
                list.add(cursor.getString(0));
            } while (cursor.moveToNext());
            cursor.close();
        }
        return list;
    }

    public int getUserPostsCount(String email) {
        if (email == null || email.isEmpty()) return 0;
        String usernameOnly = email.contains("@") ? email.split("@")[0] : email;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM videos WHERE username=? OR username=? OR username=?",
                new String[]{email, usernameOnly, "@" + usernameOnly});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }
}