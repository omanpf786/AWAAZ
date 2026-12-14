package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.ShopContactRequestEntity
import com.example.data.ShopProductEntity
import com.example.data.ShopProfileEntity
import com.example.ui.AwaazUiState
import com.example.ui.components.AvatarImage
import com.example.ui.components.BrandHeavyText
import com.example.ui.theme.LocalAwaazPalette
import com.example.ui.theme.LocalIsUrdu

@Composable
fun ShopScreen(
  state: AwaazUiState,
  onCreateShop: (
    shopName: String,
    shopkeeperName: String,
    category: String,
    description: String,
    locationLabel: String,
    contactPhone: String,
    isPhonePrivate: Boolean,
    photoUri: String?,
    firstProductName: String,
    firstProductPricePkr: Int,
  ) -> Unit,
  onAddProduct: (shopId: Long, name: String, pricePkr: Int, photoUri: String?, badge: String) -> Unit,
  onTogglePhonePrivacy: (shopId: Long, isPhonePrivate: Boolean) -> Unit,
  onSendContactRequest: (shopId: Long, message: String) -> Unit,
  onRespondContactRequest: (requestId: Long, approve: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = LocalIsUrdu.current
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategory by remember { mutableStateOf("All") }
  var selectedShopId by remember { mutableStateOf<Long?>(null) }
  var showCreateShopDialog by remember { mutableStateOf(false) }

  val categories = listOf("All", "Food & Snacks", "Books & Stationery", "Printing & Tech")

  val productsByShop = remember(state.shopProducts) {
    state.shopProducts.groupBy { it.shopId }
  }
  val requestsByShop = remember(state.shopContactRequests) {
    state.shopContactRequests.groupBy { it.shopId }
  }

  val filteredShops = remember(state.shopProfiles, state.shopProducts, searchQuery, selectedCategory) {
    val q = searchQuery.trim()
    state.shopProfiles.filter { shop ->
      val catMatch = selectedCategory == "All" || shop.category.equals(selectedCategory, ignoreCase = true)
      val shopProds = productsByShop[shop.id].orEmpty()
      val queryMatch = q.isEmpty() ||
        shop.shopName.contains(q, true) ||
        shop.shopkeeperName.contains(q, true) ||
        shop.description.contains(q, true) ||
        shop.locationLabel.contains(q, true) ||
        shopProds.any { it.name.contains(q, true) }
      catMatch && queryMatch
    }
  }

  val activeShop = remember(state.shopProfiles, selectedShopId) {
    selectedShopId?.let { id -> state.shopProfiles.firstOrNull { it.id == id } }
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(palette.background),
    contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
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
            text = if (isUrdu) "کیمپس شاپس" else "Campus Shops",
            color = palette.textPrimary,
            fontSize = 23.sp,
          )
          Text(
            text = if (isUrdu) "اصلی کھانے کے اسٹالز، طلبہ کی کتابیں اور دکانوں کے پروفائلز" else "Real food stalls, student books & shop profiles",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
        Button(
          onClick = { showCreateShopDialog = true },
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = palette.primary,
            contentColor = palette.onPrimary,
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier.testTag("shop_open_create_button"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(if (isUrdu) "شاپ کھولیں" else "Open Shop", style = MaterialTheme.typography.labelLarge)
        }
      }
    }

    // Vibrant real food highlight strip
    item {
      ColorfulFoodSpotlightStrip(
        onSelectKeyword = { keyword ->
          searchQuery = if (searchQuery.equals(keyword, ignoreCase = true)) "" else keyword
        },
      )
    }

    // Search bar
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = {
          Text(
            if (isUrdu) "سموسہ، شوارما، بریانی، نوٹ بکس یا شاپس تلاش کریں..." else "Search samosa, shawarma, biryani, notebooks, shops..."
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
          .testTag("shop_search_input"),
      )
    }

    // Category tabs
    item {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        categories.forEach { cat ->
          val active = selectedCategory == cat
          val displayCat = if (isUrdu) {
            when (cat) {
              "All" -> "سب"
              "Food & Snacks" -> "کھانا اور اسنیکس"
              "Books & Stationery" -> "کتابیں اور اسٹیشنری"
              "Printing & Tech" -> "پرنٹنگ اور ٹیک"
              else -> cat
            }
          } else {
            cat
          }
          Surface(
            onClick = { selectedCategory = cat },
            shape = RoundedCornerShape(14.dp),
            color = if (active) palette.primary else palette.card,
            border = if (active) null else BorderStroke(1.dp, palette.border),
          ) {
            Text(
              text = displayCat,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
              ),
              color = if (active) palette.onPrimary else palette.textPrimary,
              modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
            )
          }
        }
      }
    }

    if (filteredShops.isEmpty()) {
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
            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = palette.primary, modifier = Modifier.size(34.dp))
            Text("No matching campus shops", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Text("Clear search or tap Open Shop to list your stall.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
          }
        }
      }
    } else {
      items(filteredShops, key = { it.id }) { shop ->
        val products = productsByShop[shop.id].orEmpty()
        val requests = requestsByShop[shop.id].orEmpty()
        ShopProfileCard(
          shop = shop,
          products = products,
          pendingRequestsCount = requests.count { it.status == "PENDING" },
          onOpenShopProfile = { selectedShopId = shop.id },
          modifier = Modifier.padding(horizontal = 20.dp),
        )
      }
    }
  }

  if (activeShop != null) {
    ShopProfileSheet(
      shop = activeShop,
      products = productsByShop[activeShop.id].orEmpty(),
      requests = requestsByShop[activeShop.id].orEmpty(),
      currentUserId = state.userProfile.userId,
      onDismiss = { selectedShopId = null },
      onAddProduct = { name, price, photo, badge ->
        onAddProduct(activeShop.id, name, price, photo, badge)
      },
      onTogglePhonePrivacy = { nextPrivate ->
        onTogglePhonePrivacy(activeShop.id, nextPrivate)
      },
      onSendContactRequest = { msg ->
        onSendContactRequest(activeShop.id, msg)
      },
      onRespondContactRequest = onRespondContactRequest,
    )
  }

  if (showCreateShopDialog) {
    CreateShopDialog(
      defaultKeeperName = state.userProfile.displayName,
      onDismiss = { showCreateShopDialog = false },
      onCreate = { shopName, keeperName, cat, desc, loc, phone, isPriv, photo, prodName, prodPrice ->
        onCreateShop(shopName, keeperName, cat, desc, loc, phone, isPriv, photo, prodName, prodPrice)
        showCreateShopDialog = false
      },
    )
  }
}

