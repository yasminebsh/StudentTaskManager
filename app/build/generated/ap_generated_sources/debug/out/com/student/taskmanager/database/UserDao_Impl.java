package com.student.taskmanager.database;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.student.taskmanager.models.User;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation"})
public final class UserDao_Impl implements UserDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<User> __insertionAdapterOfUser;

  private final EntityDeletionOrUpdateAdapter<User> __deletionAdapterOfUser;

  private final EntityDeletionOrUpdateAdapter<User> __updateAdapterOfUser;

  public UserDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfUser = new EntityInsertionAdapter<User>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `users` (`id`,`fullName`,`email`,`password`,`studentId`,`university`,`fieldOfStudy`,`profileImagePath`,`binomeName`,`binomeEmail`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final User entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getFullName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getFullName());
        }
        if (entity.getEmail() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getEmail());
        }
        if (entity.getPassword() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getPassword());
        }
        if (entity.getStudentId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getStudentId());
        }
        if (entity.getUniversity() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getUniversity());
        }
        if (entity.getFieldOfStudy() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getFieldOfStudy());
        }
        if (entity.getProfileImagePath() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getProfileImagePath());
        }
        if (entity.getBinomeName() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getBinomeName());
        }
        if (entity.getBinomeEmail() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getBinomeEmail());
        }
        statement.bindLong(11, entity.getCreatedAt());
      }
    };
    this.__deletionAdapterOfUser = new EntityDeletionOrUpdateAdapter<User>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `users` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final User entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfUser = new EntityDeletionOrUpdateAdapter<User>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `users` SET `id` = ?,`fullName` = ?,`email` = ?,`password` = ?,`studentId` = ?,`university` = ?,`fieldOfStudy` = ?,`profileImagePath` = ?,`binomeName` = ?,`binomeEmail` = ?,`createdAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final User entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getFullName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getFullName());
        }
        if (entity.getEmail() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getEmail());
        }
        if (entity.getPassword() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getPassword());
        }
        if (entity.getStudentId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getStudentId());
        }
        if (entity.getUniversity() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getUniversity());
        }
        if (entity.getFieldOfStudy() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getFieldOfStudy());
        }
        if (entity.getProfileImagePath() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getProfileImagePath());
        }
        if (entity.getBinomeName() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getBinomeName());
        }
        if (entity.getBinomeEmail() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getBinomeEmail());
        }
        statement.bindLong(11, entity.getCreatedAt());
        statement.bindLong(12, entity.getId());
      }
    };
  }

  @Override
  public long insertUser(final User user) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfUser.insertAndReturnId(user);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteUser(final User user) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfUser.handle(user);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateUser(final User user) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfUser.handle(user);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public User getUserByEmail(final String email) {
    final String _sql = "SELECT * FROM users WHERE email = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (email == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, email);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "fullName");
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final int _cursorIndexOfPassword = CursorUtil.getColumnIndexOrThrow(_cursor, "password");
      final int _cursorIndexOfStudentId = CursorUtil.getColumnIndexOrThrow(_cursor, "studentId");
      final int _cursorIndexOfUniversity = CursorUtil.getColumnIndexOrThrow(_cursor, "university");
      final int _cursorIndexOfFieldOfStudy = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldOfStudy");
      final int _cursorIndexOfProfileImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "profileImagePath");
      final int _cursorIndexOfBinomeName = CursorUtil.getColumnIndexOrThrow(_cursor, "binomeName");
      final int _cursorIndexOfBinomeEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "binomeEmail");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final User _result;
      if (_cursor.moveToFirst()) {
        _result = new User();
        final int _tmpId;
        _tmpId = _cursor.getInt(_cursorIndexOfId);
        _result.setId(_tmpId);
        final String _tmpFullName;
        if (_cursor.isNull(_cursorIndexOfFullName)) {
          _tmpFullName = null;
        } else {
          _tmpFullName = _cursor.getString(_cursorIndexOfFullName);
        }
        _result.setFullName(_tmpFullName);
        final String _tmpEmail;
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _tmpEmail = null;
        } else {
          _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
        }
        _result.setEmail(_tmpEmail);
        final String _tmpPassword;
        if (_cursor.isNull(_cursorIndexOfPassword)) {
          _tmpPassword = null;
        } else {
          _tmpPassword = _cursor.getString(_cursorIndexOfPassword);
        }
        _result.setPassword(_tmpPassword);
        final String _tmpStudentId;
        if (_cursor.isNull(_cursorIndexOfStudentId)) {
          _tmpStudentId = null;
        } else {
          _tmpStudentId = _cursor.getString(_cursorIndexOfStudentId);
        }
        _result.setStudentId(_tmpStudentId);
        final String _tmpUniversity;
        if (_cursor.isNull(_cursorIndexOfUniversity)) {
          _tmpUniversity = null;
        } else {
          _tmpUniversity = _cursor.getString(_cursorIndexOfUniversity);
        }
        _result.setUniversity(_tmpUniversity);
        final String _tmpFieldOfStudy;
        if (_cursor.isNull(_cursorIndexOfFieldOfStudy)) {
          _tmpFieldOfStudy = null;
        } else {
          _tmpFieldOfStudy = _cursor.getString(_cursorIndexOfFieldOfStudy);
        }
        _result.setFieldOfStudy(_tmpFieldOfStudy);
        final String _tmpProfileImagePath;
        if (_cursor.isNull(_cursorIndexOfProfileImagePath)) {
          _tmpProfileImagePath = null;
        } else {
          _tmpProfileImagePath = _cursor.getString(_cursorIndexOfProfileImagePath);
        }
        _result.setProfileImagePath(_tmpProfileImagePath);
        final String _tmpBinomeName;
        if (_cursor.isNull(_cursorIndexOfBinomeName)) {
          _tmpBinomeName = null;
        } else {
          _tmpBinomeName = _cursor.getString(_cursorIndexOfBinomeName);
        }
        _result.setBinomeName(_tmpBinomeName);
        final String _tmpBinomeEmail;
        if (_cursor.isNull(_cursorIndexOfBinomeEmail)) {
          _tmpBinomeEmail = null;
        } else {
          _tmpBinomeEmail = _cursor.getString(_cursorIndexOfBinomeEmail);
        }
        _result.setBinomeEmail(_tmpBinomeEmail);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.setCreatedAt(_tmpCreatedAt);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public User login(final String email, final String password) {
    final String _sql = "SELECT * FROM users WHERE email = ? AND password = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (email == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, email);
    }
    _argIndex = 2;
    if (password == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, password);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "fullName");
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final int _cursorIndexOfPassword = CursorUtil.getColumnIndexOrThrow(_cursor, "password");
      final int _cursorIndexOfStudentId = CursorUtil.getColumnIndexOrThrow(_cursor, "studentId");
      final int _cursorIndexOfUniversity = CursorUtil.getColumnIndexOrThrow(_cursor, "university");
      final int _cursorIndexOfFieldOfStudy = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldOfStudy");
      final int _cursorIndexOfProfileImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "profileImagePath");
      final int _cursorIndexOfBinomeName = CursorUtil.getColumnIndexOrThrow(_cursor, "binomeName");
      final int _cursorIndexOfBinomeEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "binomeEmail");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final User _result;
      if (_cursor.moveToFirst()) {
        _result = new User();
        final int _tmpId;
        _tmpId = _cursor.getInt(_cursorIndexOfId);
        _result.setId(_tmpId);
        final String _tmpFullName;
        if (_cursor.isNull(_cursorIndexOfFullName)) {
          _tmpFullName = null;
        } else {
          _tmpFullName = _cursor.getString(_cursorIndexOfFullName);
        }
        _result.setFullName(_tmpFullName);
        final String _tmpEmail;
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _tmpEmail = null;
        } else {
          _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
        }
        _result.setEmail(_tmpEmail);
        final String _tmpPassword;
        if (_cursor.isNull(_cursorIndexOfPassword)) {
          _tmpPassword = null;
        } else {
          _tmpPassword = _cursor.getString(_cursorIndexOfPassword);
        }
        _result.setPassword(_tmpPassword);
        final String _tmpStudentId;
        if (_cursor.isNull(_cursorIndexOfStudentId)) {
          _tmpStudentId = null;
        } else {
          _tmpStudentId = _cursor.getString(_cursorIndexOfStudentId);
        }
        _result.setStudentId(_tmpStudentId);
        final String _tmpUniversity;
        if (_cursor.isNull(_cursorIndexOfUniversity)) {
          _tmpUniversity = null;
        } else {
          _tmpUniversity = _cursor.getString(_cursorIndexOfUniversity);
        }
        _result.setUniversity(_tmpUniversity);
        final String _tmpFieldOfStudy;
        if (_cursor.isNull(_cursorIndexOfFieldOfStudy)) {
          _tmpFieldOfStudy = null;
        } else {
          _tmpFieldOfStudy = _cursor.getString(_cursorIndexOfFieldOfStudy);
        }
        _result.setFieldOfStudy(_tmpFieldOfStudy);
        final String _tmpProfileImagePath;
        if (_cursor.isNull(_cursorIndexOfProfileImagePath)) {
          _tmpProfileImagePath = null;
        } else {
          _tmpProfileImagePath = _cursor.getString(_cursorIndexOfProfileImagePath);
        }
        _result.setProfileImagePath(_tmpProfileImagePath);
        final String _tmpBinomeName;
        if (_cursor.isNull(_cursorIndexOfBinomeName)) {
          _tmpBinomeName = null;
        } else {
          _tmpBinomeName = _cursor.getString(_cursorIndexOfBinomeName);
        }
        _result.setBinomeName(_tmpBinomeName);
        final String _tmpBinomeEmail;
        if (_cursor.isNull(_cursorIndexOfBinomeEmail)) {
          _tmpBinomeEmail = null;
        } else {
          _tmpBinomeEmail = _cursor.getString(_cursorIndexOfBinomeEmail);
        }
        _result.setBinomeEmail(_tmpBinomeEmail);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.setCreatedAt(_tmpCreatedAt);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public User getUserById(final int userId) {
    final String _sql = "SELECT * FROM users WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfFullName = CursorUtil.getColumnIndexOrThrow(_cursor, "fullName");
      final int _cursorIndexOfEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "email");
      final int _cursorIndexOfPassword = CursorUtil.getColumnIndexOrThrow(_cursor, "password");
      final int _cursorIndexOfStudentId = CursorUtil.getColumnIndexOrThrow(_cursor, "studentId");
      final int _cursorIndexOfUniversity = CursorUtil.getColumnIndexOrThrow(_cursor, "university");
      final int _cursorIndexOfFieldOfStudy = CursorUtil.getColumnIndexOrThrow(_cursor, "fieldOfStudy");
      final int _cursorIndexOfProfileImagePath = CursorUtil.getColumnIndexOrThrow(_cursor, "profileImagePath");
      final int _cursorIndexOfBinomeName = CursorUtil.getColumnIndexOrThrow(_cursor, "binomeName");
      final int _cursorIndexOfBinomeEmail = CursorUtil.getColumnIndexOrThrow(_cursor, "binomeEmail");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final User _result;
      if (_cursor.moveToFirst()) {
        _result = new User();
        final int _tmpId;
        _tmpId = _cursor.getInt(_cursorIndexOfId);
        _result.setId(_tmpId);
        final String _tmpFullName;
        if (_cursor.isNull(_cursorIndexOfFullName)) {
          _tmpFullName = null;
        } else {
          _tmpFullName = _cursor.getString(_cursorIndexOfFullName);
        }
        _result.setFullName(_tmpFullName);
        final String _tmpEmail;
        if (_cursor.isNull(_cursorIndexOfEmail)) {
          _tmpEmail = null;
        } else {
          _tmpEmail = _cursor.getString(_cursorIndexOfEmail);
        }
        _result.setEmail(_tmpEmail);
        final String _tmpPassword;
        if (_cursor.isNull(_cursorIndexOfPassword)) {
          _tmpPassword = null;
        } else {
          _tmpPassword = _cursor.getString(_cursorIndexOfPassword);
        }
        _result.setPassword(_tmpPassword);
        final String _tmpStudentId;
        if (_cursor.isNull(_cursorIndexOfStudentId)) {
          _tmpStudentId = null;
        } else {
          _tmpStudentId = _cursor.getString(_cursorIndexOfStudentId);
        }
        _result.setStudentId(_tmpStudentId);
        final String _tmpUniversity;
        if (_cursor.isNull(_cursorIndexOfUniversity)) {
          _tmpUniversity = null;
        } else {
          _tmpUniversity = _cursor.getString(_cursorIndexOfUniversity);
        }
        _result.setUniversity(_tmpUniversity);
        final String _tmpFieldOfStudy;
        if (_cursor.isNull(_cursorIndexOfFieldOfStudy)) {
          _tmpFieldOfStudy = null;
        } else {
          _tmpFieldOfStudy = _cursor.getString(_cursorIndexOfFieldOfStudy);
        }
        _result.setFieldOfStudy(_tmpFieldOfStudy);
        final String _tmpProfileImagePath;
        if (_cursor.isNull(_cursorIndexOfProfileImagePath)) {
          _tmpProfileImagePath = null;
        } else {
          _tmpProfileImagePath = _cursor.getString(_cursorIndexOfProfileImagePath);
        }
        _result.setProfileImagePath(_tmpProfileImagePath);
        final String _tmpBinomeName;
        if (_cursor.isNull(_cursorIndexOfBinomeName)) {
          _tmpBinomeName = null;
        } else {
          _tmpBinomeName = _cursor.getString(_cursorIndexOfBinomeName);
        }
        _result.setBinomeName(_tmpBinomeName);
        final String _tmpBinomeEmail;
        if (_cursor.isNull(_cursorIndexOfBinomeEmail)) {
          _tmpBinomeEmail = null;
        } else {
          _tmpBinomeEmail = _cursor.getString(_cursorIndexOfBinomeEmail);
        }
        _result.setBinomeEmail(_tmpBinomeEmail);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.setCreatedAt(_tmpCreatedAt);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int emailExists(final String email) {
    final String _sql = "SELECT COUNT(*) FROM users WHERE email = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (email == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, email);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
