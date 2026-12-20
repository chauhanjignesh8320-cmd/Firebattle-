package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdMobBannerStrip
import com.example.ui.CoinPayUiState
import com.example.ui.theme.ActionEmerald
import com.example.ui.theme.FeltBorder
import com.example.ui.theme.FeltDeepNight
import com.example.ui.theme.FeltSurface
import com.example.ui.theme.FeltSurfaceElevated
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalGoldBright
import com.example.ui.theme.RoyalGoldSoft
import com.example.ui.theme.TextOnFelt
import com.example.ui.theme.TextOnFeltMuted
import com.example.ui.theme.TextOnGold

@Composable
fun TeenPattiRewardsScreen(
    uiState: CoinPayUiState,
    initialInviteCode: String? = null,
    onClaimDailyBonus: () -> Unit,
    onClaimFreeRefill: () -> Unit,
    onWatchRewardedAd: () -> Unit = {},
    isRewardedAdReady: Boolean = false,
    onRedeemReferral: (String) -> Unit
) {
    val context = LocalContext.current
    var inviteInput by remember(initialInviteCode) { mutableStateOf(initialInviteCode.orEmpty()) }
    val myCode = uiState.profile.referralCode.trim()
    val hasCode = myCode.isNotBlank()
    val isStarter = uiState.profile.totalCoinsEarned == 0 && uiState.profile.coins == 0
    val canRefill = isStarter || uiState.profile.coins < 300
    val nextDailyBonus = (10 + ((uiState.profile.dailyStreak + 1).coerceAtMost(7) - 1) * 2).coerceAtMost(25)

    RoyalFeltBackground(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Free Chip Rewards",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = RoyalGoldBright
                    )
                    Text(
                        text = "Claim daily streaks, practice refills, and invite bonuses",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextOnFeltMuted
                    )
                }
            }

            // Watch Video Ad Card (Real Google AdMob Rewarded Ad)
            if (uiState.adConfig.adsEnabled && uiState.adConfig.rewardedEnabled) {
                item {
                    Surface(
                        color = FeltSurface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, RoyalGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayCircle,
                                        contentDescription = null,
                                        tint = RoyalGoldBright,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Watch Video Ad",
                                            fontWeight = FontWeight.Bold,
                                            color = TextOnFelt,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            text = if (isRewardedAdReady) "Watch one short ad to earn bonus chips" else "Preparing video ad...",
                                            color = TextOnFeltMuted,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                                Surface(
                                    color = RoyalGoldSoft,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, RoyalGold)
                                ) {
                                    Text(
                                        text = "+${uiState.adConfig.rewardChipsPerAd} Chips",
                                        color = RoyalGoldBright,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Button(
                                onClick = onWatchRewardedAd,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalGold,
                                    contentColor = TextOnGold
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("rewards_watch_ad_button")
                            ) {
                                Text(
                                    text = if (isRewardedAdReady) "Watch Ad • Earn +${uiState.adConfig.rewardChipsPerAd} Chips" else "Load & Watch Video Ad",
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            // Daily Bonus Card
            item {
                Surface(
                    color = FeltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.5.dp, if (uiState.canClaimDailyBonus) RoyalGold else FeltBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CardGiftcard,
                                    contentDescription = null,
                                    tint = RoyalGold,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Daily Check-In Streak",
                                        fontWeight = FontWeight.Bold,
                                        color = TextOnFelt,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "Current Streak: Day ${uiState.profile.dailyStreak}",
                                        color = TextOnFeltMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            Surface(
                                color = RoyalGoldSoft,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, RoyalGold)
                            ) {
                                Text(
                                    text = "+$nextDailyBonus Chips",
                                    color = RoyalGoldBright,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Button(
                            onClick = onClaimDailyBonus,
                            enabled = uiState.canClaimDailyBonus,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalGold,
                                contentColor = TextOnGold,
                                disabledContainerColor = FeltSurfaceElevated,
                                disabledContentColor = TextOnFeltMuted
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("rewards_daily_claim_button")
                        ) {
                            Text(
                                text = if (uiState.canClaimDailyBonus) "Claim Today's Bonus" else "Already Claimed Today",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Free Practice Refill Card
            item {
                Surface(
                    color = FeltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, if (canRefill) ActionEmerald else FeltBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = if (canRefill) ActionEmerald else TextOnFeltMuted,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isStarter) "Welcome Starter Chips" else "Free Practice Refill",
                                    fontWeight = FontWeight.Bold,
                                    color = TextOnFelt,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = if (isStarter) {
                                        "Get 1,000 free virtual chips to start playing"
                                    } else {
                                        "Unlocks whenever your chips drop below 300 (+500 chips)"
                                    },
                                    color = TextOnFeltMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        Button(
                            onClick = onClaimFreeRefill,
                            enabled = canRefill,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ActionEmerald,
                                contentColor = Color.White,
                                disabledContainerColor = FeltSurfaceElevated,
                                disabledContentColor = TextOnFeltMuted
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("rewards_refill_button")
                        ) {
                            Text(
                                text = when {
                                    isStarter -> "Claim +1,000 Starter Chips"
                                    canRefill -> "Claim +500 Refill Chips"
                                    else -> "Available Below 300 Chips"
                                },
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Invite Friends Card
            item {
                Surface(
                    color = FeltSurface,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, FeltBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.GroupAdd,
                                contentDescription = null,
                                tint = RoyalGold,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Invite Friends • +50 Chips",
                                    fontWeight = FontWeight.Bold,
                                    color = TextOnFelt,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Invited: ${uiState.totalReferralsCount} • Earned: ${uiState.referralCoinsEarned} chips",
                                    color = TextOnFeltMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Surface(
                            color = FeltDeepNight,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (hasCode) myCode else "Loading...",
                                    color = RoyalGoldBright,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    letterSpacing = 2.sp
                                )
                                IconButton(
                                    onClick = { copyToClipboard(context, "Invite Code", myCode) },
                                    enabled = hasCode
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy invite code",
                                        tint = RoyalGoldBright
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Play Royal Teen Patti free virtual chips with me! Use my code $myCode to claim +50 bonus chips!"
                                    )
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Invite Code"))
                            },
                            enabled = hasCode,
                            border = BorderStroke(1.dp, RoyalGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("rewards_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = RoyalGoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Share Invite Code", color = RoyalGoldBright, fontWeight = FontWeight.Bold)
                        }

                        if (!uiState.profile.referralClaimed) {
                            OutlinedTextField(
                                value = inviteInput,
                                onValueChange = { inviteInput = it.uppercase() },
                                label = { Text("Enter Friend's Code", color = TextOnFeltMuted) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RoyalGold,
                                    unfocusedBorderColor = FeltBorder,
                                    focusedTextColor = TextOnFelt,
                                    unfocusedTextColor = TextOnFelt
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("rewards_code_input")
                            )
                            Button(
                                onClick = {
                                    onRedeemReferral(inviteInput)
                                    inviteInput = ""
                                },
                                enabled = inviteInput.trim().length >= 4,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoyalGold,
                                    contentColor = TextOnGold
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("rewards_redeem_button")
                            ) {
                                Text("Redeem +50 Bonus Chips", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text(
                                text = "Referral welcome bonus already redeemed.",
                                color = ActionEmerald,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (uiState.adConfig.adsEnabled && uiState.adConfig.bannerEnabled) {
                item {
                    AdMobBannerStrip(
                        adUnitId = uiState.adConfig.effectiveBannerId,
                        enabled = true,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
