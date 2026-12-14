package com.example.ui.sheets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.HeadsetMic
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HelpTicketEntity
import com.example.ui.components.BrandHeavyText
import com.example.ui.theme.LocalAwaazPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiHelplineSheet(
  userName: String,
  tickets: List<HelpTicketEntity>,
  isBusy: Boolean,
  initialTab: Int = 0, // 0 = AI & App Auto-Help, 1 = Special Issues / Assistant Queue
  onAskAiHelp: (String) -> Unit,
  onEscalateSpecialIssue: (subject: String, details: String) -> Unit,
  onAssistantReply: (ticketId: Long, reply: String) -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
  var queryText by remember { mutableStateOf("") }
  var specialSubject by remember { mutableStateOf("") }
  var specialDetails by remember { mutableStateOf("") }
  var activeReplyTicketId by remember { mutableStateOf<Long?>(null) }
  var assistantReplyDraft by remember { mutableStateOf("") }

  val quickPrompts = listOf(
    "Login / Password help",
    "Light & Dark theme",
    "Public vs Private posts",
    "Legal Post Check",
    "Lost & Found steps",
    "Welcome Voice Studio",
  )

  val specialTickets = remember(tickets) {
    tickets.filter { it.status == "ESCALATED_TO_ASSISTANT" || it.status == "ASSISTANT_REPLIED" || it.issueType == "Special Issue" }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.background,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Headphone Customer Helpline + AI Manager Header
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = if (palette.isDark) palette.pill else palette.primaryDark,
          border = if (palette.isDark) BorderStroke(1.dp, palette.border) else null,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.16f)),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.HeadsetMic,
                contentDescription = "Customer Service Helpline",
                tint = Color.White,
                modifier = Modifier.size(25.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "🎧 AI Help & Customer Helpline",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
              )
              Text(
                text = "Instant app auto-support or escalate special issues to a Human Assistant.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.86f),
              )
            }
          }
        }
      }

      // Honest Firebase notice for AI placeholder fallback
      item {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = palette.softTint,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
            Text(
              text = "Sample AI Help Assistant active. Live Gemini AI management requires enabling Firebase.",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
              color = palette.textPrimary,
            )
          }
        }
      }

      // Mode Switcher: AI Auto-Help vs Special Issues Assistant Queue
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(palette.pill, RoundedCornerShape(14.dp))
            .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          listOf(
            0 to "AI Auto-Help",
            1 to "Special Queue (${specialTickets.size})",
          ).forEach { (idx, label) ->
            val active = selectedTab == idx
            Surface(
              onClick = { selectedTab = idx },
              shape = RoundedCornerShape(11.dp),
              color = if (active) palette.primary else Color.Transparent,
              modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .testTag("ai_helpline_tab_$idx"),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                  ),
                  color = if (active) palette.onPrimary else palette.textSecondary,
                )
              }
            }
          }
        }
      }

      if (selectedTab == 0) {
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            quickPrompts.forEach { prompt ->
              Surface(
                onClick = { onAskAiHelp(prompt) },
                shape = RoundedCornerShape(12.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.border),
              ) {
                Text(
                  text = prompt,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                  color = palette.primary,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
              }
            }
          }
        }

        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            OutlinedTextField(
              value = queryText,
              onValueChange = { queryText = it },
              placeholder = { Text("Ask any app or student support question...") },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("ai_help_query_input"),
            )
            Button(
              onClick = {
                val q = queryText.trim()
                if (q.isNotEmpty()) {
                  onAskAiHelp(q)
                  queryText = ""
                }
              },
              enabled = queryText.isNotBlank() && !isBusy,
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = palette.primary,
                contentColor = palette.onPrimary,
              ),
              modifier = Modifier
                .height(54.dp)
                .testTag("ai_help_send_button"),
            ) {
              if (isBusy) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.onPrimary)
              } else {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send")
              }
            }
          }
        }

        item {
          OutlinedButton(
            onClick = { selectedTab = 1 },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, palette.primary),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Need Human Assistant? Open Special Issue Form", color = palette.primary, fontWeight = FontWeight.Bold)
          }
        }

        if (tickets.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = palette.card,
              border = BorderStroke(1.dp, palette.border),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                  Text("Hi $userName, how can AWAAZ Help Desk assist you?", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                }
                Text(
                  text = "Tap any quick chip above or ask a question. App questions get instant auto-responses; special issues route to our Human Assistant team.",
                  style = MaterialTheme.typography.bodySmall,
                  color = palette.textSecondary,
                )
              }
            }
          }
        } else {
          items(tickets, key = { "ai_ticket_${it.id}" }) { ticket ->
            HelpTicketCard(
              ticket = ticket,
              showAssistantReplyBox = false,
              isReplying = false,
              replyDraft = "",
              onDraftChange = {},
              onToggleReplyBox = {},
              onSubmitReply = {},
            )
          }
        }
      } else {
        // Tab 1: Special Issue Escalation Form & Human Assistant Queue
        item {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              BrandHeavyText(
                text = "Send Special Issue to Assistant",
                color = palette.textPrimary,
                fontSize = 17.sp,
              )
              OutlinedTextField(
                value = specialSubject,
                onValueChange = { specialSubject = it },
                label = { Text("Issue Subject") },
                placeholder = { Text("e.g., Fee grant verification or hostel urgent help") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("special_issue_subject_input"),
              )
              OutlinedTextField(
                value = specialDetails,
                onValueChange = { specialDetails = it },
                label = { Text("Explain your special issue") },
                minLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("special_issue_details_input"),
              )
              Button(
                onClick = {
                  if (specialDetails.isNotBlank()) {
                    onEscalateSpecialIssue(specialSubject, specialDetails)
                    specialSubject = ""
                    specialDetails = ""
                  }
                },
                enabled = specialDetails.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = palette.primary,
                  contentColor = palette.onPrimary,
                ),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("submit_special_issue_button"),
              ) {
                Icon(Icons.Rounded.HeadsetMic, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Escalate to Human Assistant 🎧", fontWeight = FontWeight.ExtraBold)
              }
            }
          }
        }

        if (specialTickets.isEmpty()) {
          item {
            Text(
              text = "No special escalated tickets yet.",
              style = MaterialTheme.typography.bodySmall,
              color = palette.textSecondary,
              modifier = Modifier.padding(vertical = 12.dp),
            )
          }
        } else {
          items(specialTickets, key = { "special_${it.id}" }) { ticket ->
            HelpTicketCard(
              ticket = ticket,
              showAssistantReplyBox = true,
              isReplying = activeReplyTicketId == ticket.id,
              replyDraft = if (activeReplyTicketId == ticket.id) assistantReplyDraft else "",
              onDraftChange = { assistantReplyDraft = it },
              onToggleReplyBox = {
                if (activeReplyTicketId == ticket.id) {
                  activeReplyTicketId = null
                  assistantReplyDraft = ""
                } else {
                  activeReplyTicketId = ticket.id
                  assistantReplyDraft = ticket.humanAssistantReply
                }
              },
              onSubmitReply = {
                onAssistantReply(ticket.id, assistantReplyDraft)
                activeReplyTicketId = null
                assistantReplyDraft = ""
              },
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(24.dp)) }
    }
  }
}

