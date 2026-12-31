package okik.tech.fullstack.data.db

import app.cash.sqldelight.SuspendingTransactionWithoutReturn
import okik.tech.fullstack.db.FullstackDb

interface DbTransaction {
    suspend fun transaction(body: suspend SuspendingTransactionWithoutReturn.() -> Unit)
}

class DbTransactionImpl(private val database: FullstackDb): DbTransaction {
    override suspend fun transaction(body: suspend SuspendingTransactionWithoutReturn.() -> Unit) {
        database.transaction(body = body)
    }
}
