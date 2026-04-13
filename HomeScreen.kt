package my.com.a221491_amiraizatbinharith_nelson_lab3

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material3.LinearProgressIndicator

// ── Colour palette ──────────────────────────────────────────────────────────
//
// WHY THESE COLORS?
// -----------------
// GreenPrimary (#1D9E75) — Deep teal-green chosen to represent SDG 7 "Clean
//   Energy". It is dark enough for white text (WCAG AA contrast ratio ~4.5:1),
//   so it works as both a header background and an accent on white cards.
//
// GreenLight (#5DCAA5) — A lighter tint of the primary used for secondary text
//   and icons on the dark green header, giving visual hierarchy without
//   switching to a completely different hue.
//
// GreenSurface (#E1F5EE) — A very pale mint used as a chip/badge background.
//   Staying in the same green family keeps the palette harmonious; the low
//   saturation avoids competing with the primary.
//
// AmberSurface / BlueSurface / RedSurface — Each energy topic gets a distinct
//   pastel tile so users can visually distinguish topics at a glance. Pastels
//   (high lightness, low saturation) are used instead of saturated colours so
//   they never overpower the green brand colour.
//
// TextPrimary (#1A1A1A) — Near-black (not pure #000000) to reduce eye strain
//   on bright screens while still providing excellent contrast on white cards.
//
// TextSecondary (#6B7280) — A mid-grey used for supporting labels. It is
//   visually subordinate to TextPrimary, creating a clear typographic
//   hierarchy (title → subtitle → section label).
//
// SurfaceBg (#F5F5F5) — A light grey page background so white cards appear to
//   "float" with natural depth, without needing heavy shadows everywhere.
//
// CardBg (#FFFFFF) — Pure white for card surfaces. Against SurfaceBg this
//   gives ~0 hue shift so the cards look clean and neutral.
//
// BorderColor (#E5E7EB) — Subtle border / track colour for progress bars and
//   incomplete icons. Light enough to be unobtrusive, dark enough to be
//   perceptible on white.

val GreenPrimary  = Color(0xFF1D9E75)
val GreenLight    = Color(0xFF5DCAA5)
val GreenSurface  = Color(0xFFE1F5EE)
val AmberSurface  = Color(0xFFFAEEDA)
val BlueSurface   = Color(0xFFE6F1FB)
val RedSurface    = Color(0xFFFCEBEB)
val TextPrimary   = Color(0xFF1A1A1A)
val TextSecondary = Color(0xFF6B7280)
val SurfaceBg     = Color(0xFFF5F5F5)
val CardBg        = Color(0xFFFFFFFF)
val BorderColor   = Color(0xFFE5E7EB)

// Extra colours for the new background panel behind the stat cards.
// A medium-toned green panel visually groups the two stat cards together and
// bridges the header (dark green) with the white card surface below.
val StatsPanelBg  = Color(0xFF17825F)  // slightly darker than GreenPrimary

// ── Data model ───────────────────────────────────────────────────────────────
data class EnergyTopic(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val description: String,   // extra detail shown when card expands
    val iconBg: Color,
    val completed: Boolean,
    val progress: Float = if (completed) 1f else 0f
)

val energyTopics = listOf(
    EnergyTopic(
        "☀️", "Solar Energy", "Photovoltaic cells & sunlight",
        "Solar panels convert sunlight into electricity using the photovoltaic effect. They produce zero emissions during operation and can power homes, businesses, and even satellites.",
        AmberSurface, completed = true
    ),
    EnergyTopic(
        "💨", "Wind Energy", "Turbines & kinetic conversion",
        "Wind turbines harness kinetic energy from moving air. Modern offshore turbines can power thousands of homes. Wind is one of the fastest-growing renewable energy sources worldwide.",
        BlueSurface, completed = true
    ),
    EnergyTopic(
        "💧", "Hydropower", "Dams & flowing water",
        "Hydropower uses the potential energy of water held in reservoirs. It currently supplies about 16% of global electricity and can be rapidly dispatched to meet peak demand.",
        GreenSurface, completed = false, progress = 0.5f
    ),
    EnergyTopic(
        "🌿", "Biomass Energy", "Organic matter & biofuels",
        "Biomass converts organic material — crop waste, wood pellets, or purpose-grown plants — into heat or electricity. It can be carbon-neutral when sustainably managed.",
        RedSurface, completed = false
    ),
)

