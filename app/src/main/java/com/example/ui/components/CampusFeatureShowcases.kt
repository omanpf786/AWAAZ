package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalAwaazPalette

@Composable
fun LostAndFoundGuideBanner(modifier: Modifier = Modifier) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(170.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_lost_found),
          contentDescription = "How to find lost belongings on campus",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.55f to Color.Black.copy(alpha = 0.2f),
                1.0f to Color.Black.copy(alpha = 0.78f),
              )
            )
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(14.dp),
        ) {
          Text(
            text = "How to Find a Lost Item",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 17.sp,
            ),
            color = Color.White,
          )
          Text(
            text = "Dropped something on campus? Follow 3 quick steps below.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GuideStepPill(number = "1", label = "Post photo & location", modifier = Modifier.weight(1f))
        GuideStepPill(number = "2", label = "Check campus map pin", modifier = Modifier.weight(1f))
        GuideStepPill(number = "3", label = "Claim with Student ID", modifier = Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun GuideStepPill(
  number: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = palette.softTint,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = "Step $number",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
        color = palette.primary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
        color = palette.textPrimary,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun NotesExchangeShowcaseBanner(modifier: Modifier = Modifier) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(172.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_notes_exchange),
          contentDescription = "Two students exchanging Math and Programming textbooks and notes",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.55f to Color.Black.copy(alpha = 0.2f),
                1.0f to Color.Black.copy(alpha = 0.78f),
              )
            )
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(14.dp),
        ) {
          Text(
            text = "Books & Notes Exchange",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 17.sp,
            ),
            color = Color.White,
          )
          Text(
            text = "Swap Math, Calculus & Programming books with fellow students.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf("Mathematics", "Programming", "Past Papers", "Free Swap").forEach { tag ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.pill,
          ) {
            Text(
              text = tag,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
      }
    }
  }
}

data class FoodMenuItem(
  val name: String,
  val price: String,
  val rating: String,
  val drawableRes: Int,
  val searchKeyword: String,
)

@Composable
fun CampusFoodMenuCarousel(
  onSelectDish: (keyword: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val dishes = listOf(
    FoodMenuItem("Samosa & Chai", "PKR 120", "4.9", R.drawable.img_food_samosa, "Samosa"),
    FoodMenuItem("Chicken Biryani", "PKR 320", "4.8", R.drawable.img_food_biryani, "Biryani"),
    FoodMenuItem("Cheese Pizza", "PKR 650", "4.7", R.drawable.img_food_pizza, "Pizza"),
    FoodMenuItem("Shawarma Wrap", "PKR 260", "4.8", R.drawable.img_food_shawarma, "Shawarma"),
    FoodMenuItem("Zinger Burger", "PKR 380", "4.8", R.drawable.img_food_burger, "Burger"),
  )

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      BrandHeavyText(
        text = "Popular Campus Food",
        color = palette.textPrimary,
        fontSize = 18.sp,
        fontWeight = FontWeight.ExtraBold,
      )
      Text(
        text = "5% to Student Aid",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = palette.onlineGreen,
      )
    }
    Spacer(modifier = Modifier.height(10.dp))

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 20.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      dishes.forEach { dish ->
        Surface(
          onClick = { onSelectDish(dish.searchKeyword) },
          shape = RoundedCornerShape(18.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          shadowElevation = 1.dp,
          modifier = Modifier.width(146.dp),
        ) {
          Column {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(108.dp),
            ) {
              Image(
                painter = painterResource(id = dish.drawableRes),
                contentDescription = dish.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Black.copy(alpha = 0.65f),
                modifier = Modifier
                  .align(Alignment.TopEnd)
                  .padding(6.dp),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = palette.gold,
                    modifier = Modifier.size(12.dp),
                  )
                  Text(
                    text = dish.rating,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                  )
                }
              }
            }
            Column(modifier = Modifier.padding(10.dp)) {
              Text(
                text = dish.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = dish.price,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = palette.primary,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun StudentCommunityShowcaseBanner(modifier: Modifier = Modifier) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(172.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_student_community),
          contentDescription = "University students connecting and discussing in a sunlit campus courtyard",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.5f to Color.Black.copy(alpha = 0.22f),
                1.0f to Color.Black.copy(alpha = 0.8f),
              )
            )
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(14.dp),
        ) {
          Text(
            text = "Student Community Hub",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 17.sp,
            ),
            color = Color.White,
          )
          Text(
            text = "Connect, discuss campus life, and share real experiences safely.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.92f),
          )
        }
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf("Discussions", "Study Circles", "Peer Stories", "Safe Space").forEach { tag ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.pill,
          ) {
            Text(
              text = tag,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun HelpAssistanceShowcaseBanner(modifier: Modifier = Modifier) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(172.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_help_assistance),
          contentDescription = "Campus mentor guiding a fellow student at a sunlit library desk",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.5f to Color.Black.copy(alpha = 0.22f),
                1.0f to Color.Black.copy(alpha = 0.8f),
              )
            )
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(14.dp),
        ) {
          Text(
            text = "Help & Peer Assistance",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 17.sp,
            ),
            color = Color.White,
          )
          Text(
            text = "Ask for academic, emotional, or scholarship guidance anytime.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.92f),
          )
        }
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        GuideStepPill(number = "1", label = "Share what you need", modifier = Modifier.weight(1f))
        GuideStepPill(number = "2", label = "Match with a mentor", modifier = Modifier.weight(1f))
        GuideStepPill(number = "3", label = "Talk or meet safely", modifier = Modifier.weight(1f))
      }
    }
  }
}

@Composable
fun FundraisingAidShowcaseBanner(modifier: Modifier = Modifier) {
  val palette = LocalAwaazPalette.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 1.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(176.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_fundraising_aid),
          contentDescription = "Student volunteers preparing care packages for Thalassemia patients and student welfare",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0.0f to Color.Transparent,
                0.48f to Color.Black.copy(alpha = 0.24f),
                1.0f to Color.Black.copy(alpha = 0.82f),
              )
            )
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = palette.onlineGreen,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(12.dp),
        ) {
          Text(
            text = "100% Verified Aid",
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
          Text(
            text = "Fundraising & Thalassemia Care",
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 17.sp,
            ),
            color = Color.White,
          )
          Text(
            text = "Support verified student fees, Thalassemia patient care & book bank drives.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.92f),
          )
        }
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        listOf("Thalassemia Aid", "Student Fees", "Blood Support", "Book Bank").forEach { tag ->
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.softTint,
          ) {
            Text(
              text = tag,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = palette.primary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }
        }
      }
    }
  }
}

