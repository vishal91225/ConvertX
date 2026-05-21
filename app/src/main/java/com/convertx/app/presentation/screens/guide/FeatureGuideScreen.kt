package com.convertx.app.presentation.screens.guide

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.convertx.app.presentation.navigation.Screen
import com.convertx.app.presentation.theme.Nunito
import com.convertx.app.presentation.theme.Outfit
import com.convertx.app.presentation.theme.Primary
import kotlinx.coroutines.delay

// ── Data Models ───────────────────────────────────────────────────────────────
data class FeatureItem(
    val emoji: String,
    val title: String,
    val description: String,
    val howToUse: String,
    val tip: String = "",
    val isNew: Boolean = false,
    val isPro: Boolean = false,
    val navigateTo: String? = null,
    val tags: List<String> = emptyList()
)

data class FeatureCategory(
    val emoji: String,
    val title: String,
    val color: Color,
    val features: List<FeatureItem>
)

// ── All Features Data ─────────────────────────────────────────────────────────
private val allFeatureCategories = listOf(

    FeatureCategory(
        emoji = "🏠",
        title = "Home Screen",
        color = Color(0xFF5B4FCF),
        features = listOf(
            FeatureItem(
                emoji = "🔍",
                title = "Smart Search",
                description = "Koi bhi unit ka naam ya symbol type karo — instantly results milte hain.",
                howToUse = "1. Home screen pe Search icon (🔍) tap karo\n2. Type karo 'mile', 'km', '°F', 'kg'\n3. Result pe tap karo — directly us converter mein jaao",
                tip = "💡 Symbol bhi search hota hai — 'µm' ya '°C' try karo!",
                tags = listOf("beginner", "search")
            ),
            FeatureItem(
                emoji = "📌",
                title = "Pinned Favorites",
                description = "Apni most-used conversions ko home screen pe pin karo for one-tap access.",
                howToUse = "1. Kisi bhi converter mein ⭐ star button tap karo\n2. Home screen pe 'Pinned' row mein dikhega\n3. Tap karo — seedha woh conversion khulega",
                tip = "💡 Max 5 favorites pin kar sako (unlimited coming soon)",
                tags = listOf("beginner", "favorites")
            ),
            FeatureItem(
                emoji = "🕐",
                title = "Recent Conversions",
                description = "Aapki last 5 conversions home screen pe quick access ke liye.",
                howToUse = "1. Koi bhi conversion karo\n2. Home screen pe 'Recent' row mein appear hoga\n3. Tap karo — wapas usi converter mein jaao",
                tip = "💡 History screen mein poori history dekh sako",
                tags = listOf("beginner")
            )
        )
    ),

    FeatureCategory(
        emoji = "⚙️",
        title = "Converter Features",
        color = Color(0xFF00897B),
        features = listOf(
            FeatureItem(
                emoji = "🎤",
                title = "Voice Input",
                description = "Haath gande hoon ya type karna mushkil ho? Bol do aur app convert kar dega!",
                howToUse = "1. Converter screen mein 'Voice' button tap karo\n2. Clearly bolo: 'Five kilometers to miles'\n3. Value automatically fill ho jaati hai",
                tip = "💡 '5 kg to pounds', '100 dollars to rupees' — aise bolo",
                isNew = true,
                tags = listOf("intermediate", "voice")
            ),
            FeatureItem(
                emoji = "🔄",
                title = "Swap Units",
                description = "From aur To units instantly swap karo — ek tap mein reverse conversion.",
                howToUse = "1. Purple circular button (↕) tap karo\n2. Units swap ho jaate hain\n3. Result bhi automatically update hota hai",
                tip = "💡 Button 180° rotate hota hai — satisfying animation!",
                tags = listOf("beginner")
            ),
            FeatureItem(
                emoji = "🧮",
                title = "Math Expressions",
                description = "Convert karne se pehle calculate karo! Input mein directly math likho.",
                howToUse = "1. Input field mein type karo: '5+3'\n2. App pehle calculate karta hai: 8\n3. Phir convert karta hai\n4. '*' '/' '-' '+' sab kaam karta hai",
                tip = "💡 '(10+5)*2 km to miles' bhi try karo!",
                isNew = true,
                tags = listOf("advanced", "math")
            ),
            FeatureItem(
                emoji = "📋",
                title = "Copy Result",
                description = "Result copy karo — paste karo kaheen bhi.",
                howToUse = "1. Result pe long press karo\n2. 'Copied!' snackbar aayega\n3. Ya '📋 Copy' chip tap karo",
                tip = "💡 Full precision copy hoti hai — no rounding",
                tags = listOf("beginner")
            ),
            FeatureItem(
                emoji = "↗️",
                title = "Share as Beautiful Card",
                description = "Conversion ko ek beautiful image card ke roop mein share karo — WhatsApp, Instagram pe!",
                howToUse = "1. '↗ Share' chip tap karo\n2. Beautiful card generate hogi\n3. Share karoo apne friends ke saath",
                tip = "💡 Card mein 'Made with ConvertX' branding hai — free marketing!",
                isNew = true,
                tags = listOf("intermediate", "share")
            ),
            FeatureItem(
                emoji = "📐",
                title = "Formula Viewer",
                description = "Har conversion ka mathematical formula dekho — samjho kaise kaam karta hai.",
                howToUse = "1. '📐 Formula' chip tap karo\n2. Bottom sheet slide up hogi\n3. Formula + explanation padho",
                tip = "💡 Students ke liye bahut useful — exam preparation!",
                tags = listOf("intermediate", "education")
            )
        )
    ),

    FeatureCategory(
        emoji = "⚡",
        title = "Advanced Features",
        color = Color(0xFF7C4DFF),
        features = listOf(
            FeatureItem(
                emoji = "📊",
                title = "Unit Comparison Bars",
                description = "Sab units ko visually compare karo ek animated bar chart mein.",
                howToUse = "1. Converter screen mein '⚡ Advanced' section dekho\n2. '📊 Bars' chip tap karo\n3. Animated bar chart expand hoga\n4. Sabse bada bar = sabse badi value",
                tip = "💡 1 kilometer kitna bada hai vs 1 inch — visually samjho!",
                tags = listOf("advanced", "visual")
            ),
            FeatureItem(
                emoji = "🎓",
                title = "Teacher Mode",
                description = "Step-by-step explanation ki conversion kaise hui — perfect for students!",
                howToUse = "1. '🎓 Teacher' chip tap karo\n2. Step 1: Starting value\n3. Step 2: Base unit conversion\n4. Step 3: Target unit application\n5. ✅ Final answer",
                tip = "💡 Math teacher ho ya student — dono ke liye useful!",
                isNew = true,
                tags = listOf("advanced", "education")
            ),
            FeatureItem(
                emoji = "🔗",
                title = "Conversion Chain",
                description = "A → B → C convert karo! Multiple steps mein convert karo ek chain mein.",
                howToUse = "1. '🔗 Chain' chip tap karo\n2. '+ Add Chain Step' tap karo\n3. Next unit select karo\n4. Chain automatically build hoti hai\n5. 'Clear' se reset karo",
                tip = "💡 km → m → cm → mm — ek hi screen mein!",
                isNew = true,
                tags = listOf("advanced")
            ),
            FeatureItem(
                emoji = "🔢",
                title = "All Units View",
                description = "Ek value ko ek saath sab units mein dekho — scroll karke explore karo.",
                howToUse = "1. Converter screen mein scroll karo\n2. '🔢 All Units' section tap karo\n3. List expand hogi sab units ke saath\n4. Kisi bhi row tap karo — woh 'To' unit ban jaata hai",
                tip = "💡 Highlighted rows = most common units",
                tags = listOf("intermediate")
            ),
            FeatureItem(
                emoji = "✏️",
                title = "Custom Units",
                description = "Apna khud ka unit banao! Jaise '1 Chai Cup = 150 mL'.",
                howToUse = "1. Converter mein '+ Add Custom Unit' tap karo\n2. Naam likho: 'Chai Cup'\n3. Symbol: 'chai'\n4. Factor: 150 (1 chai = 150 mL)\n5. Save karo — ab dropdown mein dikhega!",
                tip = "💡 Cooking ke liye kaam ki cheez — apne portions define karo",
                isNew = true,
                tags = listOf("advanced", "custom")
            ),
            FeatureItem(
                emoji = "🍳",
                title = "Cooking Mode",
                description = "Kitchen mein haath gande hoon toh large buttons aur voice se convert karo!",
                howToUse = "1. Converter screen mein '🍳 Enter Cooking Mode' tap karo\n2. Extra large numbers dikhte hain\n3. Custom number pad use karo\n4. Voice button se bol ke bhi input do\n5. X button se exit karo",
                tip = "💡 Recipe follow karte waqt perfect — no keyboard needed!",
                isNew = true,
                tags = listOf("intermediate", "cooking")
            )
        )
    ),

    FeatureCategory(
        emoji = "🧮",
        title = "Smart Calculators",
        color = Color(0xFF1A237E),
        features = listOf(
            FeatureItem(
                emoji = "🔬",
                title = "Scientific Calculator",
                description = "Full scientific calculator with sin, cos, tan, log, √ aur calculation history.",
                howToUse = "1. Bottom nav mein 🧮 Calculators tap karo\n2. '🔬 Scientific' tab select karo\n3. DEG/RAD toggle karo\n4. Functions: sin(, cos(, tan(, log(, ln(, √(\n5. ANS button se previous result use karo",
                tip = "💡 History panel mein last 5 calculations dekho",
                tags = listOf("advanced", "math")
            ),
            FeatureItem(
                emoji = "📊",
                title = "Percentage & GST",
                description = "Percentage nikalo, GST calculate karo, reverse percentage bhi!",
                howToUse = "1. '📊 Percent' tab\n2. Value aur % dalo\n3. X% of Y, Y+X%, Y-X% sab automatically\n4. GST breakdown: base + tax separate",
                tip = "💡 Quick % buttons: 5%, 10%, 18% GST ke liye!",
                tags = listOf("beginner", "finance")
            ),
            FeatureItem(
                emoji = "💰",
                title = "Tip Calculator",
                description = "Restaurant bill pe tip calculate karo, N logon mein split karo.",
                howToUse = "1. '💰 Tip' tab\n2. Bill amount dalo\n3. Slider se tip % choose karo\n4. Kitne log? — per person amount automatically",
                tip = "💡 'Round up' toggle karo — neat numbers ke liye!",
                tags = listOf("beginner", "lifestyle")
            ),
            FeatureItem(
                emoji = "🏦",
                title = "EMI Calculator",
                description = "Loan EMI calculate karo + prepayment simulator se interest bachao.",
                howToUse = "1. '🏦 EMI' tab\n2. Loan type select karo (rate auto-fill)\n3. Amount, rate, tenure dalo\n4. Neeche 'Prepayment Simulator' se dekho extra ₹X/month kitna bachata hai",
                tip = "💡 1 extra EMI/year = 3-5 years loan khatam jaldi!",
                tags = listOf("intermediate", "finance")
            ),
            FeatureItem(
                emoji = "⚖️",
                title = "BMI Calculator",
                description = "Body Mass Index calculate karo — healthy weight range bhi batata hai.",
                howToUse = "1. '⚖️ BMI' tab\n2. Metric ya Imperial choose karo\n3. Weight aur height dalo\n4. BMI + category dikhega (Normal/Overweight etc.)\n5. 'Need to gain/lose X kg' suggestion bhi",
                tip = "💡 Healthy range: 18.5 – 24.9",
                tags = listOf("beginner", "health")
            ),
            FeatureItem(
                emoji = "💹",
                title = "CAGR Calculator",
                description = "Investment ka annual growth rate nikalo — stocks, mutual funds ke liye.",
                howToUse = "1. '📈 CAGR' tab\n2. Initial investment dalo\n3. Final value dalo\n4. Years dalo\n5. Annual growth % + year-by-year table",
                tip = "💡 Mutual fund returns compare karne ke liye perfect!",
                isNew = true,
                tags = listOf("advanced", "finance")
            ),
            FeatureItem(
                emoji = "💼",
                title = "Salary & Tax",
                description = "CTC se in-hand salary nikalo + Old vs New tax regime compare karo.",
                howToUse = "1. '💼 Salary' tab\n2. Annual CTC dalo\n3. New ya Old regime choose karo\n4. Monthly in-hand salary + complete breakdown\n5. 'Which regime saves more?' answer bhi",
                tip = "💡 FY 2024-25 ke rates use hote hain",
                isNew = true,
                tags = listOf("advanced", "finance", "India")
            ),
            FeatureItem(
                emoji = "📅",
                title = "Age Calculator",
                description = "Exact age nikalo + zodiac sign, heartbeats, breaths, next birthday!",
                howToUse = "1. '📅 Age' tab\n2. Date of birth dalo\n3. Years + Months + Days dikhega\n4. Fun stats: total heartbeats, breaths\n5. Zodiac sign + next birthday countdown",
                tip = "💡 Kisi ke liye birthday card special facts ke saath banao!",
                isNew = true,
                tags = listOf("beginner", "lifestyle")
            ),
            FeatureItem(
                emoji = "🛒",
                title = "Unit Price Comparator",
                description = "Kaunsa product best value deta hai? 2 different sizes compare karo.",
                howToUse = "1. '🛒 Unit Price' tab\n2. Product 1: naam, price, weight\n3. Product 2: naam, price, weight\n4. '+ Add Another' se 5 tak products\n5. 🥇 Best value automatically highlight",
                tip = "💡 500g ₹120 vs 1kg ₹200 — kaunsa sasta? Instantly pata!",
                isNew = true,
                tags = listOf("beginner", "lifestyle", "shopping")
            )
        )
    ),

    FeatureCategory(
        emoji = "💱",
        title = "Currency Features",
        color = Color(0xFFE65100),
        features = listOf(
            FeatureItem(
                emoji = "🌐",
                title = "Live Exchange Rates",
                description = "170+ currencies ke live rates — automatically update hote hain.",
                howToUse = "1. Home screen pe 💱 Currency card tap karo\n2. From currency select karo (USD default)\n3. To currency select karo (INR default)\n4. Amount type karo — instant conversion",
                tip = "💡 Rates har 24 ghante automatically refresh hote hain",
                tags = listOf("beginner", "currency")
            ),
            FeatureItem(
                emoji = "📶",
                title = "Offline Currency",
                description = "Internet nahi? Last cached rates use karta hai — orange banner dikhta hai.",
                howToUse = "1. Airplane mode mein bhi currency converter use karo\n2. Orange '⚠️ Using cached rates' banner dikhega\n3. Rates last update time dikhta hai",
                tip = "💡 Travel mein offline use kar sako — reliable!",
                tags = listOf("beginner", "currency", "offline")
            ),
            FeatureItem(
                emoji = "↑↓",
                title = "Rate Trend Arrow",
                description = "Currency rate badha ya ghata — percentage mein dikhata hai.",
                howToUse = "1. Currency converter use karo\n2. Neeche 'Exchange Rate Info' card dekho\n3. ↑ Green = rate badha, ↓ Red = rate ghata\n4. % change bhi dikhta hai",
                tip = "💡 Best time to exchange money track karo!",
                isNew = true,
                tags = listOf("intermediate", "currency")
            )
        )
    ),

    FeatureCategory(
        emoji = "📋",
        title = "History & Favorites",
        color = Color(0xFF8E24AA),
        features = listOf(
            FeatureItem(
                emoji = "📜",
                title = "Conversion History",
                description = "Sab conversions save hoti hain — date wise grouped, swipe to delete.",
                howToUse = "1. Bottom nav mein 🕐 History tap karo\n2. Today, Yesterday, This Week groups mein organized\n3. Left swipe karo kisi item pe — delete hoga\n4. Tap karo — woh conversion wapas khulegi",
                tip = "💡 History tab mein activity graph bhi dekho!",
                tags = listOf("beginner")
            ),
            FeatureItem(
                emoji = "📊",
                title = "Activity Graph",
                description = "Last 7 days ki conversion activity ek line graph mein — aur top categories.",
                howToUse = "1. History screen mein scroll up karo\n2. Line graph dikhega — last 7 days\n3. Neeche category distribution bars\n4. Pata chale kaunsa category most use karte ho",
                tip = "💡 3+ conversions hone ke baad graph dikhta hai",
                isNew = true,
                tags = listOf("intermediate", "stats")
            ),
            FeatureItem(
                emoji = "⭐",
                title = "Favorites",
                description = "Frequently used conversions pin karo — 2-column beautiful grid.",
                howToUse = "1. Kisi bhi converter mein ⭐ star tap karo\n2. Bottom nav mein ❤️ Favorites tab mein jaao\n3. Swipe karo card ko — remove hoga\n4. Tap karo — directly woh converter khulega",
                tip = "💡 USD→INR, km→mi jaise daily use conversions pin karo",
                tags = listOf("beginner")
            )
        )
    ),

    FeatureCategory(
        emoji = "📤",
        title = "Share & Export",
        color = Color(0xFF00ACC1),
        features = listOf(
            FeatureItem(
                emoji = "📱",
                title = "QR Code Share",
                description = "Conversion ka QR code generate karo — koi bhi scan karke dekh sakta hai.",
                howToUse = "1. Converter mein '↗ Share' chip tap karo\n2. QR dialog mein conversion aur QR code dikhega\n3. 'Share Text' button bhi hai\n4. Dono options se share kar sako",
                tip = "💡 International friends ke saath exchange rates share karo!",
                isNew = true,
                tags = listOf("intermediate", "share")
            ),
            FeatureItem(
                emoji = "📄",
                title = "Export CSV",
                description = "Poori history ek spreadsheet file mein export karo.",
                howToUse = "1. Settings → Data → 'Export History as CSV'\n2. File generate hogi\n3. Google Sheets, Excel mein open karo\n4. Date, Category, Values sab columns mein",
                tip = "💡 Finance tracking ke liye perfect — monthly expense monitor!",
                tags = listOf("advanced", "data")
            ),
            FeatureItem(
                emoji = "📥",
                title = "Import CSV",
                description = "Bulk conversions import karo ek CSV file se.",
                howToUse = "1. Settings → Data → 'Import from CSV'\n2. CSV file select karo\n3. Format: Date, Category, From Value, From Unit, To Value, To Unit\n4. History mein add ho jaati hain",
                tip = "💡 Old phone se new phone pe data migrate karo!",
                isNew = true,
                tags = listOf("advanced", "data")
            )
        )
    ),

    FeatureCategory(
        emoji = "🏠",
        title = "Widget & Shortcuts",
        color = Color(0xFF37474F),
        features = listOf(
            FeatureItem(
                emoji = "📱",
                title = "Home Screen Widget",
                description = "Phone ki home screen pe mini converter — app khule bina convert karo.",
                howToUse = "1. Home screen pe long press karo\n2. 'Widgets' tap karo\n3. ConvertX dhundo\n4. 3 sizes: Small (2×1), Medium (4×1), Large (4×2)\n5. Preferred size drag karke add karo",
                tip = "💡 Large widget mein 3 quick access buttons bhi hain!",
                tags = listOf("intermediate", "widget")
            ),
            FeatureItem(
                emoji = "⚡",
                title = "App Shortcuts",
                description = "App icon long press karo — directly Length, Currency, ya Weight converter mein jaao.",
                howToUse = "1. Home screen pe ConvertX icon ko long press karo\n2. 3 shortcuts dikhenge:\n   • 📏 Length Converter\n   • 💱 Currency Converter\n   • ⚖️ Weight Converter\n3. Tap karo — directly wahan!",
                tip = "💡 Daily use converters ke liye time bachao!",
                tags = listOf("intermediate")
            )
        )
    ),

    FeatureCategory(
        emoji = "🔔",
        title = "Notifications",
        color = Color(0xFFC62828),
        features = listOf(
            FeatureItem(
                emoji = "💡",
                title = "Daily Fun Facts",
                description = "Roz subah 10 baje ek interesting unit/science fact notification.",
                howToUse = "1. Automatically aati hai roz subah 10 baje\n2. Notification tap karo — app khulta hai\n3. 1000+ facts ka database hai\n4. Science, India, Space, Technology — har topic!",
                tip = "💡 Conversation starter ke liye perfect facts!",
                tags = listOf("beginner", "notification")
            ),
            FeatureItem(
                emoji = "💱",
                title = "Currency Rate Alerts",
                description = "Major currencies mein 2%+ change hone par alert milta hai.",
                howToUse = "1. Background mein har 6 ghante check karta hai\n2. INR, EUR, GBP, JPY monitor karta hai\n3. 2% ya zyada change pe notification aati hai\n4. Internet hona zaroori hai",
                tip = "💡 Travel plan kar rahe ho? Rate movement track karo!",
                isNew = true,
                tags = listOf("intermediate", "currency", "notification")
            )
        )
    ),

    FeatureCategory(
        emoji = "⚙️",
        title = "Settings & Customization",
        color = Color(0xFF4527A0),
        features = listOf(
            FeatureItem(
                emoji = "🌙",
                title = "Dark Mode",
                description = "System, Light, ya Dark theme choose karo.",
                howToUse = "1. Settings → Appearance → Theme\n2. System: Phone ke saath change hota hai\n3. Light: Hamesha light mode\n4. Dark: Hamesha dark mode\n5. Instantly apply hota hai",
                tip = "💡 Dynamic Color enable karo — wallpaper ke colors use hote hain (Android 12+)!",
                tags = listOf("beginner", "appearance")
            ),
            FeatureItem(
                emoji = "🎨",
                title = "Dynamic Color",
                description = "Wallpaper ke colors se app ka theme match karo — Material You!",
                howToUse = "1. Settings → Appearance → Dynamic Color toggle on karo\n2. Android 12+ needed\n3. Wallpaper change karo — app ka color bhi change hoga!\n4. Off karo toh manual Accent Color choose karo",
                tip = "💡 6 preset accent colors bhi hain!",
                tags = listOf("intermediate", "appearance")
            ),
            FeatureItem(
                emoji = "🔢",
                title = "Number Format",
                description = "Apne region ke hisaab se number format choose karo.",
                howToUse = "1. Settings → Preferences → Number Format\n2. '1,000.00' — International format\n3. '1.000,00' — European format\n4. '1 000,00' — French format",
                tip = "💡 Indian users ke liye: 1,000.00 format use karo",
                tags = listOf("intermediate", "settings")
            ),
            FeatureItem(
                emoji = "📏",
                title = "Decimal Places",
                description = "Results mein kitne decimal places dikhne chahiye — aap control karo.",
                howToUse = "1. Settings → Preferences → Decimal Places\n2. 2, 4, 6, 8, ya 10 choose karo\n3. Default: 6 decimal places\n4. Scientific notation: very large/small numbers ke liye auto",
                tip = "💡 Currency ke liye 2, engineering ke liye 8+ use karo",
                tags = listOf("advanced", "settings")
            ),
            FeatureItem(
                emoji = "📳",
                title = "Haptic Feedback",
                description = "Tap aur actions pe vibration — premium feel!",
                howToUse = "1. Settings → Preferences → Haptic Feedback toggle\n2. On: Copy, Swap, Error pe vibrate hoga\n3. Off: Koi vibration nahi\n4. 5 different patterns hain",
                tip = "💡 Copy pe success vibration, Error pe different pattern!",
                tags = listOf("beginner", "settings")
            )
        )
    )
)

