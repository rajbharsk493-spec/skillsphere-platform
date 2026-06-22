package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.CosmicBackground
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceVariant
import com.example.ui.theme.CosmicPrimary
import com.example.ui.theme.CosmicSecondary
import com.example.ui.theme.CosmicTertiary
import com.example.ui.theme.CosmicTextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                SkillSphereAppContent(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillSphereAppContent(viewModel: MainViewModel) {
    val currentSection by viewModel.currentSection.collectAsStateWithLifecycle()
    val userSession by viewModel.userSession.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Celebrate balloons state
    var showBalloons by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_skillsphere_logo),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, CosmicSecondary, CircleShape)
                        )
                        Text(
                            text = "SkillSphere AI",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    }
                },
                actions = {
                    // Floating Wallet Credits Pill
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = CosmicSurfaceVariant
                        ),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("wallet_card"),
                        border = BorderStroke(1.dp, CosmicSecondary.copy(alpha = 0.5f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Credits Indicator",
                                tint = CosmicSecondary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .rotate(30f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Wallet: $${String.format("%.2f", userSession.credits)}",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CosmicBackground,
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = CosmicSurface,
                tonalElevation = 8.dp
            ) {
                val items = listOf(
                    NavigationItem(ScreenSection.SECURE_AUTH, "Auth", Icons.Default.Lock),
                    NavigationItem(ScreenSection.SOCIAL_FEED, "Feed", Icons.Default.Share),
                    NavigationItem(ScreenSection.GEMINI_HUB, "AI Hub", Icons.Default.Refresh),
                    NavigationItem(ScreenSection.YOUTUBE_AUTOMATION, "YouTube", Icons.Default.PlayArrow),
                    NavigationItem(ScreenSection.WORKSHOP_FUNNEL, "Workshop", Icons.Default.List)
                )

                items.forEach { item ->
                    val selected = currentSection == item.section
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.currentSection.value = item.section },
                        icon = {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (selected) CosmicSecondary else Color.Gray
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) Color.White else Color.Gray
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = CosmicSurfaceVariant
                        )
                    )
                }
            }
        },
        containerColor = CosmicBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentSection,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                },
                label = "SectionTransition"
            ) { section ->
                when (section) {
                    ScreenSection.SECURE_AUTH -> SecureAuthView(viewModel)
                    ScreenSection.SOCIAL_FEED -> SocialFeedView(viewModel)
                    ScreenSection.GEMINI_HUB -> GeminiHubView(viewModel)
                    ScreenSection.YOUTUBE_AUTOMATION -> YouTubeAutomationView(viewModel) {
                        showBalloons = true
                        coroutineScope.launch {
                            delay(4000)
                            showBalloons = false
                        }
                    }
                    ScreenSection.WORKSHOP_FUNNEL -> WorkshopFunnelView(viewModel)
                }
            }

            // Decorative floating celebratory elements
            if (showBalloons) {
                ConfettiAnimationOverlay()
            }
        }
    }
}

data class NavigationItem(
    val section: ScreenSection,
    val label: String,
    val icon: ImageVector
)

