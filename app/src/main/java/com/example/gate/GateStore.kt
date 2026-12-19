package com.example.gate

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.UUID

/** Separate local database: GATE never writes into KapiKluska/T1 collections. */
class GateStore(context: Context) : SQLiteOpenHelper(context.applicationContext, "gate_operations.db", null, 7) {
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE gate_deliveries(
                id TEXT PRIMARY KEY NOT NULL,
                reference TEXT NOT NULL,
                kind TEXT NOT NULL CHECK(kind IN ('IMPORT','EXPORT')),
                supplier TEXT NOT NULL,
                planned_units INTEGER NOT NULL CHECK(planned_units>=0),
                gross_weight_kg REAL,
                alley TEXT NOT NULL,
                notes TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                closed_at INTEGER,
                ramp TEXT,
                arrival_at INTEGER,
                planned_at INTEGER,
                slot_start_time INTEGER,
                slot_end_time INTEGER,
                updated_at INTEGER NOT NULL DEFAULT 0,
                principal TEXT NOT NULL DEFAULT '',
                booking_ref TEXT NOT NULL DEFAULT '',
                file_hbl TEXT NOT NULL DEFAULT '',
                shipper TEXT NOT NULL DEFAULT '',
                consignee TEXT NOT NULL DEFAULT '',
                etd TEXT NOT NULL DEFAULT '',
                origin_kind TEXT NOT NULL DEFAULT 'PIERWOTNE',
                adr_un_code TEXT,
                adr_class TEXT,
                adr_packing_group TEXT,
                adr_notes TEXT NOT NULL DEFAULT '',
                seal_numbers TEXT NOT NULL DEFAULT '',
                cir_status TEXT,
                cir_notes TEXT NOT NULL DEFAULT '',
                report_sent_at INTEGER,
                report_sent_by TEXT
            )"""
        )
        db.execSQL(
            """CREATE TABLE gate_units(
                id TEXT PRIMARY KEY NOT NULL,
                delivery_id TEXT NOT NULL REFERENCES gate_deliveries(id),
                external_code TEXT NOT NULL UNIQUE,
                unit_type TEXT NOT NULL,
                length_cm REAL,
                width_cm REAL,
                height_cm REAL,
                state TEXT NOT NULL,
                dispatch_id TEXT,
                created_at INTEGER NOT NULL,
                blocked_reason TEXT,
                blocked_at INTEGER,
                updated_at INTEGER NOT NULL DEFAULT 0,
                origin TEXT NOT NULL DEFAULT 'OBCE',
                package_count INTEGER NOT NULL DEFAULT 1,
                gross_weight_kg REAL,
                location TEXT NOT NULL DEFAULT '',
                seal_number TEXT,
                created_by TEXT NOT NULL DEFAULT ''
            )"""
        )
        db.execSQL(
            """CREATE TABLE gate_dispatches(
                id TEXT PRIMARY KEY NOT NULL,
                reference TEXT NOT NULL,
                vehicle TEXT NOT NULL,
                driver TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                completed_at INTEGER,
                slot_start_time INTEGER,
                slot_end_time INTEGER,
                ramp TEXT,
                updated_at INTEGER NOT NULL DEFAULT 0
            )"""
        )
        db.execSQL(
            """CREATE TABLE gate_dispatch_units(
                dispatch_id TEXT NOT NULL REFERENCES gate_dispatches(id),
                unit_id TEXT NOT NULL UNIQUE REFERENCES gate_units(id),
                loaded_at INTEGER,
                PRIMARY KEY(dispatch_id,unit_id)
            )"""
        )
        db.execSQL(
            """CREATE TABLE gate_photos(
                id TEXT PRIMARY KEY NOT NULL,
                delivery_id TEXT NOT NULL REFERENCES gate_deliveries(id),
                relative_path TEXT NOT NULL,
                display_name TEXT NOT NULL,
                created_at INTEGER NOT NULL,
                storage_path TEXT,
                remote_url TEXT,
                sync_status TEXT NOT NULL DEFAULT 'PENDING',
                updated_at INTEGER NOT NULL DEFAULT 0,
                category TEXT NOT NULL DEFAULT 'OTHER'
            )"""
        )
        db.execSQL(
            """CREATE TABLE gate_audit(
                id TEXT PRIMARY KEY NOT NULL,
                delivery_id TEXT,
                unit_code TEXT,
                action TEXT NOT NULL,
                details TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE gate_dispatch_reopen_history(
                id TEXT PRIMARY KEY NOT NULL,
                dispatch_id TEXT NOT NULL REFERENCES gate_dispatches(id),
                reason TEXT NOT NULL,
                reopened_by TEXT NOT NULL,
                previous_completed_at INTEGER NOT NULL,
                reopened_at INTEGER NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE gate_drivers(
                id TEXT PRIMARY KEY NOT NULL,
                name TEXT NOT NULL,
                company TEXT NOT NULL,
                license_plate TEXT NOT NULL,
                phone TEXT NOT NULL,
                badge_number TEXT NOT NULL,
                delivery_id TEXT,
                dispatch_id TEXT,
                check_in_time INTEGER NOT NULL,
                check_out_time INTEGER,
                status TEXT NOT NULL,
                notes TEXT NOT NULL,
                updated_at INTEGER NOT NULL DEFAULT 0
            )"""
        )
        db.execSQL(
            """CREATE TABLE gate_sync_outbox(
                id TEXT PRIMARY KEY NOT NULL,
                entity_type TEXT NOT NULL,
                entity_id TEXT NOT NULL,
                operation TEXT NOT NULL CHECK(operation IN ('UPSERT','DELETE')),
                created_at INTEGER NOT NULL,
                retry_count INTEGER NOT NULL DEFAULT 0,
                last_error TEXT
            )"""
        )
        db.execSQL("CREATE INDEX idx_gate_dispatch_reopen_dispatch ON gate_dispatch_reopen_history(dispatch_id)")
        db.execSQL("CREATE INDEX idx_gate_units_code ON gate_units(external_code)")
        db.execSQL("CREATE INDEX idx_gate_photos_delivery ON gate_photos(delivery_id)")
        db.execSQL("CREATE INDEX idx_gate_audit_time ON gate_audit(created_at)")
        db.execSQL("CREATE INDEX idx_gate_audit_unit_code ON gate_audit(unit_code)")
        db.execSQL("CREATE INDEX idx_gate_units_delivery ON gate_units(delivery_id)")
        db.execSQL("CREATE INDEX idx_gate_units_state ON gate_units(state)")
        db.execSQL("CREATE INDEX idx_gate_dispatch_units_dispatch ON gate_dispatch_units(dispatch_id)")
        db.execSQL("CREATE INDEX idx_gate_drivers_status ON gate_drivers(status)")
        db.execSQL("CREATE INDEX idx_gate_sync_outbox_entity ON gate_sync_outbox(entity_type, entity_id)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN ramp TEXT")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN arrival_at INTEGER")
            db.execSQL("CREATE TABLE IF NOT EXISTS gate_photos(id TEXT PRIMARY KEY NOT NULL, delivery_id TEXT NOT NULL REFERENCES gate_deliveries(id), relative_path TEXT NOT NULL, display_name TEXT NOT NULL, created_at INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE IF NOT EXISTS gate_audit(id TEXT PRIMARY KEY NOT NULL, delivery_id TEXT, unit_code TEXT, action TEXT NOT NULL, details TEXT NOT NULL, created_at INTEGER NOT NULL)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_gate_units_code ON gate_units(external_code)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_gate_photos_delivery ON gate_photos(delivery_id)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_gate_audit_time ON gate_audit(created_at)")
        }
        if (oldVersion < 3) {
            db.execSQL("CREATE TABLE IF NOT EXISTS gate_dispatch_reopen_history(id TEXT PRIMARY KEY NOT NULL, dispatch_id TEXT NOT NULL REFERENCES gate_dispatches(id), reason TEXT NOT NULL, reopened_by TEXT NOT NULL, previous_completed_at INTEGER NOT NULL, reopened_at INTEGER NOT NULL)")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_gate_dispatch_reopen_dispatch ON gate_dispatch_reopen_history(dispatch_id)")
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN planned_at INTEGER")
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_gate_audit_unit_code ON gate_audit(unit_code)")
        }
        if (oldVersion < 5) {
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
            db.execSQL("UPDATE gate_deliveries SET updated_at = created_at WHERE updated_at = 0")

            db.execSQL("ALTER TABLE gate_units ADD COLUMN blocked_reason TEXT")
            db.execSQL("ALTER TABLE gate_units ADD COLUMN blocked_at INTEGER")
            db.execSQL("ALTER TABLE gate_units ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
            db.execSQL("UPDATE gate_units SET updated_at = created_at WHERE updated_at = 0")

            db.execSQL("ALTER TABLE gate_dispatches ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
            db.execSQL("UPDATE gate_dispatches SET updated_at = created_at WHERE updated_at = 0")

            db.execSQL("ALTER TABLE gate_photos ADD COLUMN storage_path TEXT")
            db.execSQL("ALTER TABLE gate_photos ADD COLUMN remote_url TEXT")
            db.execSQL("ALTER TABLE gate_photos ADD COLUMN sync_status TEXT NOT NULL DEFAULT 'PENDING'")
            db.execSQL("ALTER TABLE gate_photos ADD COLUMN updated_at INTEGER NOT NULL DEFAULT 0")
            db.execSQL("UPDATE gate_photos SET updated_at = created_at WHERE updated_at = 0")

            db.execSQL(
                """CREATE TABLE IF NOT EXISTS gate_sync_outbox(
                    id TEXT PRIMARY KEY NOT NULL,
                    entity_type TEXT NOT NULL,
                    entity_id TEXT NOT NULL,
                    operation TEXT NOT NULL CHECK(operation IN ('UPSERT','DELETE')),
                    created_at INTEGER NOT NULL,
                    retry_count INTEGER NOT NULL DEFAULT 0,
                    last_error TEXT
                )"""
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_gate_sync_outbox_entity ON gate_sync_outbox(entity_type, entity_id)")
        }
        if (oldVersion < 6) {
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN slot_start_time INTEGER")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN slot_end_time INTEGER")
            db.execSQL("ALTER TABLE gate_dispatches ADD COLUMN slot_start_time INTEGER")
            db.execSQL("ALTER TABLE gate_dispatches ADD COLUMN slot_end_time INTEGER")
            db.execSQL("ALTER TABLE gate_dispatches ADD COLUMN ramp TEXT")
            db.execSQL(
                """CREATE TABLE IF NOT EXISTS gate_drivers(
                    id TEXT PRIMARY KEY NOT NULL,
                    name TEXT NOT NULL,
                    company TEXT NOT NULL,
                    license_plate TEXT NOT NULL,
                    phone TEXT NOT NULL,
                    badge_number TEXT NOT NULL,
                    delivery_id TEXT,
                    dispatch_id TEXT,
                    check_in_time INTEGER NOT NULL,
                    check_out_time INTEGER,
                    status TEXT NOT NULL,
                    notes TEXT NOT NULL,
                    updated_at INTEGER NOT NULL DEFAULT 0
                )"""
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS idx_gate_drivers_status ON gate_drivers(status)")
        }
        if (oldVersion < 7) {
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN principal TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN booking_ref TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN file_hbl TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN shipper TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN consignee TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN etd TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN origin_kind TEXT NOT NULL DEFAULT 'PIERWOTNE'")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN adr_un_code TEXT")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN adr_class TEXT")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN adr_packing_group TEXT")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN adr_notes TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN seal_numbers TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN cir_status TEXT")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN cir_notes TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN report_sent_at INTEGER")
            db.execSQL("ALTER TABLE gate_deliveries ADD COLUMN report_sent_by TEXT")

            db.execSQL("ALTER TABLE gate_units ADD COLUMN origin TEXT NOT NULL DEFAULT 'OBCE'")
            db.execSQL("ALTER TABLE gate_units ADD COLUMN package_count INTEGER NOT NULL DEFAULT 1")
            db.execSQL("ALTER TABLE gate_units ADD COLUMN gross_weight_kg REAL")
            db.execSQL("ALTER TABLE gate_units ADD COLUMN location TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE gate_units ADD COLUMN seal_number TEXT")
            db.execSQL("ALTER TABLE gate_units ADD COLUMN created_by TEXT NOT NULL DEFAULT ''")

            db.execSQL("ALTER TABLE gate_photos ADD COLUMN category TEXT NOT NULL DEFAULT 'OTHER'")
        }
    }

    @Synchronized
    fun createDelivery(
        reference: String,
        kind: GateDeliveryKind,
        supplier: String,
        plannedUnits: Int,
        grossWeightKg: Double?,
        alley: String,
        notes: String,
        plannedAt: Long? = null,
        operatorName: String = "",
        ramp: String? = null,
        slotStartTime: Long? = null,
        slotEndTime: Long? = null,
        principal: String = "",
        bookingRef: String = "",
        fileHbl: String = "",
        shipper: String = "",
        consignee: String = "",
        etd: String = "",
        originKind: String = "PIERWOTNE",
        adrUnCode: String? = null,
        adrClass: String? = null,
        adrPackingGroup: String? = null,
        adrNotes: String = "",
        sealNumbers: String = ""
    ): GateResult<GateDelivery> {
        val ref = reference.trim()
        if (ref.isBlank()) return GateResult.Error("Podaj numer awizacji / przesyłki.")
        if (plannedUnits < 0) return GateResult.Error("Planowana liczba jednostek nie może być ujemna.")
        if (grossWeightKg != null && grossWeightKg < 0.0) return GateResult.Error("Waga całkowita nie może być ujemna.")
        if (alley.isBlank()) return GateResult.Error("Podaj tymczasową alejkę lub lokację (np. ML-10).")
        val cleanRamp = ramp?.trim()?.takeIf { it.isNotBlank() }
        if (slotStartTime != null && slotEndTime != null && slotEndTime <= slotStartTime) {
            return GateResult.Error("Koniec okna czasowego musi być późniejszy niż początek.")
        }
        val cleanOrigin = originKind.trim().uppercase().takeIf { it == "OBCE" || it == "PIERWOTNE" } ?: "PIERWOTNE"
        val cleanUn = adrUnCode?.trim()?.filter(Char::isDigit)?.takeIf { it.isNotBlank() }
        if (cleanUn != null && cleanUn.length != 4) {
            return GateResult.Error("Kod UN (ADR) musi składać się z 4 cyfr (np. 3481).")
        }
        val cleanAdrClass = adrClass?.trim()?.takeIf { it.isNotBlank() }
        val cleanAdrPacking = adrPackingGroup?.trim()?.uppercase()?.takeIf { it.isNotBlank() }
        val effectivePlannedAt = plannedAt ?: slotStartTime
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        return try {
            val db = writableDatabase
            if (cleanRamp != null && slotStartTime != null) {
                val effectiveEnd = slotEndTime ?: (slotStartTime + 7_200_000L)
                val conflictRef = findRampSlotConflict(db, cleanRamp, slotStartTime, effectiveEnd)
                if (conflictRef != null) {
                    return GateResult.Error("Rampa $cleanRamp jest zajęta w wybranym oknie ($conflictRef). Wybierz inny termin lub rampę.")
                }
            }
            var effectiveRamp = cleanRamp
            var effectiveArrivedAt: Long? = null
            db.beginTransaction()
            try {
                db.insertOrThrow("gate_deliveries", null, ContentValues().apply {
                    put("id", id)
                    put("reference", ref)
                    put("kind", kind.name)
                    put("supplier", supplier.trim())
                    put("planned_units", plannedUnits)
                    if (grossWeightKg != null) put("gross_weight_kg", grossWeightKg)
                    put("alley", alley.trim())
                    put("notes", notes.trim())
                    put("created_at", now)
                    if (effectivePlannedAt != null) put("planned_at", effectivePlannedAt)
                    if (cleanRamp != null) put("ramp", cleanRamp)
                    if (slotStartTime != null) put("slot_start_time", slotStartTime)
                    if (slotEndTime != null) put("slot_end_time", slotEndTime)
                    put("principal", principal.trim())
                    put("booking_ref", bookingRef.trim())
                    put("file_hbl", fileHbl.trim())
                    put("shipper", shipper.trim())
                    put("consignee", consignee.trim())
                    put("etd", etd.trim())
                    put("origin_kind", cleanOrigin)
                    if (cleanUn != null) put("adr_un_code", cleanUn)
                    if (cleanAdrClass != null) put("adr_class", cleanAdrClass)
                    if (cleanAdrPacking != null) put("adr_packing_group", cleanAdrPacking)
                    put("adr_notes", adrNotes.trim())
                    put("seal_numbers", sealNumbers.trim())
                    put("updated_at", now)
                })
                enqueueOutbox(db, ENTITY_DELIVERY, id, OP_UPSERT, now)
                val slotPart = if (cleanRamp != null && slotStartTime != null) " • slot $cleanRamp (${formatSlotRange(slotStartTime, slotEndTime)})" else ""
                val bookPart = bookingRef.trim().takeIf { it.isNotBlank() }?.let { " • Booking:$it" }.orEmpty()
                writeAudit(db, id, null, "DELIVERY_CREATED", "Utworzono przesyłkę $ref / ${kind.name}$bookPart (plan: $plannedUnits szt., lokacja: ${alley.trim()}$slotPart)$bySuffix", now)

                // Auto-link any active unlinked transport already on site matching reference / booking / HBL
                val cleanBooking = bookingRef.trim()
                val cleanHbl = fileHbl.trim()
                val matchingTransports = db.rawQuery(
                    "SELECT $TRANSPORT_SELECT_COLS FROM gate_drivers WHERE status IN (?,?,?) AND (delivery_id IS NULL OR delivery_id='')",
                    arrayOf(
                        GateTransportStatus.CHECKED_IN.name,
                        GateTransportStatus.AT_RAMP.name,
                        GateTransportStatus.BLOCKED.name
                    )
                ).use { c ->
                    buildList {
                        while (c.moveToNext()) {
                            val v = c.toGateTransportVisit()
                            val tRef = v.referenceNumber.trim()
                            if (tRef.isNotBlank() && (
                                    tRef.equals(ref, ignoreCase = true) ||
                                        (cleanBooking.isNotBlank() && tRef.equals(cleanBooking, ignoreCase = true)) ||
                                        (cleanHbl.isNotBlank() && tRef.equals(cleanHbl, ignoreCase = true))
                                    )
                            ) {
                                add(v)
                            }
                        }
                    }
                }
                matchingTransports.forEach { visit ->
                    val tRamp = extractRampFromTransportNotes(visit.notes)
                    var updatedNotes = visit.notes
                    if (visit.status == GateTransportStatus.AT_RAMP) {
                        if (tRamp != null && effectiveRamp == null) {
                            effectiveRamp = tRamp
                            effectiveArrivedAt = now
                        } else if (effectiveRamp != null && tRamp == null) {
                            updatedNotes = visit.notes
                                .split(" • ")
                                .filterNot { it.startsWith("Rampa:") }
                                .plus("Rampa: $effectiveRamp")
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                            effectiveArrivedAt = now
                        } else if (effectiveRamp != null && tRamp.equals(effectiveRamp, ignoreCase = true)) {
                            effectiveArrivedAt = now
                        }
                    }
                    db.update(
                        "gate_drivers",
                        ContentValues().apply {
                            put("delivery_id", id)
                            put("notes", updatedNotes)
                            put("updated_at", now)
                        },
                        "id=?",
                        arrayOf(visit.id)
                    )
                    enqueueOutbox(db, ENTITY_TRANSPORT, visit.id, OP_UPSERT, now)
                    writeAudit(
                        db,
                        id,
                        null,
                        "TRANSPORT_LINKED",
                        "Auto-powiązano obecny pojazd ${visit.licensePlate} (${visit.carrier}) z dostawą $ref$bySuffix",
                        now
                    )
                }
                if (effectiveArrivedAt != null && effectiveRamp != null) {
                    db.update(
                        "gate_deliveries",
                        ContentValues().apply {
                            put("ramp", effectiveRamp)
                            put("arrival_at", effectiveArrivedAt)
                            put("updated_at", now)
                        },
                        "id=?",
                        arrayOf(id)
                    )
                    writeAudit(
                        db,
                        id,
                        null,
                        "ARRIVAL_CONFIRMED",
                        "Auto-potwierdzono przyjazd dostawy $ref (Rampa: $effectiveRamp) po powiązanym transporcie$bySuffix",
                        now
                    )
                }

                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
            GateResult.Success(
                GateDelivery(
                    id = id,
                    reference = ref,
                    kind = kind,
                    supplier = supplier.trim(),
                    plannedUnits = plannedUnits,
                    grossWeightKg = grossWeightKg,
                    alley = alley.trim(),
                    notes = notes.trim(),
                    createdAt = now,
                    ramp = effectiveRamp,
                    arrivedAt = effectiveArrivedAt,
                    plannedAt = effectivePlannedAt,
                    slotStartTime = slotStartTime,
                    slotEndTime = slotEndTime,
                    updatedAt = now,
                    principal = principal.trim(),
                    bookingRef = bookingRef.trim(),
                    fileHbl = fileHbl.trim(),
                    shipper = shipper.trim(),
                    consignee = consignee.trim(),
                    etd = etd.trim(),
                    originKind = cleanOrigin,
                    adrUnCode = cleanUn,
                    adrClass = cleanAdrClass,
                    adrPackingGroup = cleanAdrPacking,
                    adrNotes = adrNotes.trim(),
                    sealNumbers = sealNumbers.trim()
                )
            )
        } catch (_: Exception) {
            GateResult.Error("Nie udało się zapisać dostawy. Sprawdź referencję.")
        }
    }

    @Synchronized
    fun updateDeliveryDossier(
        deliveryId: String,
        principal: String,
        bookingRef: String,
        fileHbl: String,
        shipper: String,
        consignee: String,
        etd: String,
        originKind: String,
        sealNumbers: String,
        supplier: String,
        plannedUnits: Int,
        grossWeightKg: Double?,
        notes: String,
        operatorName: String = ""
    ): GateResult<GateDelivery> {
        if (plannedUnits < 0) return GateResult.Error("Planowana liczba jednostek nie może być ujemna.")
        if (grossWeightKg != null && grossWeightKg < 0.0) return GateResult.Error("Waga deklarowana nie może być ujemna.")
        val existing = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie znaleziono przesyłki.")
        val cleanOrigin = originKind.trim().uppercase().takeIf { it == "OBCE" || it == "PIERWOTNE" } ?: existing.originKind
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.update(
                "gate_deliveries",
                ContentValues().apply {
                    put("principal", principal.trim().take(160))
                    put("booking_ref", bookingRef.trim().take(100))
                    put("file_hbl", fileHbl.trim().take(100))
                    put("shipper", shipper.trim().take(180))
                    put("consignee", consignee.trim().take(180))
                    put("etd", etd.trim().take(80))
                    put("origin_kind", cleanOrigin)
                    put("seal_numbers", sealNumbers.trim().take(240))
                    put("supplier", supplier.trim().take(160))
                    put("planned_units", plannedUnits)
                    if (grossWeightKg != null) put("gross_weight_kg", grossWeightKg) else putNull("gross_weight_kg")
                    put("notes", notes.trim().take(1000))
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(deliveryId)
            )
            enqueueOutbox(db, ENTITY_DELIVERY, deliveryId, OP_UPSERT, now)
            writeAudit(
                db,
                deliveryId,
                null,
                "DELIVERY_DOSSIER_UPDATED",
                "Zaktualizowano kartotekę przesyłki ${existing.reference} (Booking: ${bookingRef.trim().ifBlank { "—" }}, HBL: ${fileHbl.trim().ifBlank { "—" }})$bySuffix",
                now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        val updated = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie udało się odczytać przesyłki.")
        return GateResult.Success(updated)
    }

    @Synchronized
    fun updateDeliveryAdr(
        deliveryId: String,
        unCode: String?,
        adrClass: String?,
        packingGroup: String?,
        adrNotes: String = "",
        operatorName: String = ""
    ): GateResult<GateDelivery> {
        val existing = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie znaleziono przesyłki.")
        val cleanUn = unCode?.trim()?.filter(Char::isDigit)?.takeIf { it.isNotBlank() }
        if (cleanUn != null && cleanUn.length != 4) {
            return GateResult.Error("Kod UN (ADR) musi składać się z dokładnie 4 cyfr (np. 3481).")
        }
        val cleanClass = if (cleanUn == null) null else adrClass?.trim()?.take(16)?.takeIf { it.isNotBlank() }
        val cleanPacking = if (cleanUn == null) null else packingGroup?.trim()?.uppercase()?.take(16)?.takeIf { it.isNotBlank() }
        val cleanNotes = if (cleanUn == null) "" else adrNotes.trim().take(400)
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.update(
                "gate_deliveries",
                ContentValues().apply {
                    if (cleanUn != null) put("adr_un_code", cleanUn) else putNull("adr_un_code")
                    if (cleanClass != null) put("adr_class", cleanClass) else putNull("adr_class")
                    if (cleanPacking != null) put("adr_packing_group", cleanPacking) else putNull("adr_packing_group")
                    put("adr_notes", cleanNotes)
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(deliveryId)
            )
            enqueueOutbox(db, ENTITY_DELIVERY, deliveryId, OP_UPSERT, now)
            val summary = if (cleanUn != null) "UN:$cleanUn${cleanClass?.let { ", C:$it" }.orEmpty()}${cleanPacking?.let { ", P:$it" }.orEmpty()}" else "wyczyszczono ADR"
            writeAudit(db, deliveryId, null, "DELIVERY_ADR_UPDATED", "Zaktualizowano dane ADR dla ${existing.reference}: $summary$bySuffix", now)
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        val updated = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie udało się odczytać przesyłki.")
        return GateResult.Success(updated)
    }

    @Synchronized
    fun updateDeliveryCir(
        deliveryId: String,
        cirStatus: String?,
        cirNotes: String,
        operatorName: String = ""
    ): GateResult<GateDelivery> {
        val existing = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie znaleziono przesyłki.")
        val cleanStatus = cirStatus?.trim()?.uppercase()?.takeIf { it == "OK" || it == "IRREGULARITY" }
        if (cleanStatus == "IRREGULARITY" && cirNotes.trim().length < 3) {
            return GateResult.Error("W przypadku niezgodności C.I.R. opisz uwagę (minimum 3 znaki).")
        }
        val cleanNotes = if (cleanStatus == null) "" else cirNotes.trim().take(800)
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.update(
                "gate_deliveries",
                ContentValues().apply {
                    if (cleanStatus != null) put("cir_status", cleanStatus) else putNull("cir_status")
                    put("cir_notes", cleanNotes)
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(deliveryId)
            )
            enqueueOutbox(db, ENTITY_DELIVERY, deliveryId, OP_UPSERT, now)
            writeAudit(
                db,
                deliveryId,
                null,
                "DELIVERY_CIR_UPDATED",
                "Uzupełniono raport C.I.R. dla ${existing.reference}: ${cleanStatus ?: "BRAK"}${cleanNotes.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()}$bySuffix",
                now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        val updated = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie udało się odczytać przesyłki.")
        return GateResult.Success(updated)
    }

    @Synchronized
    fun sendDeliveryAdminReport(
        deliveryId: String,
        operatorName: String,
        reportNote: String = ""
    ): GateResult<GateDelivery> {
        val existing = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie znaleziono przesyłki.")
        val cleanOp = operatorName.trim().ifBlank { "Operator" }.take(120)
        val now = System.currentTimeMillis()
        val mergedNotes = if (reportNote.trim().isNotBlank()) {
            listOf(existing.notes.trim(), "Raport: ${reportNote.trim()}").filter { it.isNotBlank() }.joinToString(" • ").take(1000)
        } else {
            existing.notes.take(1000)
        }
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.update(
                "gate_deliveries",
                ContentValues().apply {
                    put("report_sent_at", now)
                    put("report_sent_by", cleanOp)
                    put("notes", mergedNotes)
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(deliveryId)
            )
            enqueueOutbox(db, ENTITY_DELIVERY, deliveryId, OP_UPSERT, now)
            writeAudit(
                db,
                deliveryId,
                null,
                "DELIVERY_ADMIN_REPORT_SENT",
                "Przekazano raport 100% do administracji / klienta dla ${existing.reference} (${existing.actualUnits}/${existing.plannedUnits} szt.) • $cleanOp",
                now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        val updated = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie udało się odczytać przesyłki.")
        return GateResult.Success(updated)
    }

    @Synchronized
    fun relocateDeliveryAndUnits(
        deliveryId: String,
        newLocation: String,
        applyToStagingUnits: Boolean = true,
        operatorName: String = ""
    ): GateResult<GateDelivery> {
        val cleanLoc = newLocation.trim().uppercase().take(80)
        if (cleanLoc.isBlank()) return GateResult.Error("Wybierz lub wpisz nową lokację magazynową (np. ML-10).")
        val existing = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie znaleziono przesyłki.")
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.update(
                "gate_deliveries",
                ContentValues().apply {
                    put("alley", cleanLoc)
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(deliveryId)
            )
            enqueueOutbox(db, ENTITY_DELIVERY, deliveryId, OP_UPSERT, now)

            var movedUnitsCount = 0
            if (applyToStagingUnits) {
                val unitIds = db.rawQuery(
                    "SELECT id FROM gate_units WHERE delivery_id=? AND state=?",
                    arrayOf(deliveryId, GateUnitState.IN_STAGING.name)
                ).use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0)) }
                }
                unitIds.forEach { uId ->
                    db.update(
                        "gate_units",
                        ContentValues().apply {
                            put("location", cleanLoc)
                            put("updated_at", now)
                        },
                        "id=?",
                        arrayOf(uId)
                    )
                    enqueueOutbox(db, ENTITY_UNIT, uId, OP_UPSERT, now)
                }
                movedUnitsCount = unitIds.size
            }
            writeAudit(
                db,
                deliveryId,
                null,
                "DELIVERY_RELOCATED",
                "Zmieniono lokację przesyłki ${existing.reference} z ${existing.alley} na $cleanLoc (przemieszczone palety: $movedUnitsCount)$bySuffix",
                now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        val updated = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie udało się odczytać przesyłki.")
        return GateResult.Success(updated)
    }

    @Synchronized
    fun updateUnitSealAndLocation(
        unitId: String,
        sealNumber: String?,
        location: String,
        packageCount: Int,
        grossWeightKg: Double?,
        origin: String,
        operatorName: String = ""
    ): GateResult<GateUnit> {
        if (packageCount < 0) return GateResult.Error("Ilość opakowań nie może być ujemna.")
        if (grossWeightKg != null && grossWeightKg < 0.0) return GateResult.Error("Waga rzeczywista nie może być ujemna.")
        val existing = getUnitById(unitId) ?: return GateResult.Error("Nie znaleziono jednostki.")
        val cleanSeal = sealNumber?.trim()?.take(80)?.takeIf { it.isNotBlank() }
        val cleanLocation = location.trim().uppercase().take(80)
        val cleanOrigin = origin.trim().uppercase().takeIf { it == "OBCE" || it == "PIERWOTNE" } ?: existing.origin
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.update(
                "gate_units",
                ContentValues().apply {
                    if (cleanSeal != null) put("seal_number", cleanSeal) else putNull("seal_number")
                    put("location", cleanLocation)
                    put("package_count", packageCount)
                    if (grossWeightKg != null) put("gross_weight_kg", grossWeightKg) else putNull("gross_weight_kg")
                    put("origin", cleanOrigin)
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(unitId)
            )
            enqueueOutbox(db, ENTITY_UNIT, unitId, OP_UPSERT, now)
            writeAudit(
                db,
                existing.deliveryId,
                existing.externalCode,
                "UNIT_SEAL_UPDATED",
                "Zaktualizowano paletę ${existing.externalCode} (Plomba: ${cleanSeal ?: "brak"}, Lokacja: ${cleanLocation.ifBlank { "—" }})$bySuffix",
                now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        val updated = getUnitById(unitId) ?: return GateResult.Error("Nie udało się odczytać jednostki.")
        return GateResult.Success(updated)
    }

    @Synchronized
    fun assignDeliverySlot(
        deliveryId: String,
        ramp: String,
        slotStartTime: Long,
        slotEndTime: Long,
        operatorName: String = ""
    ): GateResult<GateDelivery> {
        val cleanRamp = ramp.trim()
        if (cleanRamp.isBlank()) return GateResult.Error("Wybierz rampę dla okna czasowego.")
        if (slotEndTime <= slotStartTime) return GateResult.Error("Nieprawidłowy przedział czasu slotu.")
        val db = writableDatabase
        val existing = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie znaleziono dostawy.")
        if (existing.closedAt != null) return GateResult.Error("Dostawa jest już zamknięta.")
        val conflictRef = findRampSlotConflict(db, cleanRamp, slotStartTime, slotEndTime, excludeDeliveryId = deliveryId)
        if (conflictRef != null) {
            return GateResult.Error("Konflikt slotu: rampa $cleanRamp zajęta przez $conflictRef.")
        }
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        db.beginTransaction()
        try {
            db.update(
                "gate_deliveries",
                ContentValues().apply {
                    put("ramp", cleanRamp)
                    put("slot_start_time", slotStartTime)
                    put("slot_end_time", slotEndTime)
                    if (existing.plannedAt == null) put("planned_at", slotStartTime)
                    put("updated_at", now)
                },
                "id=? AND closed_at IS NULL",
                arrayOf(deliveryId)
            )
            enqueueOutbox(db, ENTITY_DELIVERY, deliveryId, OP_UPSERT, now)
            writeAudit(
                db,
                deliveryId,
                null,
                "DELIVERY_SLOT_ASSIGNED",
                "Zarezerwowano slot ${formatSlotRange(slotStartTime, slotEndTime)} na rampie $cleanRamp dla ${existing.reference}$bySuffix",
                now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        val updated = getDeliveryById(deliveryId) ?: return GateResult.Error("Nie udało się odczytać zaktualizowanej dostawy.")
        return GateResult.Success(updated)
    }

    @Synchronized
    fun closeDelivery(deliveryId: String, closedBy: String = ""): GateResult<GateDelivery> {
        val db = writableDatabase
        val row = db.rawQuery(
            "SELECT reference,planned_units,arrival_at,closed_at,(SELECT COUNT(*) FROM gate_units WHERE delivery_id=gate_deliveries.id) FROM gate_deliveries WHERE id=?",
            arrayOf(deliveryId)
        ).use { c ->
            if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono dostawy.")
            if (!c.isNull(3)) return GateResult.Error("Dostawa jest już zamknięta.")
            if (c.isNull(2)) return GateResult.Error("Przed zamknięciem potwierdź przyjazd i przypisz rampę.")
            Triple(c.getString(0), c.getInt(1), c.getInt(4))
        }
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            val changed = db.update(
                "gate_deliveries",
                ContentValues().apply {
                    put("closed_at", now)
                    put("updated_at", now)
                },
                "id=? AND closed_at IS NULL",
                arrayOf(deliveryId)
            )
            if (changed != 1) return GateResult.Error("Nie udało się zamknąć dostawy.")
            enqueueOutbox(db, ENTITY_DELIVERY, deliveryId, OP_UPSERT, now)
            val bySuffix = closedBy.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
            writeAudit(
                db,
                deliveryId,
                null,
                "DELIVERY_CLOSED",
                "Zamknięto dostawę ${row.first} (przyjęto ${row.third} / plan ${row.second} szt.)$bySuffix",
                now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        val updated = getDeliveryById(deliveryId)
            ?: return GateResult.Error("Nie udało się odczytać zamkniętej dostawy.")
        return GateResult.Success(updated)
    }

    @Synchronized
    fun addUnit(
        deliveryId: String,
        scannedExternalCode: String,
        unitType: String,
        lengthCm: Double?,
        widthCm: Double?,
        heightCm: Double?,
        operatorName: String = "",
        origin: String = "OBCE",
        packageCount: Int = 1,
        grossWeightKg: Double? = null,
        location: String = "",
        sealNumber: String? = null
    ): GateResult<GateUnit> {
        val code = scannedExternalCode.trim()
        if (code.isBlank()) return GateResult.Error("Zeskanuj istniejący kod E-Bramy.")
        if (unitType.isBlank()) return GateResult.Error("Podaj typ jednostki.")
        if (listOf(lengthCm, widthCm, heightCm).any { it != null && it <= 0.0 }) {
            return GateResult.Error("Wymiary muszą być większe od zera.")
        }
        if (packageCount < 0) return GateResult.Error("Ilość opakowań nie może być ujemna.")
        if (grossWeightKg != null && grossWeightKg < 0.0) return GateResult.Error("Waga rzeczywista nie może być ujemna.")
        val cleanOrigin = origin.trim().uppercase().takeIf { it == "OBCE" || it == "PIERWOTNE" } ?: "OBCE"
        val cleanSeal = sealNumber?.trim()?.take(80)?.takeIf { it.isNotBlank() }
        val cleanCreator = operatorName.trim().take(120)
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val bySuffix = cleanCreator.takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        return try {
            val db = writableDatabase
            var effectiveLoc = location.trim().uppercase().take(80)
            db.beginTransaction()
            try {
                val row = db.rawQuery(
                    "SELECT closed_at,arrival_at,alley FROM gate_deliveries WHERE id=?",
                    arrayOf(deliveryId)
                ).use { c ->
                    if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono dostawy.")
                    if (!c.isNull(0)) return GateResult.Error("Dostawa jest zamknięta.")
                    (!c.isNull(1)) to c.getString(2)
                }
                if (!row.first) return GateResult.Error("Najpierw potwierdź przyjazd i przypisz rampę.")
                if (effectiveLoc.isBlank()) {
                    effectiveLoc = row.second.trim().uppercase().take(80)
                }
                db.insertOrThrow("gate_units", null, ContentValues().apply {
                    put("id", id)
                    put("delivery_id", deliveryId)
                    put("external_code", code)
                    put("unit_type", unitType.trim())
                    if (lengthCm != null) put("length_cm", lengthCm)
                    if (widthCm != null) put("width_cm", widthCm)
                    if (heightCm != null) put("height_cm", heightCm)
                    put("state", GateUnitState.IN_STAGING.name)
                    put("created_at", now)
                    put("origin", cleanOrigin)
                    put("package_count", packageCount)
                    if (grossWeightKg != null) put("gross_weight_kg", grossWeightKg)
                    put("location", effectiveLoc)
                    if (cleanSeal != null) put("seal_number", cleanSeal)
                    put("created_by", cleanCreator)
                    put("updated_at", now)
                })
                enqueueOutbox(db, ENTITY_UNIT, id, OP_UPSERT, now)
                writeAudit(db, deliveryId, code, "UNIT_REGISTERED", "Zarejestrowano jednostkę $code (${unitType.trim()}, lokacja: ${effectiveLoc.ifBlank { "—" }})$bySuffix", now)
                db.setTransactionSuccessful()
            } finally {
                if (db.inTransaction()) db.endTransaction()
            }
            GateResult.Success(
                GateUnit(
                    id = id,
                    deliveryId = deliveryId,
                    externalCode = code,
                    unitType = unitType.trim(),
                    lengthCm = lengthCm,
                    widthCm = widthCm,
                    heightCm = heightCm,
                    state = GateUnitState.IN_STAGING,
                    dispatchId = null,
                    createdAt = now,
                    blockedReason = null,
                    blockedAt = null,
                    updatedAt = now,
                    origin = cleanOrigin,
                    packageCount = packageCount,
                    grossWeightKg = grossWeightKg,
                    location = effectiveLoc,
                    sealNumber = cleanSeal.orEmpty(),
                    createdBy = cleanCreator
                )
            )
        } catch (_: android.database.sqlite.SQLiteConstraintException) {
            GateResult.Error("Kod E-Bramy jest już zarejestrowany. Duplikat odrzucony.")
        } catch (_: Exception) {
            GateResult.Error("Nie udało się zapisać jednostki.")
        }
    }

    @Synchronized
    fun removeStagingUnit(unitId: String, operatorName: String = ""): GateResult<Boolean> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            val info = db.rawQuery(
                """SELECT u.delivery_id, u.external_code, u.state, u.dispatch_id, d.closed_at
                   FROM gate_units u JOIN gate_deliveries d ON d.id=u.delivery_id
                   WHERE u.id=?""",
                arrayOf(unitId)
            ).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono jednostki.")
                if (!c.isNull(4)) return GateResult.Error("Dostawa jest już zamknięta — nie można usunąć jednostki.")
                if (c.getString(2) != GateUnitState.IN_STAGING.name || !c.isNull(3)) {
                    return GateResult.Error("Jednostka jest przypisana do wydania lub zablokowana.")
                }
                c.getString(0) to c.getString(1)
            }
            val deleted = db.delete("gate_units", "id=? AND state=? AND dispatch_id IS NULL", arrayOf(unitId, GateUnitState.IN_STAGING.name))
            if (deleted != 1) return GateResult.Error("Nie udało się usunąć jednostki.")
            enqueueOutbox(db, ENTITY_UNIT, unitId, OP_DELETE, now)
            val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
            writeAudit(db, info.first, info.second, "UNIT_REMOVED", "Usunięto błędnie zeskanowaną jednostkę ${info.second}$bySuffix", now)
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return GateResult.Success(true)
    }

    @Synchronized
    fun deleteUnit(unitId: String, allowForce: Boolean = false, operatorName: String = ""): GateResult<GateUnit> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        var deletedUnit: GateUnit? = null
        db.beginTransaction()
        try {
            val unit = db.rawQuery(
                "SELECT $UNIT_SELECT_COLS FROM gate_units WHERE id=?",
                arrayOf(unitId)
            ).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono jednostki.")
                c.toGateUnit()
            }
            if (!allowForce && unit.state != GateUnitState.IN_STAGING && unit.state != GateUnitState.BLOCKED) {
                return GateResult.Error("Jednostka jest przypisana do wydania lub załadowana. Potwierdź wymuszone usunięcie.")
            }
            val linkedDispatchIds = db.rawQuery(
                "SELECT dispatch_id FROM gate_dispatch_units WHERE unit_id=?",
                arrayOf(unitId)
            ).use { c ->
                buildList {
                    while (c.moveToNext()) add(c.getString(0))
                    unit.dispatchId?.takeIf { it.isNotBlank() }?.let { add(it) }
                }.distinct()
            }
            if (linkedDispatchIds.isNotEmpty()) {
                db.delete("gate_dispatch_units", "unit_id=?", arrayOf(unitId))
                linkedDispatchIds.forEach { dispId ->
                    enqueueOutbox(db, ENTITY_DISPATCH_UNIT, assignmentDocId(dispId, unitId), OP_DELETE, now)
                    db.update(
                        "gate_dispatches",
                        ContentValues().apply { put("updated_at", now) },
                        "id=?",
                        arrayOf(dispId)
                    )
                    enqueueOutbox(db, ENTITY_DISPATCH, dispId, OP_UPSERT, now)
                }
            }
            val deleted = db.delete("gate_units", "id=?", arrayOf(unitId))
            if (deleted != 1) return GateResult.Error("Nie udało się usunąć jednostki.")
            enqueueOutbox(db, ENTITY_UNIT, unitId, OP_DELETE, now)
            db.update(
                "gate_deliveries",
                ContentValues().apply { put("updated_at", now) },
                "id=?",
                arrayOf(unit.deliveryId)
            )
            enqueueOutbox(db, ENTITY_DELIVERY, unit.deliveryId, OP_UPSERT, now)
            writeAudit(
                db,
                unit.deliveryId,
                unit.externalCode,
                "UNIT_DELETED",
                "Usunięto jednostkę ${unit.externalCode} (status: ${unit.state.name})$bySuffix",
                now
            )
            deletedUnit = unit
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return deletedUnit.let { GateResult.Success(it) }
    }

    @Synchronized
    fun deleteDelivery(deliveryId: String, operatorName: String = ""): GateResult<GateDeletedDeliverySummary> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        var summary: GateDeletedDeliverySummary? = null
        db.beginTransaction()
        try {
            val delivery = db.rawQuery(
                "SELECT $DELIVERY_SELECT_COLS_ALIASED FROM gate_deliveries d WHERE d.id=?",
                arrayOf(deliveryId)
            ).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono dostawy / importu.")
                c.toGateDelivery()
            }
            val unitIds = db.rawQuery(
                "SELECT id FROM gate_units WHERE delivery_id=?",
                arrayOf(deliveryId)
            ).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }
            val photos = db.rawQuery(
                "SELECT $PHOTO_SELECT_COLS FROM gate_photos WHERE delivery_id=?",
                arrayOf(deliveryId)
            ).use { c ->
                buildList { while (c.moveToNext()) add(c.toGatePhoto()) }
            }
            val dispatchLinks = db.rawQuery(
                "SELECT dispatch_id, unit_id FROM gate_dispatch_units WHERE unit_id IN (SELECT id FROM gate_units WHERE delivery_id=?)",
                arrayOf(deliveryId)
            ).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0) to c.getString(1)) }
            }
            val linkedDriverIds = db.rawQuery(
                "SELECT id FROM gate_drivers WHERE delivery_id=?",
                arrayOf(deliveryId)
            ).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }

            // Delete children before parents to preserve FK integrity
            val affectedDispatchIds = dispatchLinks.map { it.first }.distinct()
            if (dispatchLinks.isNotEmpty()) {
                db.execSQL(
                    "DELETE FROM gate_dispatch_units WHERE unit_id IN (SELECT id FROM gate_units WHERE delivery_id=?)",
                    arrayOf<Any>(deliveryId)
                )
                dispatchLinks.forEach { (dispId, uId) ->
                    enqueueOutbox(db, ENTITY_DISPATCH_UNIT, assignmentDocId(dispId, uId), OP_DELETE, now)
                }
                affectedDispatchIds.forEach { dispId ->
                    db.update(
                        "gate_dispatches",
                        ContentValues().apply { put("updated_at", now) },
                        "id=?",
                        arrayOf(dispId)
                    )
                    enqueueOutbox(db, ENTITY_DISPATCH, dispId, OP_UPSERT, now)
                }
            }

            if (linkedDriverIds.isNotEmpty()) {
                db.update(
                    "gate_drivers",
                    ContentValues().apply {
                        putNull("delivery_id")
                        put("updated_at", now)
                    },
                    "delivery_id=?",
                    arrayOf(deliveryId)
                )
                linkedDriverIds.forEach { drvId ->
                    enqueueOutbox(db, ENTITY_TRANSPORT, drvId, OP_UPSERT, now)
                }
            }

            if (unitIds.isNotEmpty()) {
                db.delete("gate_units", "delivery_id=?", arrayOf(deliveryId))
                unitIds.forEach { uid -> enqueueOutbox(db, ENTITY_UNIT, uid, OP_DELETE, now) }
            }
            if (photos.isNotEmpty()) {
                db.delete("gate_photos", "delivery_id=?", arrayOf(deliveryId))
                photos.forEach { photo -> enqueueOutbox(db, ENTITY_PHOTO, photo.id, OP_DELETE, now) }
            }

            val deleted = db.delete("gate_deliveries", "id=?", arrayOf(deliveryId))
            if (deleted != 1) return GateResult.Error("Nie udało się usunąć dostawy.")
            enqueueOutbox(db, ENTITY_DELIVERY, deliveryId, OP_DELETE, now)

            val kindLabel = if (delivery.kind == GateDeliveryKind.IMPORT) "import" else "dostawę"
            writeAudit(
                db,
                null,
                null,
                "DELIVERY_DELETED",
                "Usunięto $kindLabel ${delivery.reference} (jednostek: ${unitIds.size}, zdjęć: ${photos.size})$bySuffix",
                now
            )
            summary = GateDeletedDeliverySummary(
                delivery = delivery,
                deletedUnitsCount = unitIds.size,
                deletedPhotos = photos,
                updatedDispatchesCount = affectedDispatchIds.size
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return summary.let { GateResult.Success(it) }
    }

    @Synchronized
    fun blockUnit(unitId: String, reason: String, operatorName: String = ""): GateResult<GateUnit> {
        val cleanReason = reason.trim()
        if (cleanReason.length < 3) return GateResult.Error("Podaj powód blokady (minimum 3 znaki).")
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        var resultUnit: GateUnit? = null
        db.beginTransaction()
        try {
            val unit = db.rawQuery(
                "SELECT $UNIT_SELECT_COLS FROM gate_units WHERE id=?",
                arrayOf(unitId)
            ).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono jednostki.")
                c.toGateUnit()
            }
            if (unit.state == GateUnitState.LOADED) {
                return GateResult.Error("Nie można zablokować jednostki już załadowanej.")
            }
            if (unit.state == GateUnitState.BLOCKED) {
                return GateResult.Error("Jednostka jest już zablokowana.")
            }
            val currentDispatchId = unit.dispatchId
            if (!currentDispatchId.isNullOrBlank()) {
                val dispatchCompleted = db.rawQuery(
                    "SELECT completed_at FROM gate_dispatches WHERE id=?",
                    arrayOf(currentDispatchId)
                ).use { c -> c.moveToFirst() && !c.isNull(0) }
                if (dispatchCompleted) {
                    return GateResult.Error("Jednostka należy do zamkniętego wydania.")
                }
                db.delete("gate_dispatch_units", "dispatch_id=? AND unit_id=?", arrayOf(currentDispatchId, unitId))
                db.update(
                    "gate_dispatches",
                    ContentValues().apply { put("updated_at", now) },
                    "id=?",
                    arrayOf(currentDispatchId)
                )
                enqueueOutbox(db, ENTITY_DISPATCH_UNIT, assignmentDocId(currentDispatchId, unitId), OP_DELETE, now)
                enqueueOutbox(db, ENTITY_DISPATCH, currentDispatchId, OP_UPSERT, now)
            }
            val updatedRows = db.update(
                "gate_units",
                ContentValues().apply {
                    put("state", GateUnitState.BLOCKED.name)
                    putNull("dispatch_id")
                    put("blocked_reason", cleanReason)
                    put("blocked_at", now)
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(unitId)
            )
            if (updatedRows != 1) return GateResult.Error("Nie udało się zablokować jednostki.")
            enqueueOutbox(db, ENTITY_UNIT, unitId, OP_UPSERT, now)
            writeAudit(
                db,
                unit.deliveryId,
                unit.externalCode,
                "UNIT_BLOCKED",
                "Zablokowano jednostkę ${unit.externalCode}. Powód: $cleanReason$bySuffix",
                now
            )
            resultUnit = unit.copy(
                state = GateUnitState.BLOCKED,
                dispatchId = null,
                blockedReason = cleanReason,
                blockedAt = now,
                updatedAt = now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return resultUnit.let { GateResult.Success(it) }
    }

    @Synchronized
    fun unblockUnit(unitId: String, note: String = "", operatorName: String = ""): GateResult<GateUnit> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        var resultUnit: GateUnit? = null
        db.beginTransaction()
        try {
            val unit = db.rawQuery(
                "SELECT $UNIT_SELECT_COLS FROM gate_units WHERE id=?",
                arrayOf(unitId)
            ).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono jednostki.")
                c.toGateUnit()
            }
            if (unit.state != GateUnitState.BLOCKED) {
                return GateResult.Error("Jednostka nie jest zablokowana.")
            }
            val updatedRows = db.update(
                "gate_units",
                ContentValues().apply {
                    put("state", GateUnitState.IN_STAGING.name)
                    putNull("dispatch_id")
                    putNull("blocked_reason")
                    putNull("blocked_at")
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(unitId)
            )
            if (updatedRows != 1) return GateResult.Error("Nie udało się odblokować jednostki.")
            enqueueOutbox(db, ENTITY_UNIT, unitId, OP_UPSERT, now)
            val notePart = note.trim().takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
            writeAudit(
                db,
                unit.deliveryId,
                unit.externalCode,
                "UNIT_UNBLOCKED",
                "Odblokowano jednostkę ${unit.externalCode} do strefy$notePart$bySuffix",
                now
            )
            resultUnit = unit.copy(
                state = GateUnitState.IN_STAGING,
                dispatchId = null,
                blockedReason = null,
                blockedAt = null,
                updatedAt = now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return resultUnit.let { GateResult.Success(it) }
    }

    fun listDeliveries(): List<GateDelivery> {
        val result = mutableListOf<GateDelivery>()
        readableDatabase.rawQuery(
            "SELECT $DELIVERY_SELECT_COLS_ALIASED FROM gate_deliveries d ORDER BY d.created_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) result += c.toGateDelivery()
        }
        return result
    }

    fun getDeliveryById(deliveryId: String): GateDelivery? {
        return readableDatabase.rawQuery(
            "SELECT $DELIVERY_SELECT_COLS_ALIASED FROM gate_deliveries d WHERE d.id=?",
            arrayOf(deliveryId)
        ).use { c -> if (c.moveToFirst()) c.toGateDelivery() else null }
    }

    fun listUnits(deliveryId: String): List<GateUnit> {
        val result = mutableListOf<GateUnit>()
        readableDatabase.rawQuery(
            "SELECT $UNIT_SELECT_COLS FROM gate_units WHERE delivery_id=? ORDER BY created_at DESC",
            arrayOf(deliveryId)
        ).use { c ->
            while (c.moveToNext()) result += c.toGateUnit()
        }
        return result
    }

    fun getUnitById(unitId: String): GateUnit? {
        return readableDatabase.rawQuery(
            "SELECT $UNIT_SELECT_COLS FROM gate_units WHERE id=?",
            arrayOf(unitId)
        ).use { c -> if (c.moveToFirst()) c.toGateUnit() else null }
    }

    fun listAllUnits(limit: Int = 500): List<GateUnit> {
        val result = mutableListOf<GateUnit>()
        readableDatabase.rawQuery(
            "SELECT $UNIT_SELECT_COLS FROM gate_units ORDER BY created_at DESC LIMIT ?",
            arrayOf(limit.coerceIn(1, 2000).toString())
        ).use { c ->
            while (c.moveToNext()) result += c.toGateUnit()
        }
        return result
    }

    fun listAvailableStagingUnits(): List<GateUnit> {
        val result = mutableListOf<GateUnit>()
        readableDatabase.rawQuery(
            "SELECT $UNIT_SELECT_COLS FROM gate_units WHERE state=? AND dispatch_id IS NULL ORDER BY created_at ASC",
            arrayOf(GateUnitState.IN_STAGING.name)
        ).use { c ->
            while (c.moveToNext()) result += c.toGateUnit()
        }
        return result
    }

    fun listDispatchUnits(dispatchId: String): List<GateDispatchUnitItem> {
        val result = mutableListOf<GateDispatchUnitItem>()
        readableDatabase.rawQuery(
            """SELECT $UNIT_SELECT_COLS_ALIASED, du.loaded_at
               FROM gate_dispatch_units du
               JOIN gate_units u ON u.id=du.unit_id
               WHERE du.dispatch_id=?
               ORDER BY CASE WHEN du.loaded_at IS NULL THEN 0 ELSE 1 END, u.external_code ASC""",
            arrayOf(dispatchId)
        ).use { c ->
            while (c.moveToNext()) {
                val unit = c.toGateUnit()
                val loadedAt = if (c.isNull(19)) null else c.getLong(19)
                result += GateDispatchUnitItem(unit = unit, loadedAt = loadedAt)
            }
        }
        return result
    }

    fun getDispatchUnitRaw(dispatchId: String, unitId: String): Triple<String, String, Long?>? {
        return readableDatabase.rawQuery(
            "SELECT dispatch_id,unit_id,loaded_at FROM gate_dispatch_units WHERE dispatch_id=? AND unit_id=?",
            arrayOf(dispatchId, unitId)
        ).use { c ->
            if (!c.moveToFirst()) null
            else Triple(c.getString(0), c.getString(1), if (c.isNull(2)) null else c.getLong(2))
        }
    }

    fun getUnitTrace(unitId: String): GateUnitTrace? {
        val row = readableDatabase.rawQuery(
            """SELECT $UNIT_SELECT_COLS_ALIASED,
                      d.reference,d.kind,d.supplier,d.alley,d.ramp,d.arrival_at,
                      disp.reference,disp.vehicle,du.loaded_at,d.planned_at
               FROM gate_units u
               JOIN gate_deliveries d ON d.id=u.delivery_id
               LEFT JOIN gate_dispatches disp ON disp.id=u.dispatch_id
               LEFT JOIN gate_dispatch_units du ON du.unit_id=u.id AND du.dispatch_id=u.dispatch_id
               WHERE u.id=?""",
            arrayOf(unitId)
        ).use { c ->
            if (!c.moveToFirst()) return null
            val unit = c.toGateUnit()
            GateUnitTrace(
                unit = unit,
                deliveryReference = c.getString(19),
                deliveryKind = GateDeliveryKind.valueOf(c.getString(20)),
                supplier = c.getString(21),
                alley = c.getString(22),
                ramp = if (c.isNull(23)) null else c.getString(23),
                arrivedAt = if (c.isNull(24)) null else c.getLong(24),
                dispatchReference = if (c.isNull(25)) null else c.getString(25),
                vehicle = if (c.isNull(26)) null else c.getString(26),
                loadedAt = if (c.isNull(27)) null else c.getLong(27),
                history = emptyList(),
                photos = emptyList(),
                plannedAt = if (c.isNull(28)) null else c.getLong(28)
            )
        }
        val history = readableDatabase.rawQuery(
            "SELECT id,delivery_id,unit_code,action,details,created_at FROM gate_audit WHERE unit_code=? OR delivery_id=? ORDER BY created_at DESC LIMIT 40",
            arrayOf(row.unit.externalCode, row.unit.deliveryId)
        ).use { c ->
            buildList {
                while (c.moveToNext()) {
                    add(
                        GateAuditEvent(
                            c.getString(0),
                            if (c.isNull(1)) null else c.getString(1),
                            if (c.isNull(2)) null else c.getString(2),
                            c.getString(3),
                            c.getString(4),
                            c.getLong(5)
                        )
                    )
                }
            }
        }
        val deliveryPhotos = listDeliveryPhotos(row.unit.deliveryId)
        return row.copy(history = history, photos = deliveryPhotos)
    }

    @Synchronized
    fun createDispatch(
        reference: String,
        vehicle: String,
        carrier: String,
        scannedCodes: List<String>,
        operatorName: String = "",
        ramp: String? = null,
        slotStartTime: Long? = null,
        slotEndTime: Long? = null
    ): GateResult<GateDispatch> {
        val codes = scannedCodes.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        if (reference.isBlank() || vehicle.isBlank()) return GateResult.Error("Numer wydania i pojazd są wymagane.")
        if (codes.isEmpty()) return GateResult.Error("Zeskanuj co najmniej jeden kod E-Bramy.")
        val cleanRamp = ramp?.trim()?.takeIf { it.isNotBlank() }
        if (slotStartTime != null && slotEndTime != null && slotEndTime <= slotStartTime) {
            return GateResult.Error("Koniec okna czasowego musi być późniejszy niż początek.")
        }
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        return try {
            val db = writableDatabase
            if (cleanRamp != null && slotStartTime != null) {
                val effectiveEnd = slotEndTime ?: (slotStartTime + 7_200_000L)
                val conflictRef = findRampSlotConflict(db, cleanRamp, slotStartTime, effectiveEnd)
                if (conflictRef != null) {
                    return GateResult.Error("Rampa $cleanRamp jest zajęta w wybranym oknie ($conflictRef). Wybierz inny termin lub rampę.")
                }
            }
            val dispatchId = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            val cleanRef = reference.trim()
            val cleanVehicle = vehicle.trim()
            var effectiveCarrier = carrier.trim()
            var effectiveRamp = cleanRamp
            db.beginTransaction()
            try {
                val unitIds = mutableListOf<String>()
                val sourceDeliveryIds = linkedSetOf<String>()
                codes.forEach { code ->
                    db.rawQuery("SELECT id,state,dispatch_id,delivery_id FROM gate_units WHERE external_code=?", arrayOf(code)).use { c ->
                        if (!c.moveToFirst()) throw IllegalStateException("Kod $code nie istnieje w rejestrze GATE.")
                        val stateStr = c.getString(1)
                        if (stateStr == GateUnitState.BLOCKED.name) {
                            throw IllegalStateException("Jednostka $code jest ZABLOKOWANA i nie może zostać wydana.")
                        }
                        if (stateStr != GateUnitState.IN_STAGING.name || !c.isNull(2)) {
                            throw IllegalStateException("Kod $code nie jest dostępny do wydania.")
                        }
                        unitIds += c.getString(0)
                        if (!c.isNull(3)) {
                            c.getString(3)?.takeIf { it.isNotBlank() }?.let { sourceDeliveryIds += it }
                        }
                    }
                }
                db.insertOrThrow("gate_dispatches", null, ContentValues().apply {
                    put("id", dispatchId)
                    put("reference", cleanRef)
                    put("vehicle", cleanVehicle)
                    put("driver", effectiveCarrier)
                    put("created_at", now)
                    if (effectiveRamp != null) put("ramp", effectiveRamp)
                    if (slotStartTime != null) put("slot_start_time", slotStartTime)
                    if (slotEndTime != null) put("slot_end_time", slotEndTime)
                    put("updated_at", now)
                })
                enqueueOutbox(db, ENTITY_DISPATCH, dispatchId, OP_UPSERT, now)
                unitIds.forEach { unitId ->
                    db.insertOrThrow("gate_dispatch_units", null, ContentValues().apply {
                        put("dispatch_id", dispatchId)
                        put("unit_id", unitId)
                    })
                    db.update(
                        "gate_units",
                        ContentValues().apply {
                            put("state", GateUnitState.ASSIGNED_TO_LOAD.name)
                            put("dispatch_id", dispatchId)
                            put("updated_at", now)
                        },
                        "id=?",
                        arrayOf(unitId)
                    )
                    enqueueOutbox(db, ENTITY_DISPATCH_UNIT, assignmentDocId(dispatchId, unitId), OP_UPSERT, now)
                    enqueueOutbox(db, ENTITY_UNIT, unitId, OP_UPSERT, now)
                }

                // Auto-link active on-site transports matching normalized vehicle plate, dispatch ref, or source delivery
                val normVehicle = normalizeGateLicensePlate(cleanVehicle)
                val matchingTransports = db.rawQuery(
                    "SELECT $TRANSPORT_SELECT_COLS FROM gate_drivers WHERE status IN (?,?,?) AND (dispatch_id IS NULL OR dispatch_id='')",
                    arrayOf(
                        GateTransportStatus.CHECKED_IN.name,
                        GateTransportStatus.AT_RAMP.name,
                        GateTransportStatus.BLOCKED.name
                    )
                ).use { c ->
                    buildList {
                        while (c.moveToNext()) {
                            val v = c.toGateTransportVisit()
                            val plateMatch = normVehicle.length >= 4 && normalizeGateLicensePlate(v.licensePlate) == normVehicle
                            val refMatch = v.referenceNumber.isNotBlank() && v.referenceNumber.equals(cleanRef, ignoreCase = true)
                            val delMatch = v.deliveryId != null && v.deliveryId in sourceDeliveryIds &&
                                (normVehicle.isBlank() || normalizeGateLicensePlate(v.licensePlate) == normVehicle ||
                                    (effectiveCarrier.isNotBlank() && v.carrier.equals(effectiveCarrier, ignoreCase = true)))
                            if (plateMatch || refMatch || delMatch) {
                                add(v)
                            }
                        }
                    }
                }

                var dispatchRowUpdated = false
                matchingTransports.forEach { visit ->
                    val autoDelId = visit.deliveryId?.takeIf { it.isNotBlank() }
                        ?: sourceDeliveryIds.singleOrNull()
                    var updatedNotes = visit.notes
                    if (visit.status == GateTransportStatus.AT_RAMP) {
                        val tRamp = extractRampFromTransportNotes(visit.notes)
                        if (effectiveRamp == null && tRamp != null) {
                            effectiveRamp = tRamp
                            dispatchRowUpdated = true
                        } else if (effectiveRamp != null && tRamp == null) {
                            updatedNotes = visit.notes
                                .split(" • ")
                                .filterNot { it.startsWith("Rampa:") }
                                .plus("Rampa: $effectiveRamp")
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                        }
                    }
                    if (effectiveCarrier.isBlank() && visit.carrier.isNotBlank()) {
                        effectiveCarrier = visit.carrier
                        dispatchRowUpdated = true
                    }
                    db.update(
                        "gate_drivers",
                        ContentValues().apply {
                            put("dispatch_id", dispatchId)
                            if (visit.deliveryId.isNullOrBlank() && autoDelId != null) {
                                put("delivery_id", autoDelId)
                            }
                            put("notes", updatedNotes)
                            put("updated_at", now)
                        },
                        "id=?",
                        arrayOf(visit.id)
                    )
                    enqueueOutbox(db, ENTITY_TRANSPORT, visit.id, OP_UPSERT, now)
                    writeAudit(
                        db,
                        autoDelId,
                        null,
                        "TRANSPORT_LINKED",
                        "Auto-powiązano transport ${visit.licensePlate} z wydaniem $cleanRef$bySuffix",
                        now
                    )
                }
                if (dispatchRowUpdated) {
                    db.update(
                        "gate_dispatches",
                        ContentValues().apply {
                            if (effectiveRamp != null) put("ramp", effectiveRamp)
                            put("driver", effectiveCarrier)
                            put("updated_at", now)
                        },
                        "id=?",
                        arrayOf(dispatchId)
                    )
                }

                val slotPart = if (effectiveRamp != null && slotStartTime != null) " • slot $effectiveRamp (${formatSlotRange(slotStartTime, slotEndTime)})" else ""
                writeAudit(db, sourceDeliveryIds.firstOrNull(), null, "DISPATCH_CREATED", "Wydanie $cleanRef: ${unitIds.size} jedn., pojazd $cleanVehicle$slotPart$bySuffix", now)
                db.setTransactionSuccessful()
                GateResult.Success(
                    GateDispatch(
                        id = dispatchId,
                        reference = cleanRef,
                        vehicle = cleanVehicle,
                        carrier = effectiveCarrier,
                        createdAt = now,
                        unitCount = unitIds.size,
                        slotStartTime = slotStartTime,
                        slotEndTime = slotEndTime,
                        ramp = effectiveRamp,
                        updatedAt = now
                    )
                )
            } finally {
                if (db.inTransaction()) db.endTransaction()
            }
        } catch (e: Exception) {
            GateResult.Error(e.message ?: "Nie udało się utworzyć wydania.")
        }
    }

    @Synchronized
    fun verifyAndLoadForDispatch(
        dispatchId: String,
        externalCode: String,
        operatorName: String = ""
    ): GateDispatchScanOutcome {
        val code = externalCode.trim()
        if (code.isBlank()) {
            return GateDispatchScanOutcome(
                verdict = GateDispatchScanVerdict.UNKNOWN_CODE,
                scannedCode = code,
                dispatchId = dispatchId,
                message = "Zeskanuj kod E-Bramy."
            )
        }
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        return try {
            val db = writableDatabase

            fun loadProgressSummary(): Triple<Pair<Int, Int>, Double, Double> {
                return db.rawQuery(
                    """SELECT COUNT(*),
                              COALESCE(SUM(CASE WHEN du.loaded_at IS NOT NULL THEN 1 ELSE 0 END), 0),
                              COALESCE(SUM(CASE WHEN du.loaded_at IS NOT NULL THEN COALESCE(u.gross_weight_kg, 0.0) ELSE 0.0 END), 0.0),
                              COALESCE(SUM(COALESCE(u.gross_weight_kg, 0.0)), 0.0)
                       FROM gate_dispatch_units du
                       JOIN gate_units u ON u.id = du.unit_id
                       WHERE du.dispatch_id=?""",
                    arrayOf(dispatchId)
                ).use { c ->
                    if (c.moveToFirst()) {
                        Triple(c.getInt(1) to c.getInt(0), c.getDouble(2), c.getDouble(3))
                    } else {
                        Triple(0 to 0, 0.0, 0.0)
                    }
                }
            }

            val unit = db.rawQuery(
                "SELECT $UNIT_SELECT_COLS FROM gate_units WHERE external_code=?",
                arrayOf(code)
            ).use { c ->
                if (!c.moveToFirst()) null else c.toGateUnit()
            }

            val (countsBefore, loadedKgBefore, totalKgBefore) = loadProgressSummary()

            if (unit == null) {
                return GateDispatchScanOutcome(
                    verdict = GateDispatchScanVerdict.UNKNOWN_CODE,
                    scannedCode = code,
                    dispatchId = dispatchId,
                    message = "Nieznany kod E-Bramy: $code. Brak jednostki w rejestrze KapiKluska Global.",
                    loadedCount = countsBefore.first,
                    totalCount = countsBefore.second,
                    loadedWeightKg = loadedKgBefore,
                    totalWeightKg = totalKgBefore
                )
            }

            if (unit.state == GateUnitState.BLOCKED) {
                return GateDispatchScanOutcome(
                    verdict = GateDispatchScanVerdict.BLOCKED,
                    scannedCode = code,
                    dispatchId = dispatchId,
                    message = "Jednostka $code jest ZABLOKOWANA (kwarantanna)${unit.blockedReason?.let { ": $it" }.orEmpty()}.",
                    unit = unit,
                    loadedCount = countsBefore.first,
                    totalCount = countsBefore.second,
                    loadedWeightKg = loadedKgBefore,
                    totalWeightKg = totalKgBefore
                )
            }

            val assignedDispatchId = unit.dispatchId ?: db.rawQuery(
                "SELECT dispatch_id FROM gate_dispatch_units WHERE unit_id=?",
                arrayOf(unit.id)
            ).use { c -> if (c.moveToFirst()) c.getString(0) else null }

            if (assignedDispatchId == null) {
                val locInfo = unit.location.takeIf { it.isNotBlank() }?.let { " w strefie $it" } ?: " w strefie"
                return GateDispatchScanOutcome(
                    verdict = GateDispatchScanVerdict.UNASSIGNED_IN_STAGING,
                    scannedCode = code,
                    dispatchId = dispatchId,
                    message = "Kod $code znajduje się$locInfo, ale nie jest przypisany do tego załadunku kontenera/TIR.",
                    unit = unit,
                    loadedCount = countsBefore.first,
                    totalCount = countsBefore.second,
                    loadedWeightKg = loadedKgBefore,
                    totalWeightKg = totalKgBefore
                )
            }

            if (assignedDispatchId != dispatchId) {
                var otherRef: String? = null
                var otherVehicle: String? = null
                db.rawQuery(
                    "SELECT reference, vehicle FROM gate_dispatches WHERE id=?",
                    arrayOf(assignedDispatchId)
                ).use { c ->
                    if (c.moveToFirst()) {
                        otherRef = c.getString(0)
                        otherVehicle = c.getString(1)
                    }
                }
                val targetLabel = listOfNotNull(otherRef, otherVehicle?.let { "($it)" }).joinToString(" ").ifBlank { assignedDispatchId }
                return GateDispatchScanOutcome(
                    verdict = GateDispatchScanVerdict.WRONG_DISPATCH,
                    scannedCode = code,
                    dispatchId = dispatchId,
                    message = "BŁĘDNY ZAŁADUNEK! Kod $code przypisano do innego wydania: $targetLabel.",
                    unit = unit,
                    conflictingDispatchRef = otherRef,
                    conflictingVehicle = otherVehicle,
                    loadedCount = countsBefore.first,
                    totalCount = countsBefore.second,
                    loadedWeightKg = loadedKgBefore,
                    totalWeightKg = totalKgBefore
                )
            }

            if (unit.state == GateUnitState.LOADED) {
                return GateDispatchScanOutcome(
                    verdict = GateDispatchScanVerdict.DUPLICATE_LOADED,
                    scannedCode = code,
                    dispatchId = dispatchId,
                    message = "Duplikat: jednostka $code została już załadowana (${countsBefore.first}/${countsBefore.second}).",
                    unit = unit,
                    loadedCount = countsBefore.first,
                    totalCount = countsBefore.second,
                    loadedWeightKg = loadedKgBefore,
                    totalWeightKg = totalKgBefore
                )
            }

            val now = System.currentTimeMillis()
            db.beginTransaction()
            try {
                db.update(
                    "gate_units",
                    ContentValues().apply {
                        put("state", GateUnitState.LOADED.name)
                        put("updated_at", now)
                    },
                    "id=?",
                    arrayOf(unit.id)
                )
                db.update(
                    "gate_dispatch_units",
                    ContentValues().apply { put("loaded_at", now) },
                    "dispatch_id=? AND unit_id=?",
                    arrayOf(dispatchId, unit.id)
                )
                enqueueOutbox(db, ENTITY_UNIT, unit.id, OP_UPSERT, now)
                enqueueOutbox(db, ENTITY_DISPATCH_UNIT, assignmentDocId(dispatchId, unit.id), OP_UPSERT, now)
                writeAudit(db, unit.deliveryId, code, "UNIT_LOADED", "Potwierdzono skan załadunku $code dla wydania $dispatchId$bySuffix", now)
                db.setTransactionSuccessful()
            } finally {
                if (db.inTransaction()) db.endTransaction()
            }
            val updatedUnit = unit.copy(state = GateUnitState.LOADED, updatedAt = now)
            val (countsAfter, loadedKgAfter, totalKgAfter) = loadProgressSummary()
            GateDispatchScanOutcome(
                verdict = GateDispatchScanVerdict.LOADED_OK,
                scannedCode = code,
                dispatchId = dispatchId,
                message = "Potwierdzono załadunek: $code (${countsAfter.first}/${countsAfter.second})",
                unit = updatedUnit,
                loadedCount = countsAfter.first,
                totalCount = countsAfter.second,
                loadedWeightKg = loadedKgAfter,
                totalWeightKg = totalKgAfter
            )
        } catch (_: Exception) {
            GateDispatchScanOutcome(
                verdict = GateDispatchScanVerdict.UNKNOWN_CODE,
                scannedCode = code,
                dispatchId = dispatchId,
                message = "Błąd podczas weryfikacji skanu załadunkowego."
            )
        }
    }

    @Synchronized
    fun scanForDispatch(dispatchId: String, externalCode: String, operatorName: String = ""): GateResult<GateUnit> {
        val outcome = verifyAndLoadForDispatch(dispatchId, externalCode, operatorName)
        return if (outcome.isSuccess && outcome.unit != null) {
            GateResult.Success(outcome.unit)
        } else {
            GateResult.Error(outcome.message)
        }
    }

    @Synchronized
    fun completeDispatch(dispatchId: String, operatorName: String = ""): GateResult<Boolean> {
        val db = writableDatabase
        val counts = db.rawQuery(
            "SELECT COUNT(*),SUM(CASE WHEN loaded_at IS NOT NULL THEN 1 ELSE 0 END) FROM gate_dispatch_units WHERE dispatch_id=?",
            arrayOf(dispatchId)
        ).use { c ->
            if (c.moveToFirst()) c.getInt(0) to c.getInt(1) else 0 to 0
        }
        if (counts.first == 0) return GateResult.Error("Wydanie nie zawiera jednostek.")
        if (counts.first != counts.second) return GateResult.Error("Załadunek niekompletny: ${counts.second}/${counts.first}.")
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        db.beginTransaction()
        try {
            val changed = db.update(
                "gate_dispatches",
                ContentValues().apply {
                    put("completed_at", now)
                    put("updated_at", now)
                },
                "id=? AND completed_at IS NULL",
                arrayOf(dispatchId)
            )
            if (changed != 1) return GateResult.Error("Wydanie jest już zamknięte lub nie istnieje.")
            enqueueOutbox(db, ENTITY_DISPATCH, dispatchId, OP_UPSERT, now)
            writeAudit(db, null, null, "DISPATCH_COMPLETED", "Zamknięto wydanie $dispatchId$bySuffix", now)
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return GateResult.Success(true)
    }

    fun listDispatches(): List<GateDispatch> {
        val result = mutableListOf<GateDispatch>()
        readableDatabase.rawQuery(
            """SELECT d.id,d.reference,d.vehicle,d.driver,d.created_at,d.completed_at,COUNT(du.unit_id),
                      COALESCE(SUM(CASE WHEN du.loaded_at IS NOT NULL THEN 1 ELSE 0 END),0),d.updated_at,
                      d.slot_start_time,d.slot_end_time,d.ramp
               FROM gate_dispatches d LEFT JOIN gate_dispatch_units du ON du.dispatch_id=d.id
               GROUP BY d.id ORDER BY d.created_at DESC""",
            null
        ).use { c ->
            while (c.moveToNext()) result += GateDispatch(
                id = c.getString(0),
                reference = c.getString(1),
                vehicle = c.getString(2),
                carrier = c.getString(3),
                createdAt = c.getLong(4),
                completedAt = if (c.isNull(5)) null else c.getLong(5),
                unitCount = c.getInt(6),
                loadedCount = c.getInt(7),
                slotStartTime = if (c.isNull(9)) null else c.getLong(9),
                slotEndTime = if (c.isNull(10)) null else c.getLong(10),
                ramp = if (c.isNull(11)) null else c.getString(11),
                updatedAt = c.getLong(8)
            )
        }
        return result
    }

    fun getDispatchById(dispatchId: String): GateDispatch? {
        return readableDatabase.rawQuery(
            """SELECT d.id,d.reference,d.vehicle,d.driver,d.created_at,d.completed_at,COUNT(du.unit_id),
                      COALESCE(SUM(CASE WHEN du.loaded_at IS NOT NULL THEN 1 ELSE 0 END),0),d.updated_at,
                      d.slot_start_time,d.slot_end_time,d.ramp
               FROM gate_dispatches d LEFT JOIN gate_dispatch_units du ON du.dispatch_id=d.id
               WHERE d.id=? GROUP BY d.id""",
            arrayOf(dispatchId)
        ).use { c ->
            if (!c.moveToFirst()) null
            else GateDispatch(
                id = c.getString(0),
                reference = c.getString(1),
                vehicle = c.getString(2),
                carrier = c.getString(3),
                createdAt = c.getLong(4),
                completedAt = if (c.isNull(5)) null else c.getLong(5),
                unitCount = c.getInt(6),
                loadedCount = c.getInt(7),
                slotStartTime = if (c.isNull(9)) null else c.getLong(9),
                slotEndTime = if (c.isNull(10)) null else c.getLong(10),
                ramp = if (c.isNull(11)) null else c.getString(11),
                updatedAt = c.getLong(8)
            )
        }
    }

    @Synchronized
    fun deleteDispatch(dispatchId: String, operatorName: String = ""): GateResult<GateDeletedDispatchSummary> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        var summary: GateDeletedDispatchSummary? = null
        db.beginTransaction()
        try {
            val dispatch = db.rawQuery(
                """SELECT d.id,d.reference,d.vehicle,d.driver,d.created_at,d.completed_at,COUNT(du.unit_id),
                          COALESCE(SUM(CASE WHEN du.loaded_at IS NOT NULL THEN 1 ELSE 0 END),0),d.updated_at,
                          d.slot_start_time,d.slot_end_time,d.ramp
                   FROM gate_dispatches d LEFT JOIN gate_dispatch_units du ON du.dispatch_id=d.id
                   WHERE d.id=? GROUP BY d.id""",
                arrayOf(dispatchId)
            ).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono wydania.")
                GateDispatch(
                    id = c.getString(0),
                    reference = c.getString(1),
                    vehicle = c.getString(2),
                    carrier = c.getString(3),
                    createdAt = c.getLong(4),
                    completedAt = if (c.isNull(5)) null else c.getLong(5),
                    unitCount = c.getInt(6),
                    loadedCount = c.getInt(7),
                    slotStartTime = if (c.isNull(9)) null else c.getLong(9),
                    slotEndTime = if (c.isNull(10)) null else c.getLong(10),
                    ramp = if (c.isNull(11)) null else c.getString(11),
                    updatedAt = c.getLong(8)
                )
            }

            val linkedUnitRows = db.rawQuery(
                "SELECT id, state FROM gate_units WHERE dispatch_id=? OR id IN (SELECT unit_id FROM gate_dispatch_units WHERE dispatch_id=?)",
                arrayOf(dispatchId, dispatchId)
            ).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0) to c.getString(1)) }
            }
            val assignedUnitIds = db.rawQuery(
                "SELECT unit_id FROM gate_dispatch_units WHERE dispatch_id=?",
                arrayOf(dispatchId)
            ).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }
            val reopenIds = db.rawQuery(
                "SELECT id FROM gate_dispatch_reopen_history WHERE dispatch_id=?",
                arrayOf(dispatchId)
            ).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }
            val driverIds = db.rawQuery(
                "SELECT id FROM gate_drivers WHERE dispatch_id=?",
                arrayOf(dispatchId)
            ).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }

            if (assignedUnitIds.isNotEmpty()) {
                db.delete("gate_dispatch_units", "dispatch_id=?", arrayOf(dispatchId))
                assignedUnitIds.forEach { uid ->
                    enqueueOutbox(db, ENTITY_DISPATCH_UNIT, assignmentDocId(dispatchId, uid), OP_DELETE, now)
                }
            }

            var restoredCount = 0
            linkedUnitRows.forEach { (uid, stateStr) ->
                val values = ContentValues().apply {
                    putNull("dispatch_id")
                    put("updated_at", now)
                    if (stateStr != GateUnitState.BLOCKED.name) {
                        put("state", GateUnitState.IN_STAGING.name)
                        restoredCount++
                    }
                }
                db.update("gate_units", values, "id=?", arrayOf(uid))
                enqueueOutbox(db, ENTITY_UNIT, uid, OP_UPSERT, now)
            }

            if (reopenIds.isNotEmpty()) {
                db.delete("gate_dispatch_reopen_history", "dispatch_id=?", arrayOf(dispatchId))
                reopenIds.forEach { rid -> enqueueOutbox(db, ENTITY_REOPEN, rid, OP_DELETE, now) }
            }

            if (driverIds.isNotEmpty()) {
                db.update(
                    "gate_drivers",
                    ContentValues().apply {
                        putNull("dispatch_id")
                        put("updated_at", now)
                    },
                    "dispatch_id=?",
                    arrayOf(dispatchId)
                )
                driverIds.forEach { drvId -> enqueueOutbox(db, ENTITY_TRANSPORT, drvId, OP_UPSERT, now) }
            }

            val deleted = db.delete("gate_dispatches", "id=?", arrayOf(dispatchId))
            if (deleted != 1) return GateResult.Error("Nie udało się usunąć wydania.")
            enqueueOutbox(db, ENTITY_DISPATCH, dispatchId, OP_DELETE, now)

            writeAudit(
                db,
                null,
                null,
                "DISPATCH_DELETED",
                "Usunięto wydanie ${dispatch.reference} (${dispatch.vehicle}); przywrócono do strefy: $restoredCount jedn.$bySuffix",
                now
            )
            summary = GateDeletedDispatchSummary(
                dispatch = dispatch,
                restoredUnitsCount = restoredCount,
                removedReopenEventsCount = reopenIds.size
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return summary.let { GateResult.Success(it) }
    }

    @Synchronized
    fun reopenDispatch(dispatchId: String, reason: String, reopenedBy: String): GateResult<GateDispatch> {
        val cleanReason = reason.trim()
        if (cleanReason.length < 8) return GateResult.Error("Podaj konkretny powód (minimum 8 znaków).")
        if (reopenedBy.isBlank()) return GateResult.Error("Brak identyfikacji kierownika.")
        val db = writableDatabase
        return try {
            db.beginTransaction()
            val previousCompletedAt = db.rawQuery(
                "SELECT completed_at FROM gate_dispatches WHERE id=?", arrayOf(dispatchId)
            ).use { c ->
                if (!c.moveToFirst()) throw IllegalStateException("Nie znaleziono wydania.")
                if (c.isNull(0)) throw IllegalStateException("Wydanie nie jest zamknięte.")
                c.getLong(0)
            }
            val now = System.currentTimeMillis()
            val reopenId = UUID.randomUUID().toString()
            db.insertOrThrow("gate_dispatch_reopen_history", null, ContentValues().apply {
                put("id", reopenId)
                put("dispatch_id", dispatchId)
                put("reason", cleanReason)
                put("reopened_by", reopenedBy.trim())
                put("previous_completed_at", previousCompletedAt)
                put("reopened_at", now)
            })
            enqueueOutbox(db, ENTITY_REOPEN, reopenId, OP_UPSERT, now)

            db.update(
                "gate_dispatches",
                ContentValues().apply {
                    putNull("completed_at")
                    put("updated_at", now)
                },
                "id=? AND completed_at IS NOT NULL",
                arrayOf(dispatchId)
            )
            enqueueOutbox(db, ENTITY_DISPATCH, dispatchId, OP_UPSERT, now)

            val affectedUnitIds = db.rawQuery(
                "SELECT unit_id FROM gate_dispatch_units WHERE dispatch_id=?",
                arrayOf(dispatchId)
            ).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }
            db.update("gate_dispatch_units", ContentValues().apply { putNull("loaded_at") }, "dispatch_id=?", arrayOf(dispatchId))
            db.execSQL(
                "UPDATE gate_units SET state=?, updated_at=? WHERE dispatch_id=?",
                arrayOf<Any>(GateUnitState.ASSIGNED_TO_LOAD.name, now, dispatchId)
            )
            affectedUnitIds.forEach { uid ->
                enqueueOutbox(db, ENTITY_DISPATCH_UNIT, assignmentDocId(dispatchId, uid), OP_UPSERT, now)
                enqueueOutbox(db, ENTITY_UNIT, uid, OP_UPSERT, now)
            }
            writeAudit(db, null, null, "DISPATCH_REOPENED", "Kierownik $reopenedBy ponownie otworzył wydanie $dispatchId. Powód: $cleanReason", now)
            db.setTransactionSuccessful()
            GateResult.Success(getDispatchById(dispatchId)!!)
        } catch (e: Exception) {
            GateResult.Error(e.message ?: "Nie udało się ponownie otworzyć wydania.")
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
    }

    fun listRecentDispatchReopenHistory(limit: Int = 50): List<GateDispatchReopenEvent> {
        val result = mutableListOf<GateDispatchReopenEvent>()
        readableDatabase.rawQuery(
            "SELECT id,dispatch_id,reason,reopened_by,previous_completed_at,reopened_at FROM gate_dispatch_reopen_history ORDER BY reopened_at DESC LIMIT ?",
            arrayOf(limit.coerceIn(1, 200).toString())
        ).use { c ->
            while (c.moveToNext()) result += GateDispatchReopenEvent(
                c.getString(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4), c.getLong(5)
            )
        }
        return result
    }

    fun getReopenById(reopenId: String): GateDispatchReopenEvent? {
        return readableDatabase.rawQuery(
            "SELECT id,dispatch_id,reason,reopened_by,previous_completed_at,reopened_at FROM gate_dispatch_reopen_history WHERE id=?",
            arrayOf(reopenId)
        ).use { c ->
            if (!c.moveToFirst()) null
            else GateDispatchReopenEvent(c.getString(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4), c.getLong(5))
        }
    }

    fun listDispatchReopenHistory(dispatchId: String): List<GateDispatchReopenEvent> {
        val result = mutableListOf<GateDispatchReopenEvent>()
        readableDatabase.rawQuery(
            "SELECT id,dispatch_id,reason,reopened_by,previous_completed_at,reopened_at FROM gate_dispatch_reopen_history WHERE dispatch_id=? ORDER BY reopened_at DESC",
            arrayOf(dispatchId)
        ).use { c ->
            while (c.moveToNext()) result += GateDispatchReopenEvent(
                c.getString(0), c.getString(1), c.getString(2), c.getString(3), c.getLong(4), c.getLong(5)
            )
        }
        return result
    }

    @Synchronized
    fun confirmArrival(deliveryId: String, ramp: String, operatorName: String = ""): GateResult<GateDelivery> {
        val cleanRamp = ramp.trim()
        if (cleanRamp.isBlank()) return GateResult.Error("Wpisz numer rampy.")
        val now = System.currentTimeMillis()
        val db = writableDatabase
        db.beginTransaction()
        try {
            val (delRef, delBooking, delHbl) = db.rawQuery(
                "SELECT reference,booking_ref,file_hbl FROM gate_deliveries WHERE id=? AND closed_at IS NULL",
                arrayOf(deliveryId)
            ).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Dostawa nie istnieje albo jest zamknięta.")
                Triple(c.getString(0) ?: "", c.getString(1) ?: "", c.getString(2) ?: "")
            }

            val changed = db.update("gate_deliveries", ContentValues().apply {
                put("ramp", cleanRamp)
                put("arrival_at", now)
                put("updated_at", now)
            }, "id=? AND closed_at IS NULL", arrayOf(deliveryId))
            if (changed != 1) return GateResult.Error("Dostawa nie istnieje albo jest zamknięta.")
            enqueueOutbox(db, ENTITY_DELIVERY, deliveryId, OP_UPSERT, now)
            val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
            writeAudit(db, deliveryId, null, "ARRIVAL_CONFIRMED", "Potwierdzono przyjazd. Rampa: $cleanRamp$bySuffix", now)

            val linkedDispatchIds = db.rawQuery(
                "SELECT DISTINCT dispatch_id FROM gate_units WHERE delivery_id=? AND dispatch_id IS NOT NULL",
                arrayOf(deliveryId)
            ).use { c ->
                buildSet { while (c.moveToNext()) c.getString(0)?.takeIf { it.isNotBlank() }?.let(::add) }
            }.toMutableSet()

            // Auto-link any waiting CHECKED_IN transport linked directly, via shared dispatch, or matching ref/booking/HBL
            val waitingTransports = mutableListOf<GateTransportVisit>()
            db.rawQuery(
                "SELECT $TRANSPORT_SELECT_COLS FROM gate_drivers WHERE status=?",
                arrayOf(GateTransportStatus.CHECKED_IN.name)
            ).use { c ->
                while (c.moveToNext()) {
                    val v = c.toGateTransportVisit()
                    val directMatch = v.deliveryId == deliveryId
                    val dispatchMatch = !v.dispatchId.isNullOrBlank() && v.dispatchId in linkedDispatchIds
                    val refMatch = v.deliveryId.isNullOrBlank() && v.referenceNumber.isNotBlank() && (
                        (delRef.isNotBlank() && v.referenceNumber.equals(delRef, ignoreCase = true)) ||
                            (delBooking.isNotBlank() && v.referenceNumber.equals(delBooking, ignoreCase = true)) ||
                            (delHbl.isNotBlank() && v.referenceNumber.equals(delHbl, ignoreCase = true))
                        )
                    if (directMatch || dispatchMatch || refMatch) {
                        waitingTransports += v
                        v.dispatchId?.takeIf { it.isNotBlank() }?.let { linkedDispatchIds += it }
                    }
                }
            }
            waitingTransports.forEach { visit ->
                val updatedNotes = visit.notes
                    .split(" • ")
                    .filterNot { it.startsWith("Rampa:") }
                    .plus("Rampa: $cleanRamp")
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                db.update(
                    "gate_drivers",
                    ContentValues().apply {
                        put("status", GateTransportStatus.AT_RAMP.name)
                        if (visit.deliveryId.isNullOrBlank()) put("delivery_id", deliveryId)
                        put("notes", updatedNotes)
                        put("updated_at", now)
                    },
                    "id=?",
                    arrayOf(visit.id)
                )
                enqueueOutbox(db, ENTITY_TRANSPORT, visit.id, OP_UPSERT, now)
                writeAudit(
                    db,
                    deliveryId,
                    null,
                    "TRANSPORT_AT_RAMP",
                    "Auto-skierowano pojazd ${visit.licensePlate} na rampę $cleanRamp (powiązany z $delRef)$bySuffix",
                    now
                )
            }

            // Sync missing ramp onto open linked dispatches
            linkedDispatchIds.forEach { dispId ->
                db.rawQuery(
                    "SELECT reference,completed_at,ramp FROM gate_dispatches WHERE id=?",
                    arrayOf(dispId)
                ).use { c ->
                    if (c.moveToFirst()) {
                        val dispRef = c.getString(0) ?: ""
                        val completedAt = if (c.isNull(1)) null else c.getLong(1)
                        val curRamp = if (c.isNull(2)) "" else c.getString(2).orEmpty()
                        if (completedAt == null && curRamp.isBlank()) {
                            db.update(
                                "gate_dispatches",
                                ContentValues().apply {
                                    put("ramp", cleanRamp)
                                    put("updated_at", now)
                                },
                                "id=? AND completed_at IS NULL",
                                arrayOf(dispId)
                            )
                            enqueueOutbox(db, ENTITY_DISPATCH, dispId, OP_UPSERT, now)
                            writeAudit(
                                db,
                                deliveryId,
                                null,
                                "DISPATCH_RAMP_LINKED",
                                "Auto-przypisano rampę $cleanRamp do wydania $dispRef z dostawy $delRef$bySuffix",
                                now
                            )
                        }
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        val d = getDeliveryById(deliveryId)
            ?: return GateResult.Error("Nie udało się odczytać dostawy.")
        return GateResult.Success(d)
    }

    @Synchronized
    fun addDeliveryPhoto(
        deliveryId: String,
        relativePath: String,
        displayName: String,
        operatorName: String = "",
        category: GatePhotoCategory = GatePhotoCategory.OTHER
    ): GateResult<GatePhoto> {
        if (relativePath.isBlank()) return GateResult.Error("Brak ścieżki zdjęcia.")
        val exists = readableDatabase.rawQuery("SELECT closed_at FROM gate_deliveries WHERE id=?", arrayOf(deliveryId)).use { c ->
            if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono dostawy.")
            if (!c.isNull(0)) return GateResult.Error("Dostawa jest zamknięta — nie można dodać zdjęcia.")
            true
        }
        if (!exists) return GateResult.Error("Nie znaleziono dostawy.")
        val photoId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val photo = GatePhoto(
            id = photoId,
            deliveryId = deliveryId,
            relativePath = relativePath,
            displayName = displayName.ifBlank { category.label },
            createdAt = now,
            storagePath = buildGateStoragePath(deliveryId, photoId),
            remoteUrl = null,
            syncStatus = GateSyncStatus.PENDING,
            updatedAt = now,
            category = category
        )
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        return try {
            val db = writableDatabase
            db.beginTransaction()
            try {
                db.insertOrThrow("gate_photos", null, ContentValues().apply {
                    put("id", photo.id)
                    put("delivery_id", deliveryId)
                    put("relative_path", relativePath)
                    put("display_name", photo.displayName)
                    put("created_at", photo.createdAt)
                    put("storage_path", photo.storagePath)
                    put("sync_status", photo.syncStatus.name)
                    put("category", photo.category.name)
                    put("updated_at", now)
                })
                enqueueOutbox(db, ENTITY_PHOTO, photo.id, OP_UPSERT, now)
                writeAudit(db, deliveryId, null, "PHOTO_ADDED", "Dodano dokumentację (${category.label}): ${photo.displayName}$bySuffix", now)
                db.setTransactionSuccessful()
            } finally {
                if (db.inTransaction()) db.endTransaction()
            }
            GateResult.Success(photo)
        } catch (_: Exception) {
            GateResult.Error("Nie udało się zapisać dokumentacji zdjęciowej.")
        }
    }

    @Synchronized
    fun deleteDeliveryPhoto(photoId: String, operatorName: String = ""): GateResult<GatePhoto> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        var removedPhoto: GatePhoto? = null
        db.beginTransaction()
        try {
            val photo = db.rawQuery(
                """SELECT p.id,p.delivery_id,p.relative_path,p.display_name,p.created_at,p.storage_path,p.remote_url,p.sync_status,p.updated_at,p.category,d.closed_at
                   FROM gate_photos p JOIN gate_deliveries d ON d.id=p.delivery_id
                   WHERE p.id=?""",
                arrayOf(photoId)
            ).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono zdjęcia.")
                if (!c.isNull(10)) return GateResult.Error("Dostawa jest zamknięta — nie można usunąć zdjęcia.")
                c.toGatePhoto()
            }
            val deleted = db.delete("gate_photos", "id=?", arrayOf(photoId))
            if (deleted != 1) return GateResult.Error("Nie udało się usunąć zdjęcia.")
            enqueueOutbox(db, ENTITY_PHOTO, photoId, OP_DELETE, now)
            val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
            writeAudit(db, photo.deliveryId, null, "PHOTO_DELETED", "Usunięto dokumentację: ${photo.displayName}$bySuffix", now)
            removedPhoto = photo
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return removedPhoto.let { GateResult.Success(it) }
    }

    fun listDeliveryPhotos(deliveryId: String): List<GatePhoto> {
        val result = mutableListOf<GatePhoto>()
        readableDatabase.rawQuery(
            "SELECT $PHOTO_SELECT_COLS FROM gate_photos WHERE delivery_id=? ORDER BY created_at DESC",
            arrayOf(deliveryId)
        ).use { c ->
            while (c.moveToNext()) result += c.toGatePhoto()
        }
        return result
    }

    fun getPhotoById(photoId: String): GatePhoto? {
        return readableDatabase.rawQuery(
            "SELECT $PHOTO_SELECT_COLS FROM gate_photos WHERE id=?",
            arrayOf(photoId)
        ).use { c -> if (c.moveToFirst()) c.toGatePhoto() else null }
    }

    fun listPhotosByDeliveryMap(): Map<String, List<GatePhoto>> {
        val grouped = linkedMapOf<String, MutableList<GatePhoto>>()
        readableDatabase.rawQuery(
            "SELECT $PHOTO_SELECT_COLS FROM gate_photos ORDER BY created_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                val photo = c.toGatePhoto()
                grouped.getOrPut(photo.deliveryId) { mutableListOf() }.add(photo)
            }
        }
        return grouped
    }

    fun listPendingPhotoUploads(): List<GatePhoto> {
        val result = mutableListOf<GatePhoto>()
        readableDatabase.rawQuery(
            "SELECT $PHOTO_SELECT_COLS FROM gate_photos WHERE sync_status IN ('PENDING','ERROR') ORDER BY created_at ASC",
            null
        ).use { c ->
            while (c.moveToNext()) result += c.toGatePhoto()
        }
        return result
    }

    @Synchronized
    fun updatePhotoSyncState(
        photoId: String,
        syncStatus: GateSyncStatus,
        storagePath: String? = null,
        remoteUrl: String? = null
    ) {
        val now = System.currentTimeMillis()
        writableDatabase.update(
            "gate_photos",
            ContentValues().apply {
                put("sync_status", syncStatus.name)
                if (!storagePath.isNullOrBlank()) put("storage_path", storagePath)
                if (!remoteUrl.isNullOrBlank()) put("remote_url", remoteUrl)
                put("updated_at", now)
            },
            "id=?",
            arrayOf(photoId)
        )
    }

    fun searchUnits(query: String, stateFilter: GateUnitState? = null): List<GateUnit> {
        val term = query.trim()
        val hasQuery = term.isNotBlank()
        if (!hasQuery && stateFilter == null) return listAllUnits(200)

        val whereClauses = mutableListOf<String>()
        val args = mutableListOf<String>()
        if (hasQuery) {
            whereClauses += "(u.external_code LIKE ? OR u.unit_type LIKE ? OR u.location LIKE ? OR u.seal_number LIKE ? OR u.delivery_id IN (SELECT id FROM gate_deliveries WHERE reference LIKE ? OR supplier LIKE ? OR alley LIKE ? OR booking_ref LIKE ? OR file_hbl LIKE ? OR principal LIKE ? OR adr_un_code LIKE ?))"
            repeat(11) { args += "%$term%" }
        }
        if (stateFilter != null) {
            whereClauses += "u.state=?"
            args += stateFilter.name
        }
        val sql = """SELECT $UNIT_SELECT_COLS_ALIASED
                     FROM gate_units u WHERE ${whereClauses.joinToString(" AND ")} ORDER BY u.created_at DESC LIMIT 200"""
        val result = mutableListOf<GateUnit>()
        readableDatabase.rawQuery(sql, args.toTypedArray()).use { c ->
            while (c.moveToNext()) result += c.toGateUnit()
        }
        return result
    }

    fun getStats(): GateStats {
        val db = readableDatabase
        val openDeliveries = db.rawQuery("SELECT COUNT(*) FROM gate_deliveries WHERE closed_at IS NULL", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val closedDeliveries = db.rawQuery("SELECT COUNT(*) FROM gate_deliveries WHERE closed_at IS NOT NULL", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val stagingUnitsList = listAvailableStagingUnits()
        val allStagingCount = db.rawQuery("SELECT COUNT(*) FROM gate_units WHERE state=?", arrayOf(GateUnitState.IN_STAGING.name)).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val blockedUnits = db.rawQuery("SELECT COUNT(*) FROM gate_units WHERE state=?", arrayOf(GateUnitState.BLOCKED.name)).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val openDispatches = db.rawQuery("SELECT COUNT(*) FROM gate_dispatches WHERE completed_at IS NULL", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val totalPhotos = db.rawQuery("SELECT COUNT(*) FROM gate_photos", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val activeTransports = db.rawQuery(
            "SELECT COUNT(*) FROM gate_drivers WHERE status IN (?,?,?)",
            arrayOf(
                GateTransportStatus.CHECKED_IN.name,
                GateTransportStatus.AT_RAMP.name,
                GateTransportStatus.BLOCKED.name
            )
        ).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val pendingSync = db.rawQuery("SELECT COUNT(*) FROM gate_sync_outbox", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }

        val now = System.currentTimeMillis()
        val agingAlerts = stagingUnitsList.count { computeStagingAge(it, now).severity != GateStagingAgeSeverity.NORMAL }
        val delayedDeliveries = listDeliveries()
            .filter { it.closedAt == null }
            .count { d ->
                val sla = computeDeliveryTimeliness(d, now).status
                sla == GateSlaStatus.DELAYED || sla == GateSlaStatus.OVERDUE_WAITING
            }

        return GateStats(
            openDeliveries = openDeliveries,
            closedDeliveries = closedDeliveries,
            stagingUnits = allStagingCount,
            openDispatches = openDispatches,
            totalPhotos = totalPhotos,
            blockedUnits = blockedUnits,
            agingAlertUnits = agingAlerts,
            delayedDeliveries = delayedDeliveries,
            activeTransports = activeTransports,
            pendingSyncCount = pendingSync
        )
    }

    fun getKpiMetrics(nowMillis: Long = System.currentTimeMillis()): GateKpiMetrics {
        val deliveries = listDeliveries()
        val dispatches = listDispatches()
        val allUnits = listAllUnits(2000)
        val transports = listTransports()

        val scheduled = deliveries.filter { it.plannedAt != null }
        val onTimeCount = scheduled.count { computeDeliveryTimeliness(it, nowMillis).status == GateSlaStatus.ON_TIME }
        val onTimePercent = if (scheduled.isEmpty()) 100 else ((onTimeCount * 100.0) / scheduled.size).toInt().coerceIn(0, 100)

        val discrepancyCount = deliveries.count { it.closedAt != null && it.actualUnits != it.plannedUnits }
        val totalLoaded = allUnits.count { it.state == GateUnitState.LOADED }
        val blockedCount = allUnits.count { it.state == GateUnitState.BLOCKED }

        val activeTransportsCount = transports.count { isGateTransportOnSite(it.status) }
        val dwellSamples = transports.map { t ->
            val end = t.checkOutTime ?: nowMillis
            ((end - t.checkInTime).coerceAtLeast(0L)) / 60_000L
        }
        val avgDwell = if (dwellSamples.isEmpty()) 0L else dwellSamples.sum() / dwellSamples.size

        val todaySlots = computeForecastSlots(0, deliveries, dispatches, nowMillis)
        val busiestSlot = todaySlots
            .filter { it.windowTotalBookings > 0 }
            .maxByOrNull { it.windowTotalBookings }
        val peakSlotLabel = when {
            busiestSlot == null -> "Brak rezerwacji"
            busiestSlot.isPeakHour -> "${busiestSlot.windowLabel} (SZCZYT: ${busiestSlot.windowTotalBookings} ramp)"
            else -> "${busiestSlot.windowLabel} (${busiestSlot.windowTotalBookings} ramp)"
        }

        return GateKpiMetrics(
            totalDeliveries = deliveries.size,
            closedDeliveries = deliveries.count { it.closedAt != null },
            onTimePercent = onTimePercent,
            discrepancyCount = discrepancyCount,
            totalUnitsRegistered = allUnits.size,
            totalUnitsLoaded = totalLoaded,
            blockedUnits = blockedCount,
            activeTransportsCount = activeTransportsCount,
            avgTransportDwellMinutes = avgDwell,
            peakSlotLabel = peakSlotLabel
        )
    }

    fun listAudit(limit: Int = 150): List<GateAuditEvent> {
        val result = mutableListOf<GateAuditEvent>()
        readableDatabase.rawQuery(
            "SELECT id,delivery_id,unit_code,action,details,created_at FROM gate_audit ORDER BY created_at DESC LIMIT ?",
            arrayOf(limit.coerceIn(1, 500).toString())
        ).use { c ->
            while (c.moveToNext()) result += GateAuditEvent(
                c.getString(0),
                if (c.isNull(1)) null else c.getString(1),
                if (c.isNull(2)) null else c.getString(2),
                c.getString(3),
                c.getString(4),
                c.getLong(5)
            )
        }
        return result
    }

    fun getAuditById(auditId: String): GateAuditEvent? {
        return readableDatabase.rawQuery(
            "SELECT id,delivery_id,unit_code,action,details,created_at FROM gate_audit WHERE id=?",
            arrayOf(auditId)
        ).use { c ->
            if (!c.moveToFirst()) null
            else GateAuditEvent(
                c.getString(0),
                if (c.isNull(1)) null else c.getString(1),
                if (c.isNull(2)) null else c.getString(2),
                c.getString(3),
                c.getString(4),
                c.getLong(5)
            )
        }
    }

    // -------------------------------------------------------------------------
    // Outbox & Bidirectional Sync Merge Helpers
    // -------------------------------------------------------------------------

    fun listPendingOutbox(limit: Int = 150): List<GateOutboxItem> {
        val result = mutableListOf<GateOutboxItem>()
        readableDatabase.rawQuery(
            "SELECT id,entity_type,entity_id,operation,created_at,retry_count,last_error FROM gate_sync_outbox ORDER BY created_at ASC LIMIT ?",
            arrayOf(limit.coerceIn(1, 500).toString())
        ).use { c ->
            while (c.moveToNext()) {
                result += GateOutboxItem(
                    id = c.getString(0),
                    entityType = c.getString(1),
                    entityId = c.getString(2),
                    operation = c.getString(3),
                    createdAt = c.getLong(4),
                    retryCount = c.getInt(5),
                    lastError = if (c.isNull(6)) null else c.getString(6)
                )
            }
        }
        return result
    }

    fun countPendingOutbox(): Int =
        readableDatabase.rawQuery("SELECT COUNT(*) FROM gate_sync_outbox", null).use { if (it.moveToFirst()) it.getInt(0) else 0 }

    @Synchronized
    fun markOutboxDone(outboxId: String) {
        writableDatabase.delete("gate_sync_outbox", "id=?", arrayOf(outboxId))
    }

    @Synchronized
    fun markOutboxFailed(outboxId: String, error: String) {
        writableDatabase.execSQL(
            "UPDATE gate_sync_outbox SET retry_count = retry_count + 1, last_error = ? WHERE id = ?",
            arrayOf(error.take(300), outboxId)
        )
    }

    @Synchronized
    fun mergeRemoteDeliveries(items: List<GateDelivery>, allowPrune: Boolean = false): Boolean {
        if (items.isEmpty() && !allowPrune) return false
        val db = writableDatabase
        var modified = false
        db.beginTransaction()
        try {
            val pendingIds = pendingEntityIds(db, ENTITY_DELIVERY)
            val remoteIds = items.map { it.id }.toSet()
            items.forEach { remote ->
                if (remote.id in pendingIds) return@forEach
                val localUpdatedAt = db.rawQuery(
                    "SELECT updated_at FROM gate_deliveries WHERE id=?",
                    arrayOf(remote.id)
                ).use { c -> if (c.moveToFirst()) c.getLong(0) else null }

                val values = ContentValues().apply {
                    put("id", remote.id)
                    put("reference", remote.reference)
                    put("kind", remote.kind.name)
                    put("supplier", remote.supplier)
                    put("planned_units", remote.plannedUnits)
                    if (remote.grossWeightKg != null) put("gross_weight_kg", remote.grossWeightKg) else putNull("gross_weight_kg")
                    put("alley", remote.alley)
                    put("notes", remote.notes)
                    put("created_at", remote.createdAt)
                    if (remote.closedAt != null) put("closed_at", remote.closedAt) else putNull("closed_at")
                    if (remote.ramp != null) put("ramp", remote.ramp) else putNull("ramp")
                    if (remote.arrivedAt != null) put("arrival_at", remote.arrivedAt) else putNull("arrival_at")
                    if (remote.plannedAt != null) put("planned_at", remote.plannedAt) else putNull("planned_at")
                    if (remote.slotStartTime != null) put("slot_start_time", remote.slotStartTime) else putNull("slot_start_time")
                    if (remote.slotEndTime != null) put("slot_end_time", remote.slotEndTime) else putNull("slot_end_time")
                    put("principal", remote.principal)
                    put("booking_ref", remote.bookingRef)
                    put("file_hbl", remote.fileHbl)
                    put("shipper", remote.shipper)
                    put("consignee", remote.consignee)
                    put("etd", remote.etd)
                    put("origin_kind", remote.originKind.ifBlank { "PIERWOTNE" })
                    if (!remote.adrUnCode.isNullOrBlank()) put("adr_un_code", remote.adrUnCode) else putNull("adr_un_code")
                    if (!remote.adrClass.isNullOrBlank()) put("adr_class", remote.adrClass) else putNull("adr_class")
                    if (!remote.adrPackingGroup.isNullOrBlank()) put("adr_packing_group", remote.adrPackingGroup) else putNull("adr_packing_group")
                    put("adr_notes", remote.adrNotes)
                    put("seal_numbers", remote.sealNumbers)
                    if (!remote.cirStatus.isNullOrBlank()) put("cir_status", remote.cirStatus) else putNull("cir_status")
                    put("cir_notes", remote.cirNotes)
                    if (remote.reportSentAt != null) put("report_sent_at", remote.reportSentAt) else putNull("report_sent_at")
                    if (!remote.reportSentBy.isNullOrBlank()) put("report_sent_by", remote.reportSentBy) else putNull("report_sent_by")
                    put("updated_at", remote.updatedAt)
                }
                if (localUpdatedAt == null) {
                    if (db.insertWithOnConflict("gate_deliveries", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1L) {
                        modified = true
                    }
                } else if (remote.updatedAt >= localUpdatedAt) {
                    if (db.update("gate_deliveries", values, "id=?", arrayOf(remote.id)) > 0) {
                        modified = true
                    }
                }
            }
            if (allowPrune) {
                val localIds = db.rawQuery("SELECT id FROM gate_deliveries", null).use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0)) }
                }
                localIds.forEach { localId ->
                    if (localId !in remoteIds && localId !in pendingIds) {
                        val hasChildren = db.rawQuery(
                            "SELECT 1 FROM gate_units WHERE delivery_id=? UNION ALL SELECT 1 FROM gate_photos WHERE delivery_id=? LIMIT 1",
                            arrayOf(localId, localId)
                        ).use { it.moveToFirst() }
                        if (!hasChildren && db.delete("gate_deliveries", "id=?", arrayOf(localId)) > 0) {
                            modified = true
                        }
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return modified
    }

    @Synchronized
    fun mergeRemoteUnits(items: List<GateUnit>, allowPrune: Boolean = false): Boolean {
        if (items.isEmpty() && !allowPrune) return false
        val db = writableDatabase
        var modified = false
        db.beginTransaction()
        try {
            val pendingIds = pendingEntityIds(db, ENTITY_UNIT)
            val remoteIds = items.map { it.id }.toSet()
            items.forEach { remote ->
                if (remote.id in pendingIds) return@forEach
                val deliveryExists = db.rawQuery("SELECT 1 FROM gate_deliveries WHERE id=?", arrayOf(remote.deliveryId)).use { it.moveToFirst() }
                if (!deliveryExists) return@forEach

                val localUpdatedAt = db.rawQuery(
                    "SELECT updated_at FROM gate_units WHERE id=?",
                    arrayOf(remote.id)
                ).use { c -> if (c.moveToFirst()) c.getLong(0) else null }

                val values = ContentValues().apply {
                    put("id", remote.id)
                    put("delivery_id", remote.deliveryId)
                    put("external_code", remote.externalCode)
                    put("unit_type", remote.unitType)
                    if (remote.lengthCm != null) put("length_cm", remote.lengthCm) else putNull("length_cm")
                    if (remote.widthCm != null) put("width_cm", remote.widthCm) else putNull("width_cm")
                    if (remote.heightCm != null) put("height_cm", remote.heightCm) else putNull("height_cm")
                    put("state", remote.state.name)
                    if (remote.dispatchId != null) put("dispatch_id", remote.dispatchId) else putNull("dispatch_id")
                    put("created_at", remote.createdAt)
                    if (remote.blockedReason != null) put("blocked_reason", remote.blockedReason) else putNull("blocked_reason")
                    if (remote.blockedAt != null) put("blocked_at", remote.blockedAt) else putNull("blocked_at")
                    put("origin", remote.origin.ifBlank { "OBCE" })
                    put("package_count", remote.packageCount.coerceAtLeast(0))
                    if (remote.grossWeightKg != null) put("gross_weight_kg", remote.grossWeightKg) else putNull("gross_weight_kg")
                    put("location", remote.location)
                    if (!remote.sealNumber.isNullOrBlank()) put("seal_number", remote.sealNumber) else putNull("seal_number")
                    put("created_by", remote.createdBy)
                    put("updated_at", remote.updatedAt)
                }
                if (localUpdatedAt == null) {
                    if (db.insertWithOnConflict("gate_units", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1L) {
                        modified = true
                    }
                } else if (remote.updatedAt >= localUpdatedAt) {
                    if (db.update("gate_units", values, "id=?", arrayOf(remote.id)) > 0) {
                        modified = true
                    }
                }
            }
            if (allowPrune) {
                val localIds = db.rawQuery("SELECT id FROM gate_units", null).use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0)) }
                }
                localIds.forEach { localId ->
                    if (localId !in remoteIds && localId !in pendingIds) {
                        val hasDispatchLink = db.rawQuery(
                            "SELECT 1 FROM gate_dispatch_units WHERE unit_id=? LIMIT 1",
                            arrayOf(localId)
                        ).use { it.moveToFirst() }
                        if (!hasDispatchLink && db.delete("gate_units", "id=?", arrayOf(localId)) > 0) {
                            modified = true
                        }
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return modified
    }

    @Synchronized
    fun mergeRemoteDispatches(items: List<GateDispatch>, allowPrune: Boolean = false): Boolean {
        if (items.isEmpty() && !allowPrune) return false
        val db = writableDatabase
        var modified = false
        db.beginTransaction()
        try {
            val pendingIds = pendingEntityIds(db, ENTITY_DISPATCH)
            val remoteIds = items.map { it.id }.toSet()
            items.forEach { remote ->
                if (remote.id in pendingIds) return@forEach
                val localUpdatedAt = db.rawQuery(
                    "SELECT updated_at FROM gate_dispatches WHERE id=?",
                    arrayOf(remote.id)
                ).use { c -> if (c.moveToFirst()) c.getLong(0) else null }

                val values = ContentValues().apply {
                    put("id", remote.id)
                    put("reference", remote.reference)
                    put("vehicle", remote.vehicle)
                    put("driver", remote.carrier)
                    put("created_at", remote.createdAt)
                    if (remote.completedAt != null) put("completed_at", remote.completedAt) else putNull("completed_at")
                    if (remote.slotStartTime != null) put("slot_start_time", remote.slotStartTime) else putNull("slot_start_time")
                    if (remote.slotEndTime != null) put("slot_end_time", remote.slotEndTime) else putNull("slot_end_time")
                    if (remote.ramp != null) put("ramp", remote.ramp) else putNull("ramp")
                    put("updated_at", remote.updatedAt)
                }
                if (localUpdatedAt == null) {
                    if (db.insertWithOnConflict("gate_dispatches", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1L) {
                        modified = true
                    }
                } else if (remote.updatedAt >= localUpdatedAt) {
                    if (db.update("gate_dispatches", values, "id=?", arrayOf(remote.id)) > 0) {
                        modified = true
                    }
                }
            }
            if (allowPrune) {
                val localIds = db.rawQuery("SELECT id FROM gate_dispatches", null).use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0)) }
                }
                localIds.forEach { localId ->
                    if (localId !in remoteIds && localId !in pendingIds) {
                        val hasChildren = db.rawQuery(
                            "SELECT 1 FROM gate_dispatch_units WHERE dispatch_id=? UNION ALL SELECT 1 FROM gate_dispatch_reopen_history WHERE dispatch_id=? LIMIT 1",
                            arrayOf(localId, localId)
                        ).use { it.moveToFirst() }
                        if (!hasChildren && db.delete("gate_dispatches", "id=?", arrayOf(localId)) > 0) {
                            modified = true
                        }
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return modified
    }

    @Synchronized
    fun mergeRemoteDispatchUnits(
        items: List<Triple<String, String, Long?>>,
        allowPrune: Boolean = false
    ): Boolean {
        if (items.isEmpty() && !allowPrune) return false
        val db = writableDatabase
        var modified = false
        db.beginTransaction()
        try {
            val pendingIds = pendingEntityIds(db, ENTITY_DISPATCH_UNIT)
            val pendingUnitIds = pendingEntityIds(db, ENTITY_UNIT)
            val remotePairs = items.map { it.first to it.second }.toSet()
            items.forEach { (dispatchId, unitId, loadedAt) ->
                if (assignmentDocId(dispatchId, unitId) in pendingIds) return@forEach
                val dispatchExists = db.rawQuery("SELECT 1 FROM gate_dispatches WHERE id=?", arrayOf(dispatchId)).use { it.moveToFirst() }
                val unitExists = db.rawQuery("SELECT 1 FROM gate_units WHERE id=?", arrayOf(unitId)).use { it.moveToFirst() }
                if (!dispatchExists || !unitExists) return@forEach
                db.insertWithOnConflict(
                    "gate_dispatch_units",
                    null,
                    ContentValues().apply {
                        put("dispatch_id", dispatchId)
                        put("unit_id", unitId)
                        if (loadedAt != null) put("loaded_at", loadedAt) else putNull("loaded_at")
                    },
                    SQLiteDatabase.CONFLICT_REPLACE
                )
                modified = true
            }
            if (allowPrune) {
                val localPairs = db.rawQuery("SELECT dispatch_id, unit_id FROM gate_dispatch_units", null).use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0) to c.getString(1)) }
                }
                localPairs.forEach { (dispatchId, unitId) ->
                    val docId = assignmentDocId(dispatchId, unitId)
                    if ((dispatchId to unitId) !in remotePairs &&
                        docId !in pendingIds &&
                        unitId !in pendingUnitIds
                    ) {
                        if (db.delete("gate_dispatch_units", "dispatch_id=? AND unit_id=?", arrayOf(dispatchId, unitId)) > 0) {
                            modified = true
                        }
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return modified
    }

    @Synchronized
    fun mergeRemotePhotos(items: List<GatePhoto>, allowPrune: Boolean = false): Boolean {
        if (items.isEmpty() && !allowPrune) return false
        val db = writableDatabase
        var modified = false
        db.beginTransaction()
        try {
            val pendingIds = pendingEntityIds(db, ENTITY_PHOTO)
            val remoteIds = items.map { it.id }.toSet()
            items.forEach { remote ->
                if (remote.id in pendingIds) return@forEach
                val deliveryExists = db.rawQuery("SELECT 1 FROM gate_deliveries WHERE id=?", arrayOf(remote.deliveryId)).use { it.moveToFirst() }
                if (!deliveryExists) return@forEach

                val existing = db.rawQuery(
                    "SELECT updated_at, relative_path FROM gate_photos WHERE id=?",
                    arrayOf(remote.id)
                ).use { c ->
                    if (c.moveToFirst()) c.getLong(0) to c.getString(1) else null
                }
                val relPath = existing?.second ?: remote.relativePath.ifBlank { "gate/photos/${remote.id}.jpg" }
                val values = ContentValues().apply {
                    put("id", remote.id)
                    put("delivery_id", remote.deliveryId)
                    put("relative_path", relPath)
                    put("display_name", remote.displayName)
                    put("created_at", remote.createdAt)
                    if (!remote.storagePath.isNullOrBlank()) put("storage_path", remote.storagePath)
                    if (!remote.remoteUrl.isNullOrBlank()) put("remote_url", remote.remoteUrl)
                    put("sync_status", remote.syncStatus.name)
                    put("category", remote.category.name)
                    put("updated_at", remote.updatedAt)
                }
                if (existing == null) {
                    if (db.insertWithOnConflict("gate_photos", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1L) {
                        modified = true
                    }
                } else if (remote.updatedAt >= existing.first) {
                    if (db.update("gate_photos", values, "id=?", arrayOf(remote.id)) > 0) {
                        modified = true
                    }
                }
            }
            if (allowPrune) {
                val localIds = db.rawQuery("SELECT id FROM gate_photos", null).use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0)) }
                }
                localIds.forEach { localId ->
                    if (localId !in remoteIds && localId !in pendingIds) {
                        if (db.delete("gate_photos", "id=?", arrayOf(localId)) > 0) {
                            modified = true
                        }
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return modified
    }

    @Synchronized
    fun clearAuditLog(queueCloudDeletes: Boolean = true): List<String> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        var deletedIds: List<String> = emptyList()
        db.beginTransaction()
        try {
            deletedIds = db.rawQuery("SELECT id FROM gate_audit", null).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }
            db.delete("gate_audit", null, null)
            db.delete("gate_sync_outbox", "entity_type=?", arrayOf(ENTITY_AUDIT))
            if (queueCloudDeletes) {
                deletedIds.forEach { auditId ->
                    enqueueOutbox(db, ENTITY_AUDIT, auditId, OP_DELETE, now)
                }
            }
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return deletedIds
    }

    @Synchronized
    fun wipeAllGateData(queueCloudDeletes: Boolean = false): GateWipeSummary {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        var summary: GateWipeSummary
        db.beginTransaction()
        try {
            val deliveryIds = db.rawQuery("SELECT id FROM gate_deliveries", null).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }
            val unitIds = db.rawQuery("SELECT id FROM gate_units", null).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }
            val dispatchIds = db.rawQuery("SELECT id FROM gate_dispatches", null).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }
            val dispatchUnitIds = db.rawQuery("SELECT dispatch_id, unit_id FROM gate_dispatch_units", null).use { c ->
                buildList { while (c.moveToNext()) add(assignmentDocId(c.getString(0), c.getString(1))) }
            }
            val photosData = db.rawQuery("SELECT id, relative_path, storage_path FROM gate_photos", null).use { c ->
                buildList {
                    while (c.moveToNext()) {
                        add(Triple(c.getString(0), c.getString(1), if (c.isNull(2)) null else c.getString(2)))
                    }
                }
            }
            val transportIds = db.rawQuery("SELECT id FROM gate_drivers", null).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }
            val auditIds = db.rawQuery("SELECT id FROM gate_audit", null).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }
            val reopenIds = db.rawQuery("SELECT id FROM gate_dispatch_reopen_history", null).use { c ->
                buildList { while (c.moveToNext()) add(c.getString(0)) }
            }

            // Delete children before parents to preserve FK integrity
            db.delete("gate_dispatch_units", null, null)
            db.delete("gate_dispatch_reopen_history", null, null)
            db.delete("gate_photos", null, null)
            db.delete("gate_units", null, null)
            db.delete("gate_drivers", null, null)
            db.delete("gate_deliveries", null, null)
            db.delete("gate_dispatches", null, null)
            db.delete("gate_audit", null, null)
            db.delete("gate_sync_outbox", null, null)

            if (queueCloudDeletes) {
                dispatchUnitIds.forEach { enqueueOutbox(db, ENTITY_DISPATCH_UNIT, it, OP_DELETE, now) }
                reopenIds.forEach { enqueueOutbox(db, ENTITY_REOPEN, it, OP_DELETE, now) }
                photosData.forEach { enqueueOutbox(db, ENTITY_PHOTO, it.first, OP_DELETE, now) }
                unitIds.forEach { enqueueOutbox(db, ENTITY_UNIT, it, OP_DELETE, now) }
                transportIds.forEach { enqueueOutbox(db, ENTITY_TRANSPORT, it, OP_DELETE, now) }
                deliveryIds.forEach { enqueueOutbox(db, ENTITY_DELIVERY, it, OP_DELETE, now) }
                dispatchIds.forEach { enqueueOutbox(db, ENTITY_DISPATCH, it, OP_DELETE, now) }
                auditIds.forEach { enqueueOutbox(db, ENTITY_AUDIT, it, OP_DELETE, now) }
            }

            summary = GateWipeSummary(
                deliveriesCount = deliveryIds.size,
                unitsCount = unitIds.size,
                dispatchesCount = dispatchIds.size,
                photosCount = photosData.size,
                transportsCount = transportIds.size,
                auditCount = auditIds.size,
                reopenCount = reopenIds.size,
                photoPaths = photosData.mapNotNull { it.second.takeIf { p -> p.isNotBlank() } },
                storagePaths = photosData.mapNotNull { it.third?.takeIf { p -> p.isNotBlank() } }
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return summary
    }

    @Synchronized
    fun mergeRemoteAudit(items: List<GateAuditEvent>, allowPrune: Boolean = false): Boolean {
        if (items.isEmpty() && !allowPrune) return false
        val db = writableDatabase
        var modified = false
        db.beginTransaction()
        try {
            val pendingIds = pendingEntityIds(db, ENTITY_AUDIT)
            val remoteIds = items.map { it.id }.toSet()
            items.forEach { remote ->
                if (remote.id in pendingIds) return@forEach
                val inserted = db.insertWithOnConflict(
                    "gate_audit",
                    null,
                    ContentValues().apply {
                        put("id", remote.id)
                        if (remote.deliveryId != null) put("delivery_id", remote.deliveryId)
                        if (remote.unitCode != null) put("unit_code", remote.unitCode)
                        put("action", remote.action)
                        put("details", remote.details)
                        put("created_at", remote.createdAt)
                    },
                    SQLiteDatabase.CONFLICT_IGNORE
                )
                if (inserted != -1L) modified = true
            }
            if (allowPrune) {
                val localIds = db.rawQuery("SELECT id FROM gate_audit", null).use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0)) }
                }
                localIds.forEach { localId ->
                    if (localId !in remoteIds && localId !in pendingIds) {
                        if (db.delete("gate_audit", "id=?", arrayOf(localId)) > 0) {
                            modified = true
                        }
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return modified
    }

    @Synchronized
    fun mergeRemoteReopenHistory(items: List<GateDispatchReopenEvent>, allowPrune: Boolean = false): Boolean {
        if (items.isEmpty() && !allowPrune) return false
        val db = writableDatabase
        var modified = false
        db.beginTransaction()
        try {
            val pendingIds = pendingEntityIds(db, ENTITY_REOPEN)
            val remoteIds = items.map { it.id }.toSet()
            items.forEach { remote ->
                if (remote.id in pendingIds) return@forEach
                val dispatchExists = db.rawQuery("SELECT 1 FROM gate_dispatches WHERE id=?", arrayOf(remote.dispatchId)).use { it.moveToFirst() }
                if (!dispatchExists) return@forEach
                val inserted = db.insertWithOnConflict(
                    "gate_dispatch_reopen_history",
                    null,
                    ContentValues().apply {
                        put("id", remote.id)
                        put("dispatch_id", remote.dispatchId)
                        put("reason", remote.reason)
                        put("reopened_by", remote.reopenedBy)
                        put("previous_completed_at", remote.previousCompletedAt)
                        put("reopened_at", remote.reopenedAt)
                    },
                    SQLiteDatabase.CONFLICT_IGNORE
                )
                if (inserted != -1L) modified = true
            }
            if (allowPrune) {
                val localIds = db.rawQuery("SELECT id FROM gate_dispatch_reopen_history", null).use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0)) }
                }
                localIds.forEach { localId ->
                    if (localId !in remoteIds && localId !in pendingIds) {
                        if (db.delete("gate_dispatch_reopen_history", "id=?", arrayOf(localId)) > 0) {
                            modified = true
                        }
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return modified
    }

    private fun pendingEntityIds(db: SQLiteDatabase, entityType: String): Set<String> {
        return db.rawQuery(
            "SELECT entity_id FROM gate_sync_outbox WHERE entity_type=?",
            arrayOf(entityType)
        ).use { c ->
            buildSet { while (c.moveToNext()) add(c.getString(0)) }
        }
    }

    private fun enqueueOutbox(
        db: SQLiteDatabase,
        entityType: String,
        entityId: String,
        operation: String,
        at: Long
    ) {
        db.delete("gate_sync_outbox", "entity_type=? AND entity_id=?", arrayOf(entityType, entityId))
        db.insertOrThrow("gate_sync_outbox", null, ContentValues().apply {
            put("id", UUID.randomUUID().toString())
            put("entity_type", entityType)
            put("entity_id", entityId)
            put("operation", operation)
            put("created_at", at)
            put("retry_count", 0)
        })
    }

    private fun writeAudit(
        db: SQLiteDatabase,
        deliveryId: String?,
        unitCode: String?,
        action: String,
        details: String,
        at: Long = System.currentTimeMillis()
    ) {
        val auditId = UUID.randomUUID().toString()
        db.insertOrThrow("gate_audit", null, ContentValues().apply {
            put("id", auditId)
            if (deliveryId != null) put("delivery_id", deliveryId)
            if (unitCode != null) put("unit_code", unitCode)
            put("action", action)
            put("details", details)
            put("created_at", at)
        })
        enqueueOutbox(db, ENTITY_AUDIT, auditId, OP_UPSERT, at)
    }

    private fun findRampSlotConflict(
        db: SQLiteDatabase,
        ramp: String,
        slotStartTime: Long,
        slotEndTime: Long,
        excludeDeliveryId: String? = null,
        excludeDispatchId: String? = null
    ): String? {
        val cleanRamp = ramp.trim()
        if (cleanRamp.isBlank()) return null
        db.rawQuery(
            """SELECT id, reference, slot_start_time, slot_end_time FROM gate_deliveries
               WHERE closed_at IS NULL AND ramp IS NOT NULL AND LOWER(TRIM(ramp)) = LOWER(?)
               AND slot_start_time IS NOT NULL""",
            arrayOf(cleanRamp)
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getString(0)
                if (id == excludeDeliveryId) continue
                val start = c.getLong(2)
                val end = if (c.isNull(3)) start + 7_200_000L else c.getLong(3)
                if (start < slotEndTime && end > slotStartTime) {
                    return c.getString(1)
                }
            }
        }
        db.rawQuery(
            """SELECT id, reference, slot_start_time, slot_end_time FROM gate_dispatches
               WHERE completed_at IS NULL AND ramp IS NOT NULL AND LOWER(TRIM(ramp)) = LOWER(?)
               AND slot_start_time IS NOT NULL""",
            arrayOf(cleanRamp)
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getString(0)
                if (id == excludeDispatchId) continue
                val start = c.getLong(2)
                val end = if (c.isNull(3)) start + 7_200_000L else c.getLong(3)
                if (start < slotEndTime && end > slotStartTime) {
                    return c.getString(1)
                }
            }
        }
        return null
    }

    private fun android.database.Cursor.toGateDelivery(): GateDelivery = GateDelivery(
        id = getString(0),
        reference = getString(1),
        kind = GateDeliveryKind.valueOf(getString(2)),
        supplier = getString(3),
        plannedUnits = getInt(4),
        grossWeightKg = if (isNull(5)) null else getDouble(5),
        alley = getString(6),
        notes = getString(7),
        createdAt = getLong(8),
        closedAt = if (isNull(9)) null else getLong(9),
        actualUnits = getInt(10),
        ramp = if (isNull(11)) null else getString(11),
        arrivedAt = if (isNull(12)) null else getLong(12),
        plannedAt = if (isNull(13)) null else getLong(13),
        slotStartTime = if (isNull(15)) null else getLong(15),
        slotEndTime = if (isNull(16)) null else getLong(16),
        updatedAt = getLong(14),
        principal = if (isNull(17)) "" else getString(17),
        bookingRef = if (isNull(18)) "" else getString(18),
        fileHbl = if (isNull(19)) "" else getString(19),
        shipper = if (isNull(20)) "" else getString(20),
        consignee = if (isNull(21)) "" else getString(21),
        etd = if (isNull(22)) "" else getString(22),
        originKind = if (isNull(23)) "PIERWOTNE" else getString(23).ifBlank { "PIERWOTNE" },
        adrUnCode = if (isNull(24)) null else getString(24),
        adrClass = if (isNull(25)) null else getString(25),
        adrPackingGroup = if (isNull(26)) null else getString(26),
        adrNotes = if (isNull(27)) "" else getString(27),
        sealNumbers = if (isNull(28)) "" else getString(28),
        cirStatus = if (isNull(29)) null else getString(29),
        cirNotes = if (isNull(30)) "" else getString(30),
        reportSentAt = if (isNull(31)) null else getLong(31),
        reportSentBy = if (isNull(32)) null else getString(32)
    )

    private fun android.database.Cursor.toGateUnit(): GateUnit = GateUnit(
        id = getString(0),
        deliveryId = getString(1),
        externalCode = getString(2),
        unitType = getString(3),
        lengthCm = if (isNull(4)) null else getDouble(4),
        widthCm = if (isNull(5)) null else getDouble(5),
        heightCm = if (isNull(6)) null else getDouble(6),
        state = GateUnitState.valueOf(getString(7)),
        dispatchId = if (isNull(8)) null else getString(8),
        createdAt = getLong(9),
        blockedReason = if (isNull(10)) null else getString(10),
        blockedAt = if (isNull(11)) null else getLong(11),
        updatedAt = getLong(12),
        origin = if (isNull(13)) "OBCE" else getString(13).ifBlank { "OBCE" },
        packageCount = if (isNull(14)) 1 else getInt(14),
        grossWeightKg = if (isNull(15)) null else getDouble(15),
        location = if (isNull(16)) "" else getString(16),
        sealNumber = if (isNull(17)) "" else getString(17),
        createdBy = if (isNull(18)) "" else getString(18)
    )

    private fun android.database.Cursor.toGatePhoto(): GatePhoto {
        val syncRaw = if (isNull(7)) GateSyncStatus.PENDING.name else getString(7)
        val syncStatus = runCatching { GateSyncStatus.valueOf(syncRaw) }.getOrDefault(GateSyncStatus.PENDING)
        val catRaw = if (isNull(9)) GatePhotoCategory.OTHER.name else getString(9)
        val category = runCatching { GatePhotoCategory.valueOf(catRaw) }.getOrDefault(GatePhotoCategory.OTHER)
        return GatePhoto(
            id = getString(0),
            deliveryId = getString(1),
            relativePath = getString(2),
            displayName = getString(3),
            createdAt = getLong(4),
            storagePath = if (isNull(5)) null else getString(5),
            remoteUrl = if (isNull(6)) null else getString(6),
            syncStatus = syncStatus,
            updatedAt = getLong(8),
            category = category
        )
    }

    @Synchronized
    fun checkInTransport(
        licensePlate: String,
        carrier: String,
        referenceNumber: String = "",
        deliveryId: String? = null,
        dispatchId: String? = null,
        notes: String = "",
        operatorName: String = ""
    ): GateResult<GateTransportVisit> {
        val plate = licensePlate.trim().replace(Regex("\\s+"), " ").uppercase()
        val normalizedPlate = normalizeGateLicensePlate(plate)
        if (normalizedPlate.isBlank()) {
            return GateResult.Error("Podaj prawidłowy numer rejestracyjny pojazdu.")
        }
        val cleanCarrier = carrier.trim()
        if (cleanCarrier.isBlank()) {
            return GateResult.Error("Podaj nazwę przewoźnika / firmy transportowej.")
        }
        val cleanRef = referenceNumber.trim()
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        val displaySummary = "$plate • $cleanCarrier"
        var resolvedDeliveryId = deliveryId?.takeIf { it.isNotBlank() }
        var resolvedDispatchId = dispatchId?.takeIf { it.isNotBlank() }
        var effectiveRef = cleanRef
        return try {
            val db = writableDatabase
            // Keep duplicate detection and insert in one SQLite write transaction. This also
            // serializes separate GateStore instances pointing at the same local database.
            db.beginTransaction()
            try {
                // A BLOCKED visit is still physically on site until checkout. Compare normalized
                // plates so spacing or hyphens cannot bypass the duplicate-vehicle guard.
                val alreadyActive = db.rawQuery(
                    "SELECT company, name, license_plate FROM gate_drivers WHERE status IN (?,?,?)",
                    arrayOf(
                        GateTransportStatus.CHECKED_IN.name,
                        GateTransportStatus.AT_RAMP.name,
                        GateTransportStatus.BLOCKED.name
                    )
                ).use { c ->
                    var duplicateLabel: String? = null
                    while (c.moveToNext()) {
                        if (normalizeGateLicensePlate(c.getString(2)) == normalizedPlate) {
                            duplicateLabel = c.getString(0).ifBlank { c.getString(1) }
                            break
                        }
                    }
                    duplicateLabel
                }
                if (alreadyActive != null) {
                    return GateResult.Error("Pojazd $plate jest już zameldowany na terenie ($alreadyActive). Najpierw zarejestruj jego wyjazd.")
                }

                if (resolvedDeliveryId != null) {
                    val deliveryIsOpen = db.rawQuery(
                        "SELECT 1 FROM gate_deliveries WHERE id=? AND closed_at IS NULL",
                        arrayOf(resolvedDeliveryId)
                    ).use { it.moveToFirst() }
                    if (!deliveryIsOpen) {
                        return GateResult.Error("Nie znaleziono otwartej dostawy do powiązania z transportem.")
                    }
                }
                if (resolvedDispatchId != null) {
                    val dispatchIsOpen = db.rawQuery(
                        "SELECT 1 FROM gate_dispatches WHERE id=? AND completed_at IS NULL",
                        arrayOf(resolvedDispatchId)
                    ).use { it.moveToFirst() }
                    if (!dispatchIsOpen) {
                        return GateResult.Error("Nie znaleziono otwartego wydania do powiązania z transportem.")
                    }
                }

                // Auto-resolve open Dispatch by normalized plate or exact reference
                if (resolvedDispatchId == null) {
                    resolvedDispatchId = db.rawQuery(
                        "SELECT id,reference,vehicle FROM gate_dispatches WHERE completed_at IS NULL ORDER BY created_at DESC",
                        null
                    ).use { c ->
                        var matchedDispId: String? = null
                        var matchedDispRef: String? = null
                        while (c.moveToNext()) {
                            val dId = c.getString(0)
                            val dRef = c.getString(1) ?: ""
                            val dVehicle = c.getString(2) ?: ""
                            val plateMatches = normalizedPlate.length >= 4 && normalizeGateLicensePlate(dVehicle) == normalizedPlate
                            val refMatches = cleanRef.isNotBlank() && dRef.equals(cleanRef, ignoreCase = true)
                            if (plateMatches || refMatches) {
                                matchedDispId = dId
                                matchedDispRef = dRef
                                break
                            }
                        }
                        if (effectiveRef.isBlank() && !matchedDispRef.isNullOrBlank()) {
                            effectiveRef = matchedDispRef
                        }
                        matchedDispId
                    }
                }

                // Auto-resolve open Delivery by reference / booking / HBL
                if (resolvedDeliveryId == null && effectiveRef.isNotBlank()) {
                    resolvedDeliveryId = db.rawQuery(
                        "SELECT id,reference,booking_ref,file_hbl FROM gate_deliveries WHERE closed_at IS NULL ORDER BY (arrival_at IS NOT NULL) ASC, created_at DESC",
                        null
                    ).use { c ->
                        var matchedDelId: String? = null
                        while (c.moveToNext()) {
                            val dId = c.getString(0)
                            val dRef = c.getString(1) ?: ""
                            val dBook = c.getString(2) ?: ""
                            val dHbl = c.getString(3) ?: ""
                            if (dRef.equals(effectiveRef, ignoreCase = true) ||
                                (dBook.isNotBlank() && dBook.equals(effectiveRef, ignoreCase = true)) ||
                                (dHbl.isNotBlank() && dHbl.equals(effectiveRef, ignoreCase = true))
                            ) {
                                matchedDelId = dId
                                break
                            }
                        }
                        matchedDelId
                    }
                }

                // Transitive resolution through shared pallet units (Dispatch <-> Delivery)
                if (resolvedDeliveryId == null && resolvedDispatchId != null) {
                    resolvedDeliveryId = db.rawQuery(
                        """SELECT DISTINCT u.delivery_id
                           FROM gate_units u
                           JOIN gate_deliveries d ON d.id = u.delivery_id
                           WHERE u.dispatch_id=? AND d.closed_at IS NULL
                           ORDER BY d.created_at DESC
                           LIMIT 2""",
                        arrayOf(resolvedDispatchId)
                    ).use { c ->
                        if (c.moveToFirst() && c.count == 1) c.getString(0) else null
                    }
                }
                if (resolvedDispatchId == null && resolvedDeliveryId != null) {
                    resolvedDispatchId = db.rawQuery(
                        """SELECT DISTINCT u.dispatch_id
                           FROM gate_units u
                           JOIN gate_dispatches dp ON dp.id = u.dispatch_id
                           WHERE u.delivery_id=? AND u.dispatch_id IS NOT NULL AND dp.completed_at IS NULL
                           ORDER BY dp.created_at DESC
                           LIMIT 1""",
                        arrayOf(resolvedDeliveryId)
                    ).use { c ->
                        if (c.moveToFirst()) c.getString(0) else null
                    }
                }

                // Backfill blank referenceNumber from linked Delivery or Dispatch
                if (effectiveRef.isBlank() && resolvedDeliveryId != null) {
                    effectiveRef = db.rawQuery(
                        "SELECT reference,booking_ref FROM gate_deliveries WHERE id=?",
                        arrayOf(resolvedDeliveryId)
                    ).use { c ->
                        if (c.moveToFirst()) {
                            c.getString(1)?.takeIf { it.isNotBlank() } ?: c.getString(0).orEmpty()
                        } else ""
                    }
                }

                db.insertOrThrow("gate_drivers", null, ContentValues().apply {
                    put("id", id)
                    put("name", displaySummary)
                    put("company", cleanCarrier)
                    put("license_plate", plate)
                    put("phone", "")
                    put("badge_number", effectiveRef)
                    if (resolvedDeliveryId != null) put("delivery_id", resolvedDeliveryId)
                    if (resolvedDispatchId != null) put("dispatch_id", resolvedDispatchId)
                    put("check_in_time", now)
                    put("status", GateTransportStatus.CHECKED_IN.name)
                    put("notes", notes.trim())
                    put("updated_at", now)
                })
                enqueueOutbox(db, ENTITY_TRANSPORT, id, OP_UPSERT, now)
                val refPart = if (effectiveRef.isNotBlank()) ", awizacja: $effectiveRef" else ""
                val linkTag = when {
                    resolvedDeliveryId != null && resolvedDispatchId != null -> " • auto-pakiet (Awizacja + Wydanie)"
                    resolvedDeliveryId != null -> " • powiązano z dostawą"
                    resolvedDispatchId != null -> " • powiązano z wydaniem"
                    else -> ""
                }
                writeAudit(db, resolvedDeliveryId, null, "TRANSPORT_CHECKED_IN", "Zarejestrowano transport $plate ($cleanCarrier$refPart)$linkTag$bySuffix", now)
                db.setTransactionSuccessful()
            } finally {
                if (db.inTransaction()) db.endTransaction()
            }
            GateResult.Success(
                GateTransportVisit(
                    id = id,
                    licensePlate = plate,
                    carrier = cleanCarrier,
                    referenceNumber = effectiveRef,
                    deliveryId = resolvedDeliveryId,
                    dispatchId = resolvedDispatchId,
                    checkInTime = now,
                    checkOutTime = null,
                    status = GateTransportStatus.CHECKED_IN,
                    notes = notes.trim(),
                    updatedAt = now
                )
            )
        } catch (e: Exception) {
            GateResult.Error(e.message ?: "Nie udało się zarejestrować wjazdu pojazdu.")
        }
    }

    @Synchronized
    fun assignTransportToRamp(
        transportId: String,
        ramp: String,
        deliveryId: String? = null,
        operatorName: String = ""
    ): GateResult<GateTransportVisit> {
        val cleanRamp = ramp.trim()
        if (cleanRamp.isBlank()) return GateResult.Error("Wybierz numer rampy.")
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        var updatedVisit: GateTransportVisit? = null
        db.beginTransaction()
        try {
            val visit = db.rawQuery("SELECT $TRANSPORT_SELECT_COLS FROM gate_drivers WHERE id=?", arrayOf(transportId)).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono pojazdu.")
                c.toGateTransportVisit()
            }
            if (visit.status == GateTransportStatus.CHECKED_OUT) {
                return GateResult.Error("Pojazd opuścił już teren.")
            }
            if (visit.status == GateTransportStatus.BLOCKED) {
                return GateResult.Error("Pojazd jest zablokowany na bramie.")
            }
            val normPlate = normalizeGateLicensePlate(visit.licensePlate)
            var effectiveDispatchId = visit.dispatchId?.takeIf { it.isNotBlank() }
            if (effectiveDispatchId == null) {
                effectiveDispatchId = db.rawQuery(
                    "SELECT id,reference,vehicle FROM gate_dispatches WHERE completed_at IS NULL ORDER BY created_at DESC",
                    null
                ).use { c ->
                    var matched: String? = null
                    while (c.moveToNext()) {
                        val dId = c.getString(0)
                        val dRef = c.getString(1) ?: ""
                        val dVeh = c.getString(2) ?: ""
                        if ((normPlate.length >= 4 && normalizeGateLicensePlate(dVeh) == normPlate) ||
                            (visit.referenceNumber.isNotBlank() && dRef.equals(visit.referenceNumber, ignoreCase = true))
                        ) {
                            matched = dId
                            break
                        }
                    }
                    matched
                }
            }

            var effectiveDeliveryId = deliveryId?.takeIf { it.isNotBlank() } ?: visit.deliveryId?.takeIf { it.isNotBlank() }
            if (effectiveDeliveryId == null && visit.referenceNumber.isNotBlank()) {
                effectiveDeliveryId = db.rawQuery(
                    "SELECT id,reference,booking_ref,file_hbl FROM gate_deliveries WHERE closed_at IS NULL ORDER BY (arrival_at IS NOT NULL) ASC, created_at DESC",
                    null
                ).use { c ->
                    var matched: String? = null
                    while (c.moveToNext()) {
                        val dId = c.getString(0)
                        val dRef = c.getString(1) ?: ""
                        val dBook = c.getString(2) ?: ""
                        val dHbl = c.getString(3) ?: ""
                        if (dRef.equals(visit.referenceNumber, ignoreCase = true) ||
                            (dBook.isNotBlank() && dBook.equals(visit.referenceNumber, ignoreCase = true)) ||
                            (dHbl.isNotBlank() && dHbl.equals(visit.referenceNumber, ignoreCase = true))
                        ) {
                            matched = dId
                            break
                        }
                    }
                    matched
                }
            }
            if (effectiveDeliveryId == null && effectiveDispatchId != null) {
                effectiveDeliveryId = db.rawQuery(
                    """SELECT DISTINCT u.delivery_id
                       FROM gate_units u
                       JOIN gate_deliveries d ON d.id = u.delivery_id
                       WHERE u.dispatch_id=? AND d.closed_at IS NULL
                       ORDER BY d.created_at DESC
                       LIMIT 2""",
                    arrayOf(effectiveDispatchId)
                ).use { c ->
                    if (c.moveToFirst() && c.count == 1) c.getString(0) else null
                }
            }
            if (effectiveDispatchId == null && effectiveDeliveryId != null) {
                effectiveDispatchId = db.rawQuery(
                    """SELECT DISTINCT u.dispatch_id
                       FROM gate_units u
                       JOIN gate_dispatches dp ON dp.id = u.dispatch_id
                       WHERE u.delivery_id=? AND u.dispatch_id IS NOT NULL AND dp.completed_at IS NULL
                       ORDER BY dp.created_at DESC
                       LIMIT 1""",
                    arrayOf(effectiveDeliveryId)
                ).use { c ->
                    if (c.moveToFirst()) c.getString(0) else null
                }
            }

            val cleanedNotes = visit.notes
                .split(" • ")
                .filterNot { it.startsWith("Rampa:") }
                .plus("Rampa: $cleanRamp")
                .filter { it.isNotBlank() }
                .joinToString(" • ")
            val rows = db.update(
                "gate_drivers",
                ContentValues().apply {
                    put("status", GateTransportStatus.AT_RAMP.name)
                    if (effectiveDeliveryId != null) put("delivery_id", effectiveDeliveryId)
                    if (effectiveDispatchId != null) put("dispatch_id", effectiveDispatchId)
                    put("notes", cleanedNotes)
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(transportId)
            )
            if (rows != 1) return GateResult.Error("Nie udało się skierować pojazdu na rampę.")
            enqueueOutbox(db, ENTITY_TRANSPORT, transportId, OP_UPSERT, now)
            writeAudit(
                db,
                effectiveDeliveryId,
                null,
                "TRANSPORT_AT_RAMP",
                "Skierowano transport ${visit.licensePlate} (${visit.carrier}) na rampę $cleanRamp$bySuffix",
                now
            )

            // Auto-link Transport -> Delivery: confirm arrival / sync ramp if delivery is open
            if (effectiveDeliveryId != null) {
                db.rawQuery(
                    "SELECT reference,arrival_at,closed_at,ramp FROM gate_deliveries WHERE id=?",
                    arrayOf(effectiveDeliveryId)
                ).use { c ->
                    if (c.moveToFirst()) {
                        val delRef = c.getString(0) ?: ""
                        val arrivedAt = if (c.isNull(1)) null else c.getLong(1)
                        val closedAt = if (c.isNull(2)) null else c.getLong(2)
                        val curRamp = if (c.isNull(3)) null else c.getString(3)
                        if (closedAt == null && (arrivedAt == null || !curRamp.equals(cleanRamp, ignoreCase = true))) {
                            db.update(
                                "gate_deliveries",
                                ContentValues().apply {
                                    put("ramp", cleanRamp)
                                    if (arrivedAt == null) put("arrival_at", now)
                                    put("updated_at", now)
                                },
                                "id=? AND closed_at IS NULL",
                                arrayOf(effectiveDeliveryId)
                            )
                            enqueueOutbox(db, ENTITY_DELIVERY, effectiveDeliveryId, OP_UPSERT, now)
                            if (arrivedAt == null) {
                                writeAudit(
                                    db,
                                    effectiveDeliveryId,
                                    null,
                                    "ARRIVAL_CONFIRMED",
                                    "Auto-potwierdzono przyjazd dostawy $delRef (Rampa: $cleanRamp) z modułu Transport$bySuffix",
                                    now
                                )
                            }
                        }
                    }
                }
            }

            // Auto-link Transport -> Dispatch: populate missing ramp on linked open dispatch
            if (!effectiveDispatchId.isNullOrBlank()) {
                db.rawQuery(
                    "SELECT reference,completed_at,ramp FROM gate_dispatches WHERE id=?",
                    arrayOf(effectiveDispatchId)
                ).use { c ->
                    if (c.moveToFirst()) {
                        val dispRef = c.getString(0) ?: ""
                        val completedAt = if (c.isNull(1)) null else c.getLong(1)
                        val curRamp = if (c.isNull(2)) "" else c.getString(2).orEmpty()
                        if (completedAt == null && curRamp.isBlank()) {
                            db.update(
                                "gate_dispatches",
                                ContentValues().apply {
                                    put("ramp", cleanRamp)
                                    put("updated_at", now)
                                },
                                "id=? AND completed_at IS NULL",
                                arrayOf(effectiveDispatchId)
                            )
                            enqueueOutbox(db, ENTITY_DISPATCH, effectiveDispatchId, OP_UPSERT, now)
                            writeAudit(
                                db,
                                effectiveDeliveryId,
                                null,
                                "DISPATCH_RAMP_LINKED",
                                "Auto-przypisano rampę $cleanRamp do wydania $dispRef z pojazdu ${visit.licensePlate}$bySuffix",
                                now
                            )
                        }
                    }
                }
            }

            updatedVisit = visit.copy(
                status = GateTransportStatus.AT_RAMP,
                deliveryId = effectiveDeliveryId,
                dispatchId = effectiveDispatchId,
                notes = cleanedNotes,
                updatedAt = now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return updatedVisit.let { GateResult.Success(it) }
    }

    @Synchronized
    fun linkTransportEntities(
        transportId: String,
        deliveryId: String?,
        dispatchId: String?,
        operatorName: String = ""
    ): GateResult<GateTransportVisit> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        var updatedVisit: GateTransportVisit? = null
        db.beginTransaction()
        try {
            val visit = db.rawQuery("SELECT $TRANSPORT_SELECT_COLS FROM gate_drivers WHERE id=?", arrayOf(transportId)).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono pojazdu.")
                c.toGateTransportVisit()
            }
            val cleanDelId = deliveryId?.takeIf { it.isNotBlank() }
            val cleanDispId = dispatchId?.takeIf { it.isNotBlank() }

            if (cleanDelId != null) {
                val deliveryExists = db.rawQuery(
                    "SELECT 1 FROM gate_deliveries WHERE id=?",
                    arrayOf(cleanDelId)
                ).use { it.moveToFirst() }
                if (!deliveryExists) return GateResult.Error("Nie znaleziono dostawy do powiązania z transportem.")
            }
            if (cleanDispId != null) {
                val dispatchExists = db.rawQuery(
                    "SELECT 1 FROM gate_dispatches WHERE id=?",
                    arrayOf(cleanDispId)
                ).use { it.moveToFirst() }
                if (!dispatchExists) return GateResult.Error("Nie znaleziono wydania do powiązania z transportem.")
            }

            var newStatus = visit.status
            var newNotes = visit.notes
            val tRamp = extractRampFromTransportNotes(visit.notes)
            var effectiveRampForDispatch: String? = if (visit.status == GateTransportStatus.AT_RAMP) tRamp else null

            // If transport is already AT_RAMP with a ramp, sync it onto open Delivery
            if (visit.status == GateTransportStatus.AT_RAMP && !tRamp.isNullOrBlank()) {
                if (cleanDelId != null) {
                    db.rawQuery(
                        "SELECT reference,arrival_at,closed_at,ramp FROM gate_deliveries WHERE id=?",
                        arrayOf(cleanDelId)
                    ).use { c ->
                        if (c.moveToFirst()) {
                            val delRef = c.getString(0) ?: ""
                            val arrivedAt = if (c.isNull(1)) null else c.getLong(1)
                            val closedAt = if (c.isNull(2)) null else c.getLong(2)
                            val curRamp = if (c.isNull(3)) null else c.getString(3)
                            if (closedAt == null && (arrivedAt == null || curRamp.isNullOrBlank())) {
                                db.update(
                                    "gate_deliveries",
                                    ContentValues().apply {
                                        put("ramp", tRamp)
                                        if (arrivedAt == null) put("arrival_at", now)
                                        put("updated_at", now)
                                    },
                                    "id=? AND closed_at IS NULL",
                                    arrayOf(cleanDelId)
                                )
                                enqueueOutbox(db, ENTITY_DELIVERY, cleanDelId, OP_UPSERT, now)
                                if (arrivedAt == null) {
                                    writeAudit(
                                        db,
                                        cleanDelId,
                                        null,
                                        "ARRIVAL_CONFIRMED",
                                        "Auto-potwierdzono przyjazd dostawy $delRef (Rampa: $tRamp) przy powiązaniu z pojazdem ${visit.licensePlate}$bySuffix",
                                        now
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (visit.status == GateTransportStatus.CHECKED_IN && cleanDelId != null) {
                // If linked open Delivery is already AT_RAMP (arrivedAt != null && ramp != null), advance waiting truck to AT_RAMP
                db.rawQuery(
                    "SELECT reference,arrival_at,closed_at,ramp FROM gate_deliveries WHERE id=?",
                    arrayOf(cleanDelId)
                ).use { c ->
                    if (c.moveToFirst()) {
                        val delRef = c.getString(0) ?: ""
                        val arrivedAt = if (c.isNull(1)) null else c.getLong(1)
                        val closedAt = if (c.isNull(2)) null else c.getLong(2)
                        val delRamp = if (c.isNull(3)) null else c.getString(3)?.takeIf { it.isNotBlank() }
                        if (closedAt == null && arrivedAt != null && delRamp != null) {
                            newStatus = GateTransportStatus.AT_RAMP
                            newNotes = visit.notes
                                .split(" • ")
                                .filterNot { it.startsWith("Rampa:") }
                                .plus("Rampa: $delRamp")
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                            effectiveRampForDispatch = delRamp
                            writeAudit(
                                db,
                                cleanDelId,
                                null,
                                "TRANSPORT_AT_RAMP",
                                "Auto-skierowano pojazd ${visit.licensePlate} na rampę $delRamp (dostawa $delRef już podstawiona)$bySuffix",
                                now
                            )
                        }
                    }
                }
            }

            // Sync missing ramp onto open Dispatch whenever transport is at ramp
            if (cleanDispId != null && !effectiveRampForDispatch.isNullOrBlank()) {
                db.rawQuery(
                    "SELECT reference,completed_at,ramp FROM gate_dispatches WHERE id=?",
                    arrayOf(cleanDispId)
                ).use { c ->
                    if (c.moveToFirst()) {
                        val dispRef = c.getString(0) ?: ""
                        val completedAt = if (c.isNull(1)) null else c.getLong(1)
                        val curRamp = if (c.isNull(2)) "" else c.getString(2).orEmpty()
                        if (completedAt == null && curRamp.isBlank()) {
                            db.update(
                                "gate_dispatches",
                                ContentValues().apply {
                                    put("ramp", effectiveRampForDispatch)
                                    put("updated_at", now)
                                },
                                "id=? AND completed_at IS NULL",
                                arrayOf(cleanDispId)
                            )
                            enqueueOutbox(db, ENTITY_DISPATCH, cleanDispId, OP_UPSERT, now)
                            writeAudit(
                                db,
                                cleanDelId,
                                null,
                                "DISPATCH_RAMP_LINKED",
                                "Auto-przypisano rampę $effectiveRampForDispatch do wydania $dispRef z powiązanego transportu ${visit.licensePlate}$bySuffix",
                                now
                            )
                        }
                    }
                }
            }

            val rows = db.update(
                "gate_drivers",
                ContentValues().apply {
                    if (cleanDelId != null) put("delivery_id", cleanDelId) else putNull("delivery_id")
                    if (cleanDispId != null) put("dispatch_id", cleanDispId) else putNull("dispatch_id")
                    put("status", newStatus.name)
                    put("notes", newNotes)
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(transportId)
            )
            if (rows != 1) return GateResult.Error("Nie udało się powiązać transportu.")
            enqueueOutbox(db, ENTITY_TRANSPORT, transportId, OP_UPSERT, now)
            writeAudit(
                db,
                cleanDelId,
                null,
                "TRANSPORT_LINKED",
                "Zaktualizowano powiązanie transportu ${visit.licensePlate}$bySuffix",
                now
            )
            updatedVisit = visit.copy(
                deliveryId = cleanDelId,
                dispatchId = cleanDispId,
                status = newStatus,
                notes = newNotes,
                updatedAt = now
            )
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return updatedVisit.let { GateResult.Success(it) }
    }

    @Synchronized
    fun blockTransport(
        transportId: String,
        reason: String,
        operatorName: String = ""
    ): GateResult<GateTransportVisit> {
        val cleanReason = reason.trim()
        if (cleanReason.length < 5) return GateResult.Error("Podaj powód blokady (min. 5 znaków).")
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        var updatedVisit: GateTransportVisit? = null
        db.beginTransaction()
        try {
            val visit = db.rawQuery("SELECT $TRANSPORT_SELECT_COLS FROM gate_drivers WHERE id=?", arrayOf(transportId)).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono pojazdu.")
                c.toGateTransportVisit()
            }
            if (visit.status == GateTransportStatus.CHECKED_OUT) {
                return GateResult.Error("Pojazd opuścił już teren.")
            }
            val updatedNotes = listOf(visit.notes.trim(), "BLOKADA: $cleanReason")
                .filter { it.isNotBlank() }
                .joinToString(" • ")
            val rows = db.update(
                "gate_drivers",
                ContentValues().apply {
                    put("status", GateTransportStatus.BLOCKED.name)
                    put("notes", updatedNotes)
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(transportId)
            )
            if (rows != 1) return GateResult.Error("Nie udało się zablokować pojazdu.")
            enqueueOutbox(db, ENTITY_TRANSPORT, transportId, OP_UPSERT, now)
            writeAudit(
                db,
                visit.deliveryId,
                null,
                "TRANSPORT_BLOCKED",
                "Zablokowano wjazd pojazdu ${visit.licensePlate} (${visit.carrier}): $cleanReason$bySuffix",
                now
            )
            updatedVisit = visit.copy(status = GateTransportStatus.BLOCKED, notes = updatedNotes, updatedAt = now)
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return updatedVisit.let { GateResult.Success(it) }
    }

    @Synchronized
    fun checkOutTransport(transportId: String, operatorName: String = ""): GateResult<GateTransportVisit> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        var updatedVisit: GateTransportVisit? = null
        db.beginTransaction()
        try {
            val visit = db.rawQuery("SELECT $TRANSPORT_SELECT_COLS FROM gate_drivers WHERE id=?", arrayOf(transportId)).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono pojazdu.")
                c.toGateTransportVisit()
            }
            if (visit.status == GateTransportStatus.CHECKED_OUT) {
                return GateResult.Error("Pojazd opuścił już teren.")
            }
            val updatedRows = db.update(
                "gate_drivers",
                ContentValues().apply {
                    put("status", GateTransportStatus.CHECKED_OUT.name)
                    put("check_out_time", now)
                    put("updated_at", now)
                },
                "id=?",
                arrayOf(transportId)
            )
            if (updatedRows != 1) return GateResult.Error("Nie udało się zarejestrować wyjazdu pojazdu.")
            enqueueOutbox(db, ENTITY_TRANSPORT, transportId, OP_UPSERT, now)
            writeAudit(db, visit.deliveryId, null, "TRANSPORT_CHECKED_OUT", "Pojazd ${visit.licensePlate} (${visit.carrier}) opuścił teren$bySuffix", now)
            updatedVisit = visit.copy(status = GateTransportStatus.CHECKED_OUT, checkOutTime = now, updatedAt = now)
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return updatedVisit.let { GateResult.Success(it) }
    }

    @Synchronized
    fun deleteTransport(transportId: String, operatorName: String = ""): GateResult<GateTransportVisit> {
        val db = writableDatabase
        val now = System.currentTimeMillis()
        val bySuffix = operatorName.trim().takeIf { it.isNotBlank() }?.let { " • $it" }.orEmpty()
        var deletedVisit: GateTransportVisit? = null
        db.beginTransaction()
        try {
            val visit = db.rawQuery(
                "SELECT $TRANSPORT_SELECT_COLS FROM gate_drivers WHERE id=?",
                arrayOf(transportId)
            ).use { c ->
                if (!c.moveToFirst()) return GateResult.Error("Nie znaleziono wizyty transportu.")
                c.toGateTransportVisit()
            }
            val deleted = db.delete("gate_drivers", "id=?", arrayOf(transportId))
            if (deleted != 1) return GateResult.Error("Nie udało się usunąć wizyty transportu.")
            enqueueOutbox(db, ENTITY_TRANSPORT, transportId, OP_DELETE, now)
            writeAudit(
                db,
                visit.deliveryId,
                null,
                "TRANSPORT_DELETED",
                "Usunięto wizytę transportu ${visit.licensePlate} (${visit.carrier})$bySuffix",
                now
            )
            deletedVisit = visit
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return deletedVisit.let { GateResult.Success(it) }
    }

    fun listTransports(): List<GateTransportVisit> {
        val result = mutableListOf<GateTransportVisit>()
        readableDatabase.rawQuery(
            "SELECT $TRANSPORT_SELECT_COLS FROM gate_drivers ORDER BY check_in_time DESC",
            null
        ).use { c ->
            while (c.moveToNext()) result += c.toGateTransportVisit()
        }
        return result
    }

    fun getTransportById(transportId: String): GateTransportVisit? {
        return readableDatabase.rawQuery(
            "SELECT $TRANSPORT_SELECT_COLS FROM gate_drivers WHERE id=?",
            arrayOf(transportId)
        ).use { c -> if (c.moveToFirst()) c.toGateTransportVisit() else null }
    }

    @Synchronized
    fun mergeRemoteTransports(items: List<GateTransportVisit>, allowPrune: Boolean = false): Boolean {
        if (items.isEmpty() && !allowPrune) return false
        val db = writableDatabase
        var modified = false
        db.beginTransaction()
        try {
            val pendingIds = pendingEntityIds(db, ENTITY_TRANSPORT) + pendingEntityIds(db, "driver")
            val remoteIds = items.map { it.id }.toSet()
            items.forEach { remote ->
                if (remote.id in pendingIds) return@forEach
                val existing = db.rawQuery(
                    "SELECT updated_at FROM gate_drivers WHERE id=?",
                    arrayOf(remote.id)
                ).use { c -> if (c.moveToFirst()) c.getLong(0) else null }

                val values = ContentValues().apply {
                    put("id", remote.id)
                    put("name", "${remote.licensePlate} • ${remote.carrier}".trim(' ', '•'))
                    put("company", remote.carrier)
                    put("license_plate", remote.licensePlate)
                    put("phone", "")
                    put("badge_number", remote.referenceNumber)
                    if (remote.deliveryId != null) put("delivery_id", remote.deliveryId) else putNull("delivery_id")
                    if (remote.dispatchId != null) put("dispatch_id", remote.dispatchId) else putNull("dispatch_id")
                    put("check_in_time", remote.checkInTime)
                    if (remote.checkOutTime != null) put("check_out_time", remote.checkOutTime) else putNull("check_out_time")
                    put("status", remote.status.name)
                    put("notes", remote.notes)
                    put("updated_at", remote.updatedAt)
                }
                if (existing == null) {
                    if (db.insertWithOnConflict("gate_drivers", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1L) {
                        modified = true
                    }
                } else if (remote.updatedAt >= existing) {
                    if (db.update("gate_drivers", values, "id=?", arrayOf(remote.id)) > 0) {
                        modified = true
                    }
                }
            }
            if (allowPrune) {
                val localIds = db.rawQuery("SELECT id FROM gate_drivers", null).use { c ->
                    buildList { while (c.moveToNext()) add(c.getString(0)) }
                }
                localIds.forEach { localId ->
                    if (localId !in remoteIds && localId !in pendingIds) {
                        if (db.delete("gate_drivers", "id=?", arrayOf(localId)) > 0) {
                            modified = true
                        }
                    }
                }
            }
            db.setTransactionSuccessful()
        } finally {
            if (db.inTransaction()) db.endTransaction()
        }
        return modified
    }

    private fun android.database.Cursor.toGateTransportVisit(): GateTransportVisit {
        val rawName = getString(1)
        val rawCompany = getString(2)
        val carrier = rawCompany.ifBlank { rawName }
        return GateTransportVisit(
            id = getString(0),
            licensePlate = getString(3),
            carrier = carrier,
            referenceNumber = getString(5),
            deliveryId = if (isNull(6)) null else getString(6),
            dispatchId = if (isNull(7)) null else getString(7),
            checkInTime = getLong(8),
            checkOutTime = if (isNull(9)) null else getLong(9),
            status = runCatching { GateTransportStatus.valueOf(getString(10)) }.getOrDefault(GateTransportStatus.CHECKED_IN),
            notes = getString(11),
            updatedAt = getLong(12)
        )
    }

    companion object {
        const val ENTITY_DELIVERY = "delivery"
        const val ENTITY_UNIT = "unit"
        const val ENTITY_DISPATCH = "dispatch"
        const val ENTITY_DISPATCH_UNIT = "dispatch_unit"
        const val ENTITY_PHOTO = "photo"
        const val ENTITY_AUDIT = "audit"
        const val ENTITY_REOPEN = "reopen"
        const val ENTITY_TRANSPORT = "transport"

        const val OP_UPSERT = "UPSERT"
        const val OP_DELETE = "DELETE"

        fun assignmentDocId(dispatchId: String, unitId: String): String = "${dispatchId}_${unitId}"

        private const val DELIVERY_SELECT_COLS_ALIASED =
            "d.id,d.reference,d.kind,d.supplier,d.planned_units,d.gross_weight_kg,d.alley,d.notes,d.created_at,d.closed_at,(SELECT COUNT(*) FROM gate_units u WHERE u.delivery_id=d.id),d.ramp,d.arrival_at,d.planned_at,d.updated_at,d.slot_start_time,d.slot_end_time,d.principal,d.booking_ref,d.file_hbl,d.shipper,d.consignee,d.etd,d.origin_kind,d.adr_un_code,d.adr_class,d.adr_packing_group,d.adr_notes,d.seal_numbers,d.cir_status,d.cir_notes,d.report_sent_at,d.report_sent_by"
        private const val UNIT_SELECT_COLS =
            "id,delivery_id,external_code,unit_type,length_cm,width_cm,height_cm,state,dispatch_id,created_at,blocked_reason,blocked_at,updated_at,origin,package_count,gross_weight_kg,location,seal_number,created_by"
        private const val UNIT_SELECT_COLS_ALIASED =
            "u.id,u.delivery_id,u.external_code,u.unit_type,u.length_cm,u.width_cm,u.height_cm,u.state,u.dispatch_id,u.created_at,u.blocked_reason,u.blocked_at,u.updated_at,u.origin,u.package_count,u.gross_weight_kg,u.location,u.seal_number,u.created_by"
        private const val PHOTO_SELECT_COLS =
            "id,delivery_id,relative_path,display_name,created_at,storage_path,remote_url,sync_status,updated_at,category"
        private const val TRANSPORT_SELECT_COLS =
            "id,name,company,license_plate,phone,badge_number,delivery_id,dispatch_id,check_in_time,check_out_time,status,notes,updated_at"
    }
}