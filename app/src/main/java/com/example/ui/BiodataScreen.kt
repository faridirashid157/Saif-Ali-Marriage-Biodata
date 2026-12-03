package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.BiodataFieldItem
import com.example.data.BiodataProfileData
import com.example.data.BiodataSection
import com.example.ui.components.ArchPhotoFrame
import com.example.ui.components.BiodataDetailCard
import com.example.ui.components.BiodataSectionHeader
import com.example.ui.components.BiodataSplashOverlay
import com.example.ui.components.GeometricPatternBackground
import com.example.ui.components.OrnamentalDivider
import com.example.ui.components.PillActionButton
import com.example.ui.theme.DarkestEmerald
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.Emerald
import com.example.ui.theme.Gold
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMuted
import com.example.ui.theme.Ivory
import com.example.ui.theme.WhatsAppGreen
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@Composable
fun BiodataScreen(
  viewModel: BiodataViewModel = viewModel(),
) {
  val context = LocalContext.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scrollState = rememberScrollState()
  val coroutineScope = rememberCoroutineScope()
  val sectionOffsets = remember { mutableStateMapOf<BiodataSection, Int>() }

  LaunchedEffect(Unit) { viewModel.loadSavedPhotoIfNeeded(context) }

  LaunchedEffect(uiState.messageRes) {
    val msgId = uiState.messageRes ?: return@LaunchedEffect
    snackbarHostState.showSnackbar(context.getString(msgId))
    viewModel.clearMessage()
  }

  val pickPhotoLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) {
        viewModel.importPhotoFromUri(context, uri)
      }
    }

  val savePdfLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) {
      uri ->
      if (uri != null) {
        viewModel.savePdfToUri(context, uri)
      }
    }

  val activeSection by remember {
    derivedStateOf {
      val scrollY = scrollState.value + 160
      sectionOffsets.entries
        .sortedBy { it.value }
        .lastOrNull { it.value <= scrollY }
        ?.key ?: BiodataSection.HOME
    }
  }

  val showBackToTop by remember { derivedStateOf { scrollState.value > 520 } }

  fun scrollToSection(section: BiodataSection) {
    val target = sectionOffsets[section] ?: 0
    coroutineScope.launch { scrollState.animateScrollTo(target) }
  }

  Box(modifier = Modifier.fillMaxSize()) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      contentWindowInsets = WindowInsets(0, 0, 0, 0),
      snackbarHost = {
        SnackbarHost(
          hostState = snackbarHostState,
          modifier = Modifier.navigationBarsPadding(),
        )
      },
      floatingActionButton = {
        AnimatedVisibility(
          visible = showBackToTop,
          enter = fadeIn(tween(220)) + scaleIn(tween(220)),
          exit = fadeOut(tween(180)) + scaleOut(tween(180)),
        ) {
          FloatingActionButton(
            onClick = { scrollToSection(BiodataSection.HOME) },
            modifier = Modifier.navigationBarsPadding().testTag("back_to_top_fab"),
            containerColor = Gold,
            contentColor = DarkestEmerald,
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowUp,
              contentDescription = stringResource(R.string.cd_back_to_top),
            )
          }
        }
      },
    ) { innerPadding ->
      Column(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        SectionNavigationHeader(
          activeSection = activeSection,
          onSelectSection = ::scrollToSection,
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val isWide = maxWidth >= 620.dp

          Column(
            modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
          ) {
            HeroSection(
              photoBitmap = uiState.photoBitmap,
              isWide = isWide,
              onPickPhoto = {
                pickPhotoLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
              },
              onRemovePhoto = { viewModel.removePhoto(context) },
              onExploreClick = { scrollToSection(BiodataSection.ABOUT) },
              onContactClick = { scrollToSection(BiodataSection.CONTACT) },
              modifier =
                Modifier.onGloballyPositioned {
                  sectionOffsets[BiodataSection.HOME] = it.positionInParent().y.roundToInt()
                },
            )

            AboutSection(
              isGeneratingPdf = uiState.isGeneratingPdf,
              onDownloadPdf = { savePdfLauncher.launch("Mohammad-Saif-Ali-Biodata.pdf") },
              onSharePdf = {
                viewModel.prepareSharePdf(context) { uri ->
                  sharePdfUri(context, uri) { viewModel.showMessage(R.string.msg_no_share_app) }
                }
              },
              onShareProfile = {
                shareProfileText(context) { viewModel.showMessage(R.string.msg_no_share_app) }
              },
              modifier =
                Modifier.onGloballyPositioned {
                  sectionOffsets[BiodataSection.ABOUT] = it.positionInParent().y.roundToInt()
                },
            )

            PersonalInformationSection(
              isWide = isWide,
              modifier =
                Modifier.onGloballyPositioned {
                  sectionOffsets[BiodataSection.PERSONAL] = it.positionInParent().y.roundToInt()
                },
            )

            EducationProfessionSection(
              isWide = isWide,
              modifier =
                Modifier.onGloballyPositioned {
                  sectionOffsets[BiodataSection.EDUCATION] = it.positionInParent().y.roundToInt()
                },
            )

            FamilySection(
              isWide = isWide,
              modifier =
                Modifier.onGloballyPositioned {
                  sectionOffsets[BiodataSection.FAMILY] = it.positionInParent().y.roundToInt()
                },
            )

            AddressSection(
              onCopyAddress = {
                val clipboard =
                  context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(
                  ClipData.newPlainText(
                    "Address",
                    BiodataProfileData.buildFullAddress(context),
                  )
                )
                viewModel.showMessage(R.string.msg_address_copied)
              },
              modifier =
                Modifier.onGloballyPositioned {
                  sectionOffsets[BiodataSection.ADDRESS] = it.positionInParent().y.roundToInt()
                },
            )

            ConnectSection(
              onWhatsAppClick = {
                openWhatsApp(context) { viewModel.showMessage(R.string.msg_no_whatsapp) }
              },
              onCallClick = {
                openDialer(context) { viewModel.showMessage(R.string.msg_no_dialer) }
              },
              modifier =
                Modifier.onGloballyPositioned {
                  sectionOffsets[BiodataSection.CONTACT] = it.positionInParent().y.roundToInt()
                },
            )

            FooterSection()
          }
        }
      }
    }

    BiodataSplashOverlay(visible = uiState.showSplash)
  }
}

