package com.saidatta.myfinance

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteOpenHelper
import kotlinx.coroutines.flow.Flow
import net.sqlcipher.database.SQLiteDatabase as CipherSQLiteDatabase
import net.sqlcipher.database.SupportFactory

@Entity(tableName = "transactions")
data class FinanceTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val amountPaise: Long,
    val category: String,
    val account: String,
    val note: String = "",
    val occurredAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "accounts")
data class FinanceAccount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kind: String,
    val balancePaise: Long,
    val note: String = ""
)

@Entity(tableName = "debts")
data class FinanceDebt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val kind: String,
    val originalPaise: Long,
    val remainingPaise: Long,
    val dueDate: String = "",
    val note: String = ""
)

@Entity(tableName = "investments")
data class FinanceInvestment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val assetType: String,
    val investedPaise: Long,
    val currentPaise: Long,
    val units: String = "",
    val note: String = ""
)

@Entity(tableName = "budgets")
data class FinanceBudget(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val month: String,
    val limitPaise: Long
)

@Dao
interface FinanceDao {
    @Query("SELECT * FROM transactions ORDER BY occurredAt DESC")
    fun transactions(): Flow<List<FinanceTransaction>>
    @Insert suspend fun addTransaction(item: FinanceTransaction)
    @Delete suspend fun deleteTransaction(item: FinanceTransaction)

    @Query("SELECT * FROM accounts ORDER BY name")
    fun accounts(): Flow<List<FinanceAccount>>
    @Insert suspend fun addAccount(item: FinanceAccount)
    @Delete suspend fun deleteAccount(item: FinanceAccount)

    @Query("SELECT * FROM debts ORDER BY title")
    fun debts(): Flow<List<FinanceDebt>>
    @Insert suspend fun addDebt(item: FinanceDebt)
    @Delete suspend fun deleteDebt(item: FinanceDebt)

    @Query("SELECT * FROM investments ORDER BY name")
    fun investments(): Flow<List<FinanceInvestment>>
    @Insert suspend fun addInvestment(item: FinanceInvestment)
    @Delete suspend fun deleteInvestment(item: FinanceInvestment)

    @Query("SELECT * FROM budgets ORDER BY month DESC, category")
    fun budgets(): Flow<List<FinanceBudget>>
    @Insert suspend fun addBudget(item: FinanceBudget)
    @Delete suspend fun deleteBudget(item: FinanceBudget)
}

@Database(
    entities = [FinanceTransaction::class, FinanceAccount::class, FinanceDebt::class, FinanceInvestment::class, FinanceBudget::class],
    version = 1,
    exportSchema = true
)
abstract class FinanceDatabase : RoomDatabase() {
    abstract fun dao(): FinanceDao

    companion object {
        @Volatile private var INSTANCE: FinanceDatabase? = null
        fun get(context: Context): FinanceDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: run {
                CipherSQLiteDatabase.loadLibs(context)
                val passphrase = DatabaseKey.get(context)
                Room.databaseBuilder(context, FinanceDatabase::class.java, "myfinance.db")
                    .openHelperFactory(SupportFactory(passphrase))
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
