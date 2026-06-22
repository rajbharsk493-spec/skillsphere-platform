package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

// ==========================================
// 1. ENTITIES
// ==========================================

@Entity(tableName = "user_sessions")
data class UserSessionEntity(
    @PrimaryKey val id: Int = 1,
    val username: String = "Guest",
    val isLoggedIn: Boolean = false,
    val credits: Double = 100.0,
    val securityToken: String = "N/A",
    val subscribedCreators: String = "", // Comma-separated list of subscribed authors
    val creatorSubscriptionPrice: Double = 4.99,
    val isCreatorSubscriptionEnabled: Boolean = false
)

data class PostComment(
    val author: String,
    val commentText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0
)

@Entity(tableName = "social_posts")
data class SocialPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val author: String,
    val content: String,
    val likes: Int = 0,
    val earnings: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val isCustom: Boolean = false,
    val isTippingEnabled: Boolean = false,
    val defaultTipAmount: Double = 1.0,
    val isExclusive: Boolean = false,
    val exclusivePrice: Double = 4.99,
    val commentsRaw: String = ""
) {
    fun getCommentsList(): List<PostComment> {
        if (commentsRaw.isBlank()) return emptyList()
        return commentsRaw.split("|||").mapNotNull { segment ->
            val parts = segment.split(":::")
            if (parts.size >= 2) {
                PostComment(
                    author = parts[0],
                    commentText = parts[1],
                    timestamp = parts.getOrNull(2)?.toLongOrNull() ?: System.currentTimeMillis(),
                    likes = parts.getOrNull(3)?.toIntOrNull() ?: 0
                )
            } else null
        }
    }

    fun withAddedComment(author: String, commentText: String): SocialPostEntity {
        val cleanCommentText = commentText.replace("|||", " ").replace(":::", " ").trim()
        val newSegment = "$author:::$cleanCommentText:::${System.currentTimeMillis()}:::0"
        val newRaw = if (commentsRaw.isBlank()) newSegment else "$commentsRaw|||$newSegment"
        return this.copy(commentsRaw = newRaw)
    }

    fun withLikedComment(commentIndex: Int): SocialPostEntity {
        val list = getCommentsList().toMutableList()
        if (commentIndex in list.indices) {
            val c = list[commentIndex]
            list[commentIndex] = c.copy(likes = c.likes + 1)
        }
        val newRaw = list.joinToString("|||") { c ->
            "${c.author}:::${c.commentText}:::${c.timestamp}:::${c.likes}"
        }
        return this.copy(commentsRaw = newRaw)
    }
}

@Entity(tableName = "canva_designs")
data class CanvaDesignEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val themeStyle: String, // e.g. "Indigo Cosmic", "Emerald Teal", "Ruby Red", "Sunset Orange"
    val subtitle: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "cloud_files")
data class CloudFileEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileName: String,
    val fileType: String,
    val fileSizeMb: Double,
    val status: String = "Secured", // "Uploading", "Secured"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "youtube_campaigns")
data class YouTubeCampaignEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val niche: String,
    val title: String,
    val script: String,
    val status: String, // "Active", "Scheduled", "Completed"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "workshops")
data class WorkshopEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val ticketPrice: Double,
    val liveLandingUrl: String,
    val activeCampaigns: Int = 1,
    val totalEarnings: Double = 0.0,
    val ticketSales: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "workshop_progress")
data class WorkshopProgressEntity(
    @PrimaryKey val pathwayId: String, // "video", "copywriting", "funnel"
    val completedSteps: Int = 0, // 0 to 4 (Step 0: Select, Step 1: Study Content, Step 2: Prompt Sandbox, Step 3: Setup Funnel Settings, Step 4: Graduate)
    val score: Int = 0,
    val isCertified: Boolean = false,
    val certifiedTitle: String = "",
    val feedback: String = "",
    val userDraftPrompt: String = "",
    val lastCompletedTimestamp: Long = System.currentTimeMillis()
)

// ==========================================
// 2. DATA ACCESS OBJECT (DAO)
// ==========================================

@Dao
interface AppDao {
    // Session Queries
    @Query("SELECT * FROM user_sessions WHERE id = 1 LIMIT 1")
    fun getUserSessionFlow(): Flow<UserSessionEntity?>

    @Query("SELECT * FROM user_sessions WHERE id = 1 LIMIT 1")
    suspend fun getUserSessionDirect(): UserSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserSession(session: UserSessionEntity)

    // Social Posts Queries
    @Query("SELECT * FROM social_posts ORDER BY timestamp DESC")
    fun getAllSocialPostsFlow(): Flow<List<SocialPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSocialPost(post: SocialPostEntity)

    @Update
    suspend fun updateSocialPost(post: SocialPostEntity)

    @Query("SELECT * FROM social_posts WHERE id = :id LIMIT 1")
    suspend fun getSocialPostById(id: Int): SocialPostEntity?

    // Canva Designs Queries
    @Query("SELECT * FROM canva_designs ORDER BY timestamp DESC")
    fun getAllCanvaDesignsFlow(): Flow<List<CanvaDesignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCanvaDesign(design: CanvaDesignEntity)

