package com.alarmpad.multi

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import java.security.SecureRandom

object AlarmCloud {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val random = SecureRandom()
    fun currentUid(): String? = auth.currentUser?.uid

    fun ensureAuth(done: (String?, String?) -> Unit) {
        auth.currentUser?.let { done(it.uid, null); return }
        auth.signInAnonymously().addOnSuccessListener { done(it.user?.uid, null) }
            .addOnFailureListener { done(null, it.localizedMessage ?: "Authentication failed") }
    }

    fun createManager(done: (String?, String?) -> Unit) {
        ensureAuth { uid, error ->
            if (uid == null) { done(null, error); return@ensureAuth }
            val family = db.collection("families").document()
            val code = (1..8).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"[random.nextInt(32)] }.joinToString("")
            val batch = db.batch()
            batch.set(family, mapOf("managerUid" to uid, "createdAt" to System.currentTimeMillis(), "active" to true, "pairCode" to code))
            batch.set(family.collection("members").document(uid), mapOf("uid" to uid, "role" to "manager", "name" to "Manager", "active" to true))
            batch.set(db.collection("pairCodes").document(code), mapOf("familyId" to family.id, "active" to true, "createdBy" to uid, "createdAt" to System.currentTimeMillis()))
            batch.commit().addOnSuccessListener { done(family.id + "|" + code, null) }
                .addOnFailureListener { done(null, it.localizedMessage ?: "Could not create family") }
        }
    }

    fun joinClient(codeInput: String, done: (String?, String?) -> Unit) {
        val code = codeInput.trim().uppercase()
        ensureAuth { uid, error ->
            if (uid == null) { done(null, error); return@ensureAuth }
            db.collection("pairCodes").document(code).get().addOnSuccessListener { p ->
                val familyId = p.getString("familyId")
                if (!p.exists() || p.getBoolean("active") != true || familyId.isNullOrBlank()) {
                    done(null, "Pairing code invalid or disabled")
                } else {
                    val batch = db.batch()
                    batch.set(db.collection("families").document(familyId).collection("members").document(uid),
                        mapOf("uid" to uid, "role" to "client", "name" to "Client", "active" to true, "pairCode" to code), SetOptions.merge())
                    batch.commit().addOnSuccessListener { done(familyId, null) }
                        .addOnFailureListener { done(null, it.localizedMessage ?: "Join failed") }
                }
            }.addOnFailureListener { done(null, it.localizedMessage ?: "Code lookup failed") }
        }
    }

    fun saveAlarm(familyId: String, alarm: AlarmItem, done: ((String?) -> Unit)? = null) {
        val data = mapOf("id" to alarm.id, "label" to alarm.label, "hour" to alarm.hour, "minute" to alarm.minute,
            "days" to alarm.days.toList(), "enabled" to alarm.enabled, "message" to alarm.message, "tone" to alarm.tone,
            "ownerDevice" to alarm.ownerDevice, "source" to alarm.source, "snoozeMinutes" to alarm.snoozeMinutes, "updatedAt" to System.currentTimeMillis())
        db.collection("families").document(familyId).collection("alarms").document(alarm.id)
            .set(data, SetOptions.merge()).addOnCompleteListener { done?.invoke(if (it.isSuccessful) null else it.exception?.localizedMessage) }
    }

    fun deleteAlarm(familyId: String, id: String) {
        db.collection("families").document(familyId).collection("alarms").document(id).delete()
    }

    fun listen(familyId: String, onAlarms: (List<AlarmItem>) -> Unit, onError: (String) -> Unit): ListenerRegistration =
        db.collection("families").document(familyId).collection("alarms").addSnapshotListener { snap, e ->
            if (e != null) { onError(e.localizedMessage ?: "Sync error"); return@addSnapshotListener }
            val items = snap?.documents.orEmpty().mapNotNull { d ->
                try { AlarmItem(d.getString("id") ?: d.id, d.getString("label") ?: "Alarm",
                    (d.getLong("hour") ?: 7).toInt(), (d.getLong("minute") ?: 0).toInt(),
                    (d.get("days") as? List<*>)?.mapNotNull { (it as? Number)?.toInt() }?.toSet() ?: emptySet(),
                    d.getBoolean("enabled") ?: true, d.getString("message") ?: "", d.getString("tone") ?: "Default",
                    d.getString("ownerDevice") ?: "Paired device", d.getString("source") ?: "CLOUD",
                    (d.getLong("snoozeMinutes") ?: 5L).toInt())
                } catch (_: Exception) { null }
            }
            onAlarms(items)
        }

    data class DeviceMember(val uid: String, val name: String, val role: String, val active: Boolean)

    fun listenMembers(familyId: String, onMembers: (List<DeviceMember>) -> Unit, onError: (String) -> Unit): ListenerRegistration =
        db.collection("families").document(familyId).collection("members").addSnapshotListener { snap, e ->
            if (e != null) { onError(e.localizedMessage ?: "Member sync failed"); return@addSnapshotListener }
            onMembers(snap?.documents.orEmpty().map { d ->
                DeviceMember(d.id, d.getString("name") ?: "Client", d.getString("role") ?: "client", d.getBoolean("active") ?: false)
            })
        }

    fun setMemberActive(familyId: String, uid: String, active: Boolean, done: (String?) -> Unit = {}) {
        db.collection("families").document(familyId).collection("members").document(uid)
            .update("active", active).addOnCompleteListener { done(if (it.isSuccessful) null else it.exception?.localizedMessage) }
    }

    fun renewPairCode(familyId: String, done: (String?, String?) -> Unit) {
        ensureAuth { uid, error ->
            if (uid == null) { done(null, error); return@ensureAuth }
            val familyRef = db.collection("families").document(familyId)
            familyRef.get().addOnSuccessListener { family ->
                if (family.getString("managerUid") != uid) {
                    done(null, "Manager permission required")
                } else {
                    val code = (1..8).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"[random.nextInt(32)] }.joinToString("")
                    val batch = db.batch()
                    family.getString("pairCode")?.let { old -> batch.update(db.collection("pairCodes").document(old), "active", false) }
                    batch.set(db.collection("pairCodes").document(code), mapOf("familyId" to familyId, "active" to true, "createdBy" to uid, "createdAt" to System.currentTimeMillis()))
                    batch.update(familyRef, "pairCode", code)
                    batch.commit().addOnSuccessListener { done(code, null) }.addOnFailureListener { done(null, it.localizedMessage) }
                }
            }.addOnFailureListener { done(null, it.localizedMessage) }
        }
    }

    fun disconnect(familyId: String, done: (String?) -> Unit) {
        val uid = auth.currentUser?.uid
        if (uid == null) { done("Not signed in"); return }
        db.collection("families").document(familyId).collection("members").document(uid)
            .update("active", false).addOnCompleteListener { done(if (it.isSuccessful) null else it.exception?.localizedMessage) }
    }
}