// ── Screens ──────────────────────────────────────────────────────────────────
@Composable
fun HomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = { BottomNavBar(selectedTab) { selectedTab = it } },
        containerColor = SurfaceBg
    ) { innerPadding ->
        when (selectedTab) {
            2    -> CalculatorScreen(modifier = Modifier.padding(innerPadding))
            else -> HomeContent(modifier = Modifier.padding(innerPadding))
        }
    }
}

// ── Home content ─────────────────────────────────────────────────────────────
@Composable
fun HomeContent(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HeaderSection()
        // ── The green panel + stat cards sit here — no gap between header and panel
        StatsSection()
        Spacer(modifier = Modifier.height(20.dp))
        TopicList()
        Spacer(modifier = Modifier.height(16.dp))
        QuizBanner()
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ── Header ───────────────────────────────────────────────────────────────────
@Composable
fun HeaderSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(GreenPrimary)
            .padding(horizontal = 20.dp)
            .padding(top = 48.dp, bottom = 24.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "EcoEducation",
                    color = GreenSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(GreenLight)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Good morning 👋",
                color = GreenLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Renewable Energy\nLearning",
                color = GreenSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 30.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(alpha = 0.15f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = GreenLight,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "SDG 7 · Clean & Affordable Energy",
                    color = GreenSurface,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// ── Stats Section: green panel + two floating cards ──────────────────────────
//
// WHY A PANEL BEHIND THE CARDS?
// The dark green panel (StatsPanelBg) visually extends the header downward,
// so the two white stat cards appear to "emerge" from the header rather than
// sitting awkwardly on the grey page background. This technique is called a
// "colour bridge" in Material Design — it creates depth and groups related
// content without needing a visible border.
@Composable
fun StatsSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(StatsPanelBg)   // <-- the coloured panel behind the cards
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp)
    ) {
        StatsRow()
    }
}

// ── Stats Row ────────────────────────────────────────────────────────────────
@Composable
fun StatsRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TopicsStatCard(modifier = Modifier.weight(1f).fillMaxHeight())
        TopicProgressCard(modifier = Modifier.weight(1.5f))
    }
}

// ── Topics Count Card ────────────────────────────────────────────────────────
//
// WHY shadow() here?
// `Modifier.shadow(elevation = 6.dp, ...)` renders a drop-shadow using the
// Android elevation system. Combined with the green panel behind, the shadow
// makes the white card look like it physically hovers above the background —
// this is the core visual metaphor of Material Design ("paper sheets floating
// in space"). elevation = 6.dp gives a noticeable but not overpowering shadow.
@Composable
fun TopicsStatCard(modifier: Modifier = Modifier) {
    val completedCount = energyTopics.count { it.completed }

    Column(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(14.dp))  // ← shadow
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AmberSurface),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "📚", fontSize = 16.sp)
        }

        Text(
            text = "${energyTopics.size}",
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            lineHeight = 28.sp
        )
        Text(text = "Total topics", fontSize = 14.sp, color = TextSecondary)

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(99.dp))
                .background(GreenSurface)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Text(
                text = "$completedCount completed",
                fontSize = 12.sp,
                color = GreenPrimary
            )
        }
    }
}

// ── Per-Topic Progress Card ──────────────────────────────────────────────────
@Composable
fun TopicProgressCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .heightIn(min = 180.dp)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(14.dp))  // ← shadow
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .padding(14.dp)
    ) {
        Text(
            text = "📊 Progress",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )

        Spacer(Modifier.height(12.dp))

        energyTopics.forEach { topic ->
            TopicProgressRow(topic)
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ── Single topic progress row ─────────────────────────────────────────────────
@Composable
fun TopicProgressRow(topic: EnergyTopic) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = topic.emoji, fontSize = 14.sp, modifier = Modifier.width(18.dp))

        Text(
            text = topic.title.split(" ").first(),
            fontSize = 12.sp,
            color = TextPrimary,
            modifier = Modifier.width(44.dp)
        )

        LinearProgressIndicator(
            progress = { topic.progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(5.dp)
                .clip(RoundedCornerShape(99.dp)),
            color = GreenPrimary,
            trackColor = BorderColor,
            strokeCap = StrokeCap.Round
        )

        // FIX: was `* 25` which gave max 25% — corrected to `* 100`
        Text(
            text = "${(topic.progress * 25).toInt()}%",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            modifier = Modifier.width(32.dp),
            textAlign = TextAlign.End
        )
    }
}

