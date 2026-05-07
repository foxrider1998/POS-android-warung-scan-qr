package com.example.pos.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomDatabaseKt;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.pos.data.local.entity.TransactionEntity;
import com.example.pos.data.local.entity.TransactionItemEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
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
public final class TransactionDao_Impl implements TransactionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TransactionEntity> __insertionAdapterOfTransactionEntity;

  private final EntityInsertionAdapter<TransactionItemEntity> __insertionAdapterOfTransactionItemEntity;

  private final EntityDeletionOrUpdateAdapter<TransactionEntity> __updateAdapterOfTransactionEntity;

  public TransactionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTransactionEntity = new EntityInsertionAdapter<TransactionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `transactions` (`id`,`timestamp`,`totalAmount`,`amountPaid`,`change`,`note`,`isDebt`,`isSettled`,`settledTimestamp`,`customerName`,`isSynced`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTimestamp());
        statement.bindDouble(3, entity.getTotalAmount());
        statement.bindDouble(4, entity.getAmountPaid());
        statement.bindDouble(5, entity.getChange());
        if (entity.getNote() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getNote());
        }
        final int _tmp = entity.isDebt() ? 1 : 0;
        statement.bindLong(7, _tmp);
        final int _tmp_1 = entity.isSettled() ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        if (entity.getSettledTimestamp() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getSettledTimestamp());
        }
        if (entity.getCustomerName() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getCustomerName());
        }
        final int _tmp_2 = entity.isSynced() ? 1 : 0;
        statement.bindLong(11, _tmp_2);
      }
    };
    this.__insertionAdapterOfTransactionItemEntity = new EntityInsertionAdapter<TransactionItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `transaction_items` (`id`,`transactionId`,`productId`,`productName`,`price`,`quantity`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTransactionId());
        statement.bindLong(3, entity.getProductId());
        statement.bindString(4, entity.getProductName());
        statement.bindDouble(5, entity.getPrice());
        statement.bindLong(6, entity.getQuantity());
      }
    };
    this.__updateAdapterOfTransactionEntity = new EntityDeletionOrUpdateAdapter<TransactionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `transactions` SET `id` = ?,`timestamp` = ?,`totalAmount` = ?,`amountPaid` = ?,`change` = ?,`note` = ?,`isDebt` = ?,`isSettled` = ?,`settledTimestamp` = ?,`customerName` = ?,`isSynced` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TransactionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getTimestamp());
        statement.bindDouble(3, entity.getTotalAmount());
        statement.bindDouble(4, entity.getAmountPaid());
        statement.bindDouble(5, entity.getChange());
        if (entity.getNote() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getNote());
        }
        final int _tmp = entity.isDebt() ? 1 : 0;
        statement.bindLong(7, _tmp);
        final int _tmp_1 = entity.isSettled() ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        if (entity.getSettledTimestamp() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getSettledTimestamp());
        }
        if (entity.getCustomerName() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getCustomerName());
        }
        final int _tmp_2 = entity.isSynced() ? 1 : 0;
        statement.bindLong(11, _tmp_2);
        statement.bindLong(12, entity.getId());
      }
    };
  }

  @Override
  public Object insertTransaction(final TransactionEntity transaction,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfTransactionEntity.insertAndReturnId(transaction);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertTransactionItems(final List<TransactionItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTransactionItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateTransaction(final TransactionEntity transaction,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfTransactionEntity.handle(transaction);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertTransactionWithItems(final TransactionEntity transaction,
      final List<TransactionItemEntity> items, final Continuation<? super Unit> $completion) {
    return RoomDatabaseKt.withTransaction(__db, (__cont) -> TransactionDao.DefaultImpls.insertTransactionWithItems(TransactionDao_Impl.this, transaction, items, __cont), $completion);
  }

  @Override
  public Flow<List<TransactionWithItems>> getAllTransactions() {
    final String _sql = "SELECT * FROM transactions ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"transaction_items",
        "transactions"}, new Callable<List<TransactionWithItems>>() {
      @Override
      @NonNull
      public List<TransactionWithItems> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
            final int _cursorIndexOfTotalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "totalAmount");
            final int _cursorIndexOfAmountPaid = CursorUtil.getColumnIndexOrThrow(_cursor, "amountPaid");
            final int _cursorIndexOfChange = CursorUtil.getColumnIndexOrThrow(_cursor, "change");
            final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
            final int _cursorIndexOfIsDebt = CursorUtil.getColumnIndexOrThrow(_cursor, "isDebt");
            final int _cursorIndexOfIsSettled = CursorUtil.getColumnIndexOrThrow(_cursor, "isSettled");
            final int _cursorIndexOfSettledTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "settledTimestamp");
            final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
            final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
            final LongSparseArray<ArrayList<TransactionItemEntity>> _collectionItems = new LongSparseArray<ArrayList<TransactionItemEntity>>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              if (!_collectionItems.containsKey(_tmpKey)) {
                _collectionItems.put(_tmpKey, new ArrayList<TransactionItemEntity>());
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshiptransactionItemsAscomExamplePosDataLocalEntityTransactionItemEntity(_collectionItems);
            final List<TransactionWithItems> _result = new ArrayList<TransactionWithItems>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final TransactionWithItems _item;
              final TransactionEntity _tmpTransaction;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final long _tmpTimestamp;
              _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
              final double _tmpTotalAmount;
              _tmpTotalAmount = _cursor.getDouble(_cursorIndexOfTotalAmount);
              final double _tmpAmountPaid;
              _tmpAmountPaid = _cursor.getDouble(_cursorIndexOfAmountPaid);
              final double _tmpChange;
              _tmpChange = _cursor.getDouble(_cursorIndexOfChange);
              final String _tmpNote;
              if (_cursor.isNull(_cursorIndexOfNote)) {
                _tmpNote = null;
              } else {
                _tmpNote = _cursor.getString(_cursorIndexOfNote);
              }
              final boolean _tmpIsDebt;
              final int _tmp;
              _tmp = _cursor.getInt(_cursorIndexOfIsDebt);
              _tmpIsDebt = _tmp != 0;
              final boolean _tmpIsSettled;
              final int _tmp_1;
              _tmp_1 = _cursor.getInt(_cursorIndexOfIsSettled);
              _tmpIsSettled = _tmp_1 != 0;
              final Long _tmpSettledTimestamp;
              if (_cursor.isNull(_cursorIndexOfSettledTimestamp)) {
                _tmpSettledTimestamp = null;
              } else {
                _tmpSettledTimestamp = _cursor.getLong(_cursorIndexOfSettledTimestamp);
              }
              final String _tmpCustomerName;
              if (_cursor.isNull(_cursorIndexOfCustomerName)) {
                _tmpCustomerName = null;
              } else {
                _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
              }
              final boolean _tmpIsSynced;
              final int _tmp_2;
              _tmp_2 = _cursor.getInt(_cursorIndexOfIsSynced);
              _tmpIsSynced = _tmp_2 != 0;
              _tmpTransaction = new TransactionEntity(_tmpId,_tmpTimestamp,_tmpTotalAmount,_tmpAmountPaid,_tmpChange,_tmpNote,_tmpIsDebt,_tmpIsSettled,_tmpSettledTimestamp,_tmpCustomerName,_tmpIsSynced);
              final ArrayList<TransactionItemEntity> _tmpItemsCollection;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
              _item = new TransactionWithItems(_tmpTransaction,_tmpItemsCollection);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getUnsyncedTransactions(
      final Continuation<? super List<TransactionWithItems>> $completion) {
    final String _sql = "SELECT * FROM transactions WHERE isSynced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TransactionWithItems>>() {
      @Override
      @NonNull
      public List<TransactionWithItems> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfTotalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "totalAmount");
          final int _cursorIndexOfAmountPaid = CursorUtil.getColumnIndexOrThrow(_cursor, "amountPaid");
          final int _cursorIndexOfChange = CursorUtil.getColumnIndexOrThrow(_cursor, "change");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfIsDebt = CursorUtil.getColumnIndexOrThrow(_cursor, "isDebt");
          final int _cursorIndexOfIsSettled = CursorUtil.getColumnIndexOrThrow(_cursor, "isSettled");
          final int _cursorIndexOfSettledTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "settledTimestamp");
          final int _cursorIndexOfCustomerName = CursorUtil.getColumnIndexOrThrow(_cursor, "customerName");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final LongSparseArray<ArrayList<TransactionItemEntity>> _collectionItems = new LongSparseArray<ArrayList<TransactionItemEntity>>();
          while (_cursor.moveToNext()) {
            final long _tmpKey;
            _tmpKey = _cursor.getLong(_cursorIndexOfId);
            if (!_collectionItems.containsKey(_tmpKey)) {
              _collectionItems.put(_tmpKey, new ArrayList<TransactionItemEntity>());
            }
          }
          _cursor.moveToPosition(-1);
          __fetchRelationshiptransactionItemsAscomExamplePosDataLocalEntityTransactionItemEntity(_collectionItems);
          final List<TransactionWithItems> _result = new ArrayList<TransactionWithItems>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TransactionWithItems _item;
            final TransactionEntity _tmpTransaction;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final double _tmpTotalAmount;
            _tmpTotalAmount = _cursor.getDouble(_cursorIndexOfTotalAmount);
            final double _tmpAmountPaid;
            _tmpAmountPaid = _cursor.getDouble(_cursorIndexOfAmountPaid);
            final double _tmpChange;
            _tmpChange = _cursor.getDouble(_cursorIndexOfChange);
            final String _tmpNote;
            if (_cursor.isNull(_cursorIndexOfNote)) {
              _tmpNote = null;
            } else {
              _tmpNote = _cursor.getString(_cursorIndexOfNote);
            }
            final boolean _tmpIsDebt;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsDebt);
            _tmpIsDebt = _tmp != 0;
            final boolean _tmpIsSettled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsSettled);
            _tmpIsSettled = _tmp_1 != 0;
            final Long _tmpSettledTimestamp;
            if (_cursor.isNull(_cursorIndexOfSettledTimestamp)) {
              _tmpSettledTimestamp = null;
            } else {
              _tmpSettledTimestamp = _cursor.getLong(_cursorIndexOfSettledTimestamp);
            }
            final String _tmpCustomerName;
            if (_cursor.isNull(_cursorIndexOfCustomerName)) {
              _tmpCustomerName = null;
            } else {
              _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
            }
            final boolean _tmpIsSynced;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp_2 != 0;
            _tmpTransaction = new TransactionEntity(_tmpId,_tmpTimestamp,_tmpTotalAmount,_tmpAmountPaid,_tmpChange,_tmpNote,_tmpIsDebt,_tmpIsSettled,_tmpSettledTimestamp,_tmpCustomerName,_tmpIsSynced);
            final ArrayList<TransactionItemEntity> _tmpItemsCollection;
            final long _tmpKey_1;
            _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
            _tmpItemsCollection = _collectionItems.get(_tmpKey_1);
            _item = new TransactionWithItems(_tmpTransaction,_tmpItemsCollection);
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
  public Object markTransactionsAsSynced(final List<Long> transactionIds,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
        _stringBuilder.append("UPDATE transactions SET isSynced = 1 WHERE id IN (");
        final int _inputSize = transactionIds.size();
        StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
        _stringBuilder.append(")");
        final String _sql = _stringBuilder.toString();
        final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
        int _argIndex = 1;
        for (long _item : transactionIds) {
          _stmt.bindLong(_argIndex, _item);
          _argIndex++;
        }
        __db.beginTransaction();
        try {
          _stmt.executeUpdateDelete();
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshiptransactionItemsAscomExamplePosDataLocalEntityTransactionItemEntity(
      @NonNull final LongSparseArray<ArrayList<TransactionItemEntity>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshiptransactionItemsAscomExamplePosDataLocalEntityTransactionItemEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`transactionId`,`productId`,`productName`,`price`,`quantity` FROM `transaction_items` WHERE `transactionId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "transactionId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfTransactionId = 1;
      final int _cursorIndexOfProductId = 2;
      final int _cursorIndexOfProductName = 3;
      final int _cursorIndexOfPrice = 4;
      final int _cursorIndexOfQuantity = 5;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<TransactionItemEntity> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
          final TransactionItemEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final long _tmpTransactionId;
          _tmpTransactionId = _cursor.getLong(_cursorIndexOfTransactionId);
          final int _tmpProductId;
          _tmpProductId = _cursor.getInt(_cursorIndexOfProductId);
          final String _tmpProductName;
          _tmpProductName = _cursor.getString(_cursorIndexOfProductName);
          final double _tmpPrice;
          _tmpPrice = _cursor.getDouble(_cursorIndexOfPrice);
          final int _tmpQuantity;
          _tmpQuantity = _cursor.getInt(_cursorIndexOfQuantity);
          _item_1 = new TransactionItemEntity(_tmpId,_tmpTransactionId,_tmpProductId,_tmpProductName,_tmpPrice,_tmpQuantity);
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