// ── Main Screen ───────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureGuideScreen(
    onNavigateBack: () -> Unit,
    onNavigateTo: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var exploredCount by remember { mutableStateOf(0) }
    val totalFeatures = allFeatureCategories.sumOf { it.features.size }
    var showBeginner by remember { mutableStateOf(true) }

    val filters = listOf("All", "beginner", "advanced", "finance", "health", "lifestyle", "new")

    // Filter features
    val filteredCategories = remember(searchQuery, selectedFilter, showBeginner) {
        allFeatureCategories.mapNotNull { category ->
            val filtered = category.features.filter { feature ->
                val matchesSearch = searchQuery.isEmpty() ||
                        feature.title.contains(searchQuery, ignoreCase = true) ||
                        feature.description.contains(searchQuery, ignoreCase = true) ||
                        feature.tags.any { it.contains(searchQuery, ignoreCase = true) }

                val matchesFilter = when (selectedFilter) {
                    "All" -> true
                    "new" -> feature.isNew
                    else -> feature.tags.contains(selectedFilter)
                }

                val matchesLevel = if (showBeginner) {
                    feature.tags.contains("beginner") || feature.tags.contains("intermediate")
                } else true

                matchesSearch && matchesFilter
            }
            if (filtered.isNotEmpty()) category.copy(features = filtered) else null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "✨ Feature Guide",
                            fontFamily = Outfit,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            "$exploredCount/$totalFeatures features explored",
                            fontFamily = Nunito,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // ── Hero Banner ──────────────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF5B4FCF), Color(0xFF00897B))
                            )
                        )
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🚀", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Welcome to ConvertX!",
                            fontFamily = Outfit,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Yahan sab features ki complete guide hai.\nEk ek feature explore karo aur master bano! 💪",
                            fontFamily = Nunito,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )
                        Spacer(Modifier.height(16.dp))

                        // Progress bar
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "Features Explored",
                                    fontFamily = Nunito,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    "$exploredCount / $totalFeatures",
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            val progress by animateFloatAsState(
                                targetValue = exploredCount.toFloat() / totalFeatures,
                                animationSpec = tween(600),
                                label = "progress"
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.3f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
            }

            // ── Search Bar ───────────────────────────────────────────────────
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            "Search features...",
                            fontFamily = Nunito,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = null)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary
                    )
                )
            }

            // ── Beginner/Pro Toggle ──────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Mode:",
                        fontFamily = Nunito,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf(
                        "🌱 Beginner" to true,
                        "⚡ All Features" to false
                    ).forEach { (label, isBeg) ->
                        Surface(
                            onClick = { showBeginner = isBeg },
                            shape = RoundedCornerShape(10.dp),
                            color = if (showBeginner == isBeg) Primary
                            else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                label,
                                fontFamily = Nunito,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                color = if (showBeginner == isBeg) Color.White
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // ── Filter Chips ─────────────────────────────────────────────────
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filters) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = {
                                Text(
                                    when (filter) {
                                        "All" -> "🌟 All"
                                        "beginner" -> "🌱 Beginner"
                                        "advanced" -> "⚡ Advanced"
                                        "finance" -> "💰 Finance"
                                        "health" -> "❤️ Health"
                                        "lifestyle" -> "🌟 Lifestyle"
                                        "new" -> "🆕 New"
                                        else -> filter
                                    },
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // ── Feature Categories ────────────────────────────────────────────
            filteredCategories.forEach { category ->
                item {
                    FeatureCategorySection(
                        category = category,
                        onFeatureExplored = { exploredCount = (exploredCount + 1).coerceAtMost(totalFeatures) },
                        onNavigateTo = onNavigateTo
                    )
                }
            }

            // ── Empty State ───────────────────────────────────────────────────
            if (filteredCategories.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🔍", fontSize = 48.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "No features found",
                            fontFamily = Outfit,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )
                        Text(
                            "Try different search terms",
                            fontFamily = Nunito,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ── Footer ────────────────────────────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF5B4FCF), Color(0xFF00897B)))
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🎉", fontSize = 32.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Ab aap ConvertX ke Pro User hain!",
                            fontFamily = Outfit,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Koi bhi feature samajh nahi aaya?\nconvertx.support@gmail.com pe likhо",
                            fontFamily = Nunito,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
    }
}

