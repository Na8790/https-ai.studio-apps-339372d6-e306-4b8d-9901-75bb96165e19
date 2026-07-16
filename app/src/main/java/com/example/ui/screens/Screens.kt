package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.*
import com.example.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

// ----------------- COLOR PALETTE (BOLD TYPOGRAPHY DESIGN THEME) -----------------
object AppColors {
    val DeepRust = Color(0xFF9C4323)     // Deep rust red
    val SoftSandy = Color(0xFFFCF8F6)    // Cream peach sand
    val DarkClay = Color(0xFF201A18)     // Charcoal clay / dark black
    val HoneyGold = Color(0xFFE29525)    // Honey Gold
    val OasisGreen = Color(0xFF1B633E)   // Palm oasis green
    val SeaBlue = Color(0xFF145D7E)      // Red Sea blue
    val RosePink = Color(0xFFD4738C)     // Taif Rose pink
    val GlassWhite = Color(0xDCFFFFFF)   // Frosted white card background
    val TextMuted = Color(0xFF7A6A65)
    
    // Theme additions
    val LightPeach = Color(0xFFFFDBCC)   // #FFDBCC
    val BorderColor = Color(0xFFF0EAE8)  // #F0EAE8
    val LightBlue = Color(0xFFD8E2FF)    // #D8E2FF
    val BrightBlue = Color(0xFF005AC1)   // #005AC1
    val LightGray = Color(0xFFF1F0F4)    // #F1F0F4
}

// ----------------- MAIN APP SCAFFOLD CONTEXT -----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(viewModel: AppViewModel) {
    var currentScreen by remember { mutableStateOf("home") }
    val context = LocalContext.current

    // Observe DB states for badges or summaries on home
    val experiences by viewModel.experiences.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val smartTrips by viewModel.smartTrips.collectAsStateWithLifecycle()
    val surpriseTrips by viewModel.surpriseTrips.collectAsStateWithLifecycle()
    val gifts by viewModel.gifts.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .background(Color.White)
                    .border(BorderStroke(1.dp, AppColors.BorderColor), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Navigation items in RTL arrangement
                val items = listOf(
                    Triple("gifts", "الهدايا", Icons.Default.CardGiftcard),
                    Triple("surprise_trips", "الرحلات الغامضة", Icons.Default.Casino),
                    Triple("smart_trips", "السفر الذكي", Icons.Default.Map),
                    Triple("experiences", "التجارب المحلية", Icons.Default.CompassCalibration),
                    Triple("home", "الرئيسية", Icons.Default.Home)
                )

                items.forEach { (route, label, icon) ->
                    val isSelected = currentScreen == route
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                indication = null,
                                onClick = { currentScreen = route }
                            )
                            .testTag("nav_tab_$route")
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(AppColors.LightPeach)
                                    .padding(horizontal = 18.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = AppColors.DeepRust,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = Color.Gray.copy(alpha = 0.6f),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) AppColors.DeepRust else Color.Gray.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.SoftSandy)
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = currentScreen,
                animationSpec = tween(300),
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    "home" -> HomeScreen(
                        viewModel = viewModel,
                        bookings = bookings,
                        smartTrips = smartTrips,
                        surpriseTrips = surpriseTrips,
                        gifts = gifts,
                        onNavigateToScreen = { currentScreen = it }
                    )
                    "experiences" -> ExperiencesScreen(viewModel = viewModel)
                    "smart_trips" -> SmartTripsScreen(viewModel = viewModel, savedTrips = smartTrips)
                    "surprise_trips" -> SurpriseTripsScreen(viewModel = viewModel, surpriseTrips = surpriseTrips)
                    "gifts" -> GiftsScreen(viewModel = viewModel, experiences = experiences, sentGifts = gifts)
                }
            }
        }
    }
}

// ----------------- HEADER REUSABLE COMPOSABLE -----------------
@Composable
fun AppHeader(title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.SoftSandy)
            .padding(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left part: Avatar badge
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(AppColors.LightPeach),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "MT",
                color = AppColors.DeepRust,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
            )
        }

        // Right part: RTL texts (Title and Subtitle)
        Column(
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = subtitle.uppercase(),
                color = AppColors.DeepRust,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                textAlign = TextAlign.End
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (title.endsWith(".")) title else "$title.",
                color = AppColors.DarkClay,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.End,
                lineHeight = 36.sp
            )
        }
    }
}

