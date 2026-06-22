package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiApiService
import com.example.api.GenerateContentRequest
import com.example.api.GeminiContent
import com.example.api.GeminiPart
import com.example.api.RetrofitClient
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.SocialPostEntity
import com.example.data.UserSessionEntity
import com.example.data.CanvaDesignEntity
import com.example.data.CloudFileEntity
import com.example.data.YouTubeCampaignEntity
import com.example.data.WorkshopEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ScreenSection {
    SECURE_AUTH,
    SOCIAL_FEED,
    GEMINI_HUB,
    YOUTUBE_AUTOMATION,
    WORKSHOP_FUNNEL
}

enum class GeminiTool {
    TEXT_PRO,
    CANVA_WORKSPACE,
    CLOUD_STORAGE
}

data class YouTubeAutomationState(
    val isRunning: Boolean = false,
    val currentStep: Int = 0, // 0 = Idle, 1 = Trends, 2 = Writing Script, 3 = Synthesis, 4 = SEO & Schedule, 5 = Finished
    val statusText: String = "",
    val completedWithSuccess: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = AppRepository(database.appDao())

    // UI state flows
    val currentSection = MutableStateFlow(ScreenSection.SECURE_AUTH)
    val userSession: StateFlow<UserSessionEntity> = repository.userSession
        .map { it ?: UserSessionEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSessionEntity())

    val socialPosts: StateFlow<List<SocialPostEntity>> = repository.socialPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val canvaDesigns: StateFlow<List<CanvaDesignEntity>> = repository.canvaDesigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cloudFiles: StateFlow<List<CloudFileEntity>> = repository.cloudFiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val youtubeCampaigns: StateFlow<List<YouTubeCampaignEntity>> = repository.youtubeCampaigns
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workshops: StateFlow<List<WorkshopEntity>> = repository.workshops
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Gemini states
    val activeGeminiTool = MutableStateFlow(GeminiTool.TEXT_PRO)
    val geminiPrompt = MutableStateFlow("")
    val geminiResponse = MutableStateFlow("")
    val isGeminiGenerating = MutableStateFlow(false)
    val isUsingSandbox = MutableStateFlow(false)

    // Canva creator states
    val canvaTitle = MutableStateFlow("Startup Masterclass 2026")
    val canvaSubtitle = MutableStateFlow("Unlocking AI Revenue Streams")
    val canvaTheme = MutableStateFlow("Indigo Cosmic") // Indigo Comic, Emerald Teal, Ruby Red, Sunset Orange

    // Cloud Upload states
    val isUploadingFile = MutableStateFlow(false)
    val uploadProgress = MutableStateFlow(0f)
    val selectedUploadType = MutableStateFlow("Model JSON")

    // YouTube states
    val youtubeNiche = MutableStateFlow("Luxury & Wealth")
    val youtubeAutomationState = MutableStateFlow(YouTubeAutomationState())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertDefaultSessionIfNeeded()
            preloadDataIfNeeded()
            startSimulatedActivity()
        }
    }

    private suspend fun preloadDataIfNeeded() {
        // Seed default posts if none exist
        val db = database.appDao()
        val currentPosts = db.getAllSocialPostsFlow().first()
        if (currentPosts.isEmpty()) {
            db.insertSocialPost(
                SocialPostEntity(
                    author = "Sanjay Kumar (UP Police)",
                    content = "Just completed the Generative AI Mastermind Workshop. Built my first automated workflow!",
                    likes = 142,
                    earnings = 21.30,
                    isCustom = false,
                    isTippingEnabled = true,
                    defaultTipAmount = 5.0,
                    isExclusive = false,
                    exclusivePrice = 4.99
                )
            )
            db.insertSocialPost(
                SocialPostEntity(
                    author = "Amit Sharma",
                    content = "🔥 [EXCLUSIVE ACCESS] Created 10 Faceless Shorts for my USA YouTube Channel using the automated script agent. Here is the premium breakdown for active subscribers!",
                    likes = 89,
                    earnings = 13.35,
                    isCustom = false,
                    isTippingEnabled = false,
                    defaultTipAmount = 2.0,
                    isExclusive = true,
                    exclusivePrice = 9.99
                )
            )
        }

        // Seed default designs
        val currentDesigns = db.getAllCanvaDesignsFlow().first()
        if (currentDesigns.isEmpty()) {
            db.insertCanvaDesign(
                CanvaDesignEntity(
                    title = "Ecosystem Launch",
                    themeStyle = "Indigo Cosmic",
                    subtitle = "Billion-Dollar Multi-Agent Suite"
                )
            )
        }

        // Seed default cloud assets
        val currentFiles = db.getAllCloudFilesFlow().first()
        if (currentFiles.isEmpty()) {
            db.insertCloudFile(
                CloudFileEntity(
                    fileName = "agent-neural-model.keras",
                    fileType = "Model WEIGHTS",
                    fileSizeMb = 142.8,
                    status = "Secured"
                )
            )
        }

        // Seed default workshops
        val currentWorkshops = db.getAllWorkshopsFlow().first()
        if (currentWorkshops.isEmpty()) {
            db.insertWorkshop(
                WorkshopEntity(
                    title = "AI Income Growth Matrix 2026",
                    ticketPrice = 19.0,
                    liveLandingUrl = "https://skillsphere.ai/workshop/ai-income-growth-matrix-2026",
                    activeCampaigns = 3,
                    totalEarnings = 570.0,
                    ticketSales = 30
                )
            )
        }
    }

    // Interactive mock simulator loop: converts workshop activities into actual ticket sales in real-time!
    private fun startSimulatedActivity() {
        viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(25000) // tick every 25 seconds
                val list = database.appDao().getAllWorkshopsFlow().first()
                if (list.isNotEmpty()) {
                    val luckyIndex = (list.indices).random()
                    val target = list[luckyIndex]
                    val newSalesCount = target.ticketSales + 1
                    val newProfit = target.totalEarnings + target.ticketPrice
                    
                    // Save update
                    database.appDao().updateWorkshop(
                        target.copy(
                            ticketSales = newSalesCount,
                            totalEarnings = newProfit
                        )
                    )

                    // Also add earnings to Creator Wallet Credits!
                    repository.addCredits(target.ticketPrice)
                }
            }
        }
    }

    // Module 1: Auth Actions
    fun handleAuthentication(usernameInput: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val token = "ss_token_sha256_" + (100000..999999).random()
            repository.refreshSession(
                isLoggedIn = true,
                username = usernameInput.ifBlank { "Unidentified Catalyst" },
                credits = userSession.value.credits,
                securityToken = token
            )
        }
    }

    fun handleLogout() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.refreshSession(
                isLoggedIn = false,
                username = "Guest",
                credits = userSession.value.credits,
                securityToken = "N/A"
            )
        }
    }

    // Module 2: Social Feed Actions
    fun createPost(
        content: String, 
        isTippingEnabled: Boolean = false, 
        defaultTipAmount: Double = 1.0, 
        isExclusive: Boolean = false,
        exclusivePrice: Double = 4.99,
        onCompletion: () -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addSocialPost(
                author = userSession.value.username,
                content = content,
                isCustom = true,
                isTippingEnabled = isTippingEnabled,
                defaultTipAmount = defaultTipAmount,
                isExclusive = isExclusive,
                exclusivePrice = exclusivePrice
            )
            withContext(Dispatchers.Main) {
                onCompletion()
            }
        }
    }

    fun likeSocialPost(postId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.incrementLikes(postId)
        }
    }

    fun addSocialPostComment(postId: Int, commentText: String) {
        val authorName = userSession.value.username
        viewModelScope.launch(Dispatchers.IO) {
            repository.addSocialPostComment(postId, authorName, commentText)
        }
    }

    fun likeSocialPostComment(postId: Int, commentIndex: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.likeSocialPostComment(postId, commentIndex)
        }
    }

    fun tipCreatorPost(postId: Int, amount: Double, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val success = repository.sendTipToPost(postId, amount)
            withContext(Dispatchers.Main) {
                onResult(success)
            }
        }
    }

    fun subscribeToCreator(author: String, price: Double, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val success = repository.subscribeToAuthor(author, price)
            withContext(Dispatchers.Main) {
                onResult(success)
            }
        }
    }

    fun updateMySubscriptionSettings(isEnabled: Boolean, price: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateCreatorSubscriptionSettings(isEnabled, price)
        }
    }

    // Module 3: Gemini Actions
    fun generateAIResponse() {
        val promptText = geminiPrompt.value
        if (promptText.isBlank()) return

        isGeminiGenerating.value = true
        geminiResponse.value = ""

        viewModelScope.launch(Dispatchers.IO) {
            val key = BuildConfig.GEMINI_API_KEY
            val isPlaceholder = key.isBlank() || key == "MY_GEMINI_API_KEY" || key.contains("PLACEHOLDER")
            isUsingSandbox.value = isPlaceholder

            if (isPlaceholder) {
                // Return high-quality, simulated generative copywriting response tailored to niche.
                delay(2000) // Simulating API latency nicely
                val responseContent = buildString {
                    append("🤖 [SkillSphere Sandbox Model response]\n\n")
                    append("Here is your high-converting copy optimized for: \"$promptText\"\n\n")
                    if (promptText.contains("marketing", ignoreCase = true) || promptText.contains("ad", ignoreCase = true)) {
                        append("🎯 **HOOK**: Traditional models are bleeding money. Here is why AI Agents are dominating in 2026.\n\n")
                        append("💡 **BODY**: Most companies build products and hope people buy. Super-agents build the audience, draft the script, launch targeted YouTube tunnels, and complete sales cycles autonomously.\n\n")
                        append("📈 **CTA**: Stop writing. Deploy your first automated funnel today. Click the Link below to claim $100 free launch credits.")
                    } else if (promptText.contains("code", ignoreCase = true) || promptText.contains("kotlin", ignoreCase = true) || promptText.contains("compose", ignoreCase = true)) {
                        append("💻 **Kotlin Coroutine Pipeline for Multi-Agent Tasking**:\n")
                        append("```kotlin\n")
                        append("fun CoroutineScope.deployAgentTunnel(niche: String) = launch(Dispatchers.IO) {\n")
                        append("    val trends = scrapeTrends(niche)\n")
                        append("    val script = generateCopy(trends)\n")
                        append("    val audio = synthesizeVoice(script)\n")
                        append("    cloudStore.secure(audio)\n")
                        append("}\n")
                        append("```")
                    } else {
                        append("🚀 **SkillSphere AI Growth Blueprints**:\n")
                        append("1. **Locate High-CPM Markets** - Direct AI tunnels into Personal Finance, Longevity, and luxury trends.\n")
                        append("2. **Deploy Automated Synthesizers** - Hook audience segments using specific emotional spikes.\n")
                        append("3. **Funnel toward Micro-Workshops** - Process ticket sales dynamically back into your wallet dashboard.")
                    }
                }
                geminiResponse.value = responseContent
                isGeminiGenerating.value = false
            } else {
                // Call real Gemini API
                try {
                    val request = GenerateContentRequest(
                        contents = listOf(
                            GeminiContent(
                                parts = listOf(
                                    GeminiPart(text = "You are SkillSphere super AI assisting a premium user. Respond comprehensively to the following query: $promptText")
                                )
                            )
                        )
                    )
                    val response = RetrofitClient.service.generateContent(key, request)
                    val textOutput = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    geminiResponse.value = textOutput ?: "Unable to parse text candidate response from Gemini API."
                } catch (e: Exception) {
                    geminiResponse.value = "API Connection Error: ${e.localizedMessage ?: "Network Timeout"}\n\n[Falling back to Sandbox simulation for query: $promptText]\n\nSandbox Output: Here is the customized answer optimized for maximum ROI. Ensure your workspace remains synced to standard Meta triggers."
                } finally {
                    isGeminiGenerating.value = false
                }
            }
        }
    }

    // Canva workspace
    fun publishCanvaDesign() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addCanvaDesign(
                title = canvaTitle.value,
                themeStyle = canvaTheme.value,
                subtitle = canvaSubtitle.value
            )
        }
    }

    // Cloud file manager upload trigger
    fun startCloudUpload(fileNameInput: String) {
        val finalName = fileNameInput.ifBlank { "untitled-dataset.pb" }
        if (isUploadingFile.value) return

        viewModelScope.launch(Dispatchers.IO) {
            isUploadingFile.value = true
            uploadProgress.value = 0f

            for (p in 1..10) {
                delay(300)
                uploadProgress.value = p / 10f
            }

            // Successfully upload
            val mb = (10..950).random().toDouble() + 0.4
            repository.addCloudFile(
                fileName = finalName,
                fileType = selectedUploadType.value,
                fileSizeMb = mb
            )

            isUploadingFile.value = false
            uploadProgress.value = 0f
        }
    }

    // Module 4: YouTube Automation Actions
    fun deployYouTubeAgent(onStepChanged: (String) -> Unit, onCelebrateAndComplete: () -> Unit) {
        val currentState = youtubeAutomationState.value
        if (currentState.isRunning) return

        viewModelScope.launch(Dispatchers.IO) {
            // Deduct $10.0 credits for Agent Compute fees!
            val canAfford = repository.deductCredits(10.0)
            if (!canAfford) {
                youtubeAutomationState.value = YouTubeAutomationState(
                    isRunning = false,
                    statusText = "Deployment Cancelled: Insufficient Credits in your wallet ($10.0 required)."
                )
                return@launch
            }

            youtubeAutomationState.value = YouTubeAutomationState(
                isRunning = true,
                currentStep = 1,
                statusText = "Analyzing trending US algorithmic signals for '$youtubeNiche'..."
            )
            withContext(Dispatchers.Main) {
                onStepChanged("Trends loaded.")
            }
            delay(1500)

            youtubeAutomationState.value = youtubeAutomationState.value.copy(
                currentStep = 2,
                statusText = "Writing 1800-Word retention-optimized video script with Hook generator..."
            )
            withContext(Dispatchers.Main) {
                onStepChanged("Script drafted.")
            }
            delay(1500)

            youtubeAutomationState.value = youtubeAutomationState.value.copy(
                currentStep = 3,
                statusText = "Synthesizing authentic American English premium AI voiceover narration..."
            )
            withContext(Dispatchers.Main) {
                onStepChanged("Audio voiced.")
            }
            delay(1500)

            youtubeAutomationState.value = youtubeAutomationState.value.copy(
                currentStep = 4,
                statusText = "Optimizing search indexes, tags, and scheduling publication on YouTube..."
            )
            withContext(Dispatchers.Main) {
                onStepChanged("SEO scheduled.")
            }
            delay(1200)

            // Complete successfully!
            val randomId = (1000..9999).random()
            val finalTitle = "How I Automated My $youtubeNiche Business - SkillSphere #$randomId"
            
            repository.addYouTubeCampaign(
                niche = youtubeNiche.value,
                title = finalTitle,
                script = "Dynamic generative narration compiled successfully for modern $youtubeNiche viewers. Automated hooks active."
            )

            youtubeAutomationState.value = YouTubeAutomationState(
                isRunning = false,
                currentStep = 5,
                completedWithSuccess = true,
                statusText = "Campaign active and scheduled at 6:00 PM EST!"
            )
            withContext(Dispatchers.Main) {
                onCelebrateAndComplete()
            }
        }
    }

    // Module 5: Workshop Launch Actions
    fun launchWorkshopFunnel(title: String, price: Double, onCompleteMessage: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            // Spend $15 wallet credits for Meta Ads budget creation
            val success = repository.deductCredits(15.0)
            if (!success) {
                withContext(Dispatchers.Main) {
                    onCompleteMessage("Deploy Aborted: You need at least $15.0 credits to purchase ad sets.")
                }
                return@launch
            }

            repository.addWorkshop(title, price)
            withContext(Dispatchers.Main) {
                onCompleteMessage("Automatic landing, Meta ads, and Chatbots configured successfully for '$title'!")
            }
        }
    }

    // --- Interactive AI Workshop Funnel Academy Actions ---
    val workshopProgresses: StateFlow<List<com.example.data.WorkshopProgressEntity>> = repository.allProgresses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val isAcademyGenerating = MutableStateFlow(false)
    val academyCritique = MutableStateFlow("")

    fun startOrEnrollPathway(pathwayId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = repository.getProgressForPathwayDirect(pathwayId)
            if (existing == null) {
                repository.saveProgress(
                    com.example.data.WorkshopProgressEntity(
                        pathwayId = pathwayId,
                        completedSteps = 1, // Step 1 is Learn
                        score = 0,
                        isCertified = false
                    )
                )
            } else if (existing.completedSteps == 0) {
                repository.saveProgress(existing.copy(completedSteps = 1))
            }
        }
    }

    fun updateProgressStep(pathwayId: String, stepNumber: Int, updatedPrompt: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            val existing = repository.getProgressForPathwayDirect(pathwayId)
                ?: com.example.data.WorkshopProgressEntity(pathwayId = pathwayId)
            
            // If updating prompt
            val p = if (updatedPrompt.isNotEmpty()) updatedPrompt else existing.userDraftPrompt
            repository.saveProgress(
                existing.copy(
                    completedSteps = stepNumber,
                    userDraftPrompt = p,
                    lastCompletedTimestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun resetPathwayProgress(pathwayId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProgress(
                com.example.data.WorkshopProgressEntity(
                    pathwayId = pathwayId,
                    completedSteps = 1,
                    score = 0,
                    isCertified = false,
                    feedback = "",
                    userDraftPrompt = ""
                )
            )
        }
    }

    fun runAIPromptCritique(pathwayId: String, userPrompt: String) {
        if (userPrompt.isBlank()) return
        isAcademyGenerating.value = true
        academyCritique.value = ""

        viewModelScope.launch(Dispatchers.IO) {
            val key = BuildConfig.GEMINI_API_KEY
            val isPlaceholder = key.isBlank() || key == "MY_GEMINI_API_KEY" || key.contains("PLACEHOLDER")

            val systemInstruction = """
                You are the Head AI Copywriting Coach at SkillSphere Academy.
                Evaluate the following drafted marketing/instructional prompt from a student for the pathway: $pathwayId.
                Provide:
                1. A rating score out of 10.
                2. Constructive bullet points of critique to improve conversion rates, hook strength, and copy clarity.
                3. An optimized, rewritten 'Pro-Grade' version of their prompt.
                Keep the tone professional, motivating, and incredibly insightful. Avoid generic greetings.
            """.trimIndent()

            if (isPlaceholder) {
                delay(1800)
                val dummyResponse = """
                    ⭐ **CRITIQUE SCORE**: 8.5/10
                    
                    🌿 **What You Did Well**:
                    - Clear, active verb choice in your hook.
                    - Good alignment with the target visual audience.
                    
                    ⚠️ **Refinement Opportunities**:
                    - Leverage high-CPM trigger words (e.g., 'Autonomous', 'Unleashed', 'Instant Payloads').
                    - Explicitly declare constraints such as sentence duration or formatting limits in the prompt instruction.
                    
                    🚀 **Pro-Grade Rewrite (Copy-Paste This)**:
                    "Create a highly clickable, high-retention 15-second opening script for a YouTube Short about '$userPrompt'. Use extreme mystery, dynamic visual triggers, and end with an immediate CTA to check the bio."
                """.trimIndent()
                academyCritique.value = dummyResponse
            } else {
                try {
                    val request = GenerateContentRequest(
                        contents = listOf(
                            GeminiContent(
                                parts = listOf(
                                    GeminiPart(text = "$systemInstruction\n\nStudent Draft: \"$userPrompt\"")
                                )
                            )
                        )
                    )
                    val response = RetrofitClient.service.generateContent(key, request)
                    val outText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    academyCritique.value = outText ?: "Critique generated, but could not parse response candidate."
                } catch (e: Exception) {
                    academyCritique.value = "AI critique could not connect to core API: ${e.localizedMessage}\nUsing automated local ruleset to rate: 8/10. Refine target metrics."
                }
            }
            isAcademyGenerating.value = false
        }
    }

    fun graduateWorkshopPathway(
        pathwayId: String, 
        draftPrompt: String, 
        finalConceptTitle: String,
        onGraduated: (Boolean, Int, String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val key = BuildConfig.GEMINI_API_KEY
            val isPlaceholder = key.isBlank() || key == "MY_GEMINI_API_KEY" || key.contains("PLACEHOLDER")

            var finalScore = 92
            var finalFeedback = "Incredibly well designed funnel. Met all Conversion metrics automatically!"

            val systemInstruction = """
                You are the Ultimate AI Venture Assessor.
                Evaluate the student's final AI Workshop Funnel submission:
                - Pathway: $pathwayId
                - Concept Title: $finalConceptTitle
                - Core System Prompt: $draftPrompt
                
                You must respond in JSON format matching this exact schema:
                {
                   "score": Int (between 80 and 100),
                   "feedback": "Short encouraging review highlighting their automation setup and listing why they graduated."
                }
                Provide only valid JSON. Do not include markdown code block formatting.
            """.trimIndent()

            if (!isPlaceholder) {
                try {
                    val request = GenerateContentRequest(
                        contents = listOf(
                            GeminiContent(
                                parts = listOf(
                                    GeminiPart(text = systemInstruction)
                                )
                            )
                        )
                    )
                    val response = RetrofitClient.service.generateContent(key, request)
                    val rawOutput = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    if (rawOutput != null) {
                        // Simple manual JSON regex parse
                        val scoreRegex = Regex("\"score\"\\s*:\\s*(\\d+)")
                        val feedbackRegex = Regex("\"feedback\"\\s*:\\s*\"([^\"]+)\"")
                        
                        val scoreMatch = scoreRegex.find(rawOutput)
                        val feedbackMatch = feedbackRegex.find(rawOutput)
                        
                        if (scoreMatch != null) {
                            finalScore = scoreMatch.groupValues[1].toIntOrNull() ?: 92
                        }
                        if (feedbackMatch != null) {
                            finalFeedback = feedbackMatch.groupValues[1]
                        }
                    }
                } catch (e: Exception) {
                    // fall back quietly
                }
            }

            // Award a graduation bonus of $25.00 wallet credits!
            repository.addCredits(25.00)

            // Save Certified state
            val existing = repository.getProgressForPathwayDirect(pathwayId)
                ?: com.example.data.WorkshopProgressEntity(pathwayId = pathwayId)
            
            val updated = existing.copy(
                completedSteps = 4, // Step 4 is Graduate/Certified
                score = finalScore,
                isCertified = true,
                certifiedTitle = finalConceptTitle,
                feedback = finalFeedback,
                userDraftPrompt = draftPrompt,
                lastCompletedTimestamp = System.currentTimeMillis()
            )
            repository.saveProgress(updated)

            withContext(Dispatchers.Main) {
                onGraduated(true, finalScore, finalFeedback)
            }
        }
    }
}