@Composable
private fun SectionNavigationHeader(
  activeSection: BiodataSection,
  onSelectSection: (BiodataSection) -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    color = DarkestEmerald,
    shadowElevation = 6.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
      LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        items(BiodataSection.entries) { section ->
          val selected = section == activeSection
          Surface(
            modifier =
              Modifier.defaultMinSize(minHeight = 40.dp)
                .clip(RoundedCornerShape(50))
                .clickable { onSelectSection(section) }
                .testTag("nav_chip_${section.name.lowercase()}"),
            shape = RoundedCornerShape(50),
            color = if (selected) Gold else Emerald.copy(alpha = 0.55f),
            border =
              BorderStroke(
                width = 1.dp,
                color = if (selected) GoldBright else Gold.copy(alpha = 0.25f),
              ),
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = stringResource(section.navLabelRes),
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) DarkestEmerald else Ivory,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroSection(
  photoBitmap: android.graphics.Bitmap?,
  isWide: Boolean,
  onPickPhoto: () -> Unit,
  onRemovePhoto: () -> Unit,
  onExploreClick: () -> Unit,
  onContactClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(colors = listOf(DarkestEmerald, Emerald, DeepEmerald))
        ),
  ) {
    GeometricPatternBackground(
      modifier = Modifier.matchParentSize(),
      lineColor = Gold.copy(alpha = 0.08f),
      showParticles = true,
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 36.dp)
          .widthIn(max = 880.dp)
          .align(Alignment.Center),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      if (isWide) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(32.dp),
        ) {
          Column(
            modifier = Modifier.weight(1.2f),
            horizontalAlignment = Alignment.Start,
          ) {
            HeroTextBlock(
              centered = false,
              onExploreClick = onExploreClick,
              onContactClick = onContactClick,
            )
          }
          ArchPhotoFrame(
            bitmap = photoBitmap,
            onPickPhoto = onPickPhoto,
            onRemovePhoto = onRemovePhoto,
          )
        }
      } else {
        HeroTextBlock(
          centered = true,
          onExploreClick = onExploreClick,
          onContactClick = onContactClick,
        )
        Spacer(modifier = Modifier.height(28.dp))
        ArchPhotoFrame(
          bitmap = photoBitmap,
          onPickPhoto = onPickPhoto,
          onRemovePhoto = onRemovePhoto,
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroTextBlock(
  centered: Boolean,
  onExploreClick: () -> Unit,
  onContactClick: () -> Unit,
) {
  val horizontalAlign = if (centered) Alignment.CenterHorizontally else Alignment.Start
  val textAlign = if (centered) TextAlign.Center else TextAlign.Start

  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = horizontalAlign,
  ) {
    Text(
      text = stringResource(R.string.bismillah_greeting),
      style = MaterialTheme.typography.titleLarge,
      color = GoldBright,
      textAlign = textAlign,
    )
    Spacer(modifier = Modifier.height(14.dp))
    Surface(
      shape = RoundedCornerShape(50),
      color = Gold.copy(alpha = 0.16f),
      border = BorderStroke(1.dp, Gold.copy(alpha = 0.65f)),
    ) {
      Text(
        text = stringResource(R.string.marital_badge),
        style = MaterialTheme.typography.labelSmall,
        color = GoldBright,
        letterSpacing = 1.8.sp,
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
      )
    }
    Spacer(modifier = Modifier.height(16.dp))
    Text(
      text = stringResource(R.string.hero_name_upper),
      style = MaterialTheme.typography.displayLarge,
      color = Ivory,
      textAlign = textAlign,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.hero_subtitle),
      style = MaterialTheme.typography.headlineMedium,
      color = GoldBright,
      textAlign = textAlign,
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(
      text = stringResource(R.string.hero_tagline),
      style =
        MaterialTheme.typography.bodyLarge.copy(
          fontStyle = FontStyle.Italic,
        ),
      color = Ivory.copy(alpha = 0.88f),
      textAlign = textAlign,
    )
    Spacer(modifier = Modifier.height(18.dp))
    OrnamentalDivider(
      lineColor = GoldBright,
      diamondColor = GoldBright,
    )
    Spacer(modifier = Modifier.height(22.dp))
    FlowRow(
      horizontalArrangement =
        Arrangement.spacedBy(12.dp, if (centered) Alignment.CenterHorizontally else Alignment.Start),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      PillActionButton(
        text = stringResource(R.string.action_explore_profile),
        icon = Icons.Rounded.ArrowDownward,
        onClick = onExploreClick,
        testTag = "explore_profile_button",
        containerColor = Gold,
        contentColor = DarkestEmerald,
      )
      PillActionButton(
        text = stringResource(R.string.action_contact_now),
        icon = Icons.Rounded.PhoneIphone,
        onClick = onContactClick,
        testTag = "hero_contact_button",
        containerColor = DeepEmerald,
        contentColor = Ivory,
        borderColor = GoldBright.copy(alpha = 0.7f),
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutSection(
  isGeneratingPdf: Boolean,
  onDownloadPdf: () -> Unit,
  onSharePdf: () -> Unit,
  onShareProfile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.background)
        .padding(horizontal = 24.dp, vertical = 40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      BiodataSectionHeader(
        eyebrow = stringResource(R.string.section_about_eyebrow),
        title = stringResource(R.string.section_about_title),
        darkSurface = false,
      )
      Spacer(modifier = Modifier.height(24.dp))
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, GoldMuted),
        shadowElevation = 6.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = stringResource(R.string.about_bio_text),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            lineHeight = 28.sp,
          )
        }
      }
      Spacer(modifier = Modifier.height(22.dp))
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        PillActionButton(
          text =
            if (isGeneratingPdf) {
              stringResource(R.string.action_save_pdf) + "..."
            } else {
              stringResource(R.string.action_download_pdf)
            },
          icon = Icons.Rounded.Download,
          onClick = onDownloadPdf,
          testTag = "download_pdf_button",
          containerColor = Emerald,
          contentColor = Ivory,
        )
        PillActionButton(
          text = stringResource(R.string.action_share_pdf),
          icon = Icons.Rounded.PictureAsPdf,
          onClick = onSharePdf,
          testTag = "share_pdf_button",
          containerColor = Gold,
          contentColor = DarkestEmerald,
        )
        PillActionButton(
          text = stringResource(R.string.action_share_profile),
          icon = Icons.Rounded.Share,
          onClick = onShareProfile,
          testTag = "share_profile_button",
          containerColor = MaterialTheme.colorScheme.surface,
          contentColor = Emerald,
          borderColor = Gold,
        )
      }
    }
  }
}

