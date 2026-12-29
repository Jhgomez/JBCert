package okik.tech.fullstack.data.db.dao

import androidx.paging.PagingSource
//import app.cash.sqldelight.async.coroutines.awaitAsList
//import app.cash.sqldelight.async.coroutines.awaitAsOne
//import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import kotlinx.coroutines.CoroutineDispatcher
import okik.tech.fullstack.data.db.paging.AsyncOffsetQueryPagingSource
import okik.tech.fullstack.db.ApodEntity
import okik.tech.fullstack.db.FullstackDb

class ApodDaoImpl(
    private val database: FullstackDb,
    private val dispatcher: CoroutineDispatcher
) : ApodDao {
    private val queries = database.apodQueries

    override fun getApodPagingSource(): PagingSource<Int, ApodEntity> =
        AsyncOffsetQueryPagingSource(
            countQuery = queries.countApods(),
            transacter = queries,
            context = dispatcher,
            queryProvider = queries::apodsPage
        )

//    override suspend fun selectAll(): List<ApodEntity> = queries.selectAll().awaitAsList()
    override suspend fun selectAll(): List<ApodEntity> = queries.selectAll().executeAsList()

    override suspend fun selectById(dateId: Long): ApodEntity? =
        queries.selectById(dateId).executeAsOneOrNull()
//        queries.selectById(dateId).awaitAsOneOrNull()


    override suspend fun upsertApods(apods: Array<ApodEntity>): Array<ApodEntity> {
        for (apod in apods) {
            queries.upsert(apod)
        }

        return apods
    }

    override suspend fun upsertApod(apod: ApodEntity): ApodEntity {
        queries.upsert(apod)

        return apod
    }

    override suspend fun deleteAll() {
        queries.deleteAll()
    }
}