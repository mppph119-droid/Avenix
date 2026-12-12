package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.FfIdListingEntity
import com.example.data.model.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.FireEdgeXViewModel

@Composable
fun StoreScreen(
    viewModel: FireEdgeXViewModel,
    onOpenListing: (String) -> Unit
) {
    val listings by viewModel.storeListings.collectAsStateWithLifecycle()
    val orders by viewModel.myStoreOrders.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf(0) } // 0=Browse, 1=My Orders

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "FF ID Marketplace",
                subtitle = "Escrow-protected verified Free Fire accounts"
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    label = { Text("Browse IDs (${listings.count { it.availability == "available" }})") },
                    modifier = Modifier.testTag("store_tab_browse")
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    label = { Text("My Orders (${orders.size})") },
                    modifier = Modifier.testTag("store_tab_orders")
                )
            }
        }

        if (tab == 0) {
            items(listings, key = { it.id }) { listing ->
                ListingCard(listing = listing, onClick = { onOpenListing(listing.id) })
            }
        } else {
            if (orders.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.ShoppingBag,
                        title = "No Purchases Yet",
                        subtitle = "Accounts you buy from the FF ID Store appear here with delivery credentials."
                    )
                }
            } else {
                items(orders, key = { it.id }) { ord ->
                    val statusColor = if (ord.status == "delivered") EmeraldSuccess else WarmWarning
                    ObsidianCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(ord.listingTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary, modifier = Modifier.weight(1f))
                            StatusPill(ord.status.uppercase(), statusColor)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("Paid: ${Formatters.inr(ord.pricePaid)} • ${Formatters.fmtDate(ord.createdAt)}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        ord.adminNotes?.let {
                            Spacer(Modifier.height(6.dp))
                            Text(it, style = MaterialTheme.typography.labelLarge, color = AmberGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListingCard(listing: FfIdListingEntity, onClick: () -> Unit) {
    val available = listing.availability == "available"
    ObsidianCard(
        highlightColor = if (listing.featured && available) AmberGold else ObsidianBorder,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("store_listing_${listing.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(if (available) "AVAILABLE" else "SOLD", if (available) EmeraldSuccess else TextMuted)
                StatusPill("LV ${listing.level} • ${listing.rank}", InfoCyan)
                if (listing.firstOwner) StatusPill("1ST OWNER", AmberGold)
            }
            Text(listing.loginType, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Spacer(Modifier.height(8.dp))
        Text(listing.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        Text(listing.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Evo Guns: ${listing.evoGuns.take(2).joinToString(", ")}",
                style = MaterialTheme.typography.labelSmall,
                color = AmberGold,
                modifier = Modifier.weight(1f)
            )
            Text(Formatters.inr(listing.price), style = MaterialTheme.typography.headlineMedium, color = AmberGoldBright)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoreDetailScreen(
    listingId: String,
    viewModel: FireEdgeXViewModel,
    onBack: () -> Unit
) {
    val listing by viewModel.observeListing(listingId).collectAsStateWithLifecycle(initialValue = null)

    Scaffold(
        containerColor = ObsidianBg,
        topBar = { SubScreenTopBar(title = "FF ID Details", onBack = onBack) }
    ) { padding ->
        val item = listing
        if (item == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AmberGold)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(ObsidianBg),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ObsidianCard(highlightColor = AmberGold) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill("LV ${item.level}", InfoCyan)
                        StatusPill(item.rank, AmberGold)
                        StatusPill("${item.server} • ${item.loginType}", TextSecondary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(item.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("PRICE", Formatters.inr(item.price), AmberGoldBright, Modifier.weight(1f))
                        StatTile("ELITE PASS", if (item.elitePass) "Yes" else "No", EmeraldSuccess, Modifier.weight(1f))
                        StatTile("FIRST OWNER", if (item.firstOwner) "Verified" else "No", InfoCyan, Modifier.weight(1f))
                    }
                }
            }

            item {
                ObsidianCard {
                    Text("Evo Guns & Skins", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.evoGuns.forEach { StatusPill(it, CrimsonAccent) }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Rare Bundles", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.bundles.forEach { StatusPill(it, AmberGold) }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Emotes", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.emotes.forEach { StatusPill(it, InfoCyan) }
                    }
                }
            }

            item {
                val available = item.availability == "available"
                Button(
                    onClick = { viewModel.buyFfId(item.id) },
                    enabled = available,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = ObsidianBg),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("buy_ff_id_button")
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (available) "Buy Account with Escrow • ${Formatters.inr(item.price)}" else "Sold Out")
                }
            }
        }
    }
}
