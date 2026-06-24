package tachiyomi.data.manga

import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.async.coroutines.awaitAsOne
import kotlinx.coroutines.flow.Flow
import tachiyomi.data.Database
import tachiyomi.data.subscribeToList
import tachiyomi.domain.manga.model.NoteTag
import tachiyomi.domain.manga.model.ReaderNote
import tachiyomi.domain.manga.model.ReaderNoteWithManga
import tachiyomi.domain.manga.repository.ReaderNotesRepository
import java.util.Date

class ReaderNotesRepositoryImpl(
    private val database: Database,
) : ReaderNotesRepository {

    override fun getNotesByMangaId(mangaId: Long): Flow<List<ReaderNote>> {
        return database.reader_notesQueries
            .getNotesByMangaId(mangaId, ::mapReaderNote)
            .subscribeToList()
    }

    override suspend fun getNotesByChapterId(chapterId: Long): List<ReaderNote> {
        return database.reader_notesQueries
            .getNotesByChapterId(chapterId, ::mapReaderNote)
            .awaitAsList()
    }

    override suspend fun getNotesCountByMangaId(mangaId: Long): Long {
        return database.reader_notesQueries.getNotesCountByMangaId(mangaId).awaitAsOne()
    }

    override suspend fun insertNote(
        mangaId: Long,
        chapterId: Long,
        pageNumber: Int,
        noteText: String,
        tags: List<NoteTag>,
    ) {
        database.reader_notesQueries.insertNote(
            mangaId = mangaId,
            chapterId = chapterId,
            pageNumber = pageNumber.toLong(),
            noteText = noteText,
            tags = NoteTag.toStorageString(tags),
            createdAt = Date(),
        )
    }

    override suspend fun updateNote(noteId: Long, noteText: String) {
        database.reader_notesQueries.updateNote(noteText = noteText, noteId = noteId)
    }

    override suspend fun updateNoteTags(noteId: Long, tags: List<NoteTag>) {
        database.reader_notesQueries.updateNoteTags(
            tags = NoteTag.toStorageString(tags),
            noteId = noteId,
        )
    }

    override suspend fun deleteNote(noteId: Long) {
        database.reader_notesQueries.deleteNote(noteId)
    }

    override suspend fun deleteNotesByMangaId(mangaId: Long) {
        database.reader_notesQueries.deleteNotesByMangaId(mangaId)
    }

    override suspend fun deleteNotesByChapterId(chapterId: Long) {
        database.reader_notesQueries.deleteNotesByChapterId(chapterId)
    }

    override suspend fun getNotesForAiContext(mangaId: Long): List<ReaderNote> {
        return database.reader_notesQueries
            .getNotesByMangaId(mangaId, ::mapReaderNote)
            .awaitAsList()
    }

    override suspend fun getAllRecentNotes(limit: Int): List<ReaderNoteWithManga> {
        return database.reader_notesQueries
            .getAllRecentNotes(limit.toLong(), ::mapReaderNoteWithManga)
            .awaitAsList()
    }

    override suspend fun searchNotesByMangaTitle(query: String, limit: Int): List<ReaderNoteWithManga> {
        return database.reader_notesQueries
            .searchNotesByMangaTitle(query, limit.toLong(), ::mapReaderNoteWithManga)
            .awaitAsList()
    }

    override suspend fun searchNotesInManga(mangaId: Long, query: String): List<ReaderNote> {
        return database.reader_notesQueries
            .searchNotesInManga(mangaId, query, ::mapReaderNote)
            .awaitAsList()
    }

    override suspend fun searchNotesByTag(mangaId: Long, tag: NoteTag): List<ReaderNote> {
        return database.reader_notesQueries
            .searchNotesByTag(mangaId, tag.name, ::mapReaderNote)
            .awaitAsList()
    }

    private fun mapReaderNote(
        id: Long,
        mangaId: Long,
        chapterId: Long,
        chapterNumber: Double,
        chapterName: String,
        pageNumber: Long,
        noteText: String,
        tags: String?,
        createdAt: Date?,
    ): ReaderNote = ReaderNote(
        id = id,
        mangaId = mangaId,
        chapterId = chapterId,
        chapterNumber = chapterNumber,
        chapterName = chapterName,
        pageNumber = pageNumber.toInt(),
        noteText = noteText,
        tags = NoteTag.fromString(tags),
        createdAt = createdAt ?: Date(),
    )

    private fun mapReaderNoteWithManga(
        id: Long,
        mangaId: Long,
        mangaTitle: String,
        chapterId: Long,
        chapterNumber: Double,
        chapterName: String,
        pageNumber: Long,
        noteText: String,
        tags: String?,
        createdAt: Date?,
    ): ReaderNoteWithManga = ReaderNoteWithManga(
        id = id,
        mangaId = mangaId,
        mangaTitle = mangaTitle,
        chapterId = chapterId,
        chapterNumber = chapterNumber,
        chapterName = chapterName,
        pageNumber = pageNumber.toInt(),
        noteText = noteText,
        tags = NoteTag.fromString(tags),
        createdAt = createdAt ?: Date(),
    )
}
