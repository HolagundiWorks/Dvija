package com.hcworks.madhvadvija.designsystem

import androidx.compose.ui.graphics.Color

/** Alert kinds (Carbon support colours). Used for states and messages, never for decoration. */
enum class AlertKind { SUCCESS, WARNING, INFO, ERROR }

/** The strong tone of an alert: icons and markers. */
fun AlertKind.solid(): Color = when (this) {
    AlertKind.SUCCESS -> CarbonAlert.SuccessSolid
    AlertKind.WARNING -> CarbonAlert.WarningSolid
    AlertKind.INFO -> CarbonAlert.InfoSolid
    AlertKind.ERROR -> CarbonAlert.ErrorSolid
}

/** The colour of an alert icon on a plain surface. Warning uses a darker amber so it reaches 3:1 on white. */
fun AlertKind.icon(): Color = when (this) {
    AlertKind.WARNING -> CarbonAlert.WarningIcon
    else -> solid()
}

/** The background of an alert: chips and banners. */
fun AlertKind.container(): Color = when (this) {
    AlertKind.SUCCESS -> CarbonAlert.SuccessContainer
    AlertKind.WARNING -> CarbonAlert.WarningContainer
    AlertKind.INFO -> CarbonAlert.InfoContainer
    AlertKind.ERROR -> CarbonAlert.ErrorContainer
}

/** The text and icon colour on an alert container. */
fun AlertKind.onContainer(): Color = when (this) {
    AlertKind.SUCCESS -> CarbonAlert.SuccessOnContainer
    AlertKind.WARNING -> CarbonAlert.WarningOnContainer
    AlertKind.INFO -> CarbonAlert.InfoOnContainer
    AlertKind.ERROR -> CarbonAlert.ErrorOnContainer
}
