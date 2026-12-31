package okik.tech.fullstack.paging

import androidx.paging.PagingSource
import app.cash.sqldelight.Query
import app.cash.sqldelight.TransacterBase
import kotlin.coroutines.CoroutineContext
import kotlin.jvm.JvmName
import kotlin.jvm.JvmOverloads

@Suppress("FunctionName")
@JvmName("QueryPagingSourceLong")
@JvmOverloads
public fun <RowType : Any> QueryPagingSource(
    countQuery: Query<Long>,
    transacter: TransacterBase,
    context: CoroutineContext,
    queryProvider: (limit: Long, offset: Long) -> Query<RowType>,
    initialOffset: Long = 0,
): PagingSource<Int, RowType> = AsyncOffsetQueryPagingSource(
    queryProvider,
    countQuery,
    transacter,
    context,
    initialOffset.toInt(),
)