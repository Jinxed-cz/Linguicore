package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.DirectionsRailway
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.VocabItem

val SoftOrganicShape = RoundedCornerShape(
    topStart = 30.dp,
    topEnd = 18.dp,
    bottomStart = 18.dp,
    bottomEnd = 30.dp
)

val PebbleCardShape = RoundedCornerShape(28.dp)

@Composable
fun OrganicAmbientBackdrop(
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    Canvas(modifier = modifier.fillMaxSize()) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(size.width * 0.12f, size.height * 0.08f),
                radius = size.width * 0.65f
            ),
            center = Offset(size.width * 0.12f, size.height * 0.08f),
            radius = size.width * 0.65f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondary.copy(alpha = 0.11f), Color.Transparent),
                center = Offset(size.width * 0.92f, size.height * 0.42f),
                radius = size.width * 0.55f
            ),
            center = Offset(size.width * 0.92f, size.height * 0.42f),
            radius = size.width * 0.55f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tertiary.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(size.width * 0.25f, size.height * 0.88f),
                radius = size.width * 0.60f
            ),
            center = Offset(size.width * 0.25f, size.height * 0.88f),
            radius = size.width * 0.60f
        )
    }
}

@DrawableRes
fun exactPhotoForVocab(item: VocabItem): Int? {
    val word = "${item.foreignText} ${item.czech}".lowercase()
    return when {
        word.contains("gate") || word.contains("odletov") || word.contains("embarque") ||
            word.contains("embarquement") || word.contains("imbarco") ||
            word.contains("airport") || word.contains("letišt") || word.contains("aeropuerto") ->
            R.drawable.img_vocab_airport_gate
        word.contains("coffee") || word.contains("kaffee") || word.contains("café") ||
            word.contains("caffè") || word.contains("káva") ->
            R.drawable.img_vocab_coffee
        word.contains("water") || word.contains("wasser") || word.contains("agua") ||
            word.contains("l'eau") || word.contains("acqua") || word.contains("voda") ->
            R.drawable.img_vocab_water
        word.contains("train") || word.contains("zug") || word.contains("tren") ||
            word.contains("treno") || word.contains("bahnhof") || word.contains("gare") ||
            word.contains("vlak") || word.contains("nádraží") ->
            R.drawable.img_vocab_train
        word.contains("moto") || word.contains("orbit") ->
            R.drawable.img_vocab_tech_moto
        else -> null
    }
}

