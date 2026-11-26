package ir.khanoomi.geofencealert

import ir.khanoomi.geofencealert.service.TripReconcile
import org.junit.Assert.*
import org.junit.Test

class TripReconcileTest {

    @Test
    fun `inside with no open trip triggers catch-up enter`() {
        val a = TripReconcile.decide(
            isInside = true, insideSince = 0L, acknowledged = false,
            wasAlerting = false, nowMillis = 1_000_000L,
            distanceM = 50.0, radiusM = 200.0
        )
        assertEquals(TripReconcile.Action.ENTER, a)
    }

    @Test
    fun `inside with open trip and no alert stays silent`() {
        val a = TripReconcile.decide(
            isInside = true, insideSince = 900_000L, acknowledged = false,
            wasAlerting = false, nowMillis = 1_000_000L,
            distanceM = 50.0, radiusM = 200.0
        )
        assertEquals(TripReconcile.Action.NONE, a)
    }

    @Test
    fun `inside with open trip stopped by user stays silent`() {
        val a = TripReconcile.decide(
            isInside = true, insideSince = 900_000L, acknowledged = true,
            wasAlerting = false, nowMillis = 1_000_000L,
            distanceM = 50.0, radiusM = 200.0
        )
        assertEquals(TripReconcile.Action.NONE, a)
    }

    @Test
    fun `inside with open trip that was alerting resumes the alert`() {
        val a = TripReconcile.decide(
            isInside = true, insideSince = 900_000L, acknowledged = false,
            wasAlerting = true, nowMillis = 1_000_000L,
            distanceM = 50.0, radiusM = 200.0
        )
        assertEquals(TripReconcile.Action.RESUME, a)
    }

    @Test
    fun `inside with open trip that was alerting but stopped by user stays silent`() {
        val a = TripReconcile.decide(
            isInside = true, insideSince = 900_000L, acknowledged = true,
            wasAlerting = true, nowMillis = 1_000_000L,
            distanceM = 50.0, radiusM = 200.0
        )
        assertEquals(TripReconcile.Action.NONE, a)
    }

    @Test
    fun `outside with stale trip far away closes the trip`() {
        val a = TripReconcile.decide(
            isInside = false, insideSince = 100_000L, acknowledged = true,
            wasAlerting = false, nowMillis = 1_000_000L,
            distanceM = 500.0, radiusM = 200.0
        )
        assertEquals(TripReconcile.Action.CLOSE_TRIP, a)
    }

    @Test
    fun `outside with fresh trip does not close it (flap protection)`() {
        val a = TripReconcile.decide(
            isInside = false, insideSince = 950_000L, acknowledged = true,
            wasAlerting = false, nowMillis = 1_000_000L,
            distanceM = 500.0, radiusM = 200.0
        )
        assertEquals(TripReconcile.Action.NONE, a)
    }

    @Test
    fun `outside with stale trip but near the boundary does not close it`() {
        val a = TripReconcile.decide(
            isInside = false, insideSince = 100_000L, acknowledged = true,
            wasAlerting = false, nowMillis = 1_000_000L,
            distanceM = 250.0, radiusM = 200.0
        )
        assertEquals(TripReconcile.Action.NONE, a)
    }

    @Test
    fun `outside with no open trip does nothing`() {
        val a = TripReconcile.decide(
            isInside = false, insideSince = 0L, acknowledged = false,
            wasAlerting = false, nowMillis = 1_000_000L,
            distanceM = 500.0, radiusM = 200.0
        )
        assertEquals(TripReconcile.Action.NONE, a)
    }
}
