package com.todoo.app.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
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
public final class TodoDao_Impl implements TodoDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TodoEntity> __insertionAdapterOfTodoEntity;

  private final EntityDeletionOrUpdateAdapter<TodoEntity> __updateAdapterOfTodoEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public TodoDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTodoEntity = new EntityInsertionAdapter<TodoEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `todos` (`id`,`title`,`isDone`,`createdAt`,`modifiedAt`,`repeatInterval`,`repeatUnit`,`repeatConfiguredAt`,`lastRepeatedAt`,`reminderAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TodoEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        final int _tmp = entity.isDone() ? 1 : 0;
        statement.bindLong(3, _tmp);
        statement.bindLong(4, entity.getCreatedAt());
        statement.bindLong(5, entity.getModifiedAt());
        if (entity.getRepeatInterval() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getRepeatInterval());
        }
        if (entity.getRepeatUnit() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getRepeatUnit());
        }
        if (entity.getRepeatConfiguredAt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getRepeatConfiguredAt());
        }
        if (entity.getLastRepeatedAt() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getLastRepeatedAt());
        }
        if (entity.getReminderAt() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getReminderAt());
        }
      }
    };
    this.__updateAdapterOfTodoEntity = new EntityDeletionOrUpdateAdapter<TodoEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `todos` SET `id` = ?,`title` = ?,`isDone` = ?,`createdAt` = ?,`modifiedAt` = ?,`repeatInterval` = ?,`repeatUnit` = ?,`repeatConfiguredAt` = ?,`lastRepeatedAt` = ?,`reminderAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TodoEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        final int _tmp = entity.isDone() ? 1 : 0;
        statement.bindLong(3, _tmp);
        statement.bindLong(4, entity.getCreatedAt());
        statement.bindLong(5, entity.getModifiedAt());
        if (entity.getRepeatInterval() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getRepeatInterval());
        }
        if (entity.getRepeatUnit() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getRepeatUnit());
        }
        if (entity.getRepeatConfiguredAt() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getRepeatConfiguredAt());
        }
        if (entity.getLastRepeatedAt() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getLastRepeatedAt());
        }
        if (entity.getReminderAt() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getReminderAt());
        }
        statement.bindLong(11, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM todos WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final TodoEntity todo, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfTodoEntity.insertAndReturnId(todo);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final TodoEntity todo, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfTodoEntity.handle(todo);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteById(final long id, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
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
          __preparedStmtOfDeleteById.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TodoEntity>> observeActive() {
    final String _sql = "SELECT * FROM todos WHERE isDone = 0 ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"todos"}, new Callable<List<TodoEntity>>() {
      @Override
      @NonNull
      public List<TodoEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfIsDone = CursorUtil.getColumnIndexOrThrow(_cursor, "isDone");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfModifiedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "modifiedAt");
          final int _cursorIndexOfRepeatInterval = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatInterval");
          final int _cursorIndexOfRepeatUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatUnit");
          final int _cursorIndexOfRepeatConfiguredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatConfiguredAt");
          final int _cursorIndexOfLastRepeatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastRepeatedAt");
          final int _cursorIndexOfReminderAt = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderAt");
          final List<TodoEntity> _result = new ArrayList<TodoEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TodoEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final boolean _tmpIsDone;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDone);
            _tmpIsDone = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpModifiedAt;
            _tmpModifiedAt = _cursor.getLong(_cursorIndexOfModifiedAt);
            final Integer _tmpRepeatInterval;
            if (_cursor.isNull(_cursorIndexOfRepeatInterval)) {
              _tmpRepeatInterval = null;
            } else {
              _tmpRepeatInterval = _cursor.getInt(_cursorIndexOfRepeatInterval);
            }
            final String _tmpRepeatUnit;
            if (_cursor.isNull(_cursorIndexOfRepeatUnit)) {
              _tmpRepeatUnit = null;
            } else {
              _tmpRepeatUnit = _cursor.getString(_cursorIndexOfRepeatUnit);
            }
            final Long _tmpRepeatConfiguredAt;
            if (_cursor.isNull(_cursorIndexOfRepeatConfiguredAt)) {
              _tmpRepeatConfiguredAt = null;
            } else {
              _tmpRepeatConfiguredAt = _cursor.getLong(_cursorIndexOfRepeatConfiguredAt);
            }
            final Long _tmpLastRepeatedAt;
            if (_cursor.isNull(_cursorIndexOfLastRepeatedAt)) {
              _tmpLastRepeatedAt = null;
            } else {
              _tmpLastRepeatedAt = _cursor.getLong(_cursorIndexOfLastRepeatedAt);
            }
            final Long _tmpReminderAt;
            if (_cursor.isNull(_cursorIndexOfReminderAt)) {
              _tmpReminderAt = null;
            } else {
              _tmpReminderAt = _cursor.getLong(_cursorIndexOfReminderAt);
            }
            _item = new TodoEntity(_tmpId,_tmpTitle,_tmpIsDone,_tmpCreatedAt,_tmpModifiedAt,_tmpRepeatInterval,_tmpRepeatUnit,_tmpRepeatConfiguredAt,_tmpLastRepeatedAt,_tmpReminderAt);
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
  public Flow<List<TodoEntity>> observeDone() {
    final String _sql = "SELECT * FROM todos WHERE isDone = 1 ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"todos"}, new Callable<List<TodoEntity>>() {
      @Override
      @NonNull
      public List<TodoEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfIsDone = CursorUtil.getColumnIndexOrThrow(_cursor, "isDone");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfModifiedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "modifiedAt");
          final int _cursorIndexOfRepeatInterval = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatInterval");
          final int _cursorIndexOfRepeatUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatUnit");
          final int _cursorIndexOfRepeatConfiguredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatConfiguredAt");
          final int _cursorIndexOfLastRepeatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastRepeatedAt");
          final int _cursorIndexOfReminderAt = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderAt");
          final List<TodoEntity> _result = new ArrayList<TodoEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TodoEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final boolean _tmpIsDone;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDone);
            _tmpIsDone = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpModifiedAt;
            _tmpModifiedAt = _cursor.getLong(_cursorIndexOfModifiedAt);
            final Integer _tmpRepeatInterval;
            if (_cursor.isNull(_cursorIndexOfRepeatInterval)) {
              _tmpRepeatInterval = null;
            } else {
              _tmpRepeatInterval = _cursor.getInt(_cursorIndexOfRepeatInterval);
            }
            final String _tmpRepeatUnit;
            if (_cursor.isNull(_cursorIndexOfRepeatUnit)) {
              _tmpRepeatUnit = null;
            } else {
              _tmpRepeatUnit = _cursor.getString(_cursorIndexOfRepeatUnit);
            }
            final Long _tmpRepeatConfiguredAt;
            if (_cursor.isNull(_cursorIndexOfRepeatConfiguredAt)) {
              _tmpRepeatConfiguredAt = null;
            } else {
              _tmpRepeatConfiguredAt = _cursor.getLong(_cursorIndexOfRepeatConfiguredAt);
            }
            final Long _tmpLastRepeatedAt;
            if (_cursor.isNull(_cursorIndexOfLastRepeatedAt)) {
              _tmpLastRepeatedAt = null;
            } else {
              _tmpLastRepeatedAt = _cursor.getLong(_cursorIndexOfLastRepeatedAt);
            }
            final Long _tmpReminderAt;
            if (_cursor.isNull(_cursorIndexOfReminderAt)) {
              _tmpReminderAt = null;
            } else {
              _tmpReminderAt = _cursor.getLong(_cursorIndexOfReminderAt);
            }
            _item = new TodoEntity(_tmpId,_tmpTitle,_tmpIsDone,_tmpCreatedAt,_tmpModifiedAt,_tmpRepeatInterval,_tmpRepeatUnit,_tmpRepeatConfiguredAt,_tmpLastRepeatedAt,_tmpReminderAt);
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
  public Object getRepeatTemplates(final Continuation<? super List<TodoEntity>> $completion) {
    final String _sql = "SELECT * FROM todos WHERE repeatInterval IS NOT NULL AND repeatUnit IS NOT NULL";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TodoEntity>>() {
      @Override
      @NonNull
      public List<TodoEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfIsDone = CursorUtil.getColumnIndexOrThrow(_cursor, "isDone");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfModifiedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "modifiedAt");
          final int _cursorIndexOfRepeatInterval = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatInterval");
          final int _cursorIndexOfRepeatUnit = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatUnit");
          final int _cursorIndexOfRepeatConfiguredAt = CursorUtil.getColumnIndexOrThrow(_cursor, "repeatConfiguredAt");
          final int _cursorIndexOfLastRepeatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastRepeatedAt");
          final int _cursorIndexOfReminderAt = CursorUtil.getColumnIndexOrThrow(_cursor, "reminderAt");
          final List<TodoEntity> _result = new ArrayList<TodoEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TodoEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final boolean _tmpIsDone;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDone);
            _tmpIsDone = _tmp != 0;
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            final long _tmpModifiedAt;
            _tmpModifiedAt = _cursor.getLong(_cursorIndexOfModifiedAt);
            final Integer _tmpRepeatInterval;
            if (_cursor.isNull(_cursorIndexOfRepeatInterval)) {
              _tmpRepeatInterval = null;
            } else {
              _tmpRepeatInterval = _cursor.getInt(_cursorIndexOfRepeatInterval);
            }
            final String _tmpRepeatUnit;
            if (_cursor.isNull(_cursorIndexOfRepeatUnit)) {
              _tmpRepeatUnit = null;
            } else {
              _tmpRepeatUnit = _cursor.getString(_cursorIndexOfRepeatUnit);
            }
            final Long _tmpRepeatConfiguredAt;
            if (_cursor.isNull(_cursorIndexOfRepeatConfiguredAt)) {
              _tmpRepeatConfiguredAt = null;
            } else {
              _tmpRepeatConfiguredAt = _cursor.getLong(_cursorIndexOfRepeatConfiguredAt);
            }
            final Long _tmpLastRepeatedAt;
            if (_cursor.isNull(_cursorIndexOfLastRepeatedAt)) {
              _tmpLastRepeatedAt = null;
            } else {
              _tmpLastRepeatedAt = _cursor.getLong(_cursorIndexOfLastRepeatedAt);
            }
            final Long _tmpReminderAt;
            if (_cursor.isNull(_cursorIndexOfReminderAt)) {
              _tmpReminderAt = null;
            } else {
              _tmpReminderAt = _cursor.getLong(_cursorIndexOfReminderAt);
            }
            _item = new TodoEntity(_tmpId,_tmpTitle,_tmpIsDone,_tmpCreatedAt,_tmpModifiedAt,_tmpRepeatInterval,_tmpRepeatUnit,_tmpRepeatConfiguredAt,_tmpLastRepeatedAt,_tmpReminderAt);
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
