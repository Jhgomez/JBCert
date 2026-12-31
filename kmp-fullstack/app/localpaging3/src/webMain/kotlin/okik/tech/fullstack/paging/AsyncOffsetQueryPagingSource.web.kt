package okik.tech.fullstack.paging

import androidx.paging.PagingState
import app.cash.sqldelight.Query
import app.cash.sqldelight.SuspendingTransacter
import app.cash.sqldelight.Transacter
import app.cash.sqldelight.TransacterBase
import app.cash.sqldelight.TransactionCallbacks
import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOne
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.properties.Delegates

internal actual class AsyncOffsetQueryPagingSource<RowType : Any> actual constructor(
    queryProvider: (limit: Long, offset: Long) -> Query<RowType>,
    countQuery: Query<Long>,
    transacter: TransacterBase,
    context: CoroutineContext,
    initialOffset: Int
) : androidx.paging.PagingSource<Int, RowType>(), Query.Listener {
    actual val queryProvider: (limit: Long, offset: Long) -> Query<RowType> = queryProvider
    actual val countQuery: Query<Long> = countQuery
    actual val transacter: TransacterBase = transacter
    actual val context: CoroutineContext = context
    actual val initialOffset: Int = initialOffset

    override val jumpingSupported get() = true

    actual override suspend fun load(
        params: LoadParams<Int>,
    ): LoadResult<Int, RowType> = withContext(context) {
        val key = params.key ?: initialOffset
        val limit = when (params) {
            is LoadParams.Prepend -> minOf(key, params.loadSize)
            else -> params.loadSize
        }
        val getPagingSourceLoadResult: suspend TransactionCallbacks.() -> LoadResult.Page<Int, RowType> = {
            val count = countQuery.awaitAsOne()
            val offset = when (params) {
                is LoadParams.Prepend -> maxOf(0, key - params.loadSize)
                is LoadParams.Append -> key
                is LoadParams.Refresh -> if (key >= count - params.loadSize) maxOf(0, count - params.loadSize).toInt() else key
            }
            val data = queryProvider(limit.toLong(), offset.toLong())
                .also { currentQuery = it }
                .awaitAsList()
            val nextPosToLoad = offset + data.size
            LoadResult.Page(
                data = data,
                prevKey = offset.takeIf { it > 0 && data.isNotEmpty() },
                nextKey = nextPosToLoad.takeIf { data.isNotEmpty() && data.size >= limit && it < count },
                itemsBefore = offset,
                itemsAfter = maxOf(0, count - nextPosToLoad).toInt(),
            )
        }
        // web has to enable generateAsync therefore transacter will always be suspending
        val loadResult = when (transacter) {
            is Transacter -> error("Web targets need asynchronous execution, set generateAsync to true")
            is SuspendingTransacter -> transacter.transactionWithResult(bodyWithReturn = getPagingSourceLoadResult)
        }

        (if (invalid) LoadResult.Invalid() else loadResult)
    }

    actual override fun getRefreshKey(state: PagingState<Int, RowType>) = state.anchorPosition?.let { maxOf(0, it - (state.config.initialLoadSize / 2)) }

    protected var currentQuery: Query<RowType>? by Delegates.observable(null) { _, old, new ->
        old?.removeListener(this)
        new?.addListener(this)
    }

    actual override fun queryResultsChanged() = invalidate()
}