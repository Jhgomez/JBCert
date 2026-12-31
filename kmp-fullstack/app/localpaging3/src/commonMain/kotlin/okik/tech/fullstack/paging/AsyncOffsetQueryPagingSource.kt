/*
 * Copyright (C) 2016 Square, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package okik.tech.fullstack.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import app.cash.sqldelight.Query
import app.cash.sqldelight.TransacterBase
import kotlin.coroutines.CoroutineContext

internal expect class AsyncOffsetQueryPagingSource<RowType : Any>(
  queryProvider: (limit: Long, offset: Long) -> Query<RowType>,
  countQuery: Query<Long>,
  transacter: TransacterBase,
  context: CoroutineContext,
  initialOffset: Int,
) : PagingSource<Int, RowType>, Query.Listener {
    val queryProvider: (limit: Long, offset: Long) -> Query<RowType>
    val countQuery: Query<Long>
    val transacter: TransacterBase
    val context: CoroutineContext
    val initialOffset: Int

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, RowType>
    override fun getRefreshKey(state: PagingState<Int, RowType>): Int?

    override fun queryResultsChanged()
}

