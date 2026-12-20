package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdConfigEntity
import com.example.ui.theme.ActionCrimson
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.CoinGold
import com.example.ui.theme.TextOnGold

@Composable
internal fun AdminAdsControlTab(
    config: AdConfigEntity,
    onSaveConfig: (AdConfigEntity) -> Unit
) {
    var bannerId by remember(config.bannerAdUnitId) { mutableStateOf(config.bannerAdUnitId) }
    var interstitialId by remember(config.interstitialAdUnitId) { mutableStateOf(config.interstitialAdUnitId) }
    var rewardedId by remember(config.rewardedAdUnitId) { mutableStateOf(config.rewardedAdUnitId) }
    var rewardChips by remember(config.rewardChipsPerAd) { mutableStateOf(config.rewardChipsPerAd.toString()) }
    var interstitialEvery by remember(config.interstitialEveryRounds) { mutableStateOf(config.interstitialEveryRounds.toString()) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CoinGold,
        unfocusedBorderColor = Color(0xFF374151),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Master Revenue Switch Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2336)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AttachMoney,
                            contentDescription = null,
                            tint = if (config.adsEnabled) ActionEmerald else ActionCrimson,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Google AdMob Revenue",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Surface(
                                    color = if (config.isUsingLiveIds) ActionEmerald.copy(alpha = 0.25f) else CoinGold.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (config.isUsingLiveIds) "LIVE IDS" else "TEST MODE",
                                        color = if (config.isUsingLiveIds) Color(0xFF86EFAC) else CoinGold,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (config.adsEnabled) "Ads active across Lobby, Rewards & games" else "All ads paused",
                                color = Color(0xFF9CA3AF),
                                fontSize = 12.sp
                            )
                        }
                    }
                    Switch(
                        checked = config.adsEnabled,
                        onCheckedChange = { enabled -> onSaveConfig(config.copy(adsEnabled = enabled)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = ActionEmerald,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = ActionCrimson
                        ),
                        modifier = Modifier.testTag("admin_ads_master_switch")
                    )
                }
            }
        }

        // Format Toggles Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2336)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Ad Formats",
                        color = CoinGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    AdFormatToggleRow(
                        icon = Icons.Default.PlayCircle,
                        title = "Rewarded Video Ads",
                        subtitle = "Highest earning • Watch ad for +${config.rewardChipsPerAd} free chips",
                        checked = config.rewardedEnabled,
                        tag = "admin_ads_rewarded_switch",
                        onToggle = { onSaveConfig(config.copy(rewardedEnabled = it)) }
                    )
                    AdFormatToggleRow(
                        icon = Icons.Default.ViewCarousel,
                        title = "Interstitial Ads",
                        subtitle = "Shown every ${config.interstitialEveryRounds} game exits (never mid-hand)",
                        checked = config.interstitialEnabled,
                        tag = "admin_ads_interstitial_switch",
                        onToggle = { onSaveConfig(config.copy(interstitialEnabled = it)) }
                    )
                    AdFormatToggleRow(
                        icon = Icons.Default.AttachMoney,
                        title = "Banner Ads",
                        subtitle = "Shown at the bottom of Lobby & Rewards screens",
                        checked = config.bannerEnabled,
                        tag = "admin_ads_banner_switch",
                        onToggle = { onSaveConfig(config.copy(bannerEnabled = it)) }
                    )
                }
            }
        }

        // Live Ad Unit IDs & Tuning Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2336)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Live AdMob Unit IDs",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    OutlinedTextField(
                        value = rewardedId,
                        onValueChange = { if (it.length <= 100) rewardedId = it },
                        label = { Text("Rewarded Ad Unit ID", color = Color(0xFF9CA3AF)) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("admin_ad_rewarded_id_input")
                    )
                    OutlinedTextField(
                        value = interstitialId,
                        onValueChange = { if (it.length <= 100) interstitialId = it },
                        label = { Text("Interstitial Ad Unit ID", color = Color(0xFF9CA3AF)) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("admin_ad_interstitial_id_input")
                    )
                    OutlinedTextField(
                        value = bannerId,
                        onValueChange = { if (it.length <= 100) bannerId = it },
                        label = { Text("Banner Ad Unit ID", color = Color(0xFF9CA3AF)) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth().testTag("admin_ad_banner_id_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = rewardChips,
                            onValueChange = { rewardChips = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("Chips / Ad (50–2000)", color = Color(0xFF9CA3AF)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = interstitialEvery,
                            onValueChange = { interstitialEvery = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("Every N Exits (1–20)", color = Color(0xFF9CA3AF)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                bannerId = AdConfigEntity.DEFAULT_TEST_BANNER_ID
                                interstitialId = AdConfigEntity.DEFAULT_TEST_INTERSTITIAL_ID
                                rewardedId = AdConfigEntity.DEFAULT_TEST_REWARDED_ID
                            },
                            border = BorderStroke(1.dp, Color(0xFF6B7280)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.9f).height(48.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Test IDs", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                val rewardVal = rewardChips.toIntOrNull()?.coerceIn(50, 2000) ?: 250
                                val everyVal = interstitialEvery.toIntOrNull()?.coerceIn(1, 20) ?: 3
                                onSaveConfig(
                                    config.copy(
                                        bannerAdUnitId = bannerId.trim(),
                                        interstitialAdUnitId = interstitialId.trim(),
                                        rewardedAdUnitId = rewardedId.trim(),
                                        rewardChipsPerAd = rewardVal,
                                        interstitialEveryRounds = everyVal
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CoinGold, contentColor = TextOnGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("admin_save_ads_btn")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Ad Settings", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Setup Guide Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF172033)),
                border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = CoinGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("How Real Ad Earnings Start", color = CoinGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Text("1. Create a free account at admob.google.com and add this Android app.", color = Color(0xFFD1D5DB), fontSize = 12.sp)
                    Text("2. Create 3 Ad Units (Rewarded, Interstitial, Banner) and paste their IDs above.", color = Color(0xFFD1D5DB), fontSize = 12.sp)
                    Text("3. Replace the test App ID (admob_app_id) in app strings before releasing your APK.", color = Color(0xFFD1D5DB), fontSize = 12.sp)
                    Text("4. Revenue deposits directly into your linked bank account from Google AdMob.", color = Color(0xFF86EFAC), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun AdFormatToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = if (checked) CoinGold else Color(0xFF6B7280), modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(subtitle, color = Color(0xFF9CA3AF), fontSize = 11.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ActionEmerald,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFF4B5563)
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