// ── Feature Category Section ──────────────────────────────────────────────────
@Composable
private fun FeatureCategorySection(
    category: FeatureCategory,
    onFeatureExplored: () -> Unit,
    onNavigateTo: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Category header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(category.color),
                contentAlignment = Alignment.Center
            ) {
                Text(category.emoji, fontSize = 18.sp)
            }
            Text(
                category.title,
                fontFamily = Outfit,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                "${category.features.size}",
                fontFamily = Nunito,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }

        // Feature cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            category.features.forEach { feature ->
                FeatureCard(
                    feature = feature,
                    categoryColor = category.color,
                    onExplored = onFeatureExplored,
                    onNavigateTo = onNavigateTo
                )
            }
        }
    }
}

// ── Feature Card ──────────────────────────────────────────────────────────────
@Composable
private fun FeatureCard(
    feature: FeatureItem,
    categoryColor: Color,
    onExplored: () -> Unit,
    onNavigateTo: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var isExplored by remember { mutableStateOf(false) }

    LaunchedEffect(isExpanded) {
        if (isExpanded && !isExplored) {
            delay(500)
            isExplored = true
            onExplored()
        }
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        onClick = { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Left color accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(categoryColor)
            )

            Column(modifier = Modifier.padding(16.dp)) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Emoji circle
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(categoryColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(feature.emoji, fontSize = 20.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    feature.title,
                                    fontFamily = Outfit,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (feature.isNew) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFF4CAF50)
                                    ) {
                                        Text(
                                            "NEW",
                                            fontFamily = Nunito,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = Color.White,
                                            modifier = Modifier.padding(
                                                horizontal = 5.dp, vertical = 2.dp
                                            )
                                        )
                                    }
                                }
                                if (isExplored) {
                                    Text("✅", fontSize = 12.sp)
                                }
                            }
                            Text(
                                feature.description,
                                fontFamily = Nunito,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp,
                                maxLines = if (isExpanded) Int.MAX_VALUE else 2,
                                overflow = if (isExpanded)
                                    androidx.compose.ui.text.style.TextOverflow.Visible
                                else androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }

                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess
                        else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Expanded content
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically(tween(300)) + fadeIn(tween(300)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(200))
                ) {
                    Column(
                        modifier = Modifier.padding(top = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // How to use
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = categoryColor.copy(alpha = 0.08f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("📖", fontSize = 14.sp)
                                    Text(
                                        "Kaise Use Karein:",
                                        fontFamily = Outfit,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = categoryColor
                                    )
                                }
                                Text(
                                    feature.howToUse,
                                    fontFamily = Nunito,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 22.sp
                                )
                            }
                        }

                        // Pro tip
                        if (feature.tip.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFF3E0),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    feature.tip,
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = Color(0xFFE65100),
                                    modifier = Modifier.padding(12.dp),
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        // Navigate button
                        if (feature.navigateTo != null) {
                            Button(
                                onClick = { onNavigateTo(feature.navigateTo) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = categoryColor
                                )
                            ) {
                                Icon(
                                    Icons.Default.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "Try it Now →",
                                    fontFamily = Nunito,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Tags
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            feature.tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        "#$tag",
                                        fontFamily = Nunito,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(
                                            horizontal = 6.dp, vertical = 3.dp
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}