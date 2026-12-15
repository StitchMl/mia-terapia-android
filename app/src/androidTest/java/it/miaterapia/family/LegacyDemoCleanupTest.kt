package it.miaterapia.family

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import it.miaterapia.family.data.*
import it.miaterapia.family.notifications.ReminderDelivery
import it.miaterapia.family.domain.ScheduleEngine
import it.miaterapia.family.settings.DeviceSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

@RunWith(AndroidJUnit4::class)
class LegacyDemoCleanupTest {
    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var dao: TherapyDao
    private lateinit var repository: TherapyRepository
    private lateinit var delivery: RecordingDelivery
    private var demoWasAssigned = false

    @Before fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        demoWasAssigned = DeviceSettings(context).isAlarmAssigned("patient-demo")
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = db.therapyDao()
        delivery = RecordingDelivery()
        repository = TherapyRepository(context, db, delivery)
    }

    @After fun tearDown() {
        DeviceSettings(context).setAlarmAssigned("patient-demo", demoWasAssigned)
        db.close()
    }

    private suspend fun insertUnusedSample(withPlans: Boolean = false) {
        val scheduledAt = LocalDate.now().atTime(LocalTime.of(20, 0)).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        dao.insertPatient(PatientEntity("patient-demo", "PAZIENTE_DEMO_01", PatientType.HUMAN))
        dao.insertMedication(MedicationEntity("med-demo", "patient-demo", "Farmaco dimostrativo", "Compressa", "10 mg"))
        dao.insertDose(DoseOccurrenceEntity("dose-demo", "patient-demo", "med-demo", scheduledAt,
            doseAmount = "1", doseUnit = StockUnit.TABLET))
        dao.insertMovement(StockMovementEntity("stock-demo", "med-demo", null, "30", StockUnit.TABLET, MovementType.INITIAL))
        if (withPlans) insertTechnicalPlans()
    }

    private suspend fun insertTechnicalPlans() {
        dao.insertPlan(TreatmentPlanEntity("plan-demo", "patient-demo", "med-demo", "1970-01-01", null, ZoneId.systemDefault().id))
        dao.insertPhase(SchedulePhaseEntity("phase-demo", "plan-demo", "1970-01-01", null,
            "20:00", doseAmount = "1", doseUnit = StockUnit.TABLET))
    }

    private suspend fun insertRealDose(id: String = "real-dose"): DoseOccurrenceEntity {
        dao.insertPatient(PatientEntity("real-patient", "Profilo reale", PatientType.HUMAN))
        dao.insertMedication(MedicationEntity("real-medication", "real-patient", "Terapia reale", "Compressa", "5 mg"))
        val dose = DoseOccurrenceEntity(id, "real-patient", "real-medication", System.currentTimeMillis() + 60_000,
            doseAmount = "1", doseUnit = StockUnit.TABLET)
        dao.insertDose(dose)
        return dose
    }

    private suspend fun assertInitializationPreservesRows() {
        val before = db.therapyRows()
        repeat(2) {
            repository.initializeLocalData()
            assertEquals(before, db.therapyRows())
            assertTrue(delivery.cleared.isEmpty())
        }
    }

    @Test fun cleanInstallationStaysEmptyAfterRepeatedInitialization() = runBlocking {
        repeat(2) { repository.initializeLocalData() }
        assertTrue(dao.patients().first().isEmpty())
        assertTrue(dao.medications().first().isEmpty())
        assertTrue(db.therapyRows().values.all { it.isEmpty() })
        assertTrue(delivery.scheduled.isEmpty())
        assertTrue(delivery.cleared.isEmpty())
    }

    @Test fun unusedAlphaSampleKeepsItsAssignmentAndReminder() = runBlocking {
        insertUnusedSample()
        DeviceSettings(context).setAlarmAssigned("patient-demo", true)
        delivery.scheduled += "dose-demo"
        assertInitializationPreservesRows()
        assertTrue(DeviceSettings(context).isAlarmAssigned("patient-demo"))
        assertTrue("dose-demo" in delivery.scheduled)
    }

    @Test fun completeSampleWithPlansIsPreservedBeforeAndAfterRename() = runBlocking {
        insertUnusedSample(withPlans = true)
        assertInitializationPreservesRows()
        db.openHelper.writableDatabase.execSQL("UPDATE patients SET alias = 'PAZIENTE_DEMO_02' WHERE id = 'patient-demo'")
        assertInitializationPreservesRows()
    }

    @Test fun confirmedLegacyDoseAndItsStockRemainIdentical() = runBlocking {
        insertUnusedSample(withPlans = true)
        assertTrue(dao.confirmDose("dose-demo", 1234L))
        val before = db.therapyRows()
        DeviceSettings(context).setAlarmAssigned("patient-demo", true)
        repository.initializeLocalData()
        assertEquals(before, db.therapyRows())
        assertTrue(DeviceSettings(context).isAlarmAssigned("patient-demo"))
        assertTrue(delivery.cleared.isEmpty())
    }

    @Test fun renamedLegacyMedicationIsPreserved() = runBlocking {
        insertUnusedSample()
        db.openHelper.writableDatabase.execSQL("UPDATE medications SET name = 'Terapia personale' WHERE id = 'med-demo'")
        assertInitializationPreservesRows()
    }

    @Test fun additionalStockMovementPreventsDeletion() = runBlocking {
        insertUnusedSample()
        dao.insertMovement(StockMovementEntity(medicationId = "med-demo", causeOccurrenceId = null,
            amountDecimal = "10", unit = StockUnit.TABLET, type = MovementType.REFILL))
        assertInitializationPreservesRows()
    }

    @Test fun realMedicationOnLegacyPatientProtectsTheProfileAndAllReferences() = runBlocking {
        insertUnusedSample()
        dao.insertMedication(MedicationEntity("user-medication", "patient-demo", "Farmaco personale", "Compressa", null))
        assertInitializationPreservesRows()
    }

    @Test fun requestReferencingLegacyMedicationFromAnotherPatientIsPreserved() = runBlocking {
        insertUnusedSample()
        dao.insertRefillRequest(RefillRequestEntity(patientId = "other-patient", medicationIdsCsv = "other,med-demo",
            note = "Richiesta personale"))
        assertInitializationPreservesRows()
    }

    @Test fun externalReferenceAndPartialProfileKeepTheirRowsAndAssignment() = runBlocking {
        DeviceSettings(context).setAlarmAssigned("patient-demo", true)
        dao.insertRefillRequest(RefillRequestEntity(patientId = "patient-demo", medicationIdsCsv = "med-demo", note = null))
        assertInitializationPreservesRows()
        dao.insertPatient(PatientEntity("patient-demo", "PAZIENTE_DEMO_03", PatientType.HUMAN))
        dao.insertMedication(MedicationEntity("med-demo", "patient-demo", "Farmaco dimostrativo", "Compressa", "10 mg"))
        assertInitializationPreservesRows()
        assertTrue(DeviceSettings(context).isAlarmAssigned("patient-demo"))
    }

    @Test fun customizedSchedulePhaseProtectsTheLegacyDataset() = runBlocking {
        insertUnusedSample(withPlans = true)
        dao.insertPhase(SchedulePhaseEntity("user-phase", "plan-demo", "2026-11-01", null,
            "08:00", doseAmount = "2", doseUnit = StockUnit.TABLET))
        assertInitializationPreservesRows()
    }

    @Test fun orphanPlanAndPhaseArePreservedAlongsideAnotherTherapy() = runBlocking {
        insertTechnicalPlans()
        insertRealDose()
        assertInitializationPreservesRows()
    }

    @Test fun incompleteAndMalformedFragmentsArePreserved() = runBlocking {
        dao.insertMovement(StockMovementEntity("stock-demo", "med-demo", null, "29", StockUnit.TABLET, MovementType.INITIAL))
        assertInitializationPreservesRows()
        dao.insertPhase(SchedulePhaseEntity("phase-demo", "plan-demo", "1970-01-01", null,
            "08:00", doseAmount = "1", doseUnit = StockUnit.TABLET))
        assertInitializationPreservesRows()
        dao.insertPlan(TreatmentPlanEntity("plan-demo", "patient-demo", "med-demo", "1970-01-01", null,
            "invalid", instructions = "TEST"))
        assertInitializationPreservesRows()
    }

    @Test fun statusChangesEventsAndRescheduledTimesSurviveInitialization() = runBlocking {
        insertUnusedSample()
        val planned = requireNotNull(dao.dose("dose-demo"))
        for (status in DoseStatus.entries) {
            dao.updateDose(planned.copy(status = status))
            assertInitializationPreservesRows()
        }
        dao.updateDose(planned.copy(confirmedAtEpochMillis = 1234L))
        assertInitializationPreservesRows()
        dao.updateDose(planned.copy(status = DoseStatus.SNOOZED,
            scheduledAtEpochMillis = planned.originalScheduledAtEpochMillis + 900_000L))
        for (type in listOf(EventType.NOTIFIED, EventType.SNOOZED, EventType.UNCONFIRMED,
            EventType.CANCELLED, EventType.CORRECTION, EventType.TAKEN)) {
            dao.insertEvent(DoseEventEntity(occurrenceId = planned.id, type = type,
                occurredAtEpochMillis = 1234L, actorDeviceId = "test"))
        }
        assertInitializationPreservesRows()
    }

    @Test fun inconsistentReferencesAndEditedMetadataArePreserved() = runBlocking {
        insertUnusedSample(withPlans = true)
        val sql = db.openHelper.writableDatabase
        for (edit in listOf(
            "UPDATE medications SET strength = '20 mg' WHERE id = 'med-demo'",
            "UPDATE dose_occurrences SET patientId = 'other' WHERE id = 'dose-demo'",
            "UPDATE stock_movements SET causeOccurrenceId = 'dose-demo' WHERE id = 'stock-demo'",
            "UPDATE treatment_plans SET instructions = 'TEST' WHERE id = 'plan-demo'",
            "UPDATE schedule_phases SET timesCsv = '08:00' WHERE id = 'phase-demo'"
        )) {
            sql.execSQL(edit)
            assertInitializationPreservesRows()
        }
        dao.insertPlan(TreatmentPlanEntity("user-plan", "patient-demo", "med-demo", "1970-01-01", null, "UTC"))
        assertInitializationPreservesRows()
    }

    @Test fun archivedReminderWithCollidingHashKeepsActiveDose() = runBlocking {
        insertUnusedSample()
        val other = insertRealDose("ePse-demo")
        assertEquals("dose-demo".hashCode(), other.id.hashCode())
        dao.archiveMedication(other.medicationId, 1234L)
        delivery.scheduled += setOf(other.id, "dose-demo")
        val before = db.therapyRows()
        repository.initializeLocalData()
        assertEquals(before, db.therapyRows())
        val cleanup = delivery.cleared.single()
        assertEquals(other.id, cleanup.id)
        assertTrue(cleanup.legacyCodes.isEmpty())
        assertFalse(cleanup.legacyNotification)
        assertEquals(setOf("dose-demo"), delivery.scheduled)
    }

    @Test fun initializationNeverAttemptsToDeleteTheSample() = runBlocking {
        insertUnusedSample(withPlans = true)
        db.openHelper.writableDatabase.execSQL("""
            CREATE TRIGGER reject_demo_cleanup BEFORE DELETE ON medications
            WHEN OLD.id = 'med-demo'
            BEGIN SELECT RAISE(ABORT, 'Cancellazione inattesa'); END
        """.trimIndent())
        assertInitializationPreservesRows()
    }

    @Test fun concurrentInitializationKeepsDoseConfirmationAndStockHistory() = runBlocking {
        insertUnusedSample(withPlans = true)
        val initialization = async(Dispatchers.IO) { repeat(2) { repository.initializeLocalData() } }
        val confirmation = async(Dispatchers.IO) { dao.confirmDose("dose-demo", 1234L) }
        initialization.await()
        assertTrue(confirmation.await())
        assertEquals(DoseStatus.TAKEN, dao.dose("dose-demo")?.status)
        assertEquals(1, dao.movementCount("dose-demo", MovementType.TAKE))
        assertEquals(2, dao.stockMovements().first().size)
        assertEquals(1, db.therapyRows().getValue("dose_events").size)
        assertInitializationPreservesRows()
    }

    @Test fun assignedLegacyProfileKeepsAnEligibleReminderThroughInitializationAndRestore() = runBlocking {
        insertUnusedSample(withPlans = true)
        val zone = ZoneId.systemDefault()
        val day = LocalDate.now(zone).plusDays(1)
        val time = LocalTime.of(20, 0)
        val id = ScheduleEngine.stableOccurrenceId("phase-demo", day, time, zone)
        val scheduledAt = day.atTime(time).atZone(zone).toInstant().toEpochMilli()
        dao.insertDose(DoseOccurrenceEntity(id, "patient-demo", "med-demo", scheduledAt,
            doseAmount = "1", doseUnit = StockUnit.TABLET))
        DeviceSettings(context).setAlarmAssigned("patient-demo", true)
        delivery.scheduled += id
        assertInitializationPreservesRows()
        assertTrue(id in delivery.scheduled)
        delivery.scheduled.clear()
        repository.restoreAlarms("patient-demo")
        assertEquals(setOf(id), delivery.scheduled)
        assertTrue(delivery.cleared.none { it.id == id })
    }

    @Test fun preservingLegacyHistoryDoesNotPreventArchivedReminderRecovery() = runBlocking {
        insertUnusedSample()
        assertTrue(dao.confirmDose("dose-demo", 1234L))
        val realDose = insertRealDose()
        repository.archiveMedication(realDose.medicationId)
        delivery.scheduled += realDose.id
        delivery.cleared.clear()
        repository.initializeLocalData()
        assertFalse(realDose.id in delivery.scheduled)
        assertEquals(listOf(realDose.id), delivery.cleared.map { it.id })
        assertEquals(DoseStatus.TAKEN, dao.dose("dose-demo")?.status)
    }

    private data class Cleanup(val id: String, val legacyCodes: Set<Int>, val legacyNotification: Boolean)

    private class RecordingDelivery : ReminderDelivery {
        val cleared = mutableListOf<Cleanup>()
        val scheduled = mutableSetOf<String>()
        override fun schedule(id: String, atMillis: Long): Boolean { scheduled += id; return true }
        override fun show(id: String) = Unit
        override fun hide(id: String) = Unit
        override fun clear(id: String, legacyCodes: Set<Int>, legacyNotification: Boolean) {
            cleared += Cleanup(id, legacyCodes, legacyNotification)
            scheduled -= id
        }
    }
}

internal fun AppDatabase.therapyRows(): Map<String, List<List<String?>>> =
    listOf("patients", "medications", "dose_occurrences", "dose_events", "stock_movements",
        "treatment_plans", "schedule_phases", "refill_requests", "care_grants", "devices", "sync_outbox").associateWith { table ->
        val rows = mutableListOf<List<String?>>()
        openHelper.readableDatabase.query("SELECT * FROM $table ORDER BY 1").use { cursor ->
            while (cursor.moveToNext()) rows += (0 until cursor.columnCount).map {
                if (cursor.isNull(it)) null else cursor.getString(it)
            }
        }
        rows
    }
