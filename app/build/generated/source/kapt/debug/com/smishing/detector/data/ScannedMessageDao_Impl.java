package com.smishing.detector.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ScannedMessageDao_Impl implements ScannedMessageDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ScannedMessage> __insertionAdapterOfScannedMessage;

  private final EntityDeletionOrUpdateAdapter<ScannedMessage> __deletionAdapterOfScannedMessage;

  private final EntityDeletionOrUpdateAdapter<ScannedMessage> __updateAdapterOfScannedMessage;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  private final SharedSQLiteStatement __preparedStmtOfMarkAsRead;

  private final SharedSQLiteStatement __preparedStmtOfUpdateQuarantine;

  private final SharedSQLiteStatement __preparedStmtOfDeleteOlderThan;

  public ScannedMessageDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfScannedMessage = new EntityInsertionAdapter<ScannedMessage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `scanned_messages` (`id`,`sender`,`messageBody`,`isScam`,`confidence`,`timestamp`,`isRead`,`isQuarantined`,`detectedLanguage`,`contactName`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ScannedMessage entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getSender() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getSender());
        }
        if (entity.getMessageBody() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getMessageBody());
        }
        final int _tmp = entity.isScam() ? 1 : 0;
        statement.bindLong(4, _tmp);
        statement.bindDouble(5, entity.getConfidence());
        statement.bindLong(6, entity.getTimestamp());
        final int _tmp_1 = entity.isRead() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        final int _tmp_2 = entity.isQuarantined() ? 1 : 0;
        statement.bindLong(8, _tmp_2);
        if (entity.getDetectedLanguage() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getDetectedLanguage());
        }
        if (entity.getContactName() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getContactName());
        }
      }
    };
    this.__deletionAdapterOfScannedMessage = new EntityDeletionOrUpdateAdapter<ScannedMessage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `scanned_messages` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ScannedMessage entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfScannedMessage = new EntityDeletionOrUpdateAdapter<ScannedMessage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `scanned_messages` SET `id` = ?,`sender` = ?,`messageBody` = ?,`isScam` = ?,`confidence` = ?,`timestamp` = ?,`isRead` = ?,`isQuarantined` = ?,`detectedLanguage` = ?,`contactName` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ScannedMessage entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getSender() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getSender());
        }
        if (entity.getMessageBody() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getMessageBody());
        }
        final int _tmp = entity.isScam() ? 1 : 0;
        statement.bindLong(4, _tmp);
        statement.bindDouble(5, entity.getConfidence());
        statement.bindLong(6, entity.getTimestamp());
        final int _tmp_1 = entity.isRead() ? 1 : 0;
        statement.bindLong(7, _tmp_1);
        final int _tmp_2 = entity.isQuarantined() ? 1 : 0;
        statement.bindLong(8, _tmp_2);
        if (entity.getDetectedLanguage() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getDetectedLanguage());
        }
        if (entity.getContactName() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getContactName());
        }
        statement.bindLong(11, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM scanned_messages";
        return _query;
      }
    };
    this.__preparedStmtOfMarkAsRead = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE scanned_messages SET isRead = 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateQuarantine = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE scanned_messages SET isQuarantined = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteOlderThan = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM scanned_messages WHERE timestamp < ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final ScannedMessage message, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfScannedMessage.insertAndReturnId(message);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final ScannedMessage message, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfScannedMessage.handle(message);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final ScannedMessage message, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfScannedMessage.handle(message);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markAsRead(final int id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkAsRead.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfMarkAsRead.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateQuarantine(final int id, final boolean quarantined,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateQuarantine.acquire();
        int _argIndex = 1;
        final int _tmp = quarantined ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateQuarantine.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteOlderThan(final long before, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteOlderThan.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, before);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteOlderThan.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<ScannedMessage>> getAllMessages() {
    final String _sql = "SELECT * FROM scanned_messages ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<List<ScannedMessage>>() {
      @Override
      @NonNull
      public List<ScannedMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessageBody = CursorUtil.getColumnIndexOrThrow(_cursor, "messageBody");
          final int _cursorIndexOfIsScam = CursorUtil.getColumnIndexOrThrow(_cursor, "isScam");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "isRead");
          final int _cursorIndexOfIsQuarantined = CursorUtil.getColumnIndexOrThrow(_cursor, "isQuarantined");
          final int _cursorIndexOfDetectedLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "detectedLanguage");
          final int _cursorIndexOfContactName = CursorUtil.getColumnIndexOrThrow(_cursor, "contactName");
          final List<ScannedMessage> _result = new ArrayList<ScannedMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScannedMessage _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpMessageBody;
            if (_cursor.isNull(_cursorIndexOfMessageBody)) {
              _tmpMessageBody = null;
            } else {
              _tmpMessageBody = _cursor.getString(_cursorIndexOfMessageBody);
            }
            final boolean _tmpIsScam;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsScam);
            _tmpIsScam = _tmp != 0;
            final float _tmpConfidence;
            _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsRead;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRead);
            _tmpIsRead = _tmp_1 != 0;
            final boolean _tmpIsQuarantined;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsQuarantined);
            _tmpIsQuarantined = _tmp_2 != 0;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final String _tmpContactName;
            if (_cursor.isNull(_cursorIndexOfContactName)) {
              _tmpContactName = null;
            } else {
              _tmpContactName = _cursor.getString(_cursorIndexOfContactName);
            }
            _item = new ScannedMessage(_tmpId,_tmpSender,_tmpMessageBody,_tmpIsScam,_tmpConfidence,_tmpTimestamp,_tmpIsRead,_tmpIsQuarantined,_tmpDetectedLanguage,_tmpContactName);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ScannedMessage>> getScamMessages() {
    final String _sql = "SELECT * FROM scanned_messages WHERE isScam = 1 ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<List<ScannedMessage>>() {
      @Override
      @NonNull
      public List<ScannedMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessageBody = CursorUtil.getColumnIndexOrThrow(_cursor, "messageBody");
          final int _cursorIndexOfIsScam = CursorUtil.getColumnIndexOrThrow(_cursor, "isScam");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "isRead");
          final int _cursorIndexOfIsQuarantined = CursorUtil.getColumnIndexOrThrow(_cursor, "isQuarantined");
          final int _cursorIndexOfDetectedLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "detectedLanguage");
          final int _cursorIndexOfContactName = CursorUtil.getColumnIndexOrThrow(_cursor, "contactName");
          final List<ScannedMessage> _result = new ArrayList<ScannedMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScannedMessage _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpMessageBody;
            if (_cursor.isNull(_cursorIndexOfMessageBody)) {
              _tmpMessageBody = null;
            } else {
              _tmpMessageBody = _cursor.getString(_cursorIndexOfMessageBody);
            }
            final boolean _tmpIsScam;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsScam);
            _tmpIsScam = _tmp != 0;
            final float _tmpConfidence;
            _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsRead;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRead);
            _tmpIsRead = _tmp_1 != 0;
            final boolean _tmpIsQuarantined;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsQuarantined);
            _tmpIsQuarantined = _tmp_2 != 0;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final String _tmpContactName;
            if (_cursor.isNull(_cursorIndexOfContactName)) {
              _tmpContactName = null;
            } else {
              _tmpContactName = _cursor.getString(_cursorIndexOfContactName);
            }
            _item = new ScannedMessage(_tmpId,_tmpSender,_tmpMessageBody,_tmpIsScam,_tmpConfidence,_tmpTimestamp,_tmpIsRead,_tmpIsQuarantined,_tmpDetectedLanguage,_tmpContactName);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ScannedMessage>> getSafeMessages() {
    final String _sql = "SELECT * FROM scanned_messages WHERE isScam = 0 ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<List<ScannedMessage>>() {
      @Override
      @NonNull
      public List<ScannedMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessageBody = CursorUtil.getColumnIndexOrThrow(_cursor, "messageBody");
          final int _cursorIndexOfIsScam = CursorUtil.getColumnIndexOrThrow(_cursor, "isScam");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "isRead");
          final int _cursorIndexOfIsQuarantined = CursorUtil.getColumnIndexOrThrow(_cursor, "isQuarantined");
          final int _cursorIndexOfDetectedLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "detectedLanguage");
          final int _cursorIndexOfContactName = CursorUtil.getColumnIndexOrThrow(_cursor, "contactName");
          final List<ScannedMessage> _result = new ArrayList<ScannedMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScannedMessage _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpMessageBody;
            if (_cursor.isNull(_cursorIndexOfMessageBody)) {
              _tmpMessageBody = null;
            } else {
              _tmpMessageBody = _cursor.getString(_cursorIndexOfMessageBody);
            }
            final boolean _tmpIsScam;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsScam);
            _tmpIsScam = _tmp != 0;
            final float _tmpConfidence;
            _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsRead;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRead);
            _tmpIsRead = _tmp_1 != 0;
            final boolean _tmpIsQuarantined;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsQuarantined);
            _tmpIsQuarantined = _tmp_2 != 0;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final String _tmpContactName;
            if (_cursor.isNull(_cursorIndexOfContactName)) {
              _tmpContactName = null;
            } else {
              _tmpContactName = _cursor.getString(_cursorIndexOfContactName);
            }
            _item = new ScannedMessage(_tmpId,_tmpSender,_tmpMessageBody,_tmpIsScam,_tmpConfidence,_tmpTimestamp,_tmpIsRead,_tmpIsQuarantined,_tmpDetectedLanguage,_tmpContactName);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ScannedMessage>> getQuarantinedMessages() {
    final String _sql = "SELECT * FROM scanned_messages WHERE isQuarantined = 1 ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<List<ScannedMessage>>() {
      @Override
      @NonNull
      public List<ScannedMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessageBody = CursorUtil.getColumnIndexOrThrow(_cursor, "messageBody");
          final int _cursorIndexOfIsScam = CursorUtil.getColumnIndexOrThrow(_cursor, "isScam");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "isRead");
          final int _cursorIndexOfIsQuarantined = CursorUtil.getColumnIndexOrThrow(_cursor, "isQuarantined");
          final int _cursorIndexOfDetectedLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "detectedLanguage");
          final int _cursorIndexOfContactName = CursorUtil.getColumnIndexOrThrow(_cursor, "contactName");
          final List<ScannedMessage> _result = new ArrayList<ScannedMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScannedMessage _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpMessageBody;
            if (_cursor.isNull(_cursorIndexOfMessageBody)) {
              _tmpMessageBody = null;
            } else {
              _tmpMessageBody = _cursor.getString(_cursorIndexOfMessageBody);
            }
            final boolean _tmpIsScam;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsScam);
            _tmpIsScam = _tmp != 0;
            final float _tmpConfidence;
            _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsRead;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRead);
            _tmpIsRead = _tmp_1 != 0;
            final boolean _tmpIsQuarantined;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsQuarantined);
            _tmpIsQuarantined = _tmp_2 != 0;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final String _tmpContactName;
            if (_cursor.isNull(_cursorIndexOfContactName)) {
              _tmpContactName = null;
            } else {
              _tmpContactName = _cursor.getString(_cursorIndexOfContactName);
            }
            _item = new ScannedMessage(_tmpId,_tmpSender,_tmpMessageBody,_tmpIsScam,_tmpConfidence,_tmpTimestamp,_tmpIsRead,_tmpIsQuarantined,_tmpDetectedLanguage,_tmpContactName);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ScannedMessage>> searchMessages(final String query) {
    final String _sql = "SELECT * FROM scanned_messages WHERE (sender LIKE '%' || ? || '%' OR messageBody LIKE '%' || ? || '%') ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    _argIndex = 2;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<List<ScannedMessage>>() {
      @Override
      @NonNull
      public List<ScannedMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessageBody = CursorUtil.getColumnIndexOrThrow(_cursor, "messageBody");
          final int _cursorIndexOfIsScam = CursorUtil.getColumnIndexOrThrow(_cursor, "isScam");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "isRead");
          final int _cursorIndexOfIsQuarantined = CursorUtil.getColumnIndexOrThrow(_cursor, "isQuarantined");
          final int _cursorIndexOfDetectedLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "detectedLanguage");
          final int _cursorIndexOfContactName = CursorUtil.getColumnIndexOrThrow(_cursor, "contactName");
          final List<ScannedMessage> _result = new ArrayList<ScannedMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScannedMessage _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpMessageBody;
            if (_cursor.isNull(_cursorIndexOfMessageBody)) {
              _tmpMessageBody = null;
            } else {
              _tmpMessageBody = _cursor.getString(_cursorIndexOfMessageBody);
            }
            final boolean _tmpIsScam;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsScam);
            _tmpIsScam = _tmp != 0;
            final float _tmpConfidence;
            _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsRead;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRead);
            _tmpIsRead = _tmp_1 != 0;
            final boolean _tmpIsQuarantined;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsQuarantined);
            _tmpIsQuarantined = _tmp_2 != 0;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final String _tmpContactName;
            if (_cursor.isNull(_cursorIndexOfContactName)) {
              _tmpContactName = null;
            } else {
              _tmpContactName = _cursor.getString(_cursorIndexOfContactName);
            }
            _item = new ScannedMessage(_tmpId,_tmpSender,_tmpMessageBody,_tmpIsScam,_tmpConfidence,_tmpTimestamp,_tmpIsRead,_tmpIsQuarantined,_tmpDetectedLanguage,_tmpContactName);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ScannedMessage>> searchScamMessages(final String query) {
    final String _sql = "SELECT * FROM scanned_messages WHERE isScam = 1 AND (sender LIKE '%' || ? || '%' OR messageBody LIKE '%' || ? || '%') ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    _argIndex = 2;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<List<ScannedMessage>>() {
      @Override
      @NonNull
      public List<ScannedMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessageBody = CursorUtil.getColumnIndexOrThrow(_cursor, "messageBody");
          final int _cursorIndexOfIsScam = CursorUtil.getColumnIndexOrThrow(_cursor, "isScam");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "isRead");
          final int _cursorIndexOfIsQuarantined = CursorUtil.getColumnIndexOrThrow(_cursor, "isQuarantined");
          final int _cursorIndexOfDetectedLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "detectedLanguage");
          final int _cursorIndexOfContactName = CursorUtil.getColumnIndexOrThrow(_cursor, "contactName");
          final List<ScannedMessage> _result = new ArrayList<ScannedMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScannedMessage _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpMessageBody;
            if (_cursor.isNull(_cursorIndexOfMessageBody)) {
              _tmpMessageBody = null;
            } else {
              _tmpMessageBody = _cursor.getString(_cursorIndexOfMessageBody);
            }
            final boolean _tmpIsScam;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsScam);
            _tmpIsScam = _tmp != 0;
            final float _tmpConfidence;
            _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsRead;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRead);
            _tmpIsRead = _tmp_1 != 0;
            final boolean _tmpIsQuarantined;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsQuarantined);
            _tmpIsQuarantined = _tmp_2 != 0;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final String _tmpContactName;
            if (_cursor.isNull(_cursorIndexOfContactName)) {
              _tmpContactName = null;
            } else {
              _tmpContactName = _cursor.getString(_cursorIndexOfContactName);
            }
            _item = new ScannedMessage(_tmpId,_tmpSender,_tmpMessageBody,_tmpIsScam,_tmpConfidence,_tmpTimestamp,_tmpIsRead,_tmpIsQuarantined,_tmpDetectedLanguage,_tmpContactName);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ScannedMessage>> searchSafeMessages(final String query) {
    final String _sql = "SELECT * FROM scanned_messages WHERE isScam = 0 AND (sender LIKE '%' || ? || '%' OR messageBody LIKE '%' || ? || '%') ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    _argIndex = 2;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<List<ScannedMessage>>() {
      @Override
      @NonNull
      public List<ScannedMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessageBody = CursorUtil.getColumnIndexOrThrow(_cursor, "messageBody");
          final int _cursorIndexOfIsScam = CursorUtil.getColumnIndexOrThrow(_cursor, "isScam");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "isRead");
          final int _cursorIndexOfIsQuarantined = CursorUtil.getColumnIndexOrThrow(_cursor, "isQuarantined");
          final int _cursorIndexOfDetectedLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "detectedLanguage");
          final int _cursorIndexOfContactName = CursorUtil.getColumnIndexOrThrow(_cursor, "contactName");
          final List<ScannedMessage> _result = new ArrayList<ScannedMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScannedMessage _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpMessageBody;
            if (_cursor.isNull(_cursorIndexOfMessageBody)) {
              _tmpMessageBody = null;
            } else {
              _tmpMessageBody = _cursor.getString(_cursorIndexOfMessageBody);
            }
            final boolean _tmpIsScam;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsScam);
            _tmpIsScam = _tmp != 0;
            final float _tmpConfidence;
            _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsRead;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRead);
            _tmpIsRead = _tmp_1 != 0;
            final boolean _tmpIsQuarantined;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsQuarantined);
            _tmpIsQuarantined = _tmp_2 != 0;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final String _tmpContactName;
            if (_cursor.isNull(_cursorIndexOfContactName)) {
              _tmpContactName = null;
            } else {
              _tmpContactName = _cursor.getString(_cursorIndexOfContactName);
            }
            _item = new ScannedMessage(_tmpId,_tmpSender,_tmpMessageBody,_tmpIsScam,_tmpConfidence,_tmpTimestamp,_tmpIsRead,_tmpIsQuarantined,_tmpDetectedLanguage,_tmpContactName);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<ScannedMessage>> searchQuarantinedMessages(final String query) {
    final String _sql = "SELECT * FROM scanned_messages WHERE isQuarantined = 1 AND (sender LIKE '%' || ? || '%' OR messageBody LIKE '%' || ? || '%') ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    _argIndex = 2;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<List<ScannedMessage>>() {
      @Override
      @NonNull
      public List<ScannedMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessageBody = CursorUtil.getColumnIndexOrThrow(_cursor, "messageBody");
          final int _cursorIndexOfIsScam = CursorUtil.getColumnIndexOrThrow(_cursor, "isScam");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "isRead");
          final int _cursorIndexOfIsQuarantined = CursorUtil.getColumnIndexOrThrow(_cursor, "isQuarantined");
          final int _cursorIndexOfDetectedLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "detectedLanguage");
          final int _cursorIndexOfContactName = CursorUtil.getColumnIndexOrThrow(_cursor, "contactName");
          final List<ScannedMessage> _result = new ArrayList<ScannedMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScannedMessage _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpMessageBody;
            if (_cursor.isNull(_cursorIndexOfMessageBody)) {
              _tmpMessageBody = null;
            } else {
              _tmpMessageBody = _cursor.getString(_cursorIndexOfMessageBody);
            }
            final boolean _tmpIsScam;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsScam);
            _tmpIsScam = _tmp != 0;
            final float _tmpConfidence;
            _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsRead;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRead);
            _tmpIsRead = _tmp_1 != 0;
            final boolean _tmpIsQuarantined;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsQuarantined);
            _tmpIsQuarantined = _tmp_2 != 0;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final String _tmpContactName;
            if (_cursor.isNull(_cursorIndexOfContactName)) {
              _tmpContactName = null;
            } else {
              _tmpContactName = _cursor.getString(_cursorIndexOfContactName);
            }
            _item = new ScannedMessage(_tmpId,_tmpSender,_tmpMessageBody,_tmpIsScam,_tmpConfidence,_tmpTimestamp,_tmpIsRead,_tmpIsQuarantined,_tmpDetectedLanguage,_tmpContactName);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getById(final int id, final Continuation<? super ScannedMessage> $completion) {
    final String _sql = "SELECT * FROM scanned_messages WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ScannedMessage>() {
      @Override
      @Nullable
      public ScannedMessage call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessageBody = CursorUtil.getColumnIndexOrThrow(_cursor, "messageBody");
          final int _cursorIndexOfIsScam = CursorUtil.getColumnIndexOrThrow(_cursor, "isScam");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "isRead");
          final int _cursorIndexOfIsQuarantined = CursorUtil.getColumnIndexOrThrow(_cursor, "isQuarantined");
          final int _cursorIndexOfDetectedLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "detectedLanguage");
          final int _cursorIndexOfContactName = CursorUtil.getColumnIndexOrThrow(_cursor, "contactName");
          final ScannedMessage _result;
          if (_cursor.moveToFirst()) {
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpMessageBody;
            if (_cursor.isNull(_cursorIndexOfMessageBody)) {
              _tmpMessageBody = null;
            } else {
              _tmpMessageBody = _cursor.getString(_cursorIndexOfMessageBody);
            }
            final boolean _tmpIsScam;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsScam);
            _tmpIsScam = _tmp != 0;
            final float _tmpConfidence;
            _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsRead;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRead);
            _tmpIsRead = _tmp_1 != 0;
            final boolean _tmpIsQuarantined;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsQuarantined);
            _tmpIsQuarantined = _tmp_2 != 0;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final String _tmpContactName;
            if (_cursor.isNull(_cursorIndexOfContactName)) {
              _tmpContactName = null;
            } else {
              _tmpContactName = _cursor.getString(_cursorIndexOfContactName);
            }
            _result = new ScannedMessage(_tmpId,_tmpSender,_tmpMessageBody,_tmpIsScam,_tmpConfidence,_tmpTimestamp,_tmpIsRead,_tmpIsQuarantined,_tmpDetectedLanguage,_tmpContactName);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<Integer> getScamCount() {
    final String _sql = "SELECT COUNT(*) FROM scanned_messages WHERE isScam = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Integer> getTotalCount() {
    final String _sql = "SELECT COUNT(*) FROM scanned_messages";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Integer> getSafeCount() {
    final String _sql = "SELECT COUNT(*) FROM scanned_messages WHERE isScam = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<Integer> getQuarantinedCount() {
    final String _sql = "SELECT COUNT(*) FROM scanned_messages WHERE isQuarantined = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"scanned_messages"}, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getMessagesSince(final long since,
      final Continuation<? super List<ScannedMessage>> $completion) {
    final String _sql = "SELECT * FROM scanned_messages WHERE timestamp >= ? ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, since);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ScannedMessage>>() {
      @Override
      @NonNull
      public List<ScannedMessage> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSender = CursorUtil.getColumnIndexOrThrow(_cursor, "sender");
          final int _cursorIndexOfMessageBody = CursorUtil.getColumnIndexOrThrow(_cursor, "messageBody");
          final int _cursorIndexOfIsScam = CursorUtil.getColumnIndexOrThrow(_cursor, "isScam");
          final int _cursorIndexOfConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "confidence");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfIsRead = CursorUtil.getColumnIndexOrThrow(_cursor, "isRead");
          final int _cursorIndexOfIsQuarantined = CursorUtil.getColumnIndexOrThrow(_cursor, "isQuarantined");
          final int _cursorIndexOfDetectedLanguage = CursorUtil.getColumnIndexOrThrow(_cursor, "detectedLanguage");
          final int _cursorIndexOfContactName = CursorUtil.getColumnIndexOrThrow(_cursor, "contactName");
          final List<ScannedMessage> _result = new ArrayList<ScannedMessage>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScannedMessage _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpSender;
            if (_cursor.isNull(_cursorIndexOfSender)) {
              _tmpSender = null;
            } else {
              _tmpSender = _cursor.getString(_cursorIndexOfSender);
            }
            final String _tmpMessageBody;
            if (_cursor.isNull(_cursorIndexOfMessageBody)) {
              _tmpMessageBody = null;
            } else {
              _tmpMessageBody = _cursor.getString(_cursorIndexOfMessageBody);
            }
            final boolean _tmpIsScam;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsScam);
            _tmpIsScam = _tmp != 0;
            final float _tmpConfidence;
            _tmpConfidence = _cursor.getFloat(_cursorIndexOfConfidence);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final boolean _tmpIsRead;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRead);
            _tmpIsRead = _tmp_1 != 0;
            final boolean _tmpIsQuarantined;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsQuarantined);
            _tmpIsQuarantined = _tmp_2 != 0;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final String _tmpContactName;
            if (_cursor.isNull(_cursorIndexOfContactName)) {
              _tmpContactName = null;
            } else {
              _tmpContactName = _cursor.getString(_cursorIndexOfContactName);
            }
            _item = new ScannedMessage(_tmpId,_tmpSender,_tmpMessageBody,_tmpIsScam,_tmpConfidence,_tmpTimestamp,_tmpIsRead,_tmpIsQuarantined,_tmpDetectedLanguage,_tmpContactName);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getScamCountSince(final long since,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM scanned_messages WHERE isScam = 1 AND timestamp >= ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, since);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getTotalCountSince(final long since,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM scanned_messages WHERE timestamp >= ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, since);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getSafeCountSince(final long since,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM scanned_messages WHERE isScam = 0 AND timestamp >= ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, since);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getQuarantinedCountSince(final long since,
      final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM scanned_messages WHERE isQuarantined = 1 AND timestamp >= ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, since);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp;
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getLanguageBreakdownSince(final long since,
      final Continuation<? super List<LanguageCount>> $completion) {
    final String _sql = "SELECT detectedLanguage, COUNT(*) as count FROM scanned_messages WHERE timestamp >= ? GROUP BY detectedLanguage";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, since);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<LanguageCount>>() {
      @Override
      @NonNull
      public List<LanguageCount> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfDetectedLanguage = 0;
          final int _cursorIndexOfCount = 1;
          final List<LanguageCount> _result = new ArrayList<LanguageCount>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final LanguageCount _item;
            final String _tmpDetectedLanguage;
            if (_cursor.isNull(_cursorIndexOfDetectedLanguage)) {
              _tmpDetectedLanguage = null;
            } else {
              _tmpDetectedLanguage = _cursor.getString(_cursorIndexOfDetectedLanguage);
            }
            final int _tmpCount;
            _tmpCount = _cursor.getInt(_cursorIndexOfCount);
            _item = new LanguageCount(_tmpDetectedLanguage,_tmpCount);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