@Composable
private fun ColorfulFoodSpotlightStrip(
  onSelectKeyword: (String) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val spotlights = listOf(
    Triple("Samosa Chaat", "PKR 160", R.drawable.img_shop_samosa_platter_1797259622126) to "Samosa",
    Triple("Shawarma Wrap", "PKR 260", R.drawable.img_food_shawarma) to "Shawarma",
    Triple("Dum Biryani", "PKR 320", R.drawable.img_food_biryani) to "Biryani",
    Triple("Zinger Burger", "PKR 380", R.drawable.img_food_burger) to "Burger",
    Triple("Stationery", "PKR 180", R.drawable.img_shop_stationery_1797259624942) to "Stationery",
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState())
      .padding(horizontal = 20.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    spotlights.forEach { (item, keyword) ->
      val (title, price, resId) = item
      Surface(
        onClick = { onSelectKeyword(keyword) },
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 2.dp,
        modifier = Modifier.width(138.dp),
      ) {
        Column {
          Image(
            painter = painterResource(id = resId),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .fillMaxWidth()
              .height(94.dp),
          )
          Column(modifier = Modifier.padding(10.dp)) {
            Text(
              text = title,
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.textPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = price,
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.primary,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ShopProfileCard(
  shop: ShopProfileEntity,
  products: List<ShopProductEntity>,
  pendingRequestsCount: Int,
  onOpenShopProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Surface(
    onClick = onOpenShopProfile,
    shape = RoundedCornerShape(22.dp),
    color = palette.card,
    border = BorderStroke(1.dp, palette.border),
    shadowElevation = 2.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("shop_card_${shop.id}"),
  ) {
    Column {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(172.dp),
      ) {
        AvatarImage(
          avatarKey = "ayesha",
          imageUri = shop.photoUri,
          contentDescription = shop.shopName,
          modifier = Modifier.fillMaxSize(),
        )
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0.0f to Color.Black.copy(alpha = 0.14f),
                0.5f to Color.Transparent,
                1.0f to Color.Black.copy(alpha = 0.85f),
              )
            )
        )

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = palette.primary,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(12.dp),
        ) {
          Text(
            text = shop.category,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.onPrimary,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
          )
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color.Black.copy(alpha = 0.65f),
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(12.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.gold, modifier = Modifier.size(13.dp))
            Text("${shop.rating}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
          }
        }

        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(14.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
              text = shop.shopName,
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = Color.White,
            )
            Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.verifiedBlue, modifier = Modifier.size(16.dp))
          }
          Text(
            text = "Owner: ${shop.shopkeeperName} • ${shop.locationLabel}",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f),
          )
        }
      }

      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = shop.description,
          style = MaterialTheme.typography.bodySmall,
          color = palette.textSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        if (products.isNotEmpty()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            products.take(4).forEach { prod ->
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.pill,
                border = BorderStroke(1.dp, palette.border),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Text(prod.name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                  Text("PKR ${prod.pricePkr}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = palette.primary)
                }
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = if (shop.isPhonePrivate) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
              contentDescription = null,
              tint = if (shop.isPhonePrivate) palette.primary else palette.onlineGreen,
              modifier = Modifier.size(15.dp),
            )
            Text(
              text = if (shop.isPhonePrivate) "Contact via Request" else "Public Contact Ready",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = if (shop.isPhonePrivate) palette.primary else palette.onlineGreen,
            )
          }

          Surface(
            onClick = onOpenShopProfile,
            shape = RoundedCornerShape(12.dp),
            color = palette.primary,
          ) {
            Text(
              text = if (pendingRequestsCount > 0) "Shop Profile ($pendingRequestsCount)" else "Open Shop Profile",
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.onPrimary,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShopProfileSheet(
  shop: ShopProfileEntity,
  products: List<ShopProductEntity>,
  requests: List<ShopContactRequestEntity>,
  currentUserId: String,
  onDismiss: () -> Unit,
  onAddProduct: (name: String, pricePkr: Int, photoUri: String?, badge: String) -> Unit,
  onTogglePhonePrivacy: (Boolean) -> Unit,
  onSendContactRequest: (message: String) -> Unit,
  onRespondContactRequest: (requestId: Long, approve: Boolean) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var requestMessage by remember { mutableStateOf("") }
  var showAddProduct by remember { mutableStateOf(false) }

  val myLatestRequest = remember(requests, currentUserId) {
    requests.firstOrNull { it.requesterId == currentUserId }
  }
  val canSeePhoneNumber = !shop.isPhonePrivate ||
    shop.ownerId == currentUserId ||
    myLatestRequest?.status == "APPROVED"

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = palette.background,
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      AvatarImage(
        avatarKey = "ayesha",
        imageUri = shop.photoUri,
        contentDescription = shop.shopName,
        modifier = Modifier
          .fillMaxWidth()
          .height(176.dp)
          .clip(RoundedCornerShape(20.dp)),
      )

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          BrandHeavyText(text = shop.shopName, color = palette.textPrimary, fontSize = 22.sp, maxLines = 2)
          Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.verifiedBlue, modifier = Modifier.size(18.dp))
        }
        Text(
          text = "Shopkeeper: ${shop.shopkeeperName} • ${shop.category}",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = palette.primary,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(15.dp))
          Text(shop.locationLabel, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
        Text(shop.description, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
      }

      // Products Section
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Products (${products.size})",
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
          color = palette.textPrimary,
        )
        OutlinedButton(
          onClick = { showAddProduct = true },
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, palette.primary),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Add Item", color = palette.primary, style = MaterialTheme.typography.labelMedium)
        }
      }

      products.forEach { prod ->
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = palette.card,
          border = BorderStroke(1.dp, palette.border),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            AvatarImage(
              avatarKey = "ayesha",
              imageUri = prod.photoUri ?: shop.photoUri,
              contentDescription = prod.name,
              modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp)),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(prod.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
              Surface(shape = RoundedCornerShape(8.dp), color = palette.softTint) {
                Text(
                  text = prod.badge,
                  style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                  color = palette.primary,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = "PKR ${prod.pricePkr}",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.primary,
            )
          }
        }
      }

      // Contact Privacy & Request Card
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.softTint,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Icon(
                imageVector = if (shop.isPhonePrivate) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                contentDescription = null,
                tint = palette.primary,
              )
              Column {
                Text(
                  text = "Shop Contact Privacy",
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                  color = palette.textPrimary,
                )
                Text(
                  text = if (shop.isPhonePrivate) "Number hidden until shopkeeper approves" else "Phone number is public",
                  style = MaterialTheme.typography.labelSmall,
                  color = palette.textSecondary,
                )
              }
            }
            Switch(
              checked = shop.isPhonePrivate,
              onCheckedChange = onTogglePhonePrivacy,
              colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
              modifier = Modifier.testTag("shop_privacy_switch_${shop.id}"),
            )
          }

          if (canSeePhoneNumber) {
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = palette.card,
              border = BorderStroke(1.dp, palette.onlineGreen.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column {
                  Text("Approved Contact Number", style = MaterialTheme.typography.labelSmall, color = palette.onlineGreen)
                  Text(shop.contactPhone, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
                }
                Button(
                  onClick = {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${shop.contactPhone}"))
                    runCatching { context.startActivity(dialIntent) }
                  },
                  shape = RoundedCornerShape(12.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = palette.onlineGreen, contentColor = Color.White),
                ) {
                  Icon(Icons.Rounded.Call, contentDescription = "Call shop", modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(5.dp))
                  Text("Call")
                }
              }
            }
          } else {
            OutlinedTextField(
              value = requestMessage,
              onValueChange = { requestMessage = it },
              label = { Text("Request Contact Message") },
              placeholder = { Text("e.g., Need 2 plates at Library desk...") },
              singleLine = true,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("shop_contact_request_input"),
            )
            Button(
              onClick = {
                onSendContactRequest(requestMessage)
                requestMessage = ""
              },
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onPrimary),
              modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .testTag("shop_send_request_button"),
            ) {
              Text(
                text = when (myLatestRequest?.status) {
                  "PENDING" -> "Request Sent • Waiting Approval"
                  "DECLINED" -> "Send Contact Request Again"
                  else -> "Send Contact Request"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
              )
            }
          }
        }
      }

      // Incoming Shopkeeper Contact Requests Queue (Approve/Decline)
      if (requests.isNotEmpty()) {
        Text(
          text = "Contact Requests (${requests.size})",
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
          color = palette.textPrimary,
        )
        requests.forEach { req ->
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(req.requesterName, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                val statusColor = when (req.status) {
                  "APPROVED" -> palette.onlineGreen
                  "DECLINED" -> palette.liveRed
                  else -> palette.primary
                }
                Text(req.status, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold), color = statusColor)
              }
              Text(req.message, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
              if (req.status == "PENDING") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  OutlinedButton(
                    onClick = { onRespondContactRequest(req.id, false) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.liveRed),
                    modifier = Modifier.weight(1f),
                  ) {
                    Text("Decline", color = palette.liveRed)
                  }
                  Button(
                    onClick = { onRespondContactRequest(req.id, true) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.onlineGreen, contentColor = Color.White),
                    modifier = Modifier
                      .weight(1f)
                      .testTag("shop_approve_request_${req.id}"),
                  ) {
                    Text("Approve & Share")
                  }
                }
              }
            }
          }
        }
      }
    }
  }

  if (showAddProduct) {
    AddShopProductDialog(
      onDismiss = { showAddProduct = false },
      onAdd = { name, price, photo, badge ->
        onAddProduct(name, price, photo, badge)
        showAddProduct = false
      },
    )
  }
}