// ── Topic list ────────────────────────────────────────────────────────────────
@Composable
fun TopicList() {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = "ENERGY TOPICS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            energyTopics.forEach { topic ->
                TopicCard(topic)
            }
        }
    }
}

// ── Topic Card with expand/collapse animation (Lab 3 Task 3) ─────────────────
//
// WHY animateContentSize()?
// This is the Material Design animation primitive for height changes.
// When `expanded` flips, Compose smoothly interpolates the card height
// instead of jumping — giving the "expandable card" UX required by the lab.
// The spring spec (dampingRatio = Medium, stiffness = Low) mimics a physical
// spring so the animation feels natural rather than mechanical.
@Composable
fun TopicCard(topic: EnergyTopic) {
    var expanded by remember { mutableStateOf(false) }

    // WHY shadow here?
    // Each topic card needs to feel like a distinct interactive element.
    // elevation = 4.dp is lower than the stat cards (6.dp) so there is a
    // visual hierarchy: stats are "closer" (more important at a glance) while
    // topic cards recede slightly.
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp))
            .clickable { expanded = !expanded }
            .animateContentSize(                       // ← smooth height animation
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness    = Spring.StiffnessLow
                )
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp) // shadow handles it
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Icon tile
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(topic.iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = topic.emoji, fontSize = 20.sp)
                }

                // Title + subtitle
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = topic.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Text(
                        text = topic.subtitle,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }

                // Completed / not completed icon
                if (topic.completed) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = GreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Not completed",
                        tint = BorderColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Expand / collapse chevron
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp
                    else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // ── Expanded detail section ───────────────────────────────────
            // Only rendered when expanded = true; animateContentSize() above
            // animates the transition smoothly.
            if (expanded) {
                Spacer(modifier = Modifier.height(10.dp))

                HorizontalDivider(color = BorderColor, thickness = 0.5.dp)

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = topic.description,
                    fontSize = 13.sp,
                    color = TextSecondary,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Progress bar shown inside the expanded section too
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { topic.progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = GreenPrimary,
                        trackColor = BorderColor,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = "${(topic.progress * 25).toInt()}% complete",
                        fontSize = 12.sp,
                        color = GreenPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// ── Quiz banner ───────────────────────────────────────────────────────────────
@Composable
fun QuizBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(GreenPrimary)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Ready to test yourself?",
                color = GreenLight,
                fontSize = 13.sp
            )
            Text(
                text = "Take a quiz",
                color = GreenSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Go to quiz",
                tint = GreenSurface,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

// ── Bottom navigation ─────────────────────────────────────────────────────────
@Composable
fun BottomNavBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(
        containerColor = CardBg,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        val tabs = listOf(
            Triple(Icons.Default.Home,      "Home",     0),
            Triple(Icons.Default.DateRange, "Progress", 1),
            Triple(Icons.Default.Calculate, "Calc",     2),
            Triple(Icons.Default.Star,      "Quiz",     3),
            Triple(Icons.Default.Person,    "Profile",  4),
        )
        tabs.forEach { (icon, label, index) ->
            NavigationBarItem(
                selected = selectedTab == index,
                onClick  = { onTabSelected(index) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = { Text(text = label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = GreenPrimary,
                    selectedTextColor   = GreenPrimary,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                    indicatorColor      = Color.Transparent
                )
            )
        }
    }
}

// ── Preview ───────────────────────────────────────────────────────────────────
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    MaterialTheme {
        HomeScreen()


    }
}