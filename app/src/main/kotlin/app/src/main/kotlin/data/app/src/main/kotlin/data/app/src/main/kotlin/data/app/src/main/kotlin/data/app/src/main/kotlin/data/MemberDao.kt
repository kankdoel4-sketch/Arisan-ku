package com.example.arisanku.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {
    @Insert
    suspend fun insertMember(member: Member): Long

    @Query("SELECT * FROM members WHERE groupId = :groupId ORDER BY id")
    fun getMembersByGroupId(groupId: Long): Flow<List<Member>>

    @Update
    suspend fun updateMember(member: Member)

    @Query("SELECT * FROM members WHERE groupId = :groupId")
    suspend fun getMembersList(groupId: Long): List<Member>
}