@Composable
private fun CreateShopDialog(
  defaultKeeperName: String,
  onDismiss: () -> Unit,
  onCreate: (
    shopName: String,
    shopkeeperName: String,
    category: String,
    description: String,
    locationLabel: String,
    contactPhone: String,
    isPhonePrivate: Boolean,
    photoUri: String?,
    firstProductName: String,
    firstProductPricePkr: Int,
  ) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  BackHandler { onDismiss() }

  var shopName by remember { mutableStateOf("") }
  var keeperName by remember { mutableStateOf(defaultKeeperName) }
  var category by remember { mutableStateOf("Food & Snacks") }
  var description by remember { mutableStateOf("") }
  var location by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var isPhonePrivate by remember { mutableStateOf(true) }
  var photoUri by remember { mutableStateOf<String?>(null) }
  var productName by remember { mutableStateOf("") }
  var productPrice by remember { mutableStateOf("180") }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) photoUri = uri.toString()
  }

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
          BrandHeavyText(text = "Open Campus Shop", color = palette.textPrimary, fontSize = 20.sp)
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.textSecondary)
          }
        }

        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf("Food & Snacks", "Books & Stationery", "Printing & Tech").forEach { cat ->
            FilterChip(
              selected = category == cat,
              onClick = { category = cat },
              label = { Text(cat) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = palette.primary,
                selectedLabelColor = palette.onPrimary,
              ),
            )
          }
        }

        OutlinedTextField(value = shopName, onValueChange = { shopName = it }, label = { Text("Shop Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = keeperName, onValueChange = { keeperName = it }, label = { Text("Shopkeeper Name") }, leadingIcon = { Icon(Icons.Rounded.Person, null) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Campus Location") }, placeholder = { Text("e.g., Library Courtyard Stall 2") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Phone") }, placeholder = { Text("+92 300 0000000") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("About Shop & Items") }, minLines = 2, maxLines = 3, modifier = Modifier.fillMaxWidth())

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = productName, onValueChange = { productName = it }, label = { Text("Featured Item") }, singleLine = true, modifier = Modifier.weight(1.6f))
          OutlinedTextField(value = productPrice, onValueChange = { productPrice = it.filter(Char::isDigit) }, label = { Text("PKR") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Keep phone private until approved", style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
          Switch(
            checked = isPhonePrivate,
            onCheckedChange = { isPhonePrivate = it },
            colors = SwitchDefaults.colors(checkedTrackColor = palette.primary),
          )
        }

        OutlinedButton(
          onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(1.dp, palette.primary),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(if (photoUri != null) Icons.Rounded.CheckCircle else Icons.Rounded.AddPhotoAlternate, null, tint = palette.primary)
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (photoUri != null) "Shop Photo Selected" else "Upload Shop Photo", color = palette.primary)
        }

        Button(
          onClick = {
            if (shopName.isNotBlank() && phone.isNotBlank()) {
              onCreate(
                shopName,
                keeperName,
                category,
                description,
                location,
                phone,
                isPhonePrivate,
                photoUri,
                productName,
                productPrice.toIntOrNull() ?: 0,
              )
            }
          },
          enabled = shopName.isNotBlank() && phone.isNotBlank(),
          shape = RoundedCornerShape(18.dp),
          colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onPrimary),
          modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
          Text("Create Shop Profile")
        }
      }
    }
  }
}

