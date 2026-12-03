package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.navigation.BottomNavDestination
import com.example.ui.theme.BloomTheme
import com.example.ui.theme.PlayfairDisplayFontFamily

/**
 * Five-petal Soft Sakura flower mark used in BloomCycle headers, splash, and lock screens.
 */
@Composable
fun BloomFlowerMark(
  modifier: Modifier = Modifier,
  size: Dp = 36.dp,
  contentDescription: String? = null
) {
  Image(
    painter = painterResource(id = R.drawable.ic_bloom_sakura_mark),
    contentDescription = contentDescription,
    modifier = modifier.size(size)
  )
}

/**
 * Editorial Playfair Display "BloomCycle" wordmark with optional wide-tracked
 * "MENSTRUAL WELLNESS" subtitle matching the reference headers.
 */
@Composable
fun BloomWordmark(
  modifier: Modifier = Modifier,
  showSubtitle: Boolean = true,
  showSubtitleRules: Boolean = false,
  compact: Boolean = true,
  alignment: Alignment.Horizontal = Alignment.CenterHorizontally
) {
  val colors = BloomTheme.colors
  val typography = BloomTheme.typography

  Column(
    modifier = modifier,
    horizontalAlignment = alignment
  ) {
    Text(
      text = "BloomCycle",
      style = if (compact) {
        typography.headlineMedium.copy(
          fontFamily = PlayfairDisplayFontFamily,
          fontSize = 24.sp,
          lineHeight = 28.sp
        )
      } else {
        typography.display.copy(
          fontFamily = PlayfairDisplayFontFamily,
          fontSize = 36.sp,
          lineHeight = 42.sp
        )
      },
      color = colors.textHeadline,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis
    )
    if (showSubtitle) {
      Spacer(modifier = Modifier.height(2.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        if (showSubtitleRules) {
          Box(
            modifier = Modifier
              .width(12.dp)
              .height(1.dp)
              .background(colors.borderHover)
          )
        }
        Text(
          text = "MENSTRUAL WELLNESS",
          style = typography.brandSub,
          color = colors.secondaryBrand,
          maxLines = 1
        )
        if (showSubtitleRules) {
          Box(
            modifier = Modifier
              .width(12.dp)
              .height(1.dp)
              .background(colors.borderHover)
          )
        }
      }
    }
  }
}

/**
 * Flexible BloomCycle brand header. Supports optional leading navigation action
 * (back arrow or menu icon), compact horizontal or stacked flower + wordmark, and
 * optional trailing slot (notification bell, calendar button, skip, or step counter)
 * without forcing every screen into one rigid header layout.
 */
@Composable
fun BloomBrandHeader(
  modifier: Modifier = Modifier,
  showBrandMark: Boolean = true,
  showSubtitle: Boolean = true,
  showSubtitleRules: Boolean = true,
  stackedBrand: Boolean = false,
  onBackClick: (() -> Unit)? = null,
  onMenuClick: (() -> Unit)? = null,
  onNotificationClick: (() -> Unit)? = null,
  showNotificationDot: Boolean = false,
  leadingContent: (@Composable RowScope.() -> Unit)? = null,
  trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
  val colors = BloomTheme.colors

  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 8.dp, vertical = 6.dp)
  ) {
    // Leading slot
    Row(
      modifier = Modifier.align(Alignment.CenterStart),
      verticalAlignment = Alignment.CenterVertically
    ) {
      when {
        leadingContent != null -> leadingContent()
        onBackClick != null -> {
          IconButton(
            onClick = onBackClick,
            modifier = Modifier
              .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .testTag("header_back_btn")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Navigate back",
              tint = colors.secondaryBrand
            )
          }
        }
        onMenuClick != null -> {
          IconButton(
            onClick = onMenuClick,
            modifier = Modifier
              .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .testTag("header_menu_btn")
          ) {
            Icon(
              imageVector = Icons.Filled.Menu,
              contentDescription = "Open menu",
              tint = colors.secondaryBrand
            )
          }
        }
      }
    }

    // Center brand identity
    if (showBrandMark) {
      if (stackedBrand) {
        Column(
          modifier = Modifier.align(Alignment.Center),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          BloomFlowerMark(size = 42.dp)
          BloomWordmark(
            showSubtitle = showSubtitle,
            showSubtitleRules = showSubtitleRules,
            compact = false,
            alignment = Alignment.CenterHorizontally
          )
        }
      } else {
        Row(
          modifier = Modifier.align(Alignment.Center),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          BloomFlowerMark(size = 34.dp)
          BloomWordmark(
            showSubtitle = showSubtitle,
            showSubtitleRules = showSubtitleRules,
            compact = true,
            alignment = Alignment.CenterHorizontally
          )
        }
      }
    }

    // Trailing slot
    Row(
      modifier = Modifier.align(Alignment.CenterEnd),
      verticalAlignment = Alignment.CenterVertically
    ) {
      when {
        trailingContent != null -> trailingContent()
        onNotificationClick != null -> {
          IconButton(
            onClick = onNotificationClick,
            modifier = Modifier
              .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .testTag("header_notifications_btn")
          ) {
            Surface(
              shape = CircleShape,
              color = colors.surfaceCard.copy(alpha = 0.84f),
              border = BorderStroke(1.dp, colors.borderSubtle.copy(alpha = 0.72f)),
              modifier = Modifier.size(38.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Box {
                  Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Reminders and notifications",
                    tint = colors.secondaryBrand,
                    modifier = Modifier.size(22.dp)
                  )
                  if (showNotificationDot) {
                    Box(
                      modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.primaryAccent)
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
}

/**
 * Anchored 5-tab Soft Sakura Bottom Navigation Bar matching Master design.md & Colour DESIGN.md:
 * Home, Calendar, Insights, History, Settings.
 * Respects WindowInsets.navigationBars and enforces >= 48dp accessible touch targets.
 */
@Composable
fun BloomBottomNavigationBar(
  destinations: List<BottomNavDestination>,
  isSelected: (BottomNavDestination) -> Boolean,
  onSelect: (BottomNavDestination) -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = BloomTheme.colors
  val elevation = BloomTheme.elevation

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .shadow(
        elevation = elevation.tier2Floating,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        ambientColor = colors.shadowAmbient,
        spotColor = colors.shadowAmbient
      ),
    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    color = colors.surfaceCard
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      HorizontalDivider(
        thickness = elevation.borderHairline,
        color = colors.borderSubtle
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
      ) {
        destinations.forEach { dest ->
          val active = isSelected(dest)
          val interactionSource = remember { MutableInteractionSource() }
          val contentColor = if (active) colors.primaryAction else colors.secondaryBrand

          Column(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(if (active) colors.navActivePill else Color.Transparent)
              .semantics {
                selected = active
                contentDescription = dest.label
              }
              .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = colors.primaryAccent),
                role = Role.Tab,
                onClick = { onSelect(dest) }
              )
              .padding(vertical = 6.dp, horizontal = 4.dp)
              .testTag(dest.testTag),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
          ) {
            Icon(
              imageVector = if (active) dest.selectedIcon else dest.unselectedIcon,
              contentDescription = null,
              tint = contentColor,
              modifier = Modifier.size(22.dp)
            )
            Text(
              text = dest.label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                letterSpacing = 0.sp
              ),
              color = contentColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }
  }
}

/**
 * Responsive Navigation Rail for medium/expanded (tablet/foldable) viewports using the same
 * Soft Sakura 5-destination model.
 */
@Composable
fun BloomNavigationRail(
  destinations: List<BottomNavDestination>,
  isSelected: (BottomNavDestination) -> Boolean,
  onSelect: (BottomNavDestination) -> Unit,
  modifier: Modifier = Modifier
) {
  val colors = BloomTheme.colors

  NavigationRail(
    containerColor = colors.surfaceCard,
    contentColor = colors.secondaryBrand,
    header = {
      BloomFlowerMark(
        size = 30.dp,
        modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
      )
    },
    modifier = modifier
      .fillMaxHeight()
      .statusBarsPadding()
  ) {
    destinations.forEach { dest ->
      val active = isSelected(dest)
      NavigationRailItem(
        selected = active,
        onClick = { onSelect(dest) },
        icon = {
          Icon(
            imageVector = if (active) dest.selectedIcon else dest.unselectedIcon,
            contentDescription = dest.label
          )
        },
        label = { Text(dest.label, maxLines = 1) },
        colors = NavigationRailItemDefaults.colors(
          selectedIconColor = colors.primaryAction,
          selectedTextColor = colors.primaryAction,
          indicatorColor = colors.navActivePill,
          unselectedIconColor = colors.secondaryBrand,
          unselectedTextColor = colors.secondaryBrand
        ),
        modifier = Modifier.testTag(dest.testTag)
      )
    }
  }
}
