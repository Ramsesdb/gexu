package tachiyomi.data.ai

import app.cash.sqldelight.async.coroutines.awaitAsOne
import app.cash.sqldelight.async.coroutines.awaitAsOneOrNull
import kotlinx.coroutines.flow.Flow
import tachiyomi.data.Database
import tachiyomi.data.subscribeToList
import tachiyomi.domain.ai.model.AiConversation
import tachiyomi.domain.ai.model.AiConversationCreate
import tachiyomi.domain.ai.model.AiMessage
import tachiyomi.domain.ai.model.AiMessageCreate
import tachiyomi.domain.ai.model.MessageRole
import tachiyomi.domain.ai.repository.AiConversationRepository
import java.util.Date

class AiConversationRepositoryImpl(
    private val database: Database,
) : AiConversationRepository {

    override fun getAllConversations(): Flow<List<AiConversation>> {
        return database.ai_conversationsQueries
            .getAllConversations(::mapConversation)
            .subscribeToList()
    }

    override fun getConversationsForManga(mangaId: Long): Flow<List<AiConversation>> {
        return database.ai_conversationsQueries
            .getConversationsForManga(mangaId, ::mapConversation)
            .subscribeToList()
    }

    override fun getGeneralConversations(): Flow<List<AiConversation>> {
        return database.ai_conversationsQueries
            .getGeneralConversations(::mapConversation)
            .subscribeToList()
    }

    override suspend fun getConversationById(id: Long): AiConversation? {
        return database.ai_conversationsQueries
            .getConversationById(id, ::mapConversation)
            .awaitAsOneOrNull()
    }

    override fun getMessagesForConversation(conversationId: Long): Flow<List<AiMessage>> {
        return database.ai_conversationsQueries
            .getMessagesForConversation(conversationId, ::mapMessage)
            .subscribeToList()
    }

    override suspend fun createConversation(conversation: AiConversationCreate): Long {
        return database.transactionWithResult {
            database.ai_conversationsQueries.insertConversation(
                mangaId = conversation.mangaId,
                title = conversation.title,
                createdAt = Date(),
                updatedAt = Date(),
            )
            database.ai_conversationsQueries.lastInsertRowId().awaitAsOne()
        }
    }

    override suspend fun addMessage(message: AiMessageCreate) {
        database.transaction {
            database.ai_conversationsQueries.insertMessage(
                conversationId = message.conversationId,
                role = message.role.name.lowercase(),
                content = message.content,
                createdAt = Date(),
            )
            database.ai_conversationsQueries.updateConversationTimestamp(
                id = message.conversationId,
                updatedAt = Date(),
            )
        }
    }

    override suspend fun updateConversationTitle(id: Long, title: String) {
        database.ai_conversationsQueries.updateConversationTitle(title, id)
    }

    override suspend fun deleteConversation(id: Long) {
        database.ai_conversationsQueries.deleteConversation(id)
    }

    override suspend fun deleteConversationsForManga(mangaId: Long) {
        database.ai_conversationsQueries.deleteConversationsForManga(mangaId)
    }

    override suspend fun deleteGeneralConversations() {
        database.ai_conversationsQueries.deleteGeneralConversations()
    }

    override suspend fun getConversationCount(): Long {
        return database.ai_conversationsQueries.countConversations().awaitAsOne()
    }

    private fun mapConversation(
        id: Long,
        mangaId: Long?,
        title: String,
        createdAt: Date?,
        updatedAt: Date?,
    ): AiConversation = AiConversation(
        id = id,
        mangaId = mangaId,
        title = title,
        createdAt = createdAt ?: Date(),
        updatedAt = updatedAt ?: Date(),
    )

    private fun mapMessage(
        id: Long,
        conversationId: Long,
        role: String,
        content: String,
        createdAt: Date?,
    ): AiMessage = AiMessage(
        id = id,
        conversationId = conversationId,
        role = MessageRole.fromString(role),
        content = content,
        createdAt = createdAt ?: Date(),
    )
}