@Composable
private fun PersonalInformationSection(
  isWide: Boolean,
  modifier: Modifier = Modifier,
) {
  DarkSectionContainer(modifier = modifier) {
    BiodataSectionHeader(
      eyebrow = stringResource(R.string.section_personal_eyebrow),
      title = stringResource(R.string.section_personal_title),
      darkSurface = true,
    )
    Spacer(modifier = Modifier.height(26.dp))
    DetailGrid(
      items = BiodataProfileData.personalItems,
      isWide = isWide,
      darkSurface = true,
    )
  }
}

@Composable
private fun EducationProfessionSection(
  isWide: Boolean,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.background)
        .padding(horizontal = 24.dp, vertical = 40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 880.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      BiodataSectionHeader(
        eyebrow = stringResource(R.string.section_education_eyebrow),
        title = stringResource(R.string.section_education_title),
        darkSurface = false,
      )
      Spacer(modifier = Modifier.height(26.dp))
      if (isWide) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
          SubgroupCard(
            heading = stringResource(R.string.card_education_heading),
            headingIcon = Icons.Rounded.School,
            items = BiodataProfileData.educationItems,
            modifier = Modifier.weight(1f),
          )
          SubgroupCard(
            heading = stringResource(R.string.card_profession_heading),
            headingIcon = Icons.Rounded.WorkOutline,
            items = BiodataProfileData.professionItems,
            modifier = Modifier.weight(1f),
          )
        }
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
          SubgroupCard(
            heading = stringResource(R.string.card_education_heading),
            headingIcon = Icons.Rounded.School,
            items = BiodataProfileData.educationItems,
          )
          SubgroupCard(
            heading = stringResource(R.string.card_profession_heading),
            headingIcon = Icons.Rounded.WorkOutline,
            items = BiodataProfileData.professionItems,
          )
        }
      }
    }
  }
}

