package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AwaazPostEntity
import com.example.data.BloodDonorEntity
import com.example.data.FeatureType
import com.example.ui.AwaazUiState
import com.example.ui.PostReaction
import com.example.ui.components.BrandHeavyText
import com.example.ui.components.HelpAssistanceShowcaseBanner
import com.example.ui.components.LostAndFoundGuideBanner
import com.example.ui.theme.LocalAwaazPalette
import com.example.ui.theme.LocalIsUrdu

@Composable
fun SupportAndLostScreen(
  state: AwaazUiState,
  postReactions: Map<Long, PostReaction> = emptyMap(),
  initialSegment: Int = 0, // 0 = Get Help, 1 = Give Help, 2 = Blood Donation, 3 = Lost & Found
  onReportLostOrFound: (isFound: Boolean) -> Unit,
  onReportHelpOrIssue: (category: String) -> Unit,
  onOpenAiHelpline: (initialTab: Int) -> Unit = {},
  onOpenHelpStories: () -> Unit = {},
  onRegisterBloodDonor: (
    donorName: String,
    bloodGroup: String,
    department: String,
    campusZone: String,
    contactPhone: String,
  ) -> Unit = { _, _, _, _, _ -> },
  onToggleBloodAvailability: (Long, Boolean) -> Unit = { _, _ -> },
  onContributeFundraiser: (Long, Int) -> Unit = { _, _ -> },
  onToggleLike: (Long) -> Unit,
  onReactToPost: (Long, PostReaction) -> Unit,
  onToggleBookmark: (Long) -> Unit,
  onToggleResolved: (Long) -> Unit,
  onOpenPostDetail: (AwaazPostEntity) -> Unit,
  onOpenPostSettings: (AwaazPostEntity) -> Unit,
  onAuthorClick: (authorName: String, avatarKey: String) -> Unit = { _, _ -> },
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = LocalIsUrdu.current
  val context = LocalContext.current
  var selectedSegment by remember(initialSegment) { mutableIntStateOf(initialSegment.coerceIn(0, 3)) }
  var lostFilter by remember { mutableStateOf("All") } // All, Lost, Found, Returned
  var selectedBloodGroup by remember { mutableStateOf("All") }
  var searchQuery by remember { mutableStateOf("") }
  var showRegisterDonorDialog by remember { mutableStateOf(false) }

  val issueCategories = listOf(
    "Academic Help",
    "Campus Safety",
    "Hostel & Facility",
    "Confidential Report",
    "Financial Aid",
    "Tech Support",
  )

  val bloodGroups = listOf("All", "O+", "A+", "B+", "AB+", "O-", "A-", "B-")

  val filteredDonors = remember(state.bloodDonors, selectedBloodGroup, searchQuery) {
    val q = searchQuery.trim()
    state.bloodDonors.filter { donor ->
      val groupMatch = selectedBloodGroup == "All" || donor.bloodGroup.equals(selectedBloodGroup, true)
      val qMatch = q.isEmpty() ||
        donor.bloodGroup.contains(q, true) ||
        donor.donorName.contains(q, true) ||
        donor.campusZone.contains(q, true) ||
        donor.department.contains(q, true)
      groupMatch && qMatch
    }
  }

  val supportPosts = remember(
    state.posts,
    selectedSegment,
    lostFilter,
    searchQuery,
    state.userProfile.userId,
    state.userProfile.displayName,
  ) {
    val q = searchQuery.trim()
    state.posts.filter { post ->
      val visible = state.isPublicApproved(post) || (post.isPrivate && state.isOwnedByCurrentUser(post))
      val isSupportType = when (selectedSegment) {
        0 -> post.featureEnum == FeatureType.HELP
        1 -> post.featureEnum == FeatureType.FUNDRAISING || post.featureEnum == FeatureType.HELP
        3 -> post.featureEnum == FeatureType.LOST_FOUND
        else -> false
      }
      val matchesLostStatus = if (selectedSegment == 3 && lostFilter != "All") {
        when (lostFilter) {
          "Returned" -> post.isResolved
          "Lost" -> !post.isResolved && (post.issueCategory.equals("Lost", true) || post.title.contains("Lost", true))
          "Found" -> !post.isResolved && (post.issueCategory.equals("Found", true) || post.title.contains("Found", true))
          else -> true
        }
      } else true
      val matchesSearch = q.isEmpty() ||
        post.title.contains(q, ignoreCase = true) ||
        post.body.contains(q, ignoreCase = true) ||
        post.authorName.contains(q, ignoreCase = true) ||
        post.locationLabel.contains(q, ignoreCase = true) ||
        post.issueCategory.contains(q, ignoreCase = true)
      visible && isSupportType && matchesLostStatus && matchesSearch
    }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          BrandHeavyText(
            text = when (selectedSegment) {
              1 -> if (isUrdu) "مدد کریں اور امداد" else "Give Help & Aid"
              2 -> if (isUrdu) "خون کا عطیہ" else "Blood Donation"
              3 -> if (isUrdu) "گمشدہ اور دریافت" else "Lost & Found"
              else -> if (isUrdu) "مدد حاصل کریں" else "Get Help Desk"
            },
            color = palette.textPrimary,
            fontSize = 23.sp,
            letterSpacing = (-0.4).sp,
          )
          Text(
            text = when (selectedSegment) {
              1 -> if (isUrdu) "ساتھیوں کی مدد کریں، مدد کی کہانیاں دیکھیں یا فنڈ میں حصہ ڈالیں" else "Support peers, watch Help Stories, or donate to drives"
              2 -> if (isUrdu) "کیمپس میں خون عطیہ کرنے والوں کو تلاش کریں یا خود رجسٹر ہوں" else "Find campus blood donors or register to save lives"
              3 -> if (isUrdu) "گمشدہ اشیاء کی اطلاع دیں یا ملی ہوئی چیز محفوظ طریقے سے حاصل کریں" else "Report lost items or claim found belongings safely"
              else -> if (isUrdu) "تعلیمی، ہاسٹل یا رازدارانہ مدد کے لیے پوچھیں" else "Ask for academic, hostel, or confidential support"
            },
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
        Button(
          onClick = {
            when (selectedSegment) {
              1 -> onOpenHelpStories()
              2 -> showRegisterDonorDialog = true
              3 -> onReportLostOrFound(false)
              else -> onReportHelpOrIssue("Academic Help")
            }
          },
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier.testTag("support_quick_report_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = when (selectedSegment) {
              1 -> if (isUrdu) "کہانیاں" else "Stories"
              2 -> if (isUrdu) "عطیہ دہندہ" else "Be Donor"
              3 -> if (isUrdu) "اشیاء درج" else "Log Item"
              else -> if (isUrdu) "مدد لیں" else "Get Help"
            },
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }

    // Search bar
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = {
          Text(
            when (selectedSegment) {
              2 -> if (isUrdu) "بلڈ گروپ (O+, A-, B+) یا زون تلاش کریں..." else "Search blood group (O+, A-, B+), zone, donor..."
              3 -> if (isUrdu) "گمشدہ اشیاء، کمرے یا بلاک تلاش کریں..." else "Search lost items, rooms, blocks..."
              else -> if (isUrdu) "مدد کے مسائل یا سپورٹ تلاش کریں..." else "Search help issues, peer aid, support..."
            }
          )
        },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.primary) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = palette.textSecondary)
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = palette.card,
          unfocusedContainerColor = palette.card,
          focusedBorderColor = palette.primary,
          unfocusedBorderColor = palette.border,
        ),
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .testTag("support_search_input"),
      )
    }

    // 4-Segment Switcher: Get Help / Give Help / Blood Donation / Lost & Found
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf(
          0 to if (isUrdu) "مدد حاصل کریں" else "Get Help",
          1 to if (isUrdu) "مدد کریں" else "Give Help",
          2 to if (isUrdu) "خون کا عطیہ" else "Blood Donation",
          3 to if (isUrdu) "گمشدہ و دریافت" else "Lost & Found",
        ).forEach { (idx, label) ->
          val active = selectedSegment == idx
          Surface(
            onClick = { selectedSegment = idx },
            shape = RoundedCornerShape(14.dp),
            color = if (active) palette.primary else palette.card,
            border = if (active) null else BorderStroke(1.dp, palette.border),
            modifier = Modifier.testTag("support_segment_$idx"),
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
              ),
              color = if (active) palette.onPrimary else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
              maxLines = 1,
            )
          }
        }
      }
    }

    // Segment 0: Get Help (AI Helpline + Quick Issue Categories)
    if (selectedSegment == 0) {
      item {
        Surface(
          onClick = { onOpenAiHelpline(0) },
          shape = RoundedCornerShape(20.dp),
          color = if (palette.isDark) palette.pill else palette.primaryDark,
          border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.45f)),
          shadowElevation = 2.dp,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("support_ai_helpline_card"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.16f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.HeadsetMic, contentDescription = "AI & Customer Helpline", tint = Color.White, modifier = Modifier.size(23.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("AI Help & Helpline", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.gold, modifier = Modifier.size(15.dp))
              }
              Text(
                text = "Instant app auto-help or escalate special issues to our human assistant",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f),
              )
            }
            Surface(shape = RoundedCornerShape(10.dp), color = Color.White) {
              Text(
                text = "Open",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.primaryDark,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              )
            }
          }
        }
      }

      item {
        HelpAssistanceShowcaseBanner(modifier = Modifier.padding(horizontal = 20.dp))
      }

      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = palette.softTint,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(Icons.Rounded.ReportProblem, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
              Text("Quick Issue & Help Reporting", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
            }
            Text("Tap a category to submit a private or public request:", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              issueCategories.forEach { cat ->
                Surface(
                  onClick = { onReportHelpOrIssue(cat) },
                  shape = RoundedCornerShape(12.dp),
                  color = palette.card,
                  border = BorderStroke(1.dp, palette.border),
                ) {
                  Text(
                    text = cat,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  )
                }
              }
            }
          }
        }
      }

      item {
        Surface(
          onClick = { onOpenAiHelpline(1) },
          shape = RoundedCornerShape(18.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.softTint),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.primary, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
              Text("Campus Welfare & Special Issue Desk", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
              Text("Student Center Room 102 • Message a Human Support Assistant.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
          }
        }
      }
    }

    // Segment 1: Give Help (Help Stories CTA + Peer Aid & Fundraising)
    if (selectedSegment == 1) {
      item {
        Surface(
          onClick = onOpenHelpStories,
          shape = RoundedCornerShape(20.dp),
          color = palette.softTint,
          border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.35f)),
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .testTag("give_help_stories_banner"),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.primary),
              contentAlignment = Alignment.Center,
            ) {
              Icon(Icons.Rounded.PlayCircle, contentDescription = "Watch Help Stories", tint = palette.onPrimary, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
              Text("Help Stories (${state.helpStories.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
              Text("Watch & share short videos of paying fees, gifting books & kindness.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
            Icon(Icons.Rounded.VolunteerActivism, contentDescription = null, tint = palette.primary)
          }
        }
      }
    }

    // Segment 2: Blood Donation
    if (selectedSegment == 2) {
      item {
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          shadowElevation = 2.dp,
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        ) {
          Column {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(164.dp),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_blood_donation_1797259621677),
                contentDescription = "Campus Blood Donation Network",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Box(
                modifier = Modifier
                  .fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      0.0f to Color.Transparent,
                      0.45f to Color.Black.copy(alpha = 0.2f),
                      1.0f to Color.Black.copy(alpha = 0.85f),
                    )
                  )
              )
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = palette.liveRed,
                modifier = Modifier
                  .align(Alignment.TopStart)
                  .padding(12.dp),
              ) {
                Text(
                  text = "Emergency Blood Aid",
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
              }
              Column(
                modifier = Modifier
                  .align(Alignment.BottomStart)
                  .padding(14.dp),
              ) {
                Text("Campus Blood Donor Network", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
                Text("Verified students ready for urgent Thalassemia & medical blood support.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
              }
            }

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "${state.bloodDonors.count { it.isAvailable }} active campus donors",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
              )
              Button(
                onClick = { showRegisterDonorDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.liveRed, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("register_blood_donor_button"),
              ) {
                Icon(Icons.Rounded.Bloodtype, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Register Donor", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }

      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          bloodGroups.forEach { group ->
            val active = selectedBloodGroup == group
            Surface(
              onClick = { selectedBloodGroup = group },
              shape = RoundedCornerShape(12.dp),
              color = if (active) palette.liveRed else palette.card,
              border = if (active) null else BorderStroke(1.dp, palette.border),
            ) {
              Text(
                text = group,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = if (active) Color.White else palette.textPrimary,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
              )
            }
          }
        }
      }

      if (filteredDonors.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
              Text("No donors found for $selectedBloodGroup", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
              Text("Tap Register Donor above to add your blood group.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
          }
        }
      } else {
        items(filteredDonors, key = { "donor_${it.id}" }) { donor ->
          BloodDonorCard(
            donor = donor,
            isMine = donor.userId == state.userProfile.userId,
            onCall = {
              val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${donor.contactPhone}"))
              runCatching { context.startActivity(dialIntent) }
            },
            onToggleAvailable = { available -> onToggleBloodAvailability(donor.id, available) },
            modifier = Modifier.padding(horizontal = 20.dp),
          )
        }
      }
    }

    // Segment 3: Lost & Found
    if (selectedSegment == 3) {
      item {
        LostAndFoundGuideBanner(modifier = Modifier.padding(horizontal = 20.dp))
      }
      item {
        Column(
          modifier = Modifier.padding(horizontal = 20.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
              onClick = { onReportLostOrFound(false) },
              shape = RoundedCornerShape(14.dp),
              color = palette.liveRed.copy(alpha = 0.14f),
              border = BorderStroke(1.dp, palette.liveRed.copy(alpha = 0.4f)),
              modifier = Modifier.weight(1f),
            ) {
              Row(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Rounded.Backpack, contentDescription = null, tint = palette.liveRed, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Report Lost Item", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.liveRed)
              }
            }
            Surface(
              onClick = { onReportLostOrFound(true) },
              shape = RoundedCornerShape(14.dp),
              color = palette.onlineGreen.copy(alpha = 0.14f),
              border = BorderStroke(1.dp, palette.onlineGreen.copy(alpha = 0.4f)),
              modifier = Modifier.weight(1f),
            ) {
              Row(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = palette.onlineGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Report Found Item", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = palette.onlineGreen)
              }
            }
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            listOf("All", "Lost", "Found", "Returned").forEach { status ->
              val active = lostFilter == status
              Surface(
                onClick = { lostFilter = status },
                shape = RoundedCornerShape(12.dp),
                color = if (active) palette.primary else palette.card,
                border = if (active) null else BorderStroke(1.dp, palette.border),
              ) {
                Text(
                  text = status,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = if (active) palette.onPrimary else palette.textPrimary,
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                )
              }
            }
          }
        }
      }
    }

    // Feed items for segments 0, 1, 3
    if (selectedSegment != 2) {
      if (supportPosts.isEmpty()) {
        item {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(32.dp))
              Text("No matching items or issues", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
              Text("Try clearing your search or tap the action button above.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
          }
        }
      } else {
        items(supportPosts, key = { it.id }) { post ->
          val isOwner = state.isOwnedByCurrentUser(post)
          val commentsCount = state.commentsByPostId[post.id]?.size ?: 0
          Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            AwaazFeedPostCard(
              post = post,
              commentsCount = commentsCount,
              isOwnedByCurrentUser = isOwner,
              selectedReaction = if (post.isLiked) (postReactions[post.id] ?: PostReaction.LIKE) else null,
              onToggleLike = { onToggleLike(post.id) },
              onSelectReaction = { reaction -> onReactToPost(post.id, reaction) },
              onToggleBookmark = { onToggleBookmark(post.id) },
              onOpenDetail = { onOpenPostDetail(post) },
              onOpenSettings = { onOpenPostSettings(post) },
              onAuthorClick = { onAuthorClick(post.authorName, post.authorAvatarKey) },
              onContributeFundraiser = { amt -> onContributeFundraiser(post.id, amt) },
              onToggleResolved = if (isOwner) {
                { onToggleResolved(post.id) }
              } else null,
            )
          }
        }
      }
    }
  }

  if (showRegisterDonorDialog) {
    RegisterBloodDonorDialog(
      defaultName = state.userProfile.displayName,
      defaultDepartment = state.userProfile.campusDepartment,
      onDismiss = { showRegisterDonorDialog = false },
      onRegister = { name, group, dept, zone, phone ->
        onRegisterBloodDonor(name, group, dept, zone, phone)
        showRegisterDonorDialog = false
      },
    )
  }
}