    // Cloud Files Queries
    @Query("SELECT * FROM cloud_files ORDER BY timestamp DESC")
    fun getAllCloudFilesFlow(): Flow<List<CloudFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCloudFile(file: CloudFileEntity)

    // YouTube Campaigns Queries
    @Query("SELECT * FROM youtube_campaigns ORDER BY timestamp DESC")
    fun getAllYouTubeCampaignsFlow(): Flow<List<YouTubeCampaignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertYouTubeCampaign(campaign: YouTubeCampaignEntity)

    // Workshops Queries
    @Query("SELECT * FROM workshops ORDER BY timestamp DESC")
    fun getAllWorkshopsFlow(): Flow<List<WorkshopEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkshop(workshop: WorkshopEntity)
    
    @Update
    suspend fun updateWorkshop(workshop: WorkshopEntity)

    // Workshop Progress Queries
    @Query("SELECT * FROM workshop_progress ORDER BY lastCompletedTimestamp DESC")
    fun getAllProgressFlow(): Flow<List<WorkshopProgressEntity>>

    @Query("SELECT * FROM workshop_progress WHERE pathwayId = :pathwayId LIMIT 1")
    suspend fun getProgressByPathwayDirect(pathwayId: String): WorkshopProgressEntity?

    @Query("SELECT * FROM workshop_progress WHERE pathwayId = :pathwayId LIMIT 1")
    fun getProgressByPathwayFlow(pathwayId: String): Flow<WorkshopProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: WorkshopProgressEntity)
}

// ==========================================
// 3. DATABASE
// ==========================================

