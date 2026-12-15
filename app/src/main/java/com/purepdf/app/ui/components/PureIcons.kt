package com.purepdf.app.ui.components

import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.ui.graphics.vector.ImageVector

/** Minimal hand-written vectors (instead of material-icons-extended). */
object PureIcons {
    val Merge: ImageVector by lazy {
        materialIcon(name = "PurePdf.Merge") {
            materialPath {
                moveTo(17f, 20.41f)
                lineTo(18.41f, 19f)
                lineTo(15f, 15.59f)
                lineTo(13.59f, 17f)
                close()
                moveTo(7.5f, 8f)
                horizontalLineTo(11f)
                verticalLineToRelative(5.59f)
                lineTo(5.59f, 19f)
                lineTo(7f, 20.41f)
                lineToRelative(6f, -6f)
                verticalLineTo(8f)
                horizontalLineToRelative(3.5f)
                lineTo(12f, 3.5f)
                close()
            }
        }
    }

    val Split: ImageVector by lazy {
        materialIcon(name = "PurePdf.Split") {
            materialPath {
                moveTo(9.64f, 7.64f)
                curveToRelative(0.23f, -0.5f, 0.36f, -1.05f, 0.36f, -1.64f)
                curveToRelative(0f, -2.21f, -1.79f, -4f, -4f, -4f)
                reflectiveCurveTo(2f, 3.79f, 2f, 6f)
                reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
                curveToRelative(0.59f, 0f, 1.14f, -0.13f, 1.64f, -0.36f)
                lineTo(10f, 12f)
                lineToRelative(-2.36f, 2.36f)
                curveTo(7.14f, 14.13f, 6.59f, 14f, 6f, 14f)
                curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
                reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
                reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
                curveToRelative(0f, -0.59f, -0.13f, -1.14f, -0.36f, -1.64f)
                lineTo(12f, 14f)
                lineToRelative(7f, 7f)
                horizontalLineToRelative(3f)
                verticalLineToRelative(-1f)
                lineTo(9.64f, 7.64f)
                close()
                moveTo(6f, 8f)
                curveToRelative(-1.1f, 0f, -2f, -0.89f, -2f, -2f)
                reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
                reflectiveCurveToRelative(2f, 0.89f, 2f, 2f)
                reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
                close()
                moveTo(6f, 20f)
                curveToRelative(-1.1f, 0f, -2f, -0.89f, -2f, -2f)
                reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
                reflectiveCurveToRelative(2f, 0.89f, 2f, 2f)
                reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
                close()
                moveTo(19f, 3f)
                lineToRelative(-6f, 6f)
                lineToRelative(2f, 2f)
                lineToRelative(7f, -7f)
                verticalLineTo(3f)
                close()
            }
        }
    }
}
