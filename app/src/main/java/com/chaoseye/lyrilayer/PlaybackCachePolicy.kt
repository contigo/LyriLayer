package com.chaoseye.lyrilayer

/** Retain only an existing live read-only observer for the same track during inactivity. */
internal object PlaybackCachePolicy {
    fun retain(activeKey:String?,trackKey:String?,force:Boolean,enabled:Boolean,permission:Boolean,observing:Boolean):Boolean =
        activeKey!=null && activeKey==trackKey && !force && enabled && permission && observing
}