@Composable
private fun HelpTicketCard(
  ticket: HelpTicketEntity,
  showAssistantReplyBox: Boolean,
  isReplying: Boolean,
  replyDraft: String,
  onDraftChange: (String) -> Unit,
  onToggleReplyBox: () -> Unit,
  onSubmitReply: () -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val statusTint = when (ticket.status) {
    "ASSISTANT_REPLIED" -> palette.onlineGreen
    "ESCALATED_TO_ASSISTANT" -> palette.liveRed
    else -> palette.primary
  }
  val statusLabel = when (ticket.status) {
    "ASSISTANT_REPLIED" -> "Human Assistant Replied"
    "ESCALATED_TO_ASSISTANT" -> "Escalated to Assistant"
    else -> "Auto-Response"
  }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${ticket.userName} • ${ticket.issueType}",
          style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
          color = palette.textSecondary,
        )
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = statusTint.copy(alpha = 0.14f),
        ) {
          Text(
            text = statusLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = statusTint,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }

      Text(
        text = ticket.userMessage,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
        color = palette.textPrimary,
      )

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.pill,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = ticket.aiReply,
          style = MaterialTheme.typography.bodySmall,
          color = palette.textPrimary,
          modifier = Modifier.padding(10.dp),
        )
      }

      if (ticket.humanAssistantReply.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = palette.onlineGreen.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, palette.onlineGreen.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = "🎧 Customer Support Assistant:",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.onlineGreen,
            )
            Text(
              text = ticket.humanAssistantReply,
              style = MaterialTheme.typography.bodySmall,
              color = palette.textPrimary,
            )
          }
        }
      }

      if (showAssistantReplyBox) {
        if (isReplying) {
          OutlinedTextField(
            value = replyDraft,
            onValueChange = onDraftChange,
            label = { Text("Assistant Reply") },
            modifier = Modifier.fillMaxWidth(),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onToggleReplyBox, modifier = Modifier.weight(1f)) {
              Text("Cancel")
            }
            Button(
              onClick = onSubmitReply,
              enabled = replyDraft.isNotBlank(),
              colors = ButtonDefaults.buttonColors(
                containerColor = palette.onlineGreen,
                contentColor = Color.White,
              ),
              modifier = Modifier.weight(1f),
            ) {
              Text("Send Reply")
            }
          }
        } else {
          OutlinedButton(
            onClick = onToggleReplyBox,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, palette.border),
          ) {
            Text(
              text = if (ticket.humanAssistantReply.isBlank()) "Reply as Support Assistant" else "Update Assistant Reply",
              color = palette.primary,
            )
          }
        }
      }
    }
  }
}
