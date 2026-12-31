package com.mertcaliskanyurek.motodash.domain.repository

import com.mertcaliskanyurek.motodash.domain.model.PermissionSnapshot

interface PermissionChecker {
    fun snapshot(): PermissionSnapshot
    fun hasLocationPermission(): Boolean
    fun hasNotificationAccess(): Boolean
    fun hasOverlayPermission(): Boolean
    fun isDefaultHomeApp(): Boolean
}
