package com.link184.babycamera.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The 24dp stroke icons from the design, drawn from its SVG paths. Each is one colour, so Icon's tint
 * applies; [Logo] and [BabyFace] are the exceptions and go in an Image.
 */
internal object BabyIcons {
    val LinkTest = stroke(
        "LinkTest", 1.8f,
        "M12 12v9M8.5 8.5a5 5 0 0 1 7 0M5.6 5.6a9 9 0 0 1 12.8 0",
        circle(12f, 11.5f, 1.2f),
    )
    val Microphone = microphone(1.8f)
    val MicrophoneBold = microphone(2.2f)
    val Speaker = stroke(
        "Speaker", 1.8f,
        "M4 9v6h4l5 4V5L8 9H4z",
        "M16.5 8.5a5 5 0 0 1 0 7M19 6a8.5 8.5 0 0 1 0 12",
    )
    val SpeakerBold = stroke("SpeakerBold", 2.2f, "M4 9v6h4l5 4V5L8 9H4z", "M16.5 8.5a5 5 0 0 1 0 7")
    val Check = stroke("Check", 3f, "M5 12.5l4.5 4.5L19 7.5")
    val QrCode = stroke(
        "QrCode", 1.8f,
        roundRect(3f, 3f, 7f, 7f, 1.5f),
        roundRect(14f, 3f, 7f, 7f, 1.5f),
        roundRect(3f, 14f, 7f, 7f, 1.5f),
        "M14 14h3v3h-3zM17 17h4v4h-4",
    )
    val Moon = stroke("Moon", 1.8f, "M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5z")
    val Phone = stroke("Phone", 1.8f, roundRect(7f, 2.5f, 10f, 19f, 2.5f), "M11 18.5h2")
    val Plus = stroke("Plus", 2f, "M12 5v14M5 12h14")
    val Stop = filled("Stop", roundRect(4f, 4f, 16f, 16f, 3f))

    /** The app icon: the baby face and its sound waves on indigo. Draw it with a 14dp corner clip. */
    val Logo: ImageVector = ImageVector.Builder("Logo", 44.dp, 44.dp, 68f, 68f).apply {
        addPath(addPathNodes(roundRect(0f, 0f, 68f, 68f, 0f)), fill = SolidColor(BabyColors.Indigo))
        face(offset = 20f)
    }.build()

    /** The face alone, for the middle of the listening screens. */
    val BabyFace: ImageVector = ImageVector.Builder("BabyFace", 104.dp, 104.dp, 56f, 56f).apply {
        face(offset = 26f)
    }.build()

    private fun ImageVector.Builder.face(offset: Float) {
        fun p(d: String) = addPathNodes(d)
        val cream = SolidColor(BabyColors.OnSurface)
        val o = offset
        // The curl of hair
        addPath(
            p("M${48 - o},${39.5 - o}C${47.5 - o},${34 - o} ${52.5 - o},${32 - o} ${54.5 - o},${35 - o}C${56 - o},${37.5 - o} ${53 - o},${39.5 - o} ${51.2 - o},${37.8 - o}"),
            stroke = cream, strokeLineWidth = 2.6f, strokeLineCap = StrokeCap.Round,
        )
        addPath(p(circle(48f - o, 56f - o, 17f)), fill = cream)
        val cheek = SolidColor(Color(0xFFFF9AA8))
        addPath(p(circle(39f - o, 60.5f - o, 2.6f)), fill = cheek, fillAlpha = 0.7f)
        addPath(p(circle(57f - o, 60.5f - o, 2.6f)), fill = cheek, fillAlpha = 0.7f)
        // Closed eyes and the smile
        addPath(
            p(
                "M${45.32 - o},${55.03 - o}A3,3 0 0,1 ${39.68 - o},${55.03 - o}" +
                    "M${56.32 - o},${55.03 - o}A3,3 0 0,1 ${50.68 - o},${55.03 - o}" +
                    "M${50.46 - o},${62.22 - o}A3,3 0 0,1 ${45.54 - o},${62.22 - o}",
            ),
            stroke = SolidColor(Color(0xFF352A94)), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round,
        )
        // Sound waves
        addPath(
            p(
                "M${66.52 - o},${41.53 - o}A23.5,23.5 0 0,1 ${66.52 - o},${70.47 - o}" +
                    "M${72.87 - o},${39.22 - o}A30,30 0 0,1 ${72.87 - o},${72.78 - o}",
            ),
            stroke = SolidColor(BabyColors.Primary), strokeLineWidth = 3.6f, strokeLineCap = StrokeCap.Round,
        )
    }

    private fun microphone(width: Float) = stroke(
        "Microphone$width", width,
        roundRect(9f, 3f, 6f, 11f, 3f),
        "M5 11a7 7 0 0 0 14 0M12 18v3",
    )

    private fun stroke(name: String, width: Float, vararg paths: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            for (d in paths) {
                addPath(
                    addPathNodes(d),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = width,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()

    private fun filled(name: String, vararg paths: String): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            for (d in paths) addPath(addPathNodes(d), fill = SolidColor(Color.Black))
        }.build()

    private fun circle(cx: Float, cy: Float, r: Float) =
        "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0z"

    private fun roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) =
        if (r == 0f) {
            "M$x ${y}h${w}v${h}h${-w}z"
        } else {
            "M${x + r} ${y}h${w - 2 * r}a$r $r 0 0 1 $r ${r}v${h - 2 * r}a$r $r 0 0 1 ${-r} ${r}" +
                "h${-(w - 2 * r)}a$r $r 0 0 1 ${-r} ${-r}v${-(h - 2 * r)}a$r $r 0 0 1 $r ${-r}z"
        }
}
