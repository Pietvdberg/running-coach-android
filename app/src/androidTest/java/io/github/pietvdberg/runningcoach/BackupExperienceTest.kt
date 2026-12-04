package io.github.pietvdberg.runningcoach

import android.app.PendingIntent
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.core.app.ActivityOptionsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupExperienceTest {
    @get:Rule val compose = createComposeRule()
    @Test fun selectedDocumentExportDeleteAndConfirmedReplacementWorkOnAndroid() {
        if (Build.VERSION.SDK_INT < 29) return
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val app = context.applicationContext as NotificationTestApplication
        val coach = app.coach
        coach.deleteAllData(true)
        coach.saveGoal(Goal(GoalDistance.HALF_MARATHON, 7200, "2027-05-01"))
        coach.saveProfile(RunnerProfile(mapOf(2 to 45, 4 to 45, 7 to 90), 7))
        coach.generatePlan()
        coach.savePlanDetail(PlanDetail.WEEK)
        coach.setReminder(true, "09:15")
        coach.saveReport(ReportInput("backup-ui-report", occurredAt = "2026-12-06T09:00:00Z",
            discomfort = listOf(Discomfort("left knee", DiscomfortCourse.NEW))))
        val original = coach.snapshot()
        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, "synthetic-running-coach-ui-backup.json")
            put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
            put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/")
        })!!
        val registry = PickedDocumentRegistry(uri)
        val owner = object : ActivityResultRegistryOwner { override val activityResultRegistry = registry }
        try {
            compose.setContent { CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) { CoachScreen(coach) } }
            compose.onNodeWithText("Settings and data").performClick()
            compose.onNodeWithText("Export backup file").performScrollTo().performClick()
            compose.waitUntil(10000) { compose.onAllNodesWithText("Backup saved", substring = true).fetchSemanticsNodes().isNotEmpty() }
            val backup = context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
            assertEquals(21_097_500L, coach.inspectBackup(backup).goalDistanceMillimetres)
            compose.onNodeWithText("Delete all data").performScrollTo().performClick()
            compose.onNodeWithText("Cancel").performClick()
            assertEquals(original, coach.snapshot())
            compose.onNodeWithText("Delete all data").performScrollTo().performClick()
            compose.onNodeWithText("Confirm delete all").performClick()
            compose.waitUntil(10000) { coach.snapshot().goal == null }
            compose.onNodeWithText("Choose your distance").performScrollTo().assertIsDisplayed()
            assertEquals("", compose.onNodeWithText("Target date (optional)").fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
            assertEquals(CoachState(), coach.snapshot())
            val ledger = context.getSharedPreferences("test-running-coach-alarm-ledger", Context.MODE_PRIVATE)
            assertTrue(ledger.getStringSet("alarmIds", emptySet())!!.isEmpty())
            val weekly = PendingIntent.getBroadcast(context, 0, Intent(context, ReminderReceiver::class.java).setAction(WorkoutReminderScheduler.ACTION_REVIEW)
                .setData(Uri.parse("runningcoach://test-running-coach/review")), PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
            assertNull(weekly)
            assertEquals(backup, context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() })
            compose.onNodeWithText("Settings and data").performScrollTo().performClick()
            compose.onNodeWithText("Import backup file").performScrollTo().performClick()
            compose.waitUntil(10000) { compose.onAllNodesWithText("Replace current phone data?").fetchSemanticsNodes().isNotEmpty() }
            assertNull(coach.snapshot().goal)
            compose.onNodeWithText("Cancel").performClick()
            assertNull(coach.snapshot().goal)
            compose.onNodeWithText("Import backup file").performScrollTo().performClick()
            compose.waitUntil(10000) { compose.onAllNodesWithText("Replace current phone data?").fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText("Replace phone data").performClick()
            compose.waitUntil(10000) { coach.snapshot().goal?.distance == GoalDistance.HALF_MARATHON }
            compose.onNodeWithText("Backup imported.").assertIsDisplayed()
            assertEquals(original, coach.snapshot())
            assertEquals(2, registry.importSelections)
            assertEquals(1, registry.exportSelections)
        } finally {
            context.contentResolver.delete(uri, null, null)
            coach.deleteAllData(true)
            app.scheduler.cancelAll()
        }
    }

    @Test fun packagedApplicationExcludesAutomaticBackupAndNetworkUploads() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(0, context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
        val permissions = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions.orEmpty()
        assertFalse("android.permission.INTERNET" in permissions)
        assertFalse("android.permission.SEND_SMS" in permissions)
        val parser = context.resources.getXml(R.xml.data_extraction_rules)
        val exclusions = mutableMapOf<String, MutableSet<String>>()
        var section = ""
        parser.use {
            while (parser.eventType != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                if (parser.eventType == org.xmlpull.v1.XmlPullParser.START_TAG) {
                    if (parser.name in listOf("cloud-backup", "device-transfer")) section = parser.name
                    if (parser.name == "exclude" && parser.getAttributeValue(null, "path") == ".") exclusions.getOrPut(section) { mutableSetOf() } += parser.getAttributeValue(null, "domain")
                }
                parser.next()
            }
        }
        val domains = setOf("root", "file", "database", "sharedpref", "external")
        assertEquals(domains, exclusions["cloud-backup"])
        assertEquals(domains, exclusions["device-transfer"])
    }
}

private class PickedDocumentRegistry(private val uri: Uri) : ActivityResultRegistry() {
    var exportSelections = 0
    var importSelections = 0
    override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {
        when (contract) {
            is ActivityResultContracts.CreateDocument -> exportSelections++
            is ActivityResultContracts.OpenDocument -> importSelections++
            else -> error("Unexpected document contract in this test")
        }
        dispatchResult(requestCode, uri)
    }
}