@Database(
    entities = [
        UserSessionEntity::class,
        SocialPostEntity::class,
        CanvaDesignEntity::class,
        CloudFileEntity::class,
        YouTubeCampaignEntity::class,
        WorkshopEntity::class,
        WorkshopProgressEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "skillsphere_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

// ==========================================
// 4. REPOSITORY
// ==========================================

class AppRepository(private val appDao: AppDao) {
    val userSession: Flow<UserSessionEntity?> = appDao.getUserSessionFlow()
    val socialPosts: Flow<List<SocialPostEntity>> = appDao.getAllSocialPostsFlow()
    val canvaDesigns: Flow<List<CanvaDesignEntity>> = appDao.getAllCanvaDesignsFlow()
    val cloudFiles: Flow<List<CloudFileEntity>> = appDao.getAllCloudFilesFlow()
    val youtubeCampaigns: Flow<List<YouTubeCampaignEntity>> = appDao.getAllYouTubeCampaignsFlow()
    val workshops: Flow<List<WorkshopEntity>> = appDao.getAllWorkshopsFlow()
    val allProgresses: Flow<List<WorkshopProgressEntity>> = appDao.getAllProgressFlow()

    fun getProgressForPathway(pathwayId: String): Flow<WorkshopProgressEntity?> {
        return appDao.getProgressByPathwayFlow(pathwayId)
    }

    suspend fun getProgressForPathwayDirect(pathwayId: String): WorkshopProgressEntity? {
        return appDao.getProgressByPathwayDirect(pathwayId)
    }

    suspend fun saveProgress(progress: WorkshopProgressEntity) {
        appDao.insertProgress(progress)
    }

    suspend fun refreshSession(
        isLoggedIn: Boolean, 
        username: String, 
        credits: Double, 
        securityToken: String,
        subscribedCreators: String = "",
        creatorSubscriptionPrice: Double = 4.99,
        isCreatorSubscriptionEnabled: Boolean = false
    ) {
        val current = appDao.getUserSessionDirect() ?: UserSessionEntity()
        appDao.saveUserSession(
            current.copy(
                username = username,
                isLoggedIn = isLoggedIn,
                credits = credits,
                securityToken = securityToken,
                subscribedCreators = subscribedCreators,
                creatorSubscriptionPrice = creatorSubscriptionPrice,
                isCreatorSubscriptionEnabled = isCreatorSubscriptionEnabled
            )
        )
    }

    suspend fun updateCreatorSubscriptionSettings(isEnabled: Boolean, price: Double) {
        val current = appDao.getUserSessionDirect() ?: UserSessionEntity()
        appDao.saveUserSession(
            current.copy(
                isCreatorSubscriptionEnabled = isEnabled,
                creatorSubscriptionPrice = price
            )
        )
    }

    suspend fun subscribeToAuthor(author: String, price: Double): Boolean {
        val current = appDao.getUserSessionDirect() ?: return false
        if (current.credits >= price) {
            val newList = if (current.subscribedCreators.isBlank()) {
                author
            } else {
                val existing = current.subscribedCreators.split(",").map { it.trim() }
                if (existing.contains(author)) return true // Already subscribed
                current.subscribedCreators + ",$author"
            }
            
            appDao.saveUserSession(
                current.copy(
                    credits = current.credits - price,
                    subscribedCreators = newList
                )
            )

            // Reward credit creator earnings (add to their first post's earnings if it exists)
            val posts = appDao.getAllSocialPostsFlow().first()
            val authorsFirstPost = posts.find { it.author == author }
            if (authorsFirstPost != null) {
                appDao.updateSocialPost(authorsFirstPost.copy(earnings = authorsFirstPost.earnings + price))
            }
            return true
        }
        return false
    }

    suspend fun sendTipToPost(postId: Int, amount: Double): Boolean {
        val current = appDao.getUserSessionDirect() ?: return false
        if (current.credits >= amount) {
            val post = appDao.getSocialPostById(postId) ?: return false
            if (post.author == current.username) return false // Cannot tip oneself
            
            // Deduct from sender
            appDao.saveUserSession(current.copy(credits = current.credits - amount))
            // Add to creator's post earnings
            appDao.updateSocialPost(post.copy(earnings = post.earnings + amount))
            return true
        }
        return false
    }

    suspend fun updateCredits(credits: Double) {
        val current = appDao.getUserSessionDirect() ?: UserSessionEntity()
        appDao.saveUserSession(current.copy(credits = credits))
    }

    suspend fun addCredits(amount: Double) {
        val current = appDao.getUserSessionDirect() ?: UserSessionEntity()
        appDao.saveUserSession(current.copy(credits = current.credits + amount))
    }

    suspend fun deductCredits(amount: Double): Boolean {
        val current = appDao.getUserSessionDirect() ?: UserSessionEntity()
        if (current.credits >= amount) {
            appDao.saveUserSession(current.copy(credits = current.credits - amount))
            return true
        }
        return false
    }

    suspend fun insertDefaultSessionIfNeeded() {
        val current = appDao.getUserSessionDirect()
        if (current == null) {
            appDao.saveUserSession(UserSessionEntity())
        }
    }

    suspend fun addSocialPost(
        author: String, 
        content: String, 
        isCustom: Boolean = true,
        isTippingEnabled: Boolean = false,
        defaultTipAmount: Double = 1.0,
        isExclusive: Boolean = false,
        exclusivePrice: Double = 4.99
    ) {
        appDao.insertSocialPost(
            SocialPostEntity(
                author = author,
                content = content,
                likes = 0,
                earnings = 0.0,
                isCustom = isCustom,
                isTippingEnabled = isTippingEnabled,
                defaultTipAmount = defaultTipAmount,
                isExclusive = isExclusive,
                exclusivePrice = exclusivePrice
            )
        )
    }

    suspend fun incrementLikes(postId: Int) {
        val post = appDao.getSocialPostById(postId)
        if (post != null) {
            val newLikes = post.likes + 1
            val newEarnings = post.earnings + 0.15 // $0.15 creator reward per like
            appDao.updateSocialPost(post.copy(likes = newLikes, earnings = newEarnings))
        }
    }

    suspend fun addSocialPostComment(postId: Int, author: String, commentText: String) {
        val post = appDao.getSocialPostById(postId)
        if (post != null) {
            val updatedPost = post.withAddedComment(author, commentText)
            appDao.updateSocialPost(updatedPost)
        }
    }

    suspend fun likeSocialPostComment(postId: Int, commentIndex: Int) {
        val post = appDao.getSocialPostById(postId)
        if (post != null) {
            val updatedPost = post.withLikedComment(commentIndex)
            appDao.updateSocialPost(updatedPost)
        }
    }

    suspend fun addCanvaDesign(title: String, themeStyle: String, subtitle: String) {
        appDao.insertCanvaDesign(
            CanvaDesignEntity(
                title = title,
                themeStyle = themeStyle,
                subtitle = subtitle
            )
        )
    }

    suspend fun addCloudFile(fileName: String, fileType: String, fileSizeMb: Double) {
        appDao.insertCloudFile(
            CloudFileEntity(
                fileName = fileName,
                fileType = fileType,
                fileSizeMb = fileSizeMb
            )
        )
    }

    suspend fun addYouTubeCampaign(niche: String, title: String, script: String) {
        appDao.insertYouTubeCampaign(
            YouTubeCampaignEntity(
                niche = niche,
                title = title,
                script = script,
                status = "Scheduled"
            )
        )
    }

    suspend fun addWorkshop(title: String, ticketPrice: Double) {
        val cleanSlug = title.lowercase().replace(" ", "-").replace(Regex("[^a-z0-9-]"), "")
        appDao.insertWorkshop(
            WorkshopEntity(
                title = title,
                ticketPrice = ticketPrice,
                liveLandingUrl = "https://skillsphere.ai/workshop/$cleanSlug",
                activeCampaigns = 3,
                totalEarnings = 0.0,
                ticketSales = 0
            )
        )
    }

    suspend fun populatePredefinedSocialPostsAndSession() {
        // Only run if empty
        val currentSession = appDao.getUserSessionDirect()
        if (currentSession == null) {
            appDao.saveUserSession(UserSessionEntity(username = "Guest", isLoggedIn = false, credits = 100.0))
        }

        // Check posts
        // Wait, how do we verify if posts are populated? We can block count or query.
        // We can just rely on checking if list is empty in caller or simply inspect it.
    }
}