// ----------------- 1. HOME SCREEN -----------------
@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    bookings: List<BookedExperience>,
    smartTrips: List<SmartTrip>,
    surpriseTrips: List<SurpriseTrip>,
    gifts: List<Gift>,
    onNavigateToScreen: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            AppHeader(
                title = "مرحباً بك في تِجربة",
                subtitle = "اكتشف عراقة الماضي ومتعة السفر والرحلات المحلية الذكية"
            )
        }

        // Stats Banner (Flat, Bold Border, Rounded 32dp)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(32.dp),
                border = BorderStroke(1.dp, AppColors.BorderColor),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeStatItem(count = bookings.size, label = "تجارب محجوزة", color = AppColors.OasisGreen)
                    HomeStatItem(count = smartTrips.size + surpriseTrips.size, label = "رحلات ذكية", color = AppColors.DeepRust)
                    HomeStatItem(count = gifts.size, label = "هدايا مرسلة", color = AppColors.HoneyGold)
                }
            }
        }

        // Featured Surprise Trip Card (From the Design HTML, Rounded 32dp)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { onNavigateToScreen("surprise_trips") }
                    .testTag("hero_surprise_card"),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.DeepRust),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Overlapping avatar circles on top-left
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(top = 24.dp, start = 24.dp),
                        horizontalArrangement = Arrangement.spacedBy((-8).dp)
                    ) {
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).border(2.dp, AppColors.DeepRust, CircleShape).background(Color.White.copy(alpha = 0.3f)))
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).border(2.dp, AppColors.DeepRust, CircleShape).background(Color.White.copy(alpha = 0.5f)))
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).border(2.dp, AppColors.DeepRust, CircleShape).background(Color.White.copy(alpha = 0.7f)))
                    }

                    // Content on center-right
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 24.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "رحلة مفاجئة؟",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "حدد ميزانيتك واترك الباقي علينا. وجهتك سر حتى الانطلاق.",
                            color = AppColors.LightPeach,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 16.sp,
                            modifier = Modifier.widthIn(max = 240.dp)
                        )
                    }
                }
            }
        }

        // Quick Navigation Grid Title (Bold Typography Style)
        item {
            Text(
                text = "استكشف خدمات المنصة.",
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = AppColors.DarkClay,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 20.dp, end = 24.dp, bottom = 8.dp),
                textAlign = TextAlign.End
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f)) {
                        QuickNavCard(
                            title = "التجارب المحلية",
                            desc = "احجز تجارب حقيقية مع نحالين ومزارعين وصيادين محليين",
                            icon = Icons.Default.CompassCalibration,
                            color = AppColors.OasisGreen,
                            onClick = { onNavigateToScreen("experiences") }
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        QuickNavCard(
                            title = "السفر الذكي",
                            desc = "صمم رحلتك المتكاملة بذكاء اصطناعي حسب ميزانيتك",
                            icon = Icons.Default.Map,
                            color = AppColors.SeaBlue,
                            onClick = { onNavigateToScreen("smart_trips") }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.weight(1f)) {
                        QuickNavCard(
                            title = "رحلة غامضة مفاجئة",
                            desc = "حدد ميزانيتك ودعنا ننظم رحلتك ونكشف وجهتها قبل ٢٤ ساعة",
                            icon = Icons.Default.Casino,
                            color = AppColors.DeepRust,
                            onClick = { onNavigateToScreen("surprise_trips") }
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        QuickNavCard(
                            title = "إهداء تجربة",
                            desc = "اشترِ رحلة أو تجربة مميزة وقدمها كهدية مغلفة بالحب لأصدقائك",
                            icon = Icons.Default.CardGiftcard,
                            color = AppColors.RosePink,
                            onClick = { onNavigateToScreen("gifts") }
                        )
                    }
                }
            }
        }

        // Active Booked Experiences Title (Bold Typography Style)
        item {
            Text(
                text = "حجوزات تجاربك الحالية.",
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = AppColors.DarkClay,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 8.dp),
                textAlign = TextAlign.End
            )
        }

        if (bookings.isEmpty()) {
            item {
                EmptyStateCard(
                    message = "لا توجد تجارب محجوزة حالياً. ابدأ مغامرتك واحجز تجربتك المحلية الأولى الآن!",
                    icon = Icons.Default.ConfirmationNumber,
                    buttonText = "استعرض التجارب المحلية",
                    onButtonClick = { onNavigateToScreen("experiences") }
                )
            }
        } else {
            items(bookings) { booking ->
                BookedExperienceItem(booking)
            }
        }

        // My Saved Smart Trips Title (Bold Typography Style)
        item {
            Text(
                text = "خطط رحلاتك الذكية.",
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                color = AppColors.DarkClay,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 8.dp),
                textAlign = TextAlign.End
            )
        }

        if (smartTrips.isEmpty()) {
            item {
                EmptyStateCard(
                    message = "لا تملك خطط رحلات محفوظة. جرب السفر الذكي ودع الذكاء اصطناعي يخطط لك!",
                    icon = Icons.Default.Map,
                    buttonText = "ابدأ التخطيط الذكي",
                    onButtonClick = { onNavigateToScreen("smart_trips") }
                )
            }
        } else {
            items(smartTrips.take(3)) { trip ->
                SavedTripItem(trip)
            }
        }
    }
}

