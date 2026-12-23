package net.kuafuai.andee.desktop.mac

import org.json.JSONObject

/**
 * Which apps the running turn put in front, for 干完回到前台 = 只即时.
 *
 * The switch exists for one reason: an app that is frontmost posts no system notification, so a WeChat the
 * brain just answered in is deaf to Andee until something else comes forward. 「开」 brings Andee back after
 * every turn, including one that never left; 「只即时」 brings it back only when the turn itself left a chat
 * app in front. Both halves of that are needed: the chat app has to be one of the apps a screen tool brought
 * forward **in this turn** (a person chatting in WeChat while a background turn ends is not to be pulled out
 * of it), and it has to still be in front when the turn ends (if they have moved on to something else, there
 * is nothing to close).
 */
object DrivenApps {
    /** Bundle ids (lowercased) of the apps a screen tool of the running turn brought forward. */
    private val touched: MutableSet<String> = java.util.Collections.synchronizedSet(HashSet())

    /**
     * After a tool that brings an app forward, from the brain's loop thread. Reads who is in front now,
     * which is the app the tool just activated: `Bridge.frontmost()` never answers Andee itself.
     */
    fun note() {
        if (!Bridge.available) return
        runCatching { Bridge.frontmost() }.getOrNull()?.let { touched.add(key(it.optString("bundle"))) }
    }

    /** A turn began: nothing of this turn has touched anything yet. A turn cut off never reaches its end. */
    fun forget() = touched.clear()

    /**
     * Whether the app in front now is a chat app this turn put there. Asks the same question as the
     * decision, for a setting read from anywhere.
     */
    fun chatLeftInFront(): Boolean {
        val front = if (Bridge.available) runCatching { Bridge.frontmost() }.getOrNull() else null
        val hit = decide(synchronized(touched) { touched.toSet() }, front)
        forget()
        return hit
    }

    internal fun key(bundle: String) = bundle.trim().lowercase()

    /** [front] is `Bridge.frontmost()`: `{name, bundle, pid}`, or null when nothing regular is in front. */
    internal fun decide(touched: Set<String>, front: JSONObject?): Boolean {
        front ?: return false
        if (key(front.optString("bundle")) !in touched) return false
        return MacNotifications.isChatApp(front.optString("bundle"), front.optString("name"))
    }
}
