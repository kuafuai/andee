package net.kuafuai.andee.desktop

import net.kuafuai.andee.desktop.mac.DrivenApps
import net.kuafuai.andee.desktop.mac.MacNotifications
import org.json.JSONObject
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 干完回到前台 = 只即时: only a chat app this turn put in front, still in front when the turn ends. */
class DrivenAppsTest {
    private fun front(bundle: String, name: String = "") = JSONObject().put("bundle", bundle).put("name", name).put("pid", 1)

    @Test
    fun `a chat app the turn brought forward, still in front`() {
        val touched = setOf("com.tencent.xinwechat")
        assertTrue(DrivenApps.decide(touched, front("com.tencent.xinWeChat", "WeChat")))
    }

    @Test
    fun `the person's own chat window is left alone`() {
        // A background turn that touched nothing; WeChat is in front because the user is in it.
        assertFalse(DrivenApps.decide(emptySet(), front("com.tencent.xinwechat")))
    }

    @Test
    fun `a chat app they have already left`() {
        assertFalse(DrivenApps.decide(setOf("com.tencent.xinwechat"), front("com.google.Chrome", "Google Chrome")))
    }

    @Test
    fun `an app that is not a chat app`() {
        assertFalse(DrivenApps.decide(setOf("com.google.chrome"), front("com.google.Chrome")))
    }

    @Test
    fun `nothing in front`() {
        assertFalse(DrivenApps.decide(setOf("com.tencent.xinwechat"), null))
    }

    @Test
    fun `a chat app known by name where the bundle id is not on the list`() {
        assertTrue(MacNotifications.isChatApp("com.bytedance.macos.feishu", "飞书"))
        assertTrue(MacNotifications.isChatApp("COM.Tencent.XinWeChat"))
        assertFalse(MacNotifications.isChatApp("com.apple.Safari", "Safari"))
        assertFalse(MacNotifications.isChatApp("", ""))
    }
}
