package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AuthFieldTarget
import com.example.ui.AuthUiError
import com.example.ui.WelcomeVoiceLang
import com.example.ui.components.BrandHeavyText
import com.example.ui.currentTimeGreetingEnglish
import com.example.ui.currentTimeGreetingUrdu
import com.example.ui.theme.LocalAwaazPalette

val AwaazGenderOptions = listOf("Male", "Female")

@Composable
fun VipGenderSelector(
  selectedGender: String,
  onSelectGender: (String) -> Unit,
  isUrdu: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = if (isUrdu) "جنس" else "Gender",
      style = MaterialTheme.typography.labelLarge.copy(
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 0.2.sp,
      ),
      color = palette.textPrimary,
    )
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      AwaazGenderOptions.forEach { option ->
        val active = selectedGender.equals(option, ignoreCase = true)
        val genderIcon = if (option == "Male") Icons.Rounded.Male else Icons.Rounded.Female
        val displayLabel = if (isUrdu) {
          if (option == "Male") "مرد" else "خاتون"
        } else {
          option
        }
        Surface(
          onClick = { onSelectGender(option) },
          shape = RoundedCornerShape(16.dp),
          color = if (active) palette.softTint else palette.pill,
          border = BorderStroke(
            width = if (active) 1.6.dp else 1.dp,
            color = if (active) palette.primary else palette.border,
          ),
          shadowElevation = if (active) 2.dp else 0.dp,
          modifier = Modifier
            .weight(1f)
            .height(54.dp)
            .testTag("gender_card_${option.lowercase()}"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(30.dp)
                  .clip(CircleShape)
                  .background(if (active) palette.primary else palette.card),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = genderIcon,
                  contentDescription = displayLabel,
                  tint = if (active) palette.onPrimary else palette.primary,
                  modifier = Modifier.size(18.dp),
                )
              }
              Text(
                text = displayLabel,
                style = MaterialTheme.typography.titleSmall.copy(
                  fontWeight = if (active) FontWeight.ExtraBold else FontWeight.SemiBold,
                ),
                color = palette.textPrimary,
                maxLines = 1,
              )
            }
            Icon(
              imageVector = if (active) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
              contentDescription = null,
              tint = if (active) palette.primary else palette.textSecondary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
fun AuthAndOnboardingScreen(
  initialDepartment: String = "BS Computer Science • Semester 5",
  selectedVoiceLang: WelcomeVoiceLang = WelcomeVoiceLang.ENGLISH,
  hasCustomVoice: Boolean = false,
  isAuthBusy: Boolean = false,
  authError: AuthUiError? = null,
  onClearError: () -> Unit = {},
  onSelectVoiceLang: (WelcomeVoiceLang) -> Unit = {},
  onOpenVoiceStudio: () -> Unit = {},
  onContinueWithGoogle: () -> Unit = {},
  onLogin: (identifier: String, password: String) -> Unit = { _, _ -> },
  onRegister: (
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
    department: String,
    gender: String,
    ageText: String,
  ) -> Unit = { _, _, _, _, _, _, _ -> },
  canDismiss: Boolean = false,
  onDismiss: () -> Unit = {},
) {
  val palette = LocalAwaazPalette.current
  val isUrdu = selectedVoiceLang == WelcomeVoiceLang.URDU
  var isRegisterMode by remember { mutableStateOf(true) }

  // Shared & Login fields
  var email by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }

  // Register-only fields
  var name by remember { mutableStateOf("") }
  var confirmPassword by remember { mutableStateOf("") }
  var confirmPasswordVisible by remember { mutableStateOf(false) }
  var department by remember { mutableStateOf(initialDepartment) }
  var selectedGender by remember { mutableStateOf("Female") }
  var ageText by remember { mutableStateOf("20") }

  val engGreeting = remember { currentTimeGreetingEnglish() }
  val urduGreeting = remember { currentTimeGreetingUrdu() }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(palette.background)
      .statusBarsPadding()
      .navigationBarsPadding()
      .imePadding(),
  ) {
    if (canDismiss) {
      IconButton(
        onClick = onDismiss,
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(12.dp),
      ) {
        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = palette.textPrimary)
      }
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 22.dp, vertical = 20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.5.dp, palette.gold.copy(alpha = if (palette.isDark) 0.55f else 0.35f)),
        shadowElevation = 6.dp,
        modifier = Modifier.size(78.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_awaaz_icon),
          contentDescription = "AWAAZ Logo",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        BrandHeavyText(
          text = "AWAAZ",
          color = if (palette.isDark) palette.textPrimary else palette.primaryDark,
          fontSize = 32.sp,
          letterSpacing = 1.2.sp,
          fontWeight = FontWeight.Black,
        )
        Spacer(modifier = Modifier.width(5.dp))
        Icon(
          imageVector = Icons.Rounded.Verified,
          contentDescription = "Verified",
          tint = palette.verifiedBlue,
          modifier = Modifier.size(20.dp),
        )
      }

      Spacer(modifier = Modifier.height(4.dp))

      Text(
        text = if (isUrdu) "آپ اکیلے نہیں ہیں • محفوظ طلبہ کمیونٹی" else "You are not alone • Safe Student Community",
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textSecondary,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Language Switcher: English on Left (default), Urdu on Right
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(palette.pill, RoundedCornerShape(14.dp))
          .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        WelcomeVoiceLang.entries.forEach { lang ->
          val isSelected = selectedVoiceLang == lang
          Surface(
            onClick = { onSelectVoiceLang(lang) },
            shape = RoundedCornerShape(11.dp),
            color = if (isSelected) palette.primary else Color.Transparent,
            modifier = Modifier
              .weight(1f)
              .height(38.dp)
              .testTag("onboarding_voice_lang_${lang.name.lowercase()}"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = lang.label,
                style = MaterialTheme.typography.labelLarge.copy(
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (isSelected) palette.onPrimary else palette.textPrimary,
                maxLines = 1,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Primary Continue with Google Button
      Surface(
        onClick = {
          if (!isAuthBusy) {
            onClearError()
            onContinueWithGoogle()
          }
        },
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.2.dp, palette.border),
        shadowElevation = 2.dp,
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("google_sign_in_button"),
      ) {
        Row(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          if (isAuthBusy) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              strokeWidth = 2.2.dp,
              color = palette.primary,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = if (isUrdu) "رابطہ ہو رہا ہے..." else "Connecting...",
              style = MaterialTheme.typography.titleSmall,
              color = palette.textPrimary,
            )
          } else {
            Surface(
              shape = CircleShape,
              color = Color.White,
              border = BorderStroke(1.dp, Color(0xFFE0E0E0)),
              modifier = Modifier.size(26.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(
                  text = "G",
                  style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                  ),
                  color = Color(0xFF4285F4),
                )
              }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = if (isUrdu) "گوگل کے ساتھ جاری رکھیں" else "Continue with Google",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
              color = palette.textPrimary,
            )
          }
        }
      }

      if (authError != null && authError.field == AuthFieldTarget.GENERAL) {
        Spacer(modifier = Modifier.height(10.dp))
        val displayError = localizeAuthMessage(authError.message, isUrdu)
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = palette.liveRed.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, palette.liveRed.copy(alpha = 0.4f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_error_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.ErrorOutline,
              contentDescription = null,
              tint = palette.liveRed,
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = displayError,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
              color = palette.liveRed,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = palette.border)
        Text(
          text = if (isUrdu) "یا ای میل استعمال کریں" else "or use email",
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
          color = palette.textSecondary,
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = palette.border)
      }

      Spacer(modifier = Modifier.height(14.dp))

      Surface(
        shape = RoundedCornerShape(24.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Mode switcher: Register / Sign In
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(palette.pill, RoundedCornerShape(14.dp))
              .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            val authTabs = if (isUrdu) {
              listOf(true to "اکاؤنٹ بنائیں", false to "لاگ ان کریں")
            } else {
              listOf(true to "Create Account", false to "Sign In")
            }
            authTabs.forEach { (registerTab, label) ->
              val active = isRegisterMode == registerTab
              Surface(
                onClick = {
                  isRegisterMode = registerTab
                  onClearError()
                },
                shape = RoundedCornerShape(11.dp),
                color = if (active) palette.primary else Color.Transparent,
                modifier = Modifier
                  .weight(1f)
                  .height(40.dp)
                  .testTag(if (registerTab) "auth_tab_register" else "auth_tab_signin"),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                      fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (active) palette.onPrimary else palette.textSecondary,
                  )
                }
              }
            }
          }

          if (authError != null && authError.field != AuthFieldTarget.GENERAL) {
            val displayError = localizeAuthMessage(authError.message, isUrdu)
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = palette.liveRed.copy(alpha = 0.12f),
              border = BorderStroke(1.dp, palette.liveRed.copy(alpha = 0.4f)),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_error_banner"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.ErrorOutline,
                  contentDescription = null,
                  tint = palette.liveRed,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = displayError,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                  color = palette.liveRed,
                )
              }
            }
          }

          if (isRegisterMode) {
            val isNameError = authError?.field == AuthFieldTarget.NAME
            OutlinedTextField(
              value = name,
              onValueChange = {
                name = it
                onClearError()
              },
              label = { Text(if (isUrdu) "پورا نام" else "Full Name") },
              placeholder = { Text(if (isUrdu) "مثال: عائشہ" else "e.g., Ayesha") },
              leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = palette.primary) },
              isError = isNameError,
              supportingText = if (isNameError) {
                { Text(localizeAuthMessage(authError!!.message, isUrdu), color = palette.liveRed, fontWeight = FontWeight.SemiBold) }
              } else null,
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_name_input"),
            )

            VipGenderSelector(
              selectedGender = selectedGender,
              onSelectGender = { selectedGender = it },
              isUrdu = isUrdu,
            )
          }

          val isIdentifierError = authError?.field == AuthFieldTarget.EMAIL_OR_USERNAME
          OutlinedTextField(
            value = email,
            onValueChange = {
              email = it
              onClearError()
            },
            label = {
              Text(
                when {
                  isUrdu && isRegisterMode -> "ای میل پتہ"
                  isUrdu -> "ای میل یا یوزرنیم"
                  isRegisterMode -> "Email Address"
                  else -> "Email or Username"
                }
              )
            },
            placeholder = {
              Text(
                when {
                  isUrdu && isRegisterMode -> "student@university.edu"
                  isUrdu -> "ای میل یا اپنا آواز یوزرنیم"
                  isRegisterMode -> "student@university.edu"
                  else -> "Email or your Awaaz username"
                }
              )
            },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, tint = palette.primary) },
            isError = isIdentifierError,
            supportingText = if (isIdentifierError) {
              {
                Text(
                  text = localizeAuthMessage(authError!!.message, isUrdu),
                  color = palette.liveRed,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.testTag("auth_identifier_error"),
                )
              }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("auth_email_input"),
          )

          val isPasswordError = authError?.field == AuthFieldTarget.PASSWORD
          OutlinedTextField(
            value = password,
            onValueChange = {
              password = it
              onClearError()
            },
            label = { Text(if (isUrdu) "پاسورڈ" else "Password") },
            placeholder = {
              Text(
                when {
                  isUrdu && isRegisterMode -> "کم از کم 6 حروف"
                  isUrdu -> "اپنا پاسورڈ درج کریں"
                  isRegisterMode -> "At least 6 characters"
                  else -> "Enter your password"
                }
              )
            },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.primary) },
            trailingIcon = {
              IconButton(
                onClick = { passwordVisible = !passwordVisible },
                modifier = Modifier.testTag("auth_password_toggle"),
              ) {
                Icon(
                  imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                  contentDescription = if (passwordVisible) "Hide password" else "Show password",
                  tint = palette.textSecondary,
                )
              }
            },
            isError = isPasswordError,
            supportingText = if (isPasswordError) {
              {
                Text(
                  text = localizeAuthMessage(authError!!.message, isUrdu),
                  color = palette.liveRed,
                  fontWeight = FontWeight.SemiBold,
                  modifier = Modifier.testTag("auth_password_error"),
                )
              }
            } else null,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("auth_password_input"),
          )

          if (isRegisterMode) {
            val isConfirmError = authError?.field == AuthFieldTarget.CONFIRM_PASSWORD
            OutlinedTextField(
              value = confirmPassword,
              onValueChange = {
                confirmPassword = it
                onClearError()
              },
              label = { Text(if (isUrdu) "پاسورڈ کی تصدیق کریں" else "Confirm Password") },
              placeholder = { Text(if (isUrdu) "دوبارہ پاسورڈ درج کریں" else "Re-enter your password") },
              leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.primary) },
              trailingIcon = {
                IconButton(
                  onClick = { confirmPasswordVisible = !confirmPasswordVisible },
                  modifier = Modifier.testTag("auth_confirm_password_toggle"),
                ) {
                  Icon(
                    imageVector = if (confirmPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = if (confirmPasswordVisible) "Hide confirm password" else "Show confirm password",
                    tint = palette.textSecondary,
                  )
                }
              },
              isError = isConfirmError,
              supportingText = if (isConfirmError) {
                { Text(localizeAuthMessage(authError!!.message, isUrdu), color = palette.liveRed, fontWeight = FontWeight.SemiBold) }
              } else null,
              visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("auth_confirm_password_input"),
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = department,
                onValueChange = { department = it },
                label = { Text(if (isUrdu) "ڈیپارٹمنٹ" else "Department") },
                leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null, tint = palette.primary) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .weight(1.7f)
                  .testTag("onboarding_dept_input"),
              )
              val isAgeError = authError?.field == AuthFieldTarget.AGE
              OutlinedTextField(
                value = ageText,
                onValueChange = { input ->
                  ageText = input.filter(Char::isDigit).take(2)
                  onClearError()
                },
                label = { Text(if (isUrdu) "عمر" else "Age") },
                leadingIcon = { Icon(Icons.Rounded.Cake, contentDescription = null, tint = palette.primary) },
                isError = isAgeError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("register_age_input"),
              )
            }

            Surface(
              onClick = onOpenVoiceStudio,
              shape = RoundedCornerShape(14.dp),
              color = palette.softTint,
              modifier = Modifier
                .fillMaxWidth()
                .testTag("onboarding_voice_studio_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                  contentDescription = null,
                  tint = palette.primary,
                  modifier = Modifier.size(18.dp),
                )
                val previewName = name.trim().ifEmpty { if (isUrdu) "دوست" else "Friend" }
                val previewText = when {
                  hasCustomVoice && isUrdu -> "آپ کی اپنی ریکارڈ شدہ آواز فعال ہے • بدلنے کے لیے ٹیپ کریں"
                  hasCustomVoice -> "Using your recorded real voice • Tap to change"
                  isUrdu -> "\"$urduGreeting $previewName۔ آپ اکیلے نہیں ہیں۔\" • وائس اسٹوڈیو"
                  else -> "\"$engGreeting $previewName. You are not alone.\" • Voice Studio"
                }
                Text(
                  text = previewText,
                  style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                  color = palette.textPrimary,
                )
              }
            }
          }

          Button(
            onClick = {
              if (isRegisterMode) {
                onRegister(
                  name,
                  email,
                  password,
                  confirmPassword,
                  department,
                  selectedGender,
                  ageText,
                )
              } else {
                onLogin(email, password)
              }
            },
            enabled = !isAuthBusy,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = palette.primary,
              contentColor = palette.onPrimary,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("onboarding_continue_button"),
          ) {
            Text(
              text = when {
                isUrdu && isRegisterMode -> "اکاؤنٹ بنائیں اور آواز میں داخل ہوں"
                isUrdu -> "آواز میں لاگ ان کریں"
                isRegisterMode -> "Create Account & Enter Awaaz"
                else -> "Sign In to Awaaz"
              },
              style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
              ),
              color = palette.onPrimary,
            )
          }
        }
      }
    }
  }
}

