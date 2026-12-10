package com.chaoseye.lyrilayer

import org.junit.Assert.*
import org.junit.Test

class PlaybackCachePolicyTest {
    @Test fun sameTrackRetainsLiveObserver(){
        assertTrue(PlaybackCachePolicy.retain("a","a",false,true,true,true))
    }
    @Test fun invalidationAndPermissionChangesClear(){
        assertFalse(PlaybackCachePolicy.retain("a","a",true,true,true,true))
        assertFalse(PlaybackCachePolicy.retain("a","a",false,false,true,true))
        assertFalse(PlaybackCachePolicy.retain("a","a",false,true,false,true))
    }
    @Test fun missingChangedOrCompletedObserverClears(){
        assertFalse(PlaybackCachePolicy.retain("a","b",false,true,true,true))
        assertFalse(PlaybackCachePolicy.retain("a",null,false,true,true,true))
        assertFalse(PlaybackCachePolicy.retain(null,null,false,true,true,true))
        assertFalse(PlaybackCachePolicy.retain("a","a",false,true,true,false))
    }
}