@Composable
fun HomeStatItem(count: Int, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count.toString(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun QuickNavCard(
    title: String,
    desc: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clickable { onClick() }
            .testTag("nav_card_${title}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = AppColors.DarkClay,
                    textAlign = TextAlign.End
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
fun BookedExperienceItem(booking: BookedExperience) {
    val formattedDate = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date(booking.bookingDate))
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Price & Status Block
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = "${booking.totalPrice} ريال",
                    color = AppColors.DeepRust,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AppColors.OasisGreen.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = booking.status,
                        color = AppColors.OasisGreen,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Info Block
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(1f).padding(end = 12.dp)
            ) {
                Text(
                    text = booking.experienceTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = AppColors.DarkClay,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "المضيف: ${booking.host}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "التاريخ: $formattedDate | الأشخاص: ${booking.numberOfPeople}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            // Small Graphic Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AppColors.SoftSandy),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EventAvailable,
                    contentDescription = null,
                    tint = AppColors.OasisGreen,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun SavedTripItem(trip: SmartTrip) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBackIos,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(14.dp)
            )
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(1f).padding(end = 12.dp)
            ) {
                Text(
                    text = "رحلة إلى ${trip.suggestedCity}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = AppColors.DarkClay
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "الفندق: ${trip.hotelName}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "المدة: ${trip.durationDays} أيام | الميزانية: ${trip.budget} ريال",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
                if (trip.preferredActivities.isNotEmpty() || trip.accommodationType.isNotEmpty() || trip.physicalLevel.isNotEmpty() || trip.dietaryRestrictions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val items = mutableListOf<String>()
                        if (trip.preferredActivities.isNotEmpty()) items.add(trip.preferredActivities)
                        if (trip.accommodationType.isNotEmpty()) items.add(trip.accommodationType)
                        if (trip.physicalLevel.isNotEmpty()) items.add("نشاط: ${trip.physicalLevel}")
                        if (trip.dietaryRestrictions.isNotEmpty()) items.add("غذاء: ${trip.dietaryRestrictions}")
                        
                        items.take(3).forEachIndexed { i, item ->
                            if (i > 0) {
                                Text(" • ", fontSize = 9.sp, color = Color.Gray)
                            }
                            Text(
                                text = item,
                                fontSize = 9.sp,
                                color = AppColors.DeepRust,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AppColors.SeaBlue.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = null,
                    tint = AppColors.SeaBlue,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    message: String,
    icon: ImageVector,
    buttonText: String,
    onButtonClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.LightGray,
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 16.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onButtonClick,
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.DeepRust),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(text = buttonText, color = Color.White, fontSize = 11.sp)
            }
        }
    }
}

// ----------------- 2. LOCAL EXPERIENCES SCREEN -----------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExperiencesScreen(viewModel: AppViewModel) {
    val experiences by viewModel.experiences.collectAsStateWithLifecycle()
    var selectedCategory by remember { mutableStateOf("الكل") }
    var selectedExperience by remember { mutableStateOf<LocalExperience?>(null) }
    var showAddExperienceDialog by remember { mutableStateOf(false) }

    val categories = listOf("الكل", "زراعة", "نحل", "صيد", "طبخ", "حرف")

    val filteredExperiences = if (selectedCategory == "الكل") {
        experiences
    } else {
        experiences.filter { it.category == selectedCategory }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddExperienceDialog = true },
                containerColor = AppColors.DeepRust,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("add_experience_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "أضف تجربتك الخاصة")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                item {
                    AppHeader(
                        title = "قسم التجارب المحلية",
                        subtitle = "اكتشف وعش تجارب حقيقية نادرة مع خبراء محليين"
                    )
                }

                // Category Tabs
                item {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        items(categories.reversed()) { cat ->
                            val isSelected = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isSelected) AppColors.DeepRust else Color.White)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) AppColors.DeepRust else Color.LightGray.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else AppColors.DarkClay
                                )
                            }
                        }
                    }
                }

                if (filteredExperiences.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Inbox,
                                contentDescription = null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "لا توجد تجارب معروضة في هذا القسم حالياً.",
                                color = Color.Gray,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(filteredExperiences) { exp ->
                        ExperienceCard(experience = exp, onClick = { selectedExperience = exp })
                    }
                }
            }

            // Dialog for detail view and booking
            selectedExperience?.let { exp ->
                ExperienceDetailsDialog(
                    experience = exp,
                    onDismiss = { selectedExperience = null },
                    onConfirmBooking = { guests, date ->
                        viewModel.bookExperience(
                            experienceId = exp.id,
                            experienceTitle = exp.title,
                            host = exp.host,
                            bookingDate = date,
                            numberOfPeople = guests,
                            totalPrice = exp.price * guests
                        )
                        selectedExperience = null
                    }
                )
            }

            // Dialog for creating custom experience
            if (showAddExperienceDialog) {
                AddExperienceDialog(
                    onDismiss = { showAddExperienceDialog = false },
                    onSave = { title, host, role, desc, loc, price, cat, dur ->
                        viewModel.createExperience(
                            title = title,
                            host = host,
                            hostRole = role,
                            description = desc,
                            location = loc,
                            price = price,
                            category = cat,
                            duration = dur,
                            imageResName = "custom"
                        )
                        showAddExperienceDialog = false
                    }
                )
            }
        }
    }
}