@Composable
private fun BloodDonorCard(
  donor: BloodDonorEntity,
  isMine: Boolean,
  onCall: () -> Unit,
  onToggleAvailable: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("blood_donor_card_${donor.id}"),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(52.dp)
          .clip(CircleShape)
          .background(palette.liveRed.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = donor.bloodGroup,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
          color = palette.liveRed,
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(donor.donorName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
        Text(donor.department, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = palette.primary, modifier = Modifier.size(13.dp))
          Text("${donor.campusZone} • ${donor.lastDonationLabel}", style = MaterialTheme.typography.labelSmall, color = palette.primary)
        }
      }

      if (isMine) {
        Switch(
          checked = donor.isAvailable,
          onCheckedChange = onToggleAvailable,
          colors = SwitchDefaults.colors(checkedTrackColor = palette.onlineGreen),
        )
      } else {
        Button(
          onClick = onCall,
          enabled = donor.isAvailable,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (donor.isAvailable) palette.liveRed else palette.pill,
            contentColor = Color.White,
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        ) {
          Icon(Icons.Rounded.Call, contentDescription = "Call donor", modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(if (donor.isAvailable) "Call" else "Paused", style = MaterialTheme.typography.labelMedium)
        }
      }
    }
  }
}

@Composable
private fun RegisterBloodDonorDialog(
  defaultName: String,
  defaultDepartment: String,
  onDismiss: () -> Unit,
  onRegister: (
    donorName: String,
    bloodGroup: String,
    department: String,
    campusZone: String,
    contactPhone: String,
  ) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  BackHandler { onDismiss() }

  var name by remember { mutableStateOf(defaultName) }
  var bloodGroup by remember { mutableStateOf("O+") }
  var department by remember { mutableStateOf(defaultDepartment) }
  var campusZone by remember { mutableStateOf("Central Library Desk") }
  var phone by remember { mutableStateOf("") }

  val groups = listOf("O+", "A+", "B+", "AB+", "O-", "A-", "B-")

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = palette.background,
      border = BorderStroke(1.dp, palette.border),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          BrandHeavyText(text = "Register as Blood Donor", color = palette.textPrimary, fontSize = 19.sp)
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.textSecondary)
          }
        }

        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          groups.forEach { group ->
            FilterChip(
              selected = bloodGroup == group,
              onClick = { bloodGroup = group },
              label = { Text(group) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = palette.liveRed,
                selectedLabelColor = Color.White,
              ),
            )
          }
        }

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Donor Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = department, onValueChange = { department = it }, label = { Text("Department") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = campusZone, onValueChange = { campusZone = it }, label = { Text("Campus Location / Block") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Contact Phone") },
          placeholder = { Text("+92 300 0000000") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
          Button(
            onClick = {
              if (phone.isNotBlank()) onRegister(name, bloodGroup, department, campusZone, phone)
            },
            enabled = phone.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = palette.liveRed, contentColor = Color.White),
            modifier = Modifier
              .weight(1.3f)
              .testTag("submit_blood_donor_button"),
          ) {
            Text("Register Now")
          }
        }
      }
    }
  }
}