private fun localizeAuthMessage(message: String, isUrdu: Boolean): String {
  if (!isUrdu) return message
  return when {
    message == "Your wrong password" -> "آپ کا پاسورڈ غلط ہے"
    message == "Your wrong email" -> "آپ کا ای میل غلط ہے"
    message == "Your wrong username" -> "آپ کا یوزرنیم غلط ہے"
    message.contains("GOOGLE_WEB_CLIENT_ID") ->
      "گوگل سائن ان کے لیے AI Studio Secrets میں GOOGLE_WEB_CLIENT_ID شامل کریں، یا نیچے ای میل سے لاگ ان/سائن اپ کریں۔"
    message.contains("One account per user") ->
      "اس ڈیوائس پر صرف ایک اکاؤنٹ کی اجازت ہے۔ براہ کرم اپنے موجودہ اکاؤنٹ سے لاگ ان کریں۔"
    message.contains("No Google account") ->
      "اس ڈیوائس پر کوئی گوگل اکاؤنٹ موجود نہیں ہے۔ سیٹنگز میں گوگل اکاؤنٹ شامل کریں یا ای میل سے لاگ ان کریں۔"
    message.contains("real full name") -> "براہ کرم اپنا اصل پورا نام درج کریں۔"
    message.contains("at least 6") -> "پاسورڈ کم از کم 6 حروف کا ہونا ضروری ہے۔"
    message.contains("age between 15 and 80") -> "براہ کرم عمر 15 سے 80 کے درمیان درج کریں۔"
    message.contains("email already has an account") -> "اس ای میل پر پہلے سے اکاؤنٹ موجود ہے۔ براہ کرم لاگ ان کریں۔"
    message.contains("username is already registered") -> "یہ یوزرنیم پہلے سے رجسٹرڈ ہے۔ براہ کرم لاگ ان کریں۔"
    else -> message
  }
}