@Composable
fun ExperienceCard(experience: LocalExperience, onClick: () -> Unit) {
    // Elegant color mapping representing local heritage
    val themeColor = when (experience.category) {
        "نحل" -> AppColors.HoneyGold
        "زراعة" -> AppColors.OasisGreen
        "صيد" -> AppColors.SeaBlue
        "طبخ" -> AppColors.DeepRust
        "حرف" -> AppColors.DarkClay
        else -> AppColors.RosePink
    }

    val emoji = when (experience.category) {
        "نحل" -> "🐝"
        "زراعة" -> "🌴"
        "صيد" -> "🎣"
        "طبخ" -> "🍲"
        "حرف" -> "🏺"
        else -> "✨"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() }
            .testTag("experience_card_${experience.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Elegant top graphic representing experience
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(themeColor.copy(alpha = 0.8f), themeColor)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = emoji, fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.25f))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = experience.category,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Ribbon for hosted by user
                if (experience.isCustom) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppColors.HoneyGold)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text("منك أنت", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = experience.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = AppColors.DarkClay,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "بإشراف: ${experience.host} (${experience.hostRole})",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = themeColor,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = Color.LightGray.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Price tag
                    Column {
                        Text(
                            text = "${experience.price} ريال",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = AppColors.DeepRust
                        )
                        Text(text = "للشخص الواحد", fontSize = 9.sp, color = Color.Gray)
                    }

                    // Key features
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = experience.duration, fontSize = 11.sp, color = AppColors.DarkClay)
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = experience.location, fontSize = 11.sp, color = AppColors.DarkClay)
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExperienceDetailsDialog(
    experience: LocalExperience,
    onDismiss: () -> Unit,
    onConfirmBooking: (guests: Int, date: Long) -> Unit
) {
    var guestCount by remember { mutableStateOf(1) }
    var selectedDateStr by remember { mutableStateOf("") }
    val context = LocalContext.current

    val themeColor = when (experience.category) {
        "نحل" -> AppColors.HoneyGold
        "زراعة" -> AppColors.OasisGreen
        "صيد" -> AppColors.SeaBlue
        "طبخ" -> AppColors.DeepRust
        "حرف" -> AppColors.DarkClay
        else -> AppColors.RosePink
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.End
            ) {
                // Header Image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(themeColor.copy(alpha = 0.6f), themeColor)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "تفاصيل الحجز",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = experience.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = AppColors.DarkClay,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "الموقع: ${experience.location} | المدة: ${experience.duration}",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = experience.description,
                        fontSize = 12.sp,
                        color = AppColors.DarkClay.copy(alpha = 0.85f),
                        textAlign = TextAlign.End,
                        lineHeight = 16.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "عن المضيف:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = AppColors.DarkClay,
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = "${experience.host} - ${experience.hostRole}",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.End
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Divider(color = Color.LightGray.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Booking inputs
                    Text(
                        text = "حدد تاريخ الزيارة (مثال: 2026/07/15):",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = AppColors.DarkClay,
                        textAlign = TextAlign.End
                    )
                    OutlinedTextField(
                        value = selectedDateStr,
                        onValueChange = { selectedDateStr = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        placeholder = { Text("مثال: 2026/07/15", textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AppColors.DeepRust,
                            unfocusedBorderColor = Color.LightGray
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Guest count stepper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (guestCount > 1) guestCount-- },
                                colors = IconButtonDefaults.iconButtonColors(containerColor = AppColors.SoftSandy)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "أنقص")
                            }
                            Text(
                                text = guestCount.toString(),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            IconButton(
                                onClick = { guestCount++ },
                                colors = IconButtonDefaults.iconButtonColors(containerColor = AppColors.SoftSandy)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "أضف")
                            }
                        }
                        Text(
                            text = "عدد الأشخاص:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AppColors.DarkClay
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Calculation summary
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppColors.SoftSandy)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${experience.price * guestCount} ريال",
                            color = AppColors.DeepRust,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "إجمالي التكلفة التقديرية:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.DarkClay
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (selectedDateStr.isBlank()) {
                                    Toast.makeText(context, "الرجاء تحديد تاريخ الحجز أولاً", Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                val parsedDate = try {
                                    val sdf = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
                                    sdf.parse(selectedDateStr)?.time ?: System.currentTimeMillis()
                                } catch (e: Exception) {
                                    System.currentTimeMillis()
                                }
                                onConfirmBooking(guestCount, parsedDate)
                                Toast.makeText(context, "تم تأكيد حجز التجربة بنجاح!", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.DeepRust),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("confirm_booking_button"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("تأكيد الدفع والحجز", color = Color.White, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onDismiss,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray),
                            modifier = Modifier.weight(0.7f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("إلغاء")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExperienceDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, host: String, role: String, desc: String, loc: String, price: Double, category: String, duration: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var host by remember { mutableStateOf("") }
    var hostRole by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var priceStr by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("زراعة") }
    val categories = listOf("زراعة", "نحل", "صيد", "طبخ", "حرف")
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "عرض تجربة محلية جديدة",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AppColors.DarkClay,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "أهلاً بك كصاحب مهارة أو خبرة، املأ البيانات التالية لعرض مهارتك وتجربتك للزوار",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان التجربة (مثال: جني النخيل)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = hostRole,
                        onValueChange = { hostRole = it },
                        label = { Text("مسمى خبرتك (مزارع خبير)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = host,
                        onValueChange = { host = it },
                        label = { Text("اسمك الثلاثي كمرشد", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("وصف دقيق للتجربة والأنشطة", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it },
                        label = { Text("مدة التجربة (مثال: ٤ ساعات)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = { Text("الموقع (مثال: واحة الأحساء)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Category list
                    var showCatDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        Button(
                            onClick = { showCatDropdown = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.SoftSandy),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = "الفئة: $category", color = AppColors.DarkClay, fontSize = 11.sp)
                        }
                        DropdownMenu(
                            expanded = showCatDropdown,
                            onDismissRequest = { showCatDropdown = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat, textAlign = TextAlign.End) },
                                    onClick = {
                                        category = cat
                                        showCatDropdown = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { priceStr = it },
                        label = { Text("السعر للشخص (ريال)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1.2f),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val price = priceStr.toDoubleOrNull()
                            if (title.isBlank() || host.isBlank() || desc.isBlank() || location.isBlank() || price == null) {
                                Toast.makeText(context, "الرجاء إكمال كافة البيانات بشكل صحيح", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            onSave(title, host, hostRole, desc, location, price, category, duration)
                            Toast.makeText(context, "تم نشر تجربتك المحلية بنجاح وهي متاحة للزوار الآن!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.OasisGreen),
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("save_experience_button"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("نشر وإتاحة الحجز", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray),
                        modifier = Modifier.weight(0.7f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("إلغاء")
                    }
                }
            }
        }
    }
}

// ----------------- 3. SMART TRIPS SCREEN -----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartTripsScreen(viewModel: AppViewModel, savedTrips: List<SmartTrip>) {
    var budgetStr by remember { mutableStateOf("") }
    var peopleStr by remember { mutableStateOf("1") }
    var daysStr by remember { mutableStateOf("3") }
    var tripType by remember { mutableStateOf("ثقافة وتراث") }
    var preferredActivities by remember { mutableStateOf("استرخاء") }
    var accommodationType by remember { mutableStateOf("فنادق") }
    var dietaryRestrictions by remember { mutableStateOf("") }
    var physicalLevel by remember { mutableStateOf("متوسط") }

    val isGenerating by viewModel.isGeneratingTrip.collectAsStateWithLifecycle()
    val generatedResult by viewModel.generatedTripResult.collectAsStateWithLifecycle()

    val tripTypes = listOf("ثقافة وتراث", "هدوء واسترخاء", "مغامرة واستكشاف", "عائلية")
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            AppHeader(
                title = "السفر الذكي بالذكاء الاصطناعي",
                subtitle = "صمم برنامج رحلتك التفاعلية المتكاملة بضغطة زر حسب رغبتك وميزانيتك"
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "تفاصيل تخطيط الرحلة",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = AppColors.DarkClay,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = budgetStr,
                        onValueChange = { budgetStr = it },
                        label = { Text("الميزانية التقديرية الإجمالية (ريال)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = daysStr,
                            onValueChange = { daysStr = it },
                            label = { Text("عدد الأيام (١ - ١٠)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        OutlinedTextField(
                            value = peopleStr,
                            onValueChange = { peopleStr = it },
                            label = { Text("عدد المسافرين", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "جو ونوع الرحلة المفضل:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.DarkClay
                    )

                    // Trip Type Segmented/Wrap Layout
                    Column(modifier = Modifier.fillMaxWidth()) {
                        var expanded by remember { mutableStateOf(false) }
                        Button(
                            onClick = { expanded = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.SoftSandy),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = tripType, color = AppColors.DarkClay)
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            tripTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) },
                                    onClick = {
                                        tripType = type
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "نوع الأنشطة المفضلة:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.DarkClay,
                        modifier = Modifier.align(Alignment.End)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val activitiesList = listOf("مغامرة", "ثقافة", "استرخاء")
                        val activityIcons = listOf(Icons.Default.Explore, Icons.Default.AccountBalance, Icons.Default.Spa)
                        activitiesList.forEachIndexed { index, act ->
                            val isSelected = preferredActivities == act
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) AppColors.DeepRust else AppColors.SoftSandy)
                                    .clickable { preferredActivities = act }
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(
                                        imageVector = activityIcons[index],
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else AppColors.DarkClay,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = act,
                                        color = if (isSelected) Color.White else AppColors.DarkClay,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "نوع الإقامة المفضل:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.DarkClay,
                        modifier = Modifier.align(Alignment.End)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val accList = listOf("فنادق", "شقق", "بيوت ضيافة")
                        val accIcons = listOf(Icons.Default.Hotel, Icons.Default.Home, Icons.Default.Cabin)
                        accList.forEachIndexed { index, acc ->
                            val isSelected = accommodationType == acc
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) AppColors.DeepRust else AppColors.SoftSandy)
                                    .clickable { accommodationType = acc }
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(
                                        imageVector = accIcons[index],
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else AppColors.DarkClay,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = acc,
                                        color = if (isSelected) Color.White else AppColors.DarkClay,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "مستوى النشاط البدني المطلوب:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.DarkClay,
                        modifier = Modifier.align(Alignment.End)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val levelList = listOf("خفيف", "متوسط", "عالي")
                        val levelIcons = listOf(Icons.Default.DirectionsWalk, Icons.Default.DirectionsRun, Icons.Default.FitnessCenter)
                        levelList.forEachIndexed { index, lvl ->
                            val isSelected = physicalLevel == lvl
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) AppColors.DeepRust else AppColors.SoftSandy)
                                    .clickable { physicalLevel = lvl }
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(
                                        imageVector = levelIcons[index],
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else AppColors.DarkClay,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = lvl,
                                        color = if (isSelected) Color.White else AppColors.DarkClay,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = dietaryRestrictions,
                        onValueChange = { dietaryRestrictions = it },
                        label = { Text("القيود والتفضيلات الغذائية (اختياري)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        singleLine = true,
                        placeholder = { Text("مثال: نباتي، خالي من الجلوتين، حلال", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val budget = budgetStr.toDoubleOrNull()
                            val people = peopleStr.toIntOrNull()
                            val days = daysStr.toIntOrNull()

                            if (budget == null || people == null || days == null) {
                                Toast.makeText(context, "الرجاء التحقق من صحة المدخلات وإدخال الميزانية", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            viewModel.generateAndSaveSmartTrip(
                                budget = budget,
                                peopleCount = people,
                                durationDays = days,
                                tripType = tripType,
                                preferredActivities = preferredActivities,
                                accommodationType = accommodationType,
                                dietaryRestrictions = dietaryRestrictions,
                                physicalLevel = physicalLevel
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.DeepRust),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_trip_button"),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isGenerating
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري تخطيط وتوليد رحلتك...", color = Color.White)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("صمم خطتي السياحية الآن", color = Color.White, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AppColors.HoneyGold)
                            }
                        }
                    }
                }
            }
        }

        // Generated Trip Output Card
        if (isGenerating || generatedResult != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, AppColors.HoneyGold),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        if (isGenerating) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = AppColors.DeepRust)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "جاري تجميع خطط الإقامة، تقدير التكلفة، وجدولة المعالم التراثية في ذكائنا التفاعلي...",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            generatedResult?.let { result ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(AppColors.OasisGreen.copy(alpha = 0.15f))
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "مخطط ومرخص",
                                            color = AppColors.OasisGreen,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "الخطة السياحية المقترحة",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = AppColors.DarkClay
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Divider(color = Color.LightGray.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "الوجهة: ${result.suggestedCity}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = AppColors.DeepRust,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "الإقامة المقترحة: ${result.hotelName}",
                                    fontSize = 13.sp,
                                    color = AppColors.DarkClay,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "برنامج وخط سير الرحلة بالتفصيل:",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = AppColors.DarkClay,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = result.fullItinerary,
                                    fontSize = 12.sp,
                                    color = Color.DarkGray,
                                    lineHeight = 18.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AppColors.SoftSandy)
                                        .padding(10.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "تقدير التكاليف المالية المجموع:",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                        Text(
                                            text = result.totalCostEstimate,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.OasisGreen,
                                            textAlign = TextAlign.End
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        viewModel.clearGeneratedStates()
                                        Toast.makeText(context, "تم حفظ الرحلة بنجاح في أرشيف رحلاتي المخططة!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.OasisGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                ) {
                                    Text("حفظ والرجوع", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Historic Saved Trips Header
        if (savedTrips.isNotEmpty()) {
            item {
                Text(
                    text = "سجل رحلاتك الذكية المحفوظة",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AppColors.DarkClay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    textAlign = TextAlign.End
                )
            }

            items(savedTrips) { trip ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ميزانية: ${trip.budget} ريال",
                                color = AppColors.DeepRust,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "رحلة إلى ${trip.suggestedCity}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = AppColors.DarkClay
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "السكن: ${trip.hotelName} | المدة: ${trip.durationDays} أيام | المسافرين: ${trip.peopleCount}",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = trip.fullItineraryJson,
                            fontSize = 11.sp,
                            color = Color.DarkGray.copy(alpha = 0.8f),
                            lineHeight = 15.sp,
                            textAlign = TextAlign.End,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

// ----------------- 4. SURPRISE TRIPS SCREEN -----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurpriseTripsScreen(viewModel: AppViewModel, surpriseTrips: List<SurpriseTrip>) {
    var budgetStr by remember { mutableStateOf("") }
    var daysStr by remember { mutableStateOf("3") }
    var interests by remember { mutableStateOf("صيد وبحر") }

    val isGenerating by viewModel.isGeneratingSurprise.collectAsStateWithLifecycle()
    val generatedResult by viewModel.generatedSurpriseResult.collectAsStateWithLifecycle()

    val interestOptions = listOf("صيد وبحر", "تسلق ومغامرة", "تاريخ وعراقة", "شتاء بارد وضباب")
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            AppHeader(
                title = "قسم الرحلات المفاجئة الغامضة",
                subtitle = "حدد اهتماماتك وميزانيتك ودعنا نصنع لك رحلة غامضة ومثيرة لا تكشف تفاصيلها إلا قبل ٢٤ ساعة!"
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "تجهيز رحلتك المفاجئة",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = AppColors.DarkClay,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = budgetStr,
                        onValueChange = { budgetStr = it },
                        label = { Text("ميزانيتك التقديرية (ريال)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = daysStr,
                        onValueChange = { daysStr = it },
                        label = { Text("عدد أيام المغامرة", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "اهتماماتك السياحية الأساسية:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.DarkClay
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    var showDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showDropdown = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.SoftSandy),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(text = interests, color = AppColors.DarkClay)
                        }
                        DropdownMenu(
                            expanded = showDropdown,
                            onDismissRequest = { showDropdown = false }
                        ) {
                            interestOptions.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) },
                                    onClick = {
                                        interests = opt
                                        showDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val budget = budgetStr.toDoubleOrNull()
                            val days = daysStr.toIntOrNull()

                            if (budget == null || days == null) {
                                Toast.makeText(context, "الرجاء تعبئة الميزانية والمدة بشكل صحيح", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            viewModel.generateAndSaveSurpriseTrip(budget, days, interests)
                            Toast.makeText(context, "تم تجهيز رحلتك الغامضة وحفظها كبطاقة مقفلة!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.DeepRust),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("surprise_trip_button"),
                        shape = RoundedCornerShape(10.dp),
                        enabled = !isGenerating
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("نظم مغامرتي الغامضة الآن", color = Color.White, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.Default.HelpCenter, contentDescription = null, tint = AppColors.HoneyGold)
                            }
                        }
                    }
                }
            }
        }

        // Active Mystery / Locked Surprise Cards List
        if (surpriseTrips.isNotEmpty()) {
            item {
                Text(
                    text = "بطاقات رحلاتك المفاجئة النشطة",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AppColors.DarkClay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    textAlign = TextAlign.End
                )
            }

            items(surpriseTrips) { trip ->
                SurpriseTripCard(trip = trip, onUnlock = { viewModel.unlockSurpriseTrip(trip.id) })
            }
        }
    }
}

@Composable
fun SurpriseTripCard(trip: SurpriseTrip, onUnlock: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${trip.budget} ريال",
                    color = AppColors.DeepRust,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "رحلة غامضة (${trip.durationDays} أيام)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = AppColors.DarkClay
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (trip.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                        contentDescription = null,
                        tint = if (trip.isLocked) AppColors.HoneyGold else AppColors.OasisGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "اهتمامات الرحلة: ${trip.interests}",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.End
            )

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))

            if (trip.isLocked) {
                // Countdown simulator view
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(AppColors.DarkClay, AppColors.DarkClay.copy(alpha = 0.95f))
                            )
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "الوقت المتبقي لكشف تفاصيل الرحلة:",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "٢٣ ساعة | ٥٩ دقيقة | ٤٨ ثانية",
                            color = AppColors.HoneyGold,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "سيتم إرسال تذاكر الطيران وتفاصيل الفندق والوجهة والأنشطة كلياً قبل موعد رحلتك بـ ٢٤ ساعة لمفاجأة تامة!",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                onUnlock()
                                Toast.makeText(context, "تم كشف الوجهة الغامضة في مغامرتك بنجاح! طقس رائع بانتظارك!", Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.DeepRust),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("كشف الوجهة مبكراً (للتجربة)", color = Color.White, fontSize = 11.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(13.dp))
                            }
                        }
                    }
                }
            } else {
                // Reveled Trip details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                    horizontalAlignment = Alignment.End
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppColors.OasisGreen.copy(alpha = 0.15f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "تم الكشف والمفاجأة! وجهتك الغامضة هي: ${trip.cityName}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = AppColors.OasisGreen,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "الفندق السري المحجوز: ${trip.hotelName}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = AppColors.DarkClay
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "برنامج الرحلة المفصل:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.DarkClay
                    )
                    Text(
                        text = trip.itinerary,
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// ----------------- 5. GIFTS & SURPRISES SCREEN -----------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftsScreen(viewModel: AppViewModel, experiences: List<LocalExperience>, sentGifts: List<Gift>) {
    var recipientName by remember { mutableStateOf("") }
    var recipientPhone by remember { mutableStateOf("") }
    var giftMessage by remember { mutableStateOf("") }
    var selectedExp by remember { mutableStateOf<LocalExperience?>(null) }
    var showGiftSmsDialog by remember { mutableStateOf<Gift?>(null) }

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        item {
            AppHeader(
                title = "قسم الهدايا السياحية والمفاجآت",
                subtitle = "اشترِ رحلة متكاملة أو تجربة محلية مميزة كهدية مدهشة لمن تحب، وسنقوم بإبلاغهم برسالة مفاجأة غامضة!"
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "شراء وإهداء تجربة مميزة",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = AppColors.DarkClay,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = recipientName,
                        onValueChange = { recipientName = it },
                        label = { Text("اسم المهدى إليه (المرسل له)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = recipientPhone,
                        onValueChange = { recipientPhone = it },
                        label = { Text("رقم هاتف المهدى إليه (لإرسال المفاجأة)", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Selection of Experience to Gift
                    Text(
                        text = "اختر التجربة المحلية للإهداء:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.DarkClay
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    var showExpDropdown by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { showExpDropdown = true },
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.SoftSandy),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = selectedExp?.title ?: "اضغط هنا لاختيار التجربة السياحية",
                                color = AppColors.DarkClay,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DropdownMenu(
                            expanded = showExpDropdown,
                            onDismissRequest = { showExpDropdown = false }
                        ) {
                            experiences.forEach { exp ->
                                DropdownMenuItem(
                                    text = { Text(exp.title, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) },
                                    onClick = {
                                        selectedExp = exp
                                        showExpDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = giftMessage,
                        onValueChange = { giftMessage = it },
                        label = { Text("رسالة إهداء شخصية دافئة ومميزة", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(70.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = AppColors.DeepRust)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val exp = selectedExp
                            if (recipientName.isBlank() || recipientPhone.isBlank() || exp == null) {
                                Toast.makeText(context, "الرجاء تعبئة بيانات المستلم وتحديد التجربة كهدية", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            val newGift = Gift(
                                recipientName = recipientName,
                                recipientPhone = recipientPhone,
                                giftType = "تجربة محلية",
                                giftTitle = exp.title,
                                message = giftMessage
                            )

                            viewModel.sendGift(
                                recipientName = recipientName,
                                recipientPhone = recipientPhone,
                                giftType = "تجربة محلية",
                                giftTitle = exp.title,
                                message = giftMessage
                            )

                            recipientName = ""
                            recipientPhone = ""
                            giftMessage = ""
                            selectedExp = null

                            // Show SMS Simulation dialog immediately
                            showGiftSmsDialog = newGift
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.DeepRust),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("send_gift_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("شراء وإرسال الهدية الآن", color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = AppColors.HoneyGold)
                        }
                    }
                }
            }
        }

        // Sent Gifts Log History
        if (sentGifts.isNotEmpty()) {
            item {
                Text(
                    text = "سجل الهدايا المرسلة والمشتراة",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = AppColors.DarkClay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    textAlign = TextAlign.End
                )
            }

            items(sentGifts) { gift ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(AppColors.OasisGreen.copy(alpha = 0.15f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("تم الإرسال والتبليغ", color = AppColors.OasisGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "هدية إلى: ${gift.recipientName}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = AppColors.DarkClay
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "الهدية المهداة: ${gift.giftTitle}",
                            fontSize = 12.sp,
                            color = AppColors.DeepRust,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "الهاتف: ${gift.recipientPhone} | الرسالة المرفقة: \"${gift.message}\"",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }
    }

    // Gift SMS Notification Simulation Dialog
    showGiftSmsDialog?.let { gift ->
        Dialog(onDismissRequest = { showGiftSmsDialog = null }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.DarkClay),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Sms,
                        contentDescription = null,
                        tint = AppColors.HoneyGold,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "محاكاة رسالة SMS الفورية المرسلة للمستلم",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "لقد تم إرسال الرسالة التالية إلى رقم الهاتف: ${gift.recipientPhone}",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated SMS Bubble
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(14.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "مرحباً ${gift.recipientName}،",
                                fontWeight = FontWeight.Bold,
                                color = AppColors.DarkClay,
                                fontSize = 13.sp,
                                textAlign = TextAlign.End
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "لديك هدية خاصة عبارة عن رحلة أو تجربة مميزة، سيتم إرسال التفاصيل لاحقاً.",
                                fontWeight = FontWeight.Medium,
                                color = AppColors.DeepRust,
                                fontSize = 13.sp,
                                textAlign = TextAlign.End,
                                lineHeight = 18.sp
                            )
                            if (gift.message.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "الرسالة الشخصية: \"${gift.message}\"",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.End
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = { showGiftSmsDialog = null },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.HoneyGold),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("موافق، إغلاق المحاكاة", color = AppColors.DarkClay, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