@Composable
private fun SubgroupCard(
  heading: String,
  headingIcon: androidx.compose.ui.graphics.vector.ImageVector,
  items: List<BiodataFieldItem>,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.2.dp, GoldMuted),
    shadowElevation = 5.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier =
            Modifier.size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(Emerald),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = headingIcon,
            contentDescription = null,
            tint = GoldBright,
            modifier = Modifier.size(21.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          text = heading,
          style = MaterialTheme.typography.titleLarge,
          color = Emerald,
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.forEachIndexed { idx, item ->
          BiodataDetailCard(
            label = stringResource(item.labelRes),
            value = stringResource(item.valueRes),
            icon = item.icon,
            darkSurface = false,
            delayMillis = idx * 70,
          )
        }
      }
    }
  }
}

@Composable
private fun FamilySection(
  isWide: Boolean,
  modifier: Modifier = Modifier,
) {
  DarkSectionContainer(modifier = modifier) {
    BiodataSectionHeader(
      eyebrow = stringResource(R.string.section_family_eyebrow),
      title = stringResource(R.string.section_family_title),
      darkSurface = true,
    )
    Spacer(modifier = Modifier.height(26.dp))
    DetailGrid(
      items = BiodataProfileData.familyItems,
      isWide = isWide,
      darkSurface = true,
    )
  }
}

@Composable
private fun AddressSection(
  onCopyAddress: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .background(MaterialTheme.colorScheme.background)
        .padding(horizontal = 24.dp, vertical = 40.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 680.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      BiodataSectionHeader(
        eyebrow = stringResource(R.string.section_address_eyebrow),
        title = stringResource(R.string.section_address_title),
        darkSurface = false,
      )
      Spacer(modifier = Modifier.height(24.dp))
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, GoldMuted),
        shadowElevation = 6.dp,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Box(
            modifier =
              Modifier.size(52.dp)
                .clip(CircleShape)
                .background(Emerald.copy(alpha = 0.1f))
                .border(1.dp, Gold.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.LocationOn,
              contentDescription = null,
              tint = Emerald,
              modifier = Modifier.size(26.dp),
            )
          }
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = stringResource(R.string.address_line_1),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.address_line_2),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = stringResource(R.string.address_line_3),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Emerald,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(18.dp))
          PillActionButton(
            text = stringResource(R.string.action_copy_address),
            icon = Icons.Rounded.ContentCopy,
            onClick = onCopyAddress,
            testTag = "copy_address_button",
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = Emerald,
            borderColor = Gold,
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConnectSection(
  onWhatsAppClick: () -> Unit,
  onCallClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  DarkSectionContainer(modifier = modifier) {
    BiodataSectionHeader(
      eyebrow = stringResource(R.string.section_contact_eyebrow),
      title = stringResource(R.string.section_contact_title),
      darkSurface = true,
    )
    Spacer(modifier = Modifier.height(24.dp))
    Surface(
      modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp),
      shape = MaterialTheme.shapes.large,
      color = Emerald.copy(alpha = 0.9f),
      border = BorderStroke(1.2.dp, Gold.copy(alpha = 0.5f)),
      shadowElevation = 6.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = stringResource(R.string.label_mobile_number).uppercase(),
          style = MaterialTheme.typography.labelMedium,
          color = GoldBright,
          letterSpacing = 2.sp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = stringResource(R.string.value_mobile_number),
          style = MaterialTheme.typography.displayMedium,
          color = Ivory,
          letterSpacing = 1.5.sp,
        )
        Spacer(modifier = Modifier.height(22.dp))
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          PillActionButton(
            text = stringResource(R.string.action_whatsapp),
            icon = Icons.Rounded.Chat,
            onClick = onWhatsAppClick,
            testTag = "whatsapp_button",
            containerColor = WhatsAppGreen,
            contentColor = Ivory,
          )
          PillActionButton(
            text = stringResource(R.string.action_call_now),
            icon = Icons.Rounded.Call,
            onClick = onCallClick,
            testTag = "call_now_button",
            containerColor = Gold,
            contentColor = DarkestEmerald,
          )
        }
      }
    }
  }
}