fun iconForVocab(item: VocabItem): ImageVector {
    val word = "${item.foreignText} ${item.czech}".lowercase()
    return when {
        word.contains("coffee") || word.contains("káv") || word.contains("kaffee") || word.contains("café") || word.contains("caffè") ||
            word.contains("tea") || word.contains("čaj") || word.contains("tee") || word.contains("thé") || word.contains("tè") || word.contains("té") ->
            Icons.Filled.Coffee
        word.contains("water") || word.contains("vod") || word.contains("wasser") || word.contains("agua") || word.contains("eau") || word.contains("acqua") ->
            Icons.Filled.WaterDrop
        word.contains("train") || word.contains("zug") || word.contains("tren") || word.contains("treno") ||
            word.contains("bahnhof") || word.contains("gare") || word.contains("nádraž") ->
            Icons.Filled.DirectionsRailway
        word.contains("gate") || word.contains("airport") || word.contains("letišt") || word.contains("odletov") ->
            Icons.Filled.FlightTakeoff
        word.contains("ticket") || word.contains("jízden") || word.contains("billet") || word.contains("biglietto") ->
            Icons.Filled.ConfirmationNumber
        word.contains("electric") || word.contains("elektrick") ->
            Icons.Filled.ElectricBolt
        word.contains("hello") || word.contains("hallo") || word.contains("hola") || word.contains("bonjour") || word.contains("ciao") ->
            Icons.Filled.WavingHand
        word == "i" || word == "ich" || word == "yo" || word == "je" || word == "io" ||
            word == "you" || word == "du" || word == "tú" || word == "tu" || word.contains("he / she") ||
            word.contains("friend") || word.contains("amigo") || word.contains("ami") ->
            Icons.Filled.Person
        word.contains("good") || word.contains("gut") || word.contains("bueno") || word.contains("bon") || word.contains("buono") ||
            word.contains("like") || word.contains("rád") || word.contains("mög") || word.contains("aim") ->
            Icons.Filled.ThumbUp
        word.contains("please") || word.contains("bitte") || word.contains("favor") || word.contains("plaît") || word.contains("favore") ->
            Icons.Filled.VolunteerActivism
        word.contains("drink") || word.contains("trinken") || word.contains("beber") || word.contains("boire") || word.contains("bere") ->
            Icons.Filled.LocalCafe
        word.contains("want") || word.contains("chtít") ->
            Icons.Filled.FavoriteBorder
        word.contains("music") || word.contains("hudb") || word.contains("kytar") ->
            Icons.Filled.MusicNote
        word.contains("moto") -> Icons.Filled.TwoWheeler
        word.contains("orbit") -> Icons.Filled.RocketLaunch
        word.contains("work") || word.contains("prác") || word.contains("arbeit") || word.contains("trabaj") || word.contains("travail") || word.contains("lavoro") ->
            Icons.Filled.WorkOutline
        item.category.contains("Byznys", ignoreCase = true) || item.category.contains("Práce", ignoreCase = true) ->
            Icons.Filled.WorkOutline
        item.category.contains("Jídlo", ignoreCase = true) -> Icons.Filled.Restaurant
        item.category.contains("Nakupování", ignoreCase = true) -> Icons.Filled.ShoppingBag
        item.category.contains("Zdraví", ignoreCase = true) -> Icons.Filled.LocalHospital
        item.category.contains("Domov", ignoreCase = true) -> Icons.Filled.Home
        item.category.contains("Město", ignoreCase = true) -> Icons.Filled.LocationCity
        item.category.contains("Čas", ignoreCase = true) -> Icons.Filled.Schedule
        item.category.contains("Příroda", ignoreCase = true) -> Icons.Filled.Landscape
        item.category.contains("Vzdělání", ignoreCase = true) -> Icons.AutoMirrored.Filled.MenuBook
        item.category.contains("Lidé", ignoreCase = true) -> Icons.Filled.Groups
        item.colloquial -> Icons.Filled.Forum
        else -> Icons.Filled.AutoAwesome
    }
}

@Composable
fun VocabCardArtwork(
    item: VocabItem,
    height: Dp = 132.dp,
    modifier: Modifier = Modifier
) {
    val photoRes = exactPhotoForVocab(item)
    val badgeIcon = iconForVocab(item)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(SoftOrganicShape)
    ) {
        if (photoRes != null) {
            Image(
                painter = painterResource(id = photoRes),
                contentDescription = "${item.category}: ${item.czech}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                            )
                        )
                    )
            )
        } else {
            // Word-accurate warm editorial vector composition for abstract/grammar/greeting words
            val p = MaterialTheme.colorScheme.primary
            val pc = MaterialTheme.colorScheme.primaryContainer
            val s = MaterialTheme.colorScheme.secondaryContainer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.linearGradient(listOf(pc, s))),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = p.copy(alpha = 0.14f),
                        radius = size.minDimension * 0.42f,
                        center = Offset(size.width * 0.5f, size.height * 0.52f)
                    )
                    drawCircle(
                        color = p.copy(alpha = 0.10f),
                        radius = size.minDimension * 0.25f,
                        center = Offset(size.width * 0.85f, size.height * 0.2f)
                    )
                }
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    shape = CircleShape,
                    tonalElevation = 2.dp,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = item.czech,
                            tint = p,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Text(
                text = "${item.level.code} • ${item.category}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        if (photoRes != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = badgeIcon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
