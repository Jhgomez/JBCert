package okik.tech.fullstack.data.db

import app.cash.sqldelight.SuspendingTransactionWithReturn
import app.cash.sqldelight.SuspendingTransactionWithoutReturn
import app.cash.sqldelight.TransactionWithoutReturn
import okik.tech.fullstack.db.FullstackDb

interface DbTransaction {
//    suspend fun <R> transactionWithResult(bodyWithReturn: suspend SuspendingTransactionWithReturn<R>.() -> R): R
    fun transaction(body: TransactionWithoutReturn.() -> Unit)
}

class DbTransactionImpl(private val database: FullstackDb): DbTransaction {
//    override suspend fun <R> transactionWithResult(
//        bodyWithReturn: suspend SuspendingTransactionWithReturn<R>.() -> R
//    ): R = database.transactionWithResult(bodyWithReturn = bodyWithReturn)

    override fun transaction(body: TransactionWithoutReturn.() -> Unit) {
        database.transaction(body = body)
    }

}