@Composable
private fun FooterSection() {
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .background(DarkestEmerald)
        .navigationBarsPadding()
        .padding(horizontal = 24.dp, vertical = 28.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    OrnamentalDivider(lineWidth = 48.dp, lineColor = Gold, diamondColor = GoldBright)
    Spacer(modifier = Modifier.height(14.dp))
    Text(
      text = stringResource(R.string.footer_closing),
      style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
      color = Ivory.copy(alpha = 0.9f),
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = stringResource(R.string.footer_subtext),
      style = MaterialTheme.typography.labelMedium,
      color = GoldBright.copy(alpha = 0.85f),
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun DarkSectionContainer(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .background(DeepEmerald),
  ) {
    GeometricPatternBackground(
      modifier = Modifier.matchParentSize(),
      lineColor = Gold.copy(alpha = 0.06f),
      showParticles = false,
    )
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 40.dp)
          .widthIn(max = 880.dp)
          .align(Alignment.Center),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      content()
    }
  }
}

@Composable
private fun DetailGrid(
  items: List<BiodataFieldItem>,
  isWide: Boolean,
  darkSurface: Boolean,
) {
  if (isWide) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
      items.chunked(2).forEachIndexed { rowIndex, pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          pair.forEachIndexed { colIndex, item ->
            BiodataDetailCard(
              label = stringResource(item.labelRes),
              value = stringResource(item.valueRes),
              icon = item.icon,
              darkSurface = darkSurface,
              delayMillis = (rowIndex * 2 + colIndex) * 55,
              modifier = Modifier.weight(1f),
            )
          }
          if (pair.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  } else {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      items.forEachIndexed { index, item ->
        BiodataDetailCard(
          label = stringResource(item.labelRes),
          value = stringResource(item.valueRes),
          icon = item.icon,
          darkSurface = darkSurface,
          delayMillis = index * 50,
        )
      }
    }
  }
}

private fun openWhatsApp(context: Context, onError: () -> Unit) {
  val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BiodataProfileData.buildWhatsAppUrl()))
  runCatching { context.startActivity(intent) }.onFailure { onError() }
}

private fun openDialer(context: Context, onError: () -> Unit) {
  val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${BiodataProfileData.MOBILE_NUMBER}"))
  runCatching { context.startActivity(intent) }.onFailure { onError() }
}

private fun shareProfileText(context: Context, onError: () -> Unit) {
  val shareIntent =
    Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(
        Intent.EXTRA_SUBJECT,
        "${context.getString(R.string.profile_full_name)} — ${context.getString(R.string.hero_subtitle)}",
      )
      putExtra(Intent.EXTRA_TEXT, BiodataProfileData.buildShareText(context))
    }
  val chooser = Intent.createChooser(shareIntent, context.getString(R.string.action_share_profile))
  runCatching { context.startActivity(chooser) }.onFailure { onError() }
}

private fun sharePdfUri(context: Context, pdfUri: Uri, onError: () -> Unit) {
  val shareIntent =
    Intent(Intent.ACTION_SEND).apply {
      type = "application/pdf"
      putExtra(Intent.EXTRA_STREAM, pdfUri)
      putExtra(
        Intent.EXTRA_SUBJECT,
        "${context.getString(R.string.profile_full_name)} — ${context.getString(R.string.hero_subtitle)}",
      )
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
  val chooser = Intent.createChooser(shareIntent, context.getString(R.string.action_share_pdf))
  runCatching { context.startActivity(chooser) }.onFailure { onError() }
}
