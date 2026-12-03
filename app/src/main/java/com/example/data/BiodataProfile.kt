package com.example.data

import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Diversity3
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class BiodataSection(@StringRes val navLabelRes: Int) {
  HOME(R.string.nav_home),
  ABOUT(R.string.nav_about),
  PERSONAL(R.string.nav_personal),
  EDUCATION(R.string.nav_education),
  FAMILY(R.string.nav_family),
  ADDRESS(R.string.nav_address),
  CONTACT(R.string.nav_contact),
}

data class BiodataFieldItem(
  @StringRes val labelRes: Int,
  @StringRes val valueRes: Int,
  val icon: ImageVector,
)

object BiodataProfileData {
  const val MOBILE_NUMBER = "7050192838"
  const val WHATSAPP_E164 = "917050192838"
  const val WHATSAPP_GREETING =
    "Assalamu Alaikum, I saw Mohammad Saif Ali's marriage biodata and would like to know more."

  val personalItems =
    listOf(
      BiodataFieldItem(R.string.label_dob, R.string.value_dob, Icons.Rounded.CalendarMonth),
      BiodataFieldItem(R.string.label_age, R.string.value_age, Icons.Rounded.Cake),
      BiodataFieldItem(R.string.label_height, R.string.value_height, Icons.Rounded.Height),
      BiodataFieldItem(R.string.label_religion, R.string.value_religion, Icons.Rounded.Mosque),
      BiodataFieldItem(
        R.string.label_marital_status,
        R.string.value_marital_status,
        Icons.Rounded.FavoriteBorder,
      ),
      BiodataFieldItem(
        R.string.label_mother_tongue,
        R.string.value_mother_tongue,
        Icons.Rounded.Language,
      ),
    )

  val educationItems =
    listOf(
      BiodataFieldItem(
        R.string.label_qualification,
        R.string.value_qualification,
        Icons.Rounded.School,
      )
    )

  val professionItems =
    listOf(
      BiodataFieldItem(
        R.string.label_occupation,
        R.string.value_occupation,
        Icons.Rounded.Storefront,
      ),
      BiodataFieldItem(
        R.string.label_monthly_income,
        R.string.value_monthly_income,
        Icons.Rounded.Payments,
      ),
    )

  val familyItems =
    listOf(
      BiodataFieldItem(
        R.string.label_father_name,
        R.string.value_father_name,
        Icons.Rounded.Badge,
      ),
      BiodataFieldItem(R.string.label_brothers, R.string.value_brothers, Icons.Rounded.Groups),
      BiodataFieldItem(
        R.string.label_sisters,
        R.string.value_sisters,
        Icons.Rounded.SupervisorAccount,
      ),
      BiodataFieldItem(
        R.string.label_family_background,
        R.string.value_family_background,
        Icons.Rounded.AccountBalance,
      ),
    )

  fun buildWhatsAppUrl(): String =
    "https://wa.me/$WHATSAPP_E164?text=${Uri.encode(WHATSAPP_GREETING)}"

  fun buildFullAddress(context: Context): String =
    listOf(
        context.getString(R.string.address_line_1),
        context.getString(R.string.address_line_2),
        context.getString(R.string.address_line_3),
      )
      .joinToString("\n")

  fun buildShareText(context: Context): String =
    buildString {
      appendLine(context.getString(R.string.bismillah_greeting))
      appendLine("${context.getString(R.string.profile_full_name)} — ${context.getString(R.string.hero_subtitle)}")
      appendLine()
      appendLine("${context.getString(R.string.section_personal_title)}:")
      personalItems.forEach { item ->
        appendLine("• ${context.getString(item.labelRes)}: ${context.getString(item.valueRes)}")
      }
      appendLine()
      appendLine("${context.getString(R.string.section_education_title)}:")
      (educationItems + professionItems).forEach { item ->
        appendLine("• ${context.getString(item.labelRes)}: ${context.getString(item.valueRes)}")
      }
      appendLine()
      appendLine("${context.getString(R.string.section_family_title)}:")
      familyItems.forEach { item ->
        appendLine("• ${context.getString(item.labelRes)}: ${context.getString(item.valueRes)}")
      }
      appendLine()
      appendLine("${context.getString(R.string.section_address_title)}:")
      appendLine(buildFullAddress(context))
      appendLine()
      appendLine("${context.getString(R.string.label_mobile_number)}: $MOBILE_NUMBER")
      append(context.getString(R.string.footer_closing))
    }
}