// ====================================================
// MODULE 1: SECURE AUTHENTICATION SCREEN
// ====================================================
@Composable
fun SecureAuthView(viewModel: MainViewModel) {
    val context = LocalContext.current
    val userSession by viewModel.userSession.collectAsStateWithLifecycle()
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, CosmicPrimary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Lock Logo",
                        tint = CosmicPrimary,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "End-to-End Secure User Access",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CosmicSecondary)
                        )
                        Text(
                            text = "Zero-Knowledge Encryption Active",
                            color = CosmicSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (!userSession.isLoggedIn) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                    modifier = Modifier.fillMaxWidth().testTag("auth_form_card"),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Access Ecosystem",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = usernameInput,
                            onValueChange = { usernameInput = it },
                            label = { Text("Username / Email") },
                            leadingIcon = { Icon(Icons.Default.AccountBox, "Username Icon") },
                            modifier = Modifier.fillMaxWidth().testTag("username_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CosmicSecondary,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedLabelColor = CosmicSecondary,
                                unfocusedLabelColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text("Secure Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, "Lock Icon") },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) Icons.Default.Check else Icons.Default.Lock,
                                        contentDescription = "Toggle Password Visibility"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("password_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CosmicSecondary,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedLabelColor = CosmicSecondary,
                                unfocusedLabelColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        Button(
                            onClick = {
                                if (usernameInput.isNotBlank()) {
                                    viewModel.handleAuthentication(usernameInput)
                                } else {
                                    viewModel.handleAuthentication("Nexus Catalyst")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("login_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicPrimary)
                        ) {
                            Text(
                                "Unlock Ecosystem Access",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                    modifier = Modifier.fillMaxWidth().testTag("logged_in_card"),
                    border = BorderStroke(1.dp, CosmicSecondary.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val clipboardManager = LocalClipboardManager.current

                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(CosmicPrimary, CosmicSecondary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userSession.username.take(2).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 28.sp
                            )
                        }

                        Text(
                            text = "Identity: ${userSession.username}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )

                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Generated Session Token",
                                    fontSize = 11.sp,
                                    color = CosmicTextSecondary
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = userSession.securityToken,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CosmicSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(userSession.securityToken))
                                            Toast.makeText(context, "Token Copied!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Copy Token",
                                            tint = CosmicSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { viewModel.handleLogout() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f))
                        ) {
                            Text(
                                "Disconnect Session Securely",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ====================================================
// MODULE 2: SOCIAL MEDIA PLATFORM FEED
// ====================================================
@Composable
fun SocialFeedView(viewModel: MainViewModel) {
    val socialPosts by viewModel.socialPosts.collectAsStateWithLifecycle()
    val userSession by viewModel.userSession.collectAsStateWithLifecycle()
    var postInputText by remember { mutableStateOf("") }
    var expandedCreator by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Local state for publishing
    var isTippingEnabledInput by remember { mutableStateOf(false) }
    var defaultTipInCredits by remember { mutableStateOf("5.00") }
    var isExclusiveContentInput by remember { mutableStateOf(false) }

    // Local state for creator settings panel
    var showCreatorSettings by remember { mutableStateOf(false) }
    var settingsSubEnabled by remember { mutableStateOf(false) }
    var settingsSubPrice by remember { mutableStateOf("4.99") }

    // Dialog state for tipping a creator
    var activePostForTip by remember { mutableStateOf<com.example.data.SocialPostEntity?>(null) }
    var tippingAmountInput by remember { mutableStateOf("") }

    // Dialog state for viewing a creator profile / subscribe action
    var activeProfileAuthor by remember { mutableStateOf<String?>(null) }

    // Dropdown filter state for the social feed posts
    var activeFilter by remember { mutableStateOf("All") }
    var filterDropdownExpanded by remember { mutableStateOf(false) }

    // Search query state for keywords within author names or post contents
    var searchQuery by remember { mutableStateOf("") }

    val filteredPosts = remember(socialPosts, activeFilter, searchQuery, userSession.subscribedCreators) {
        val baseFiltered = when (activeFilter) {
            "Subscribed" -> {
                val subbedList = userSession.subscribedCreators.split(",")
                    .map { it.trim().lowercase() }
                    .filter { it.isNotEmpty() }
                socialPosts.filter { post ->
                    subbedList.contains(post.author.trim().lowercase())
                }
            }
            "Trending" -> {
                // Sorters: likes descending, then earnings, then timestamp descending
                socialPosts.sortedWith(
                    compareByDescending<com.example.data.SocialPostEntity> { it.likes }
                        .thenByDescending { it.earnings }
                        .thenByDescending { it.timestamp }
                )
            }
            else -> socialPosts
        }

        if (searchQuery.isBlank()) {
            baseFiltered
        } else {
            val q = searchQuery.trim().lowercase()
            baseFiltered.filter { post ->
                post.author.lowercase().contains(q) || post.content.lowercase().contains(q)
            }
        }
    }

    // Sync settings when session loads
    LaunchedEffect(userSession) {
        settingsSubEnabled = userSession.isCreatorSubscriptionEnabled
        settingsSubPrice = String.format("%.2f", userSession.creatorSubscriptionPrice)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "📱 Skill Sharing Feed",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 20.sp
                )
                Text(
                    text = "Publish AI insights to earn wallet credits",
                    color = CosmicTextSecondary,
                    fontSize = 12.sp
                )
            }

            IconButton(
                onClick = { expandedCreator = !expandedCreator },
                modifier = Modifier
                    .background(CosmicPrimary, CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = if (expandedCreator) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = "Toggle creator block",
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Card 1: Creator Subscription Center
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("creator_sub_center_card"),
            border = BorderStroke(1.dp, CosmicPrimary.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Star, contentDescription = "Sub settings", tint = CosmicSecondary, modifier = Modifier.size(18.dp))
                        Text("👑 Creator Subscription Settings", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                    }
                    Button(
                        onClick = { showCreatorSettings = !showCreatorSettings },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(if (showCreatorSettings) "Hide" else "Manage", color = Color(0xFF0F111A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (showCreatorSettings) {
                    Text("Enable a monthly fee for readers to unlock your custom exclusive content uploads.", color = Color.Gray, fontSize = 11.sp)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Active Subscription Tier", color = Color.White, fontSize = 12.sp)
                        Switch(
                            checked = settingsSubEnabled,
                            onCheckedChange = { settingsSubEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CosmicSecondary,
                                checkedTrackColor = CosmicPrimary
                            )
                        )
                    }
                    
                    if (settingsSubEnabled) {
                        OutlinedTextField(
                            value = settingsSubPrice,
                            onValueChange = { settingsSubPrice = it },
                            label = { Text("Monthly Price (Credits)", color = Color.Gray, fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = CosmicSecondary
                            ),
                            singleLine = true
                        )
                    }
                    
                    Button(
                        onClick = {
                            val priceValue = settingsSubPrice.toDoubleOrNull() ?: 4.99
                            viewModel.updateMySubscriptionSettings(settingsSubEnabled, priceValue)
                            Toast.makeText(context, "Subscription Tier Saved Successfully", Toast.LENGTH_SHORT).show()
                            showCreatorSettings = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save Membership Configuration", color = Color(0xFF0F111A), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                } else {
                    val statusText = if (userSession.isCreatorSubscriptionEnabled) {
                        "Active (Charging $${String.format("%.2f", userSession.creatorSubscriptionPrice)}/month)"
                    } else {
                        "Inactive (Toggle settings to activate dynamic paywall)"
                    }
                    Text(statusText, color = CosmicSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Create post expandable box
        AnimatedVisibility(
            visible = expandedCreator,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                border = BorderStroke(1.dp, CosmicSecondary.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Publish AI Revelation",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    OutlinedTextField(
                        value = postInputText,
                        onValueChange = { postInputText = it },
                        placeholder = { Text("What did you deploy today?", color = Color.White.copy(alpha = 0.4f)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("post_input_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CosmicSecondary,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    // Switches Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Tipping toggle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { isTippingEnabledInput = !isTippingEnabledInput }.padding(4.dp)
                        ) {
                            Checkbox(
                                checked = isTippingEnabledInput,
                                onCheckedChange = { isTippingEnabledInput = it },
                                colors = CheckboxDefaults.colors(checkedColor = CosmicSecondary)
                            )
                            Text("Enable Tips", color = Color.White, fontSize = 12.sp)
                        }

                        // Subscribers only toggle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { isExclusiveContentInput = !isExclusiveContentInput }.padding(4.dp)
                        ) {
                            Checkbox(
                                checked = isExclusiveContentInput,
                                onCheckedChange = { isExclusiveContentInput = it },
                                colors = CheckboxDefaults.colors(checkedColor = CosmicSecondary)
                            )
                            Text("Exclusive Lock", color = Color.White, fontSize = 12.sp)
                        }
                    }

                    if (isTippingEnabledInput) {
                        OutlinedTextField(
                            value = defaultTipInCredits,
                            onValueChange = { defaultTipInCredits = it },
                            label = { Text("Default Tip Amount (Credits)", color = Color.Gray, fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = CosmicSecondary
                            ),
                            singleLine = true
                        )
                    }

                    if (isExclusiveContentInput && !userSession.isCreatorSubscriptionEnabled) {
                        Text(
                            text = "⚡ Configure and enable your monthly subscription tier above so visitors can join your circle and pay fees.",
                            color = CosmicTertiary,
                            fontSize = 11.sp
                        )
                    }

                    Button(
                        onClick = {
                            if (postInputText.isNotBlank()) {
                                val tipValue = defaultTipInCredits.toDoubleOrNull() ?: 1.00
                                viewModel.createPost(
                                    content = postInputText,
                                    isTippingEnabled = isTippingEnabledInput,
                                    defaultTipAmount = tipValue,
                                    isExclusive = isExclusiveContentInput,
                                    exclusivePrice = userSession.creatorSubscriptionPrice
                                ) {
                                    Toast.makeText(context, "Post Shared Globals!", Toast.LENGTH_SHORT).show()
                                    postInputText = ""
                                    isTippingEnabledInput = false
                                    isExclusiveContentInput = false
                                    expandedCreator = false
                                }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("publish_post_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary)
                    ) {
                        Text("Publish", color = Color(0xFF0F111A), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Search Bar for filtering creator posts
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search by author name or keywords...", color = Color.Gray, fontSize = 12.sp) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Search Icon",
                    tint = CosmicSecondary,
                    modifier = Modifier.size(16.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.testTag("clear_search_button")
                    ) {
                        Text("✕", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp)
                .testTag("social_feed_search_bar"),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = CosmicSecondary,
                unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                focusedContainerColor = CosmicSurface,
                unfocusedContainerColor = CosmicSurface
            )
        )

        // Dropdown filter UI row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Feed Module: ${filteredPosts.size} posts found",
                color = CosmicTextSecondary,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )

            Box {
                Button(
                    onClick = { filterDropdownExpanded = true },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceVariant),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("feed_filter_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share, // clean icon represent filtering/sharing
                        contentDescription = "Filter icon",
                        tint = CosmicSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Show: $activeFilter",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (filterDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Dropdown indicator",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }

                DropdownMenu(
                    expanded = filterDropdownExpanded,
                    onDismissRequest = { filterDropdownExpanded = false },
                    modifier = Modifier
                        .background(CosmicSurface)
                        .border(1.dp, CosmicPrimary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .testTag("feed_filter_dropdown_menu")
                ) {
                    listOf("All", "Subscribed", "Trending").forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = when (option) {
                                        "All" -> "🌎 All Posts"
                                        "Subscribed" -> "👥 Subscribed Only"
                                        "Trending" -> "🔥 Trending Posts"
                                        else -> option
                                    },
                                    color = if (activeFilter == option) CosmicSecondary else Color.White,
                                    fontWeight = if (activeFilter == option) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 12.sp
                                )
                            },
                            onClick = {
                                activeFilter = option
                                filterDropdownExpanded = false
                            },
                            modifier = Modifier.testTag("filter_option_$option")
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).testTag("posts_lazy_column"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                RechartsTrendChart(
                    socialPosts = socialPosts,
                    currentUsername = userSession.username
                )
            }

            items(filteredPosts, key = { it.id }) { post ->
                val isMyPost = post.author == userSession.username
                val isSubscribed = userSession.subscribedCreators.split(",")
                    .map { it.trim().lowercase() }
                    .contains(post.author.trim().lowercase())

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                    modifier = Modifier.fillMaxWidth().testTag("post_card_${post.id}")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    activeProfileAuthor = post.author
                                }
                                .padding(4.dp)
                                .testTag("author_header_row_${post.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (post.isCustom) CosmicPrimary else Color(0xFF1E88E5)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = post.author.take(1).uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = post.author,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 14.sp
                                    )
                                    if (post.isExclusive) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(CosmicPrimary.copy(alpha = 0.8f))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text("EXCLUSIVE", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Text(
                                    text = "AI Catalyst (Tap to view profile 👤)",
                                    color = CosmicSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Render locked overlay OR post content
                        if (post.isExclusive && !isSubscribed && !isMyPost) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("unsubscribed_locked_card_${post.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Subscription locked",
                                        tint = CosmicTertiary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "Subscribers Only Content",
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Unlock all exclusive posts and tools published by ${post.author}.",
                                        color = Color.Gray,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = {
                                            viewModel.subscribeToCreator(post.author, post.exclusivePrice) { success ->
                                                if (success) {
                                                    Toast.makeText(context, "Subscription active! Content unlocked.", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    Toast.makeText(context, "Insufficient Wallet Balance!", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("subscribe_button_${post.id}")
                                    ) {
                                        Text(
                                            text = "Subscribe for $${String.format("%.2f", post.exclusivePrice)}/mo", 
                                            color = Color(0xFF0F111A), 
                                            fontWeight = FontWeight.Bold, 
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            if (post.isExclusive) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(BorderStroke(1.dp, CosmicSecondary.copy(alpha = 0.4f)), RoundedCornerShape(8.dp))
                                        .background(CosmicSecondary.copy(alpha = 0.05f))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "🔓 PREMIUM MEMBERSHIP ACCESS:\n" + post.content,
                                        color = Color.White.copy(alpha = 0.95f),
                                        fontSize = 14.sp,
                                        lineHeight = 20.sp
                                    )
                                }
                            } else {
                                Text(
                                    text = post.content,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = Color.White.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Interactive pop like button
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { viewModel.likeSocialPost(post.id) }
                                    .padding(vertical = 4.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Likes count",
                                    tint = CosmicTertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${post.likes} Likes",
                                    color = Color.LightGray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // 'Tip Creator' button for each post
                            val tipAmount = if (post.defaultTipAmount > 0) post.defaultTipAmount else 1.0
                            Button(
                                onClick = {
                                    if (isMyPost) {
                                        Toast.makeText(context, "You cannot tip your own post!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        tippingAmountInput = String.format("%.2f", tipAmount)
                                        activePostForTip = post
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isMyPost) CosmicPrimary.copy(alpha = 0.5f) else CosmicPrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .height(30.dp)
                                    .testTag("tip_creator_button_${post.id}")
                            ) {
                                Icon(Icons.Default.Star, contentDescription = "Tip icon", tint = Color.White, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tip Creator", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Text(
                                text = "Earnings: $${String.format("%.2f", post.earnings)}",
                                color = CosmicSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Seamless Comments Section
                        val commentsList = post.getCommentsList()
                        var commentsExpanded by remember { mutableStateOf(false) }

                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = Color.White.copy(alpha = 0.05f))
                        Spacer(modifier = Modifier.height(6.dp))

                        // Comments toggle ribbon
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { commentsExpanded = !commentsExpanded }
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "💬 Comments (${commentsList.size})",
                                color = CosmicSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("comments_toggle_${post.id}")
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = if (commentsExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "Expand comments",
                                tint = Color.LightGray,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        if (commentsExpanded) {
                            Spacer(modifier = Modifier.height(8.dp))

                            if (commentsList.isEmpty()) {
                                Text(
                                    text = "No comments yet. Write one below to join the discussion!",
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp)
                                )
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    commentsList.forEachIndexed { index, comment ->
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                                                .padding(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = comment.author,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CosmicSecondary,
                                                    fontSize = 11.sp,
                                                    modifier = Modifier.testTag("comment_author_${post.id}_$index")
                                                )
                                                Text(
                                                    text = "Just now",
                                                    color = Color.Gray,
                                                    fontSize = 8.sp,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = comment.commentText,
                                                color = Color.White.copy(alpha = 0.85f),
                                                fontSize = 12.sp,
                                                modifier = Modifier.testTag("comment_text_${post.id}_$index")
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.Start,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                IconButton(
                                                    onClick = {
                                                        viewModel.likeSocialPostComment(post.id, index)
                                                    },
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .testTag("comment_like_button_${post.id}_$index")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Favorite,
                                                        contentDescription = "Like Comment",
                                                        tint = if (comment.likes > 0) CosmicSecondary else Color.Gray.copy(alpha = 0.6f),
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(2.dp))
                                                Text(
                                                    text = "${comment.likes}",
                                                    color = if (comment.likes > 0) CosmicSecondary else Color.Gray,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.testTag("comment_likes_count_${post.id}_$index")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Add Comment inline form
                            var localCommentInput by remember { mutableStateOf("") }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = localCommentInput,
                                    onValueChange = { localCommentInput = it },
                                    placeholder = { Text("Write a response...", color = Color.Gray, fontSize = 11.sp) },
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 12.sp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("post_comment_input_${post.id}"),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = CosmicSecondary,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.12f),
                                        focusedContainerColor = CosmicSurfaceVariant,
                                        unfocusedContainerColor = CosmicSurfaceVariant
                                    )
                                )

                                Button(
                                    onClick = {
                                        if (localCommentInput.isNotBlank()) {
                                            viewModel.addSocialPostComment(post.id, localCommentInput)
                                            localCommentInput = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .height(36.dp)
                                        .testTag("post_comment_submit_${post.id}")
                                ) {
                                    Text(
                                        text = "Post",
                                        color = Color(0xFF0F111A),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog for Sending Custom Tip Credits to creator
    activePostForTip?.let { post ->
        AlertDialog(
            onDismissRequest = { activePostForTip = null },
            title = {
                Text(
                    text = "Tip Creator: ${post.author}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Transfer credits from your wallet directly to ${post.author}. Your current balance is $${String.format("%.2f", userSession.credits)} credits.",
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = tippingAmountInput,
                        onValueChange = { tippingAmountInput = it },
                        label = { Text("Tip Amount (Credits)", color = Color.Gray, fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("custom_tip_amount_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = CosmicSecondary
                        ),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = tippingAmountInput.toDoubleOrNull()
                        if (amount == null || amount <= 0) {
                            Toast.makeText(context, "Please enter a valid credit amount", Toast.LENGTH_SHORT).show()
                        } else if (amount > userSession.credits) {
                            Toast.makeText(context, "Insufficient balance! Your balance is $${String.format("%.2f", userSession.credits)} credits", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.tipCreatorPost(post.id, amount) { success ->
                                if (success) {
                                    Toast.makeText(context, "💸 Confirmation: Tipped $${String.format("%.2f", amount)} directly to ${post.author} successfully!", Toast.LENGTH_LONG).show()
                                    activePostForTip = null
                                } else {
                                    Toast.makeText(context, "Failed: Transfer could not be completed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary),
                    modifier = Modifier.testTag("confirm_tip_button")
                ) {
                    Text("Send Tip", color = Color(0xFF0F111A), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { activePostForTip = null },
                    modifier = Modifier.testTag("dismiss_tip_button")
                ) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = CosmicSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Modal Dialog for Creator User Profiles and Subscription Management
    activeProfileAuthor?.let { authorName ->
        val isSelf = authorName.equals(userSession.username, ignoreCase = true)
        val isAlreadySub = userSession.subscribedCreators.split(",")
            .map { it.trim().lowercase() }
            .contains(authorName.trim().lowercase())
        
        // Retrieve the subscription price from any post of this author, or use default of 4.99
        val creatorPost = socialPosts.find { it.author.equals(authorName, ignoreCase = true) }
        val price = creatorPost?.exclusivePrice ?: 4.99

        AlertDialog(
            onDismissRequest = { activeProfileAuthor = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(CosmicSecondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = authorName.take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F111A),
                            fontSize = 18.sp
                        )
                    }
                    Column {
                        Text(
                            text = authorName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (isSelf) "Logged-in Creator (You)" else "AI & Tech Catalyst Creator",
                            color = CosmicSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Divider(color = Color.White.copy(alpha = 0.08f))

                    Text(
                        text = "Creator Bio & Vision:",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Expert developer in specialized Generative AI models, agentic workflows, and high-impact automated pipeline creation. Sharing exclusive code blueprints and monetization formulas.",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Membership Price:", color = Color.Gray, fontSize = 11.sp)
                                Text("$${String.format("%.2f", price)} Credits/mo", color = CosmicSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Status:", color = Color.Gray, fontSize = 11.sp)
                                val statusText = when {
                                    isSelf -> "Your Account"
                                    isAlreadySub -> "🔓 Subscribed (Access Granted)"
                                    else -> "🔒 Unsubscribed (Locked)"
                                }
                                Text(statusText, color = if (isAlreadySub || isSelf) CosmicSecondary else CosmicTertiary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (isSelf) {
                    Button(
                        onClick = { activeProfileAuthor = null },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary),
                        modifier = Modifier.testTag("dismiss_self_profile")
                    ) {
                        Text("Close Profile", color = Color(0xFF0F111A), fontWeight = FontWeight.Bold)
                    }
                } else if (isAlreadySub) {
                    Button(
                        onClick = { activeProfileAuthor = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                        modifier = Modifier.testTag("dismiss_subbed_profile")
                    ) {
                        Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.subscribeToCreator(authorName, price) { success ->
                                if (success) {
                                    Toast.makeText(context, "🔓 Subscription active! Content unlocked for $authorName.", Toast.LENGTH_LONG).show()
                                    activeProfileAuthor = null
                                } else {
                                    Toast.makeText(context, "Insufficient Wallet Balance! Need $${String.format("%.2f", price)} credits.", Toast.LENGTH_LONG).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary),
                        modifier = Modifier.testTag("profile_subscribe_button")
                    ) {
                        Text("Subscribe with Credits", color = Color(0xFF0F111A), fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                if (!isSelf) {
                    TextButton(
                        onClick = { activeProfileAuthor = null },
                        modifier = Modifier.testTag("cancel_sub_button")
                    ) {
                        Text("Cancel", color = Color.White)
                    }
                }
            },
            containerColor = CosmicSurface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}

// ====================================================
// MODULE 3: GEMINI AI AND SECURE STORAGE UTILS
// ====================================================
@Composable
fun GeminiHubView(viewModel: MainViewModel) {
    val activeTool by viewModel.activeGeminiTool.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = "🧠 Unified Advanced AI Hub",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 20.sp
            )
            Text(
                text = "Direct API orchestration sandbox",
                color = CosmicTextSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Tool selector rows
        TabRow(
            selectedTabIndex = activeTool.ordinal,
            containerColor = CosmicSurface,
            contentColor = CosmicSecondary,
            modifier = Modifier.clip(RoundedCornerShape(8.dp))
        ) {
            val tabs = listOf(
                Pair("Gemini Text", GeminiTool.TEXT_PRO),
                Pair("Canva Studio", GeminiTool.CANVA_WORKSPACE),
                Pair("Cloud Store", GeminiTool.CLOUD_STORAGE)
            )

            tabs.forEachIndexed { index, pair ->
                val active = activeTool == pair.second
                Tab(
                    selected = active,
                    onClick = { viewModel.activeGeminiTool.value = pair.second },
                    text = {
                        Text(
                            pair.first,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.weight(1f)) {
            AnimatedContent(
                targetState = activeTool,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "GeminiToolTransition"
            ) { tool ->
                when (tool) {
                    GeminiTool.TEXT_PRO -> GeminiTextToolView(viewModel)
                    GeminiTool.CANVA_WORKSPACE -> CanvaWorkspaceToolView(viewModel)
                    GeminiTool.CLOUD_STORAGE -> CloudStorageToolView(viewModel)
                }
            }
        }
    }
}

@Composable
fun GeminiTextToolView(viewModel: MainViewModel) {
    val prompt by viewModel.geminiPrompt.collectAsStateWithLifecycle()
    val response by viewModel.geminiResponse.collectAsStateWithLifecycle()
    val generating by viewModel.isGeminiGenerating.collectAsStateWithLifecycle()
    val sandbox by viewModel.isUsingSandbox.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "Ask the Gemini Flash Agent",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { viewModel.geminiPrompt.value = it },
                        placeholder = { Text("Write high-converting advertising hooks for tech trends...", color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth().testTag("gemini_prompt_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CosmicSecondary,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    Button(
                        onClick = { viewModel.generateAIResponse() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("gemini_generate_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicPrimary),
                        enabled = !generating
                    ) {
                        if (generating) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        } else {
                            Text("Orchestrate AI Generation", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (generating || response.isNotEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, CosmicSecondary.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "AI output response",
                                fontWeight = FontWeight.Bold,
                                color = CosmicSecondary,
                                fontSize = 13.sp
                            )
                            if (sandbox) {
                                Text(
                                    "Sandbox Session Mode",
                                    fontSize = 11.sp,
                                    color = CosmicTertiary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (generating && response.isEmpty()) {
                            Text("Connecting neural weights... API response compiling...", color = Color.Gray, fontSize = 13.sp)
                        } else {
                            Text(
                                text = response,
                                color = Color.White,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CanvaWorkspaceToolView(viewModel: MainViewModel) {
    val title by viewModel.canvaTitle.collectAsStateWithLifecycle()
    val subtitle by viewModel.canvaSubtitle.collectAsStateWithLifecycle()
    val theme by viewModel.canvaTheme.collectAsStateWithLifecycle()
    val portfolioDesigns by viewModel.canvaDesigns.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Smart Graphic Formulator",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { viewModel.canvaTitle.value = it },
                        label = { Text("Banner Heading") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CosmicSecondary,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    OutlinedTextField(
                        value = subtitle,
                        onValueChange = { viewModel.canvaSubtitle.value = it },
                        label = { Text("Body Call To Action") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CosmicSecondary,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )

                    // Theme choice Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Indigo Cosmic", "Emerald Teal", "Ruby Red", "Sunset Orange").forEach { style ->
                            val active = theme == style
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (active) CosmicSurfaceVariant else Color.Transparent
                                    )
                                    .border(
                                        1.dp,
                                        if (active) CosmicSecondary else Color.White.copy(alpha = 0.15f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.canvaTheme.value = style }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    style.split(" ")[0], // just pick first word to fit compactly
                                    color = if (active) Color.White else Color.Gray,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        // DESIGN LIVE PREVIEW
        item {
            Text("Design Live Canvas Preview", fontWeight = FontWeight.Bold, color = CosmicTextSecondary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))

            val brush = when (theme) {
                "Emerald Teal" -> Brush.linearGradient(listOf(Color(0xFF00BFA5), Color(0xFF00E676)))
                "Ruby Red" -> Brush.linearGradient(listOf(Color(0xFFD50000), Color(0xFFFF4081)))
                "Sunset Orange" -> Brush.linearGradient(listOf(Color(0xFFFF6D00), Color(0xFFFFD600)))
                else -> Brush.linearGradient(listOf(CosmicPrimary, CosmicSecondary))
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .testTag("canva_live_preview"),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(brush)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.CenterStart),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = title.ifBlank { "LUNCH MASTERCLASS" }.uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle.ifBlank { "UNLOCK REVENUE" },
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.4f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("V1.0 Canva", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    viewModel.publishCanvaDesign()
                    Toast.makeText(context, "Design Saved to Creative Portfolio!", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().testTag("publish_design_button"),
                colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Publish to Portfolio Assets", color = Color(0xFF0F111A), fontWeight = FontWeight.Bold)
            }
        }

        if (portfolioDesigns.isNotEmpty()) {
            item {
                Text("Creative Portfolio HISTORY", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
            }

            items(portfolioDesigns) { design ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(design.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                            Text(design.subtitle, color = Color.Gray, fontSize = 11.sp)
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                design.themeStyle,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                color = CosmicSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CloudStorageToolView(viewModel: MainViewModel) {
    val isUploading by viewModel.isUploadingFile.collectAsStateWithLifecycle()
    val uploadProgress by viewModel.uploadProgress.collectAsStateWithLifecycle()
    val uploadType by viewModel.selectedUploadType.collectAsStateWithLifecycle()
    val cloudFiles by viewModel.cloudFiles.collectAsStateWithLifecycle()
    var inputFileName by remember { mutableStateOf("") }
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Secure Cloud Storage Uploader",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )

                    OutlinedTextField(
                        value = inputFileName,
                        onValueChange = { inputFileName = it },
                        label = { Text("Asset Resource File Name") },
                        placeholder = { Text("e.g. neural-weights-model.keras") },
                        modifier = Modifier.fillMaxWidth().testTag("cloud_filename_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = CosmicSecondary
                        )
                    )

                    // Type Choice Segment Rows
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Model JSON", "Weights Keras", "Prompt Map", "Audio OGG").forEach { type ->
                            val active = uploadType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        if (active) CosmicPrimary else Color.White.copy(alpha = 0.05f)
                                    )
                                    .clickable { viewModel.selectedUploadType.value = type }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    type.split(" ")[0],
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.startCloudUpload(inputFileName)
                            inputFileName = ""
                        },
                        modifier = Modifier.fillMaxWidth().testTag("upload_file_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicPrimary),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !isUploading
                    ) {
                        Text("Connect Secure Upload Engine", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isUploading) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Uploading Secure Key block...", color = CosmicSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("${(uploadProgress * 100).toInt()}%", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = uploadProgress,
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = CosmicSecondary,
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                    }
                }
            }
        }

        if (cloudFiles.isNotEmpty()) {
            item {
                Text("🛡️ AWS / Google Cloud Secure Core", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
            }

            items(cloudFiles) { file ->
                Card(
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Security Active",
                                tint = CosmicSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(file.fileName, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                Text("${file.fileType}   •   ${String.format("%.1f", file.fileSizeMb)} MB", color = Color.Gray, fontSize = 11.sp)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF2E7D32))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(file.status.uppercase(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ====================================================
// MODULE 4: HIGH-CPM USA YOUTUBE AUTOMATION
// ====================================================
@Composable
fun YouTubeAutomationView(viewModel: MainViewModel, onAutomationSucceeded: () -> Unit) {
    val niche by viewModel.youtubeNiche.collectAsStateWithLifecycle()
    val pipelineState by viewModel.youtubeAutomationState.collectAsStateWithLifecycle()
    val activeCampaigns by viewModel.youtubeCampaigns.collectAsStateWithLifecycle()
    val session by viewModel.userSession.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "🎬 USA YouTube Automation Engine",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 20.sp
                )
                Text(
                    text = "High-CPM English Cash Cow Generator (American target channels)",
                    color = CosmicTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Target US High-CPM Market Niche",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp
                    )

                    // Niche dropdown emulator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Luxury & Wealth", "Tech Reviews", "Personal Finance", "Longevity").forEach { choice ->
                            val active = niche == choice
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (active) CosmicPrimary else Color.Transparent
                                    )
                                    .border(
                                        1.dp,
                                        if (active) CosmicSecondary else Color.White.copy(alpha = 0.15f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { viewModel.youtubeNiche.value = choice }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    choice.split(" ")[0],
                                    color = if (active) Color.White else Color.Gray,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Divider(color = Color.White.copy(alpha = 0.1f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Agent Cost:", color = Color.Gray, fontSize = 12.sp)
                        Text("$10.00 Credits", color = CosmicSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            viewModel.deployYouTubeAgent(
                                onStepChanged = { message ->
                                    // Toast or track logs nicely
                                },
                                onCelebrateAndComplete = {
                                    Toast.makeText(context, "USA Video Scheduled!", Toast.LENGTH_LONG).show()
                                    onAutomationSucceeded()
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("deploy_youtube_button"),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CosmicPrimary),
                        enabled = !pipelineState.isRunning
                    ) {
                        Text("Deploy Automated Cash Cow Agent", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // AGENT PROCESSING LOGS STATE
        if (pipelineState.isRunning || pipelineState.currentStep == 5) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Agent Deploy Status Pipeline", fontWeight = FontWeight.Bold, color = CosmicSecondary, fontSize = 13.sp)
                            if (pipelineState.isRunning) {
                                CircularProgressIndicator(color = CosmicSecondary, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.Check, "Success logo", tint = Color.Green, modifier = Modifier.size(16.dp))
                            }
                        }

                        // Automated steps items list
                        listOf(
                            Pair(1, "Scraping viral USA algorithmic keywords..."),
                            Pair(2, "Generating English high-retention script with hooks..."),
                            Pair(3, "Synthesizing authentic American English voice clone..."),
                            Pair(4, "Optimizing SEO tags & Scheduling dispatch on Eastern Time...")
                        ).forEach { stepPair ->
                            val completed = pipelineState.currentStep > stepPair.first || pipelineState.currentStep == 5
                            val active = pipelineState.currentStep == stepPair.first

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (completed) Icons.Default.Check else Icons.Default.PlayArrow,
                                    contentDescription = "Step Indicator",
                                    tint = if (completed) Color.Green else if (active) CosmicSecondary else Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    stepPair.second,
                                    color = if (completed) Color.White else if (active) CosmicSecondary else Color.Gray,
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = pipelineState.statusText,
                            color = CosmicTertiary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        if (activeCampaigns.isNotEmpty()) {
            item {
                Text("Scheduled Cash Cow Campaigns", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
            }

            items(activeCampaigns) { campaign ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(campaign.niche, color = CosmicSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFE53935))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("SCHEDULED", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(campaign.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "SEO Automated Tags: #$niche #Automation #SkillSphereAI #USA_CPM",
                            color = Color.LightGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

// ====================================================
// MODULE 5: AUTOMATED DIGITAL MARKETING MATRIX
// ============// ====================================================
// MODULE 5: AUTOMATED DIGITAL MARKETING MATRIX & ACADEMY
// ====================================================
data class AcademyPathway(
    val id: String,
    val title: String,
    val niche: String,
    val description: String,
    val badgeColor: Color,
    val learningBulletPoints: List<String>,
    val defaultPromptText: String
)

@Composable
fun WorkshopFunnelView(viewModel: MainViewModel) {
    val launchedWorkshops by viewModel.workshops.collectAsStateWithLifecycle()
    val academyProgresses by viewModel.workshopProgresses.collectAsStateWithLifecycle()
    val isAcademyGenerating by viewModel.isAcademyGenerating.collectAsStateWithLifecycle()
    val academyCritique by viewModel.academyCritique.collectAsStateWithLifecycle()
    val userSession by viewModel.userSession.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0 = Academy, 1 = Portfolio Funnels
    var selectedPathwayId by remember { mutableStateOf<String?>(null) }
    
    // Existing portfolio form fields
    var workshopTitle by remember { mutableStateOf("") }
    var workshopPrice by remember { mutableStateOf(19.0) }
    
    // Academy form fields
    var userDraftPromptInput by remember { mutableStateOf("") }
    var userConceptTitleInput by remember { mutableStateOf("") }
    var userConceptPriceSetting by remember { mutableStateOf(49.0) }
    
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val pathways = remember {
        listOf(
            AcademyPathway(
                id = "video",
                title = "AI Video Automator",
                niche = "Faceless Channels & Algorithmic Loops",
                description = "Master retention-engineered scripting, voice synthesis, and high-CPM niche selection.",
                badgeColor = CosmicTertiary,
                learningBulletPoints = listOf(
                    "Identify high CPM segments (Finance, Tech, Longevity) to maximize video monetization.",
                    "Design high-converting retention curves using psychological curiosity loops.",
                    "Generate rich voiceovers employing modern AI speech engines.",
                    "Maximize social payloads by scripting automated hashtags."
                ),
                defaultPromptText = "Create a high-retention 30-second YouTube Short script on 'the trillion dollar space mineral boom' utilizing cosmic themes and dynamic CTA triggers."
            ),
            AcademyPathway(
                id = "copywriting",
                title = "Hyper-Scale Copywriter",
                niche = "Landing Pages & Ad Sets",
                description = "Architect automated high-converting landing copies, marketing banners, and advertising books.",
                badgeColor = CosmicSecondary,
                learningBulletPoints = listOf(
                    "Develop powerful hooks addressing cognitive biases.",
                    "Structure complete copywriting pages using the scientific AIDA model.",
                    "Automate variant generation for seamless A/B marketing splits.",
                    "Configure high-urgency CTAs boosting checkout ratios."
                ),
                defaultPromptText = "Draft a Facebook campaign copywriting copy promoting our overnight AI marketing masterclass. Make it mysterious, punchy, and include dynamic discount codes."
            ),
            AcademyPathway(
                id = "funnel",
                title = "Autonomous Funnel Architect",
                niche = "Conversational Chatbots & Stripe Links",
                description = "Orchestrate multi-agent payment tunnels with integrated conversational elements, Stripe links, and webhooks.",
                badgeColor = CosmicPrimary,
                learningBulletPoints = listOf(
                    "Integrate Stripe sandbox checkouts with zero-latency hooks.",
                    "Configure a conversational purchase bot addressing user objections in real-time.",
                    "Automate high-velocity list building using lead generation triggers.",
                    "Create customized auto-delivery mail pipelines sending digital products immediately."
                ),
                defaultPromptText = "Design a complete conversation wireframe for a lead capturing chat assistant that qualifies high-net-worth coaching leads and delivers a calendar appointment link."
            )
        )
    }

    val selectedPathway = pathways.find { it.id == selectedPathwayId }
    val currentProgress = selectedPathwayId?.let { pid ->
        academyProgresses.find { it.pathwayId == pid }
    }

    // Sync input fields when progress shifts
    LaunchedEffect(selectedPathwayId, currentProgress) {
        if (selectedPathway != null && currentProgress != null) {
            userDraftPromptInput = currentProgress.userDraftPrompt.ifBlank { selectedPathway.defaultPromptText }
            userConceptTitleInput = currentProgress.certifiedTitle.ifBlank { "Elite Automated ${selectedPathway.title}" }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tab Header containing dynamic description
        item {
            Column {
                Text(
                    text = "💼 SkillSphere Funnel Academy",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 22.sp
                )
                Text(
                    text = "Launch, test, and graduate from elite multi-agent AI sales funnels",
                    color = CosmicTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // Beautiful Tab Selector Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CosmicSurface, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("AI Academy", "My Portfolio Portfolio").forEachIndexed { index, label ->
                    val isSelected = activeTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) CosmicSurfaceVariant else Color.Transparent)
                            .clickable { activeTab = index }
                            .padding(vertical = 10.dp)
                            .testTag(if (index == 0) "academy_tab_button" else "portfolio_tab_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) CosmicSecondary else Color.Gray,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // TAB COMPARISON
        if (activeTab == 0) {
            // ============================================
            // TAB 0: AI LANDING & EDUCATION ACADEMY
            // ============================================
            if (selectedPathwayId == null) {
                // SECTION: PATHWAY SELECTOR SCREEN
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .testTag("academy_banner_card"),
                        border = BorderStroke(1.dp, CosmicPrimary.copy(alpha = 0.4f))
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_academy_banner_1782122045122),
                                contentDescription = "Academy Header Banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            // Overlay gradient
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "Elite Interactive Workshops",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    style = LocalTextStyle.current.copy(
                                        shadow = androidx.compose.ui.graphics.Shadow(
                                            color = Color.Black,
                                            blurRadius = 3f
                                        )
                                    )
                                )
                                Text(
                                    text = "Study concepts, draft system prompts, critique with live Gemini AI, and earn $25.00 credits payouts!",
                                    color = CosmicSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Available AI Specialization Pathways",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Loop available pathways
                items(pathways) { pathway ->
                    val progress = academyProgresses.find { it.pathwayId == pathway.id }
                    val currentStep = progress?.completedSteps ?: 0
                    val isCertified = progress?.isCertified ?: false

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pathway_card_${pathway.id}"),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isCertified) Color.Green.copy(alpha = 0.4f) else if (currentStep > 0) CosmicSecondary.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(pathway.badgeColor)
                                    )
                                    Text(
                                        text = pathway.title,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 16.sp
                                    )
                                }

                                // Status Pill
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (isCertified) Color.Green.copy(alpha = 0.15f)
                                            else if (currentStep > 0) CosmicSecondary.copy(alpha = 0.15f)
                                            else Color.White.copy(alpha = 0.05f)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (isCertified) "GRADUATED 🎓" else if (currentStep > 0) "STEP $currentStep/4 ACTIVE" else "NOT ENROLLED",
                                        color = if (isCertified) Color.Green else if (currentStep > 0) CosmicSecondary else Color.LightGray,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Niche: ${pathway.niche}",
                                color = CosmicTextSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = pathway.description,
                                color = Color.LightGray,
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (isCertified) {
                                    Button(
                                        onClick = { selectedPathwayId = pathway.id },
                                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceVariant),
                                        modifier = Modifier
                                            .weight(1.5f)
                                            .height(44.dp)
                                            .testTag("review_certified_btn_${pathway.id}"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text("Review Credentials 📋", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    IconButton(
                                        onClick = {
                                            viewModel.resetPathwayProgress(pathway.id)
                                            Toast.makeText(context, "Lesson Pathway Reset!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(Color.Red.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                            .testTag("reset_pathway_btn_${pathway.id}")
                                    ) {
                                        Icon(Icons.Default.Refresh, "Reset Course progress", tint = Color.Red, modifier = Modifier.size(18.dp))
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            viewModel.startOrEnrollPathway(pathway.id)
                                            selectedPathwayId = pathway.id
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (currentStep > 0) CosmicPrimary else CosmicSecondary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .testTag("enroll_pathway_btn_${pathway.id}"),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Text(
                                            text = if (currentStep > 0) "Continue Learning Module" else "Enroll & Launch Funnel Academy",
                                            color = if (currentStep > 0) Color.White else Color(0xFF0F111A),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // ============================================
                // SECTION: ACTIVE PATHWAY STEP COMPONENT BUILDER
                // ============================================
                val pathway = selectedPathway!!
                val currentStep = currentProgress?.completedSteps ?: 1
                val isCertified = currentProgress?.isCertified ?: false

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { selectedPathwayId = null },
                            modifier = Modifier
                                .background(CosmicSurfaceVariant, CircleShape)
                                .size(36.dp)
                                .testTag("exit_course_button")
                        ) {
                            Text("←", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(pathway.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                            Text("Interactive Study Desk", color = CosmicSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }

                        Box(modifier = Modifier.size(36.dp)) // symmetry spacer
                    }
                }

                // STEP PROGRESS FLOWBAR VISUALIZER
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("Framework", "AI Prompt Lab", "Configuration", "Graduation 🎓").forEachIndexed { index, label ->
                                val stepNum = index + 1
                                val isActive = stepNum == currentStep
                                val isDone = stepNum < currentStep || isCertified
                                val circleColor = if (isDone) Color.Green else if (isActive) CosmicSecondary else Color.Gray.copy(alpha = 0.5f)

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(circleColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isDone) {
                                            Icon(Icons.Default.Check, "Done Step", tint = Color(0xFF0F111A), modifier = Modifier.size(12.dp))
                                        } else {
                                            Text(stepNum.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = label,
                                        fontSize = 8.sp,
                                        textAlign = TextAlign.Center,
                                        color = if (isActive) CosmicSecondary else if (isDone) Color.Green else Color.Gray,
                                        fontWeight = if (isActive || isDone) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // RENDER INDIVIDUAL CORE STEP VIEW CHANNELS
                if (currentStep == 1 && !isCertified) {
                    // STEP 1: READ STRATEGIC BLUEPRINT
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CosmicPrimary.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Info, "Strategy Icon", tint = CosmicSecondary, modifier = Modifier.size(18.dp))
                                    Text("Step 1 of 4: Strategic Blueprint Framework", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    "Learn high-velocity digital marketing frameworks designed specifically for '${pathway.title}'. To automate this funnel successfully, master these key tenets:",
                                    color = Color.LightGray,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                // Render educational points
                                pathway.learningBulletPoints.forEachIndexed { idx, point ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("🔥", fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                        Column {
                                            Text("Axiom ${idx + 1}:", color = CosmicSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                            Text(point, color = Color.White, fontSize = 12.sp)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Divider(color = Color.White.copy(alpha = 0.08f))
                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = { viewModel.updateProgressStep(pathway.id, 2) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CosmicPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("academy_proceed_step_1"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Proceed to Step 2: AI Prompt Lab 🧪", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                } else if (currentStep == 2 && !isCertified) {
                    // STEP 2: ENTER CRITIQUE PROMPT LAB
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CosmicSecondary.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Refresh, "Prompt lab icon", tint = CosmicSecondary, modifier = Modifier.size(18.dp))
                                    Text("Step 2 of 4: The AI Prompt Laboratory", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                                }

                                Text(
                                    "Your system prompt drives the conversational parameters, auto copywriting scripts, and conversion mechanics of this funnel. Draft or modify it below to let AI critiques rate it:",
                                    color = Color.LightGray,
                                    fontSize = 12.sp
                                )

                                OutlinedTextField(
                                    value = userDraftPromptInput,
                                    onValueChange = { userDraftPromptInput = it },
                                    placeholder = { Text("Describe what hooks, scripts, or bot rules this pathway should execute...", color = Color.Gray, fontSize = 12.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp)
                                        .testTag("academy_prompt_draft_tf"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = CosmicSecondary,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                                    ),
                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.runAIPromptCritique(pathway.id, userDraftPromptInput)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary),
                                        enabled = !isAcademyGenerating,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .height(44.dp)
                                            .testTag("academy_critique_run_btn")
                                    ) {
                                        Text(
                                            if (isAcademyGenerating) "Consulting Coach..." else "Critique with AI 🧠",
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F111A),
                                            fontSize = 11.sp
                                        )
                                    }

                                    // Auto reset back
                                    IconButton(
                                        onClick = { userDraftPromptInput = pathway.defaultPromptText },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(CosmicSurfaceVariant, RoundedCornerShape(8.dp))
                                    ) {
                                        Icon(Icons.Default.Refresh, "Restore Default Prompt", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                    }
                                }

                                if (isAcademyGenerating) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(80.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            CircularProgressIndicator(color = CosmicSecondary, modifier = Modifier.size(24.dp))
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("SkillSphere Copywriting Master grading...", color = CosmicTextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                } else if (academyCritique.isNotEmpty()) {
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth().testTag("academy_critique_response_panel")
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Default.Star, "Score", tint = CosmicSecondary, modifier = Modifier.size(14.dp))
                                                Text("AI Coach Critique Feedback Results", color = CosmicSecondary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = academyCritique,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp,
                                                fontFamily = FontFamily.SansSerif
                                            )
                                        }
                                    }
                                }

                                Divider(color = Color.White.copy(alpha = 0.08f))

                                Button(
                                    onClick = { 
                                        viewModel.updateProgressStep(pathway.id, 3, userDraftPromptInput) 
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CosmicPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("academy_proceed_step_2"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Lock Draft & Load Price Config ⚙️", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else if (currentStep == 3 && !isCertified) {
                    // STEP 3: CONVERSIONAL CONFIGURING
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, CosmicPrimary.copy(alpha = 0.2f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Settings, "Config icon", tint = CosmicSecondary, modifier = Modifier.size(18.dp))
                                    Text("Step 3 of 4: Setup Funnel Analytics", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                                }

                                Text(
                                    "Assign operational and commercial branding tags to launch your micro funnel inside the simulator workspace:",
                                    color = Color.LightGray,
                                    fontSize = 12.sp
                                )

                                OutlinedTextField(
                                    value = userConceptTitleInput,
                                    onValueChange = { userConceptTitleInput = it },
                                    label = { Text("Product / Certificate Title Branding") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("academy_concept_title_tf"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedBorderColor = CosmicSecondary,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                                    )
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Product Ticket Price Strategy", color = Color.White, fontSize = 12.sp)
                                        Text("$${userConceptPriceSetting.toInt()}", color = CosmicSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    Slider(
                                        value = userConceptPriceSetting.toFloat(),
                                        onValueChange = { userConceptPriceSetting = it.toDouble() },
                                        valueRange = 10f..250f,
                                        steps = 24,
                                        colors = SliderDefaults.colors(
                                            thumbColor = CosmicSecondary,
                                            activeTrackColor = CosmicSecondary
                                        ),
                                        modifier = Modifier.fillMaxWidth().testTag("academy_price_slider")
                                    )
                                }

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            Text("🤖 CRM Webhook Integration", color = Color.Gray, fontSize = 10.sp)
                                            Text("ACTIVE", color = Color.Green, fontWeight = FontWeight.Bold, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        }
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            Text("💳 Stripe Sandbox Payment payload", color = Color.Gray, fontSize = 10.sp)
                                            Text("SYNCED", color = Color.Green, fontWeight = FontWeight.Bold, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        }
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                            Text("🔥 Simulated CPM Traffic Rate", color = Color.Gray, fontSize = 10.sp)
                                            Text("$32.40 CPM", color = CosmicSecondary, fontWeight = FontWeight.Bold, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }

                                Divider(color = Color.White.copy(alpha = 0.08f))

                                Button(
                                    onClick = { 
                                        viewModel.updateProgressStep(pathway.id, 4) 
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CosmicPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("academy_proceed_step_3"),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Proceed to Step 4: Graduate Academy 🎓", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                } else {
                    // ============================================
                    // STEP 4: GRADUATE & DEPLOY FUNNEL PORTFOLIO
                    // ============================================
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, if (isCertified) Color.Green.copy(alpha = 0.6f) else CosmicSecondary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth().testTag("graduation_assessment_panel")
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(if (isCertified) Color.Green.copy(alpha = 0.15f) else CosmicSecondary.copy(alpha = 0.1f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isCertified) "🎓" else "🏅",
                                        fontSize = 32.sp
                                    )
                                }

                                Text(
                                    text = if (isCertified) "GRADUATED CERTIFICATION ACCREDITED" else "Final Module Evaluation Assessment",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    textAlign = TextAlign.Center
                                )

                                if (!isCertified) {
                                    Text(
                                        text = "The AI Venture Assessor will compile your copywriting parameters, pricing blueprints, and check for cognitive CTA consistency to grade your launch. Click below to proceed:",
                                        color = Color.LightGray,
                                        fontSize = 12.sp,
                                        textAlign = TextAlign.Center
                                    )

                                    Button(
                                        onClick = {
                                            viewModel.graduateWorkshopPathway(
                                                pathwayId = pathway.id,
                                                draftPrompt = userDraftPromptInput,
                                                finalConceptTitle = userConceptTitleInput
                                            ) { success, score, feedback ->
                                                if (success) {
                                                    Toast.makeText(context, "Successfully Certified with score: $score/100!", Toast.LENGTH_LONG).show()
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = CosmicSecondary),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp)
                                            .testTag("academy_run_graduation_btn"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Execute Graduation Assessor & Claim $25 Bonus", color = Color(0xFF0F111A), fontWeight = FontWeight.ExtraBold)
                                    }
                                } else {
                                    // CERTIFICATE ACCREDITATION DISPLAY
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color.Green.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth().testTag("certified_panel")
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "OFFICIAL GRADUATE CREDENTIALS",
                                                fontFamily = FontFamily.Monospace,
                                                color = Color.Green,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = currentProgress?.certifiedTitle ?: userConceptTitleInput,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                fontSize = 18.sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Assessor Score: ${currentProgress?.score ?: 92}/100",
                                                color = CosmicSecondary,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Divider(color = Color.White.copy(alpha = 0.08f))
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = currentProgress?.feedback ?: "Accreditation approved.",
                                                color = Color.LightGray,
                                                fontSize = 11.sp,
                                                textAlign = TextAlign.Center,
                                                lineHeight = 15.sp
                                            )
                                        }
                                    }

                                    // Interoperable Modules Links
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        Text("Ecosystem Integration Hub", fontWeight = FontWeight.Bold, color = CosmicSecondary, fontSize = 11.sp, modifier = Modifier.padding(bottom = 2.dp))

                                        // OPTION 1: DEPLOY TO FUNNEL PORTFOLIO
                                        Button(
                                            onClick = {
                                                viewModel.launchWorkshopFunnel(
                                                    title = currentProgress?.certifiedTitle ?: userConceptTitleInput,
                                                    price = userConceptPriceSetting
                                                ) { msg ->
                                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                    activeTab = 1 // redirect to see it in action!
                                                    selectedPathwayId = null
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CosmicPrimary),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                                .testTag("academy_deploy_to_portfolio_btn")
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Default.Add, "Deploy Icon", tint = Color.White, modifier = Modifier.size(16.dp))
                                                Text("Sync to Live Portfolio Tunnels", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }

                                        // OPTION 2: PUBLISH TO SOCIAL FEED
                                        Button(
                                            onClick = {
                                                val certTitle = currentProgress?.certifiedTitle ?: userConceptTitleInput
                                                val postContent = """
                                                    🎓 [SkillSphere Funnel Academy Certification]
                                                    
                                                    Successfully graduated from the "${pathway.title}" pathway!
                                                    🏆 Final Assessor Score: ${currentProgress?.score ?: 92}/100
                                                    💡 Workshop Concept: "$certTitle"
                                                    ⚙️ Core AI System Prompt: "${draftPromptTextTrunc(userDraftPromptInput)}"
                                                    
                                                    Unlocked a $25 graduation bonus in credits and synced to livestream matrix sales!
                                                """.trimIndent()
                                                
                                                viewModel.createPost(
                                                    content = postContent,
                                                    isTippingEnabled = true,
                                                    defaultTipAmount = 2.0
                                                ) {
                                                    Toast.makeText(context, "Certificate shared on Social Feed!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CosmicSurfaceVariant),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                                .testTag("academy_share_feed_btn")
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Default.Share, "Share Icon", tint = CosmicSecondary, modifier = Modifier.size(16.dp))
                                                Text("Publish & Share Certificate to Feed", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            }
                                        }

                                        // OPTION 3: REVIEW / RETRY PROGRESS
                                        Button(
                                            onClick = {
                                                viewModel.resetPathwayProgress(pathway.id)
                                                Toast.makeText(context, "Lesson progress reset! Draft a more competitive funnel.", Toast.LENGTH_SHORT).show()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                            border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.4f)),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                                .testTag("academy_retake_course_btn")
                                        ) {
                                            Text("Recalibrate & Retry Lesson Pathway 🔄", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // ============================================
            // TAB 1: PRE-EXISTING ORIGINAL BUSINESS LOGIC (PORTFOLIO)
            // ============================================
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Orchestrate New Funnel Matrix",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 14.sp
                        )

                        OutlinedTextField(
                            value = workshopTitle,
                            onValueChange = { workshopTitle = it },
                            label = { Text("Workshop Concept / Theme") },
                            placeholder = { Text("AI Income Growth Matrix 2026") },
                            modifier = Modifier.fillMaxWidth().testTag("workshop_title_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = CosmicSecondary,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Ticket Price: $${workshopPrice.toInt()}",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Slider(
                                value = workshopPrice.toFloat(),
                                onValueChange = { workshopPrice = it.toDouble() },
                                valueRange = 5f..150f,
                                steps = 29,
                                modifier = Modifier.weight(2f),
                                colors = SliderDefaults.colors(
                                    thumbColor = CosmicSecondary,
                                    activeTrackColor = CosmicSecondary
                                )
                            )
                        }

                        Divider(color = Color.White.copy(alpha = 0.08f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Deployment Budget Fee:", color = Color.Gray, fontSize = 11.sp)
                            Text("$15.00 Credits", color = CosmicSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val finalTitle = workshopTitle.ifBlank { "Unleashing AI Growth Matrix" }
                                viewModel.launchWorkshopFunnel(finalTitle, workshopPrice) { message ->
                                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                    workshopTitle = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("launch_workshop_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = CosmicPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Create Auto-Funnel Campaign", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
                        }
                    }
                }
            }

            if (launchedWorkshops.isNotEmpty()) {
                item {
                    Text(
                        text = "Active Automated Campaigns Matrix",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(launchedWorkshops) { workshop ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CosmicSurfaceVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🚀 " + workshop.title,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CosmicSurface),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        "Ticket: $${workshop.ticketPrice.toInt()}",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 11.sp,
                                        color = CosmicSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Stats counters ticking live
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Dynamic ticket Sales", fontSize = 11.sp, color = Color.LightGray)
                                    Text("${workshop.ticketSales} Tickets Sold", fontWeight = FontWeight.ExtraBold, color = Color.White, fontSize = 15.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Total automatic profit", fontSize = 11.sp, color = Color.LightGray)
                                    Text("$${String.format("%.2f", workshop.totalEarnings)}", fontWeight = FontWeight.ExtraBold, color = Color(0xFF00E676), fontSize = 15.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Divider(color = Color.White.copy(alpha = 0.08f))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Automation funnel live checklists
                            Text("Active Funnel Agent Nodes", fontWeight = FontWeight.Bold, color = CosmicSecondary, fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, "Active check", tint = Color.Green, modifier = Modifier.size(14.dp))
                                Text("Auto Landing Page live: ${workshop.liveLandingUrl}", color = Color.LightGray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, "Active check", tint = Color.Green, modifier = Modifier.size(14.dp))
                                Text("Ad Generator: Marketing graphics active", color = Color.LightGray, fontSize = 11.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Check, "Active check", tint = Color.Green, modifier = Modifier.size(14.dp))
                                Text("Conversion Chatbot: Stripe sandbox integrations linked", color = Color.LightGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun draftPromptTextTrunc(text: String): String {
    return if (text.length > 50) text.take(50) + "..." else text
}

// Custom overlay for high-fidelity interactive celebration
@Composable
fun ConfettiAnimationOverlay() {
    val transition = rememberInfiniteTransition(label = "ConfettiInfinite")
    val scaleFactor by transition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ScaleFactor"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.scale(scaleFactor)
        ) {
            Text(
                "🚀 AGENT DEPLOYED 🚀",
                fontWeight = FontWeight.ExtraBold,
                color = CosmicSecondary,
                fontSize = 24.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "CONGRATULATIONS!",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("🎈", "🎉", "🔥", "📈", "🇺🇸").forEach { sym ->
                    Text(sym, fontSize = 42.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultAppPreview() {
    MyApplicationTheme {
        SkillSphereAppContent(MainViewModel(ApplicationProviderDummy()))
    }
}

// Helper to compile preview with dummy application context if needed
class ApplicationProviderDummy : android.app.Application()

@Composable
fun RechartsTrendChart(
    socialPosts: List<com.example.data.SocialPostEntity>,
    currentUsername: String
) {
    // 1. Calculate user's total post earnings
    val myPosts = socialPosts.filter { it.author.equals(currentUsername, ignoreCase = true) }
    val totalPostEarnings = myPosts.sumOf { it.earnings }

    // 2. Generate 30 cumulative historical data points.
    val dataPoints = remember(totalPostEarnings) {
        val points = DoubleArray(30)
        val baseStart = 15.0 // starting baseline earnings on Day 1
        for (i in 0 until 30) {
            val fraction = i / 29.0
            val growthCurve = fraction * 55.0
            val wave = kotlin.math.sin(fraction * 12.0) * 2.5
            // Add real-time earnings progressively
            val realTimeContribution = fraction * totalPostEarnings
            points[i] = baseStart + growthCurve + wave + realTimeContribution
        }
        points
    }

    val maxEarnings = dataPoints.maxOrNull() ?: 100.0
    val minEarnings = dataPoints.minOrNull() ?: 0.0
    val range = (maxEarnings - minEarnings).coerceAtLeast(10.0)

    // Interactive selection tracking state
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.5.dp, CosmicPrimary.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .testTag("recharts_trend_chart_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Section mimicking Recharts legend/title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CosmicSecondary)
                        )
                        Text(
                            text = "Cumulative Creator Earnings (30-Day Trend)",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "Powered by Recharts Native Canvas Engine",
                        color = CosmicTextSecondary,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CosmicSecondary.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Real-time Delta: +$${String.format("%.2f", totalPostEarnings)}",
                        color = CosmicSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Current highlight Metric Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val hoveredValue = selectedIndex?.let { dataPoints[it] } ?: dataPoints.last()
                val hoveredDay = selectedIndex?.let { "Day ${it + 1}" } ?: "Day 30 (Latest)"

                Column {
                    Text(
                        text = "$${String.format("%.2f", hoveredValue)}",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = "$hoveredDay cumulative balance",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Trend up icon",
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "18.4% MoM",
                        color = Color(0xFF00E676),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chart area canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .pointerInput(dataPoints) {
                        detectTapGestures(
                            onPress = { offset ->
                                val width = size.width
                                val stepWidth = width / 29f
                                val index = (offset.x / stepWidth).roundToInt().coerceIn(0, 29)
                                selectedIndex = index
                                tryAwaitRelease()
                                selectedIndex = null
                            }
                        )
                    }
                    .testTag("recharts_trend_canvas_container")
            ) {
                val gridColor = Color.White.copy(alpha = 0.05f)
                val strokeBrush = Brush.horizontalGradient(
                    colors = listOf(CosmicPrimary, CosmicSecondary)
                )
                val fillBrush = Brush.verticalGradient(
                    colors = listOf(CosmicSecondary.copy(alpha = 0.25f), Color.Transparent)
                )

                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height

                    // 1. Grid
                    val gridLinesCount = 4
                    for (g in 0..gridLinesCount) {
                        val y = (canvasHeight / gridLinesCount) * g
                        drawLine(
                            color = gridColor,
                            start = androidx.compose.ui.geometry.Offset(0f, y),
                            end = androidx.compose.ui.geometry.Offset(canvasWidth, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // 2. Map coordinates
                    val stepWidth = canvasWidth / 29f
                    val bottomPadding = 12.dp.toPx()
                    val topPadding = 12.dp.toPx()
                    val drawHeight = canvasHeight - bottomPadding - topPadding

                    val coords = dataPoints.mapIndexed { idx, value ->
                        val x = idx * stepWidth
                        val norm = (value - minEarnings) / range
                        val y = canvasHeight - bottomPadding - (norm * drawHeight).toFloat()
                        androidx.compose.ui.geometry.Offset(x, y)
                    }

                    // 3. Fill Path under curve
                    val areaPath = androidx.compose.ui.graphics.Path().apply {
                        if (coords.isNotEmpty()) {
                            moveTo(coords.first().x, canvasHeight)
                            lineTo(coords.first().x, coords.first().y)
                            for (i in 1 until coords.size) {
                                val prev = coords[i - 1]
                                val curr = coords[i]
                                val controlX1 = prev.x + (curr.x - prev.x) / 2f
                                val controlY1 = prev.y
                                val controlX2 = prev.x + (curr.x - prev.x) / 2f
                                val controlY2 = curr.y
                                cubicTo(controlX1, controlY1, controlX2, controlY2, curr.x, curr.y)
                            }
                            lineTo(coords.last().x, canvasHeight)
                            close()
                        }
                    }
                    drawPath(path = areaPath, brush = fillBrush)

                    // 4. Stroke Path curve
                    val linePath = androidx.compose.ui.graphics.Path().apply {
                        if (coords.isNotEmpty()) {
                            moveTo(coords.first().x, coords.first().y)
                            for (i in 1 until coords.size) {
                                val prev = coords[i - 1]
                                val curr = coords[i]
                                val controlX1 = prev.x + (curr.x - prev.x) / 2f
                                val controlY1 = prev.y
                                val controlX2 = prev.x + (curr.x - prev.x) / 2f
                                val controlY2 = curr.y
                                cubicTo(controlX1, controlY1, controlX2, controlY2, curr.x, curr.y)
                            }
                        }
                    }
                    drawPath(
                        path = linePath,
                        brush = strokeBrush,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 3.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    )

                    // 5. Active tracking dot / hover line
                    val hoverIndex = selectedIndex
                    if (hoverIndex != null && hoverIndex in coords.indices) {
                        val activeCoord = coords[hoverIndex]

                        drawLine(
                            color = CosmicSecondary.copy(alpha = 0.5f),
                            start = androidx.compose.ui.geometry.Offset(activeCoord.x, 0f),
                            end = androidx.compose.ui.geometry.Offset(activeCoord.x, canvasHeight),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                intervals = floatArrayOf(10f, 10f),
                                phase = 0f
                            )
                        )

                        drawCircle(
                            color = CosmicSecondary.copy(alpha = 0.35f),
                            radius = 8.dp.toPx(),
                            center = activeCoord
                        )

                        drawCircle(
                            color = CosmicSecondary,
                            radius = 4.dp.toPx(),
                            center = activeCoord
                        )
                    } else {
                        coords.lastOrNull()?.let { lastCoord ->
                            drawCircle(
                                color = CosmicSecondary.copy(alpha = 0.25f),
                                radius = 7.dp.toPx(),
                                center = lastCoord
                            )
                            drawCircle(
                                color = CosmicSecondary,
                                radius = 3.5.dp.toPx(),
                                center = lastCoord
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // X-Axis
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Day 1", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text("Day 15", color = Color.Gray, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                Text("Day 30 (Peak)", color = CosmicSecondary, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = Color.White.copy(alpha = 0.08f))
            Spacer(modifier = Modifier.height(12.dp))

            // Revenue Streams Title
            Text(
                text = "Revenue Stream Diagnostics",
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 11.sp,
                fontFamily = FontFamily.SansSerif
            )
            Spacer(modifier = Modifier.height(8.dp))

            val currentValue = selectedIndex?.let { dataPoints[it] } ?: dataPoints.last()
            val tipsShare = currentValue * 0.40
            val subShare = currentValue * 0.35
            val adsShare = currentValue * 0.25

            // Custom Segmented Progress Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White.copy(alpha = 0.05f))
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.40f)
                        .fillMaxHeight()
                        .background(CosmicSecondary)
                )
                Box(
                    modifier = Modifier
                        .weight(0.35f)
                        .fillMaxHeight()
                        .background(CosmicPrimary)
                )
                Box(
                    modifier = Modifier
                        .weight(0.25f)
                        .fillMaxHeight()
                        .background(CosmicTertiary)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Income Breakdown Labels and dynamic values
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Tips Share
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(CosmicSecondary)
                        )
                        Text("Tips (40%)", color = Color.LightGray, fontSize = 9.sp)
                    }
                    Text(
                        text = "$${String.format("%.2f", tipsShare)}",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.testTag("earnings_breakdown_tips")
                    )
                }

                // Subscriptions Share
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(CosmicPrimary)
                        )
                        Text("Subs (35%)", color = Color.LightGray, fontSize = 9.sp)
                    }
                    Text(
                        text = "$${String.format("%.2f", subShare)}",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.testTag("earnings_breakdown_subs")
                    )
                }

                // Ad Revenue Share
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(CosmicTertiary)
                        )
                        Text("Ads (25%)", color = Color.LightGray, fontSize = 9.sp)
                    }
                    Text(
                        text = "$${String.format("%.2f", adsShare)}",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier.testTag("earnings_breakdown_ads")
                    )
                }
            }
        }
    }
}