@Composable
private fun AddShopProductDialog(
  onDismiss: () -> Unit,
  onAdd: (name: String, pricePkr: Int, photoUri: String?, badge: String) -> Unit,
) {
  val palette = LocalAwaazPalette.current
  BackHandler { onDismiss() }

  var name by remember { mutableStateOf("") }
  var price by remember { mutableStateOf("") }
  var badge by remember { mutableStateOf("Fresh") }
  var photoUri by remember { mutableStateOf<String?>(null) }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) photoUri = uri.toString()
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(22.dp),
      color = palette.background,
      border = BorderStroke(1.dp, palette.border),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Add Product to Shop", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold), color = palette.textPrimary)
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = price, onValueChange = { price = it.filter(Char::isDigit) }, label = { Text("Price (PKR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Badge") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedButton(
          onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, palette.primary),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Rounded.AddPhotoAlternate, null, tint = palette.primary)
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (photoUri != null) "Photo Attached" else "Add Item Photo", color = palette.primary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
          Button(
            onClick = {
              val p = price.toIntOrNull() ?: 0
              if (name.isNotBlank() && p > 0) onAdd(name, p, photoUri, badge)
            },
            enabled = name.isNotBlank() && (price.toIntOrNull() ?: 0) > 0,
            colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onPrimary),
            modifier = Modifier.weight(1f),
          ) {
            Text("Add Item")
          }
        }
      }
    }
  }
}
