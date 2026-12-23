package com.hostRelay.desktop.ui.games

import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image

internal enum class Game(
    val title: String,
    val caption: String,
    val background: String,
    val icon: Sprite,
    val items: List<Sprite>,
) {
    Minecraft("Minecraft", "JAVA EDITION", "/minecraft-valley.png", grassBlock, minecraftItems),
    ProjectZomboid("Project Zomboid", "SURVIVAL", "/zomboid-town.png", fireAxe, survivalItems),
    StardewValley("Stardew Valley", "FARM LIFE", "/stardew-farm.png", chicken, farmItems),
    Terraria("Terraria", "ADVENTURE", "/terraria-islands.png", forestTree, adventureItems),
    BeamNGDrive("BeamNG.drive", "DRIVING SIM", "/beamng-pass.png", sportsCar, drivingItems);

    // Decode each background only on its first visit.
    val landscape by lazy {
        val bytes = requireNotNull(Game::class.java.getResourceAsStream(background)).use { it.readBytes() }
        Image.makeFromEncoded(bytes).use { it.toComposeImageBitmap() }
    }
}