@Composable
fun WelcomeVoiceBanner(
  visible: Boolean,
  userName: String,
  voiceLang: WelcomeVoiceLang = WelcomeVoiceLang.ENGLISH,
  onReplayVoice: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalAwaazPalette.current
  AnimatedVisibility(
    visible = visible,
    enter = slideInVertically { -it } + fadeIn(),
    exit = slideOutVertically { -it } + fadeOut(),
    modifier = modifier,
  ) {
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = if (palette.isDark) palette.pill else palette.primaryDark,
      border = if (palette.isDark) BorderStroke(1.dp, palette.border) else null,
      shadowElevation = 6.dp,
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          onClick = onReplayVoice,
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.16f),
          modifier = Modifier.size(40.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = "Replay welcome voice",
              tint = Color.White,
              modifier = Modifier.size(21.dp),
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          val engGreetingBanner = remember { currentTimeGreetingEnglish() }
          val urduGreetingBanner = remember { currentTimeGreetingUrdu() }
          Text(
            text = if (voiceLang == WelcomeVoiceLang.URDU) {
              "$urduGreetingBanner، $userName! آواز میں خوش آمدید۔"
            } else {
              "$engGreetingBanner, $userName! Welcome to Awaaz."
            },
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              fontSize = 14.sp,
            ),
            color = Color.White,
          )
          Text(
            text = if (voiceLang == WelcomeVoiceLang.URDU) {
              "آپ اکیلے نہیں ہیں • دوبارہ سننے کے لیے اسپیکر دبائیں"
            } else {
              "You are not alone • Tap speaker to replay"
            },
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.85f),
          )
        }
        IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Dismiss welcome banner",
            tint = Color.White.copy(alpha = 0.8f),
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
